package netsmart.etl;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONObject;
import netsmart.ywjk.service.guidangService;
import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

public class GetDzdaFileDataEtl implements EtlCustomRunInterface
{

	private Logger logger = Logger.getLogger(GetDzdaFileDataEtl.class.getName());
	
	@Override
	public int etlRun(EtlField etlField)
	{
		int ret = 0;
		logger.info("-------欢迎进入异常档案数据，主动调用归档接口。----begin---------");
		String desc = etlField.getEtlRunDesc();
		Map map = BasicStringUtil.getParseMapString(desc);
		String field01 = (String) map.get("field01");
		String businessCode = (String) map.get("business_code");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetDzdaFileDataEtl.class.getName());
		
		String guidangUrlPath = systemConfigMgr.getConfigString("whgjj.dzdaguidangxinxi");
		logger.info("本地调用业务系统 异常结果告知 接口，接口url为："+guidangUrlPath);
			
		if(getDzdaFileDataUtil(guidangUrlPath, field01, businessCode,  dbTran))
		{
			logger.info("归档成功，操作结束！");
			ret = 1;
		}
		else
		{
			logger.info("归档失败，操作结束！");
		}
		logger.info("-------异常档案数据，主动调用归档接口----end---------。");
		
		return ret;
	}
	
	
	
	private boolean getDzdaFileDataUtil(String guidangUrlPath, String field01, String businessCode, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		if(BasicStringUtil.isNotNullString(field01,businessCode))
		{
			logger.info("-----单笔主动抓取归档测试调用开始！field01："+field01+";businessCode:"+businessCode);
			
			
			
			retFlag = interFaceGuiDang(guidangUrlPath, field01, businessCode, dbTran);
			
			logger.info("-----单笔主动抓取归档单笔测试调用结束！field01:"+field01);
		}
		else
		{
			logger.info("-----单笔主动抓取归档-测试调用开始！");
			
			//查出所有状态为100/200 的数据，就是有异常的。【如果归档成功了，就需要在该表中查一查，是否存在该数据。如果存在，则将该数据的flag状态改成200.  如果归档失败了，就往这个表中插入一条数据，重复就不插入。】
			String selSql = "select business_code,field01,err_info from basic_guidang_err_info where flag in  ('100','200') ";
			Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
			Map tempMap = new HashMap();
			for(int i=1;i<dataAllMap.size();i++)
			{
				tempMap = (Map) dataAllMap.get(String.valueOf(i));
				logger.info("批量处理当前处理笔数：  "+i+"  ;当前流水号："+field01);
				field01 = (String) tempMap.get("FIELD01");
				businessCode = (String) tempMap.get("BUSINESS_CODE");
				retFlag = interFaceGuiDang(guidangUrlPath, field01, businessCode, dbTran);
				
				if(!retFlag)
				{
					logger.error("接口调用异常！field01:"+field01);
					break;
				}
				else
				{
					logger.info("成功调用一笔！field01:"+field01);
				}
			}
			logger.info("-单笔主动抓取归档----批量回写结束！");
		}
		
		return retFlag;
	}
	
	
	
	
	private boolean interFaceGuiDang(String guidangUrlPath, String field01, String businessCode, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		String data = "";
		
		Map dataMap = new HashMap();
		dataMap.put("ywlsh", field01);
		dataMap.put("ywlxdm", businessCode);
		
		data = JSONObject.fromObject(dataMap).toString();
		
		String ywReturnData = "";
		if(guidangUrlPath.startsWith("https") || guidangUrlPath.startsWith("HTTPS"))
		{
			ywReturnData = interfaceUtilHttps(guidangUrlPath);
		}
		else
		{
			ywReturnData = interfaceUtilHttp(guidangUrlPath, data);
		}
		
		logger.info("档案归档异常结果反馈接口 回参为："+ywReturnData);
		
		Map returnMap = getMapFromJson(ywReturnData);
		
		if(returnMap != null && !returnMap.isEmpty())
		{
			//将数据拿到，调用档案系统的归档接口。
			guidangService guidang = new guidangService();
			Map retMap = guidang.dzdaGuiDang(returnMap);
			if("1".equals(retMap.get("code")))
			{
				markSuccessDataUtil("1", field01, businessCode,"归档成功！", dbTran);
				retFlag = true;
			}
			else
			{
				logger.error("档案归档操作失败了！"+retMap.get("message"));
			}
		}
		else
		{
			logger.error("接口调用失败了！field01:"+field01);
			markDataUtil("100", field01, businessCode, ywReturnData, dbTran);
		}
		
		
		return retFlag;
	}
	
	
	private boolean markSuccessDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		
		if(dbTran.isExistsData("select field01 from basic_guidang_err_info where field01 ='"+field01+"' and business_code ='"+businessCode+"'"))
		{
			String updateSql = "update basic_guidang_err_info set flag ='"+resultFlag+"'  ,last_req_time = sysdate, last_req_data = '"+lastReturnData+"' where field01 = '"+field01+"' and business_code = '"+businessCode+"' ";
			if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
			{
				retFlag = true;
				logger.info("档案归档接收成功，更新标记操作成功了！");	
			}
			else
			{
				logger.error("更新标记操作失败了！"+updateSql);
			}
		}
		return retFlag;
	}
	
	
	private boolean markDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		String updateSql = "update basic_guidang_err_info set flag ='"+resultFlag+"',err_desc='调用业务系统接口获取归档数据失败！' ,req_num = req_num +1 ,last_req_time = sysdate, last_req_data = '"+lastReturnData+"' where field01 = '"+field01+"' and business_code = '"+businessCode+"' ";
		if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
		{
			retFlag = true;
			logger.info("更新标记操作成功了！");	
		}
		else
		{
			logger.error("更新标记操作失败了！"+updateSql);
		}
		return retFlag;
	}
	
	private  Map getMapFromJson(String jsonData)
	{
		System.out.println("完整结束");
		Map<String, Object> dataMap = null;
		if (BasicStringUtil.isNotNullString(jsonData))
		{
			dataMap = JSONObject.fromObject(jsonData);
		}
		return dataMap;
	}
	
	private  String interfaceUtilHttps(String urlPath)
	{
		CloseableHttpResponse response = null;
		CloseableHttpClient httpclient = null;
		String returnStr = "";
		try {
			// 实现一个X509TrustManager接口，用于绕过验证，不用修改里面的方法
			X509TrustManager trustManager = new X509TrustManager()
			{
				@Override
				public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException
				{
					// TODO Auto-generated method stub
				}
				@Override
				public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException
				{
					// TODO Auto-generated method stub
				}
				@Override
				public X509Certificate[] getAcceptedIssuers()
				{
					// TODO Auto-generated method stub
					return null;
				}
			};
			
			SSLContext sc = SSLContext.getInstance("TLSv1");
			sc.init(null, new TrustManager[]{ trustManager }, null);
			
			
			
	        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sc,NoopHostnameVerifier.INSTANCE);
			httpclient = HttpClients.custom().setSSLSocketFactory(sslsf).build();
			HttpGet httpGet = new HttpGet(urlPath);
			response = httpclient.execute(httpGet);
			HttpEntity entity = response.getEntity();
			returnStr = EntityUtils.toString(entity, "utf-8");
			
			response.close();
			httpclient.close();
			
			
		} catch (KeyManagementException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			logger.info("1111111111111111",e);
		} catch (NoSuchAlgorithmException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			logger.info("1111111111111122",e);
		} catch (ClientProtocolException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
		} catch (IOException e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			logger.info("1111111111111133",e);
		}
		 finally
		{
			 if(response != null)
			 {
				 try {
					response.close();
				} catch (IOException e) {
					e.printStackTrace();
					logger.info("1111111111111144",e);
				}
			 }
			 
			 if(httpclient != null)
			 {
				 try
				{
					httpclient.close();
				} catch (IOException e)
				{
					// TODO Auto-generated catch block
					e.printStackTrace();
					logger.info("1111111111111155",e);
				}
			 }
			 
			 
		}
		
		return returnStr;
	}
		
	
	private  String interfaceUtilHttp(String urlPath, String data)
	{
		HttpURLConnection conn ;
		InputStream is = null;
		BufferedReader br = null;
		try
		{
			System.out.println("调用的类型为----------------:"+urlPath);
			URL url = new URL(urlPath);
			// 打开和url之间的连接
			conn = (HttpURLConnection) url.openConnection();
			PrintWriter out = null;

			/** 设置URLConnection的参数和普通的请求属性****start ***/

			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

			conn.setRequestProperty("Content-Type","application/json");
			
			/** 设置URLConnection的参数和普通的请求属性****end ***/
			
			// 设置是否向httpUrlConnection输出，设置是否从httpUrlConnection读入，此外发送post请求必须设置这两个
			// 最常用的Http请求无非是get和post，get请求可以获取静态页面，也可以把参数放在URL字串后面，传递给servlet，
			// post与get的 不同之处在于post的参数不是放在URL字串里面，而是放在http请求的正文内。
			conn.setDoOutput(true);
			conn.setDoInput(true);

			conn.setRequestMethod("POST");// GET和POST必须全大写
			/** GET方法请求*****start */
			/**
			 * 如果只是发送GET方式请求，使用connet方法建立和远程资源之间的实际连接即可；
			 * 如果发送POST方式的请求，需要获取URLConnection实例对应的输出流来发送请求参数。
			 * */
			
			  
//			  conn.connect();
			  
			 

			/** GET方法请求*****end */

			/*** POST方法请求****start */

			
			out = new
			PrintWriter(conn.getOutputStream());//获取URLConnection对象对应的输出流
			out.print(data);//发送请求参数即数据
			out.flush();//缓冲数据
			 
			/*** POST方法请求****end */

			// 获取URLConnection对象对应的输入流
			is = conn.getInputStream();
			// 构造一个字符流缓存
			br = new BufferedReader(new InputStreamReader(is));
			String str = "";
			String retStr = "";
			while ((str = br.readLine()) != null)
			{
				str = new String(str.getBytes(), "UTF-8");// 解决中文乱码问题
				System.out.println(str);
				retStr = retStr + str;
			}
			// 关闭流
			is.close();
			// 断开连接，最好写上，disconnect是在底层tcp socket链接空闲时才切断。如果正在被其他线程使用就不切断。
			// 固定多线程的话，如果不disconnect，链接会增多，直到收发不出信息。写上disconnect后正常一些。
			conn.disconnect();
			
			
			return retStr;
		} catch (Exception e)
		{
			e.printStackTrace();
			logger.error("1050-调用接口时001，失败了", e);
			return null;
		}
		finally
		{
			try 
			{
				if(is != null)
				{
					is.close();
				}
				if(br != null)
				{
					br.close();
				}
			} catch (IOException e) {
				// TODO 自动生成的 catch 块
				e.printStackTrace();
			}
		}
	}
	
	
}
