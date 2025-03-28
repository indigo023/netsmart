package netsmart.etl;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GetDzdaMxDataEtl implements EtlCustomRunInterface
{
	private final Logger logger = Logger.getLogger(GetDzdaMxDataEtl.class.getName());
	
	@Override
	public int etlRun(EtlField etlFiled)
	{
		logger.info("-----------进入电子档案业务明细获取接口！----------");
		try
		{
			String descData = etlFiled.getEtlRunDesc();
			Map descDataMap = BasicStringUtil.getParseMapString(descData);
			
			logger.info("etl备注传参解析后的数据为descDataMap："+descDataMap);
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
			
			/**
			 * 电子档案业务明细获取接口
			 */
			String KaiShiChaXunDate = (String) descDataMap.get("kscxrq");
			String jieShuChaXunDate = (String) descDataMap.get("jscxrq");
			String businessCode = (String) descDataMap.get("ywlxdm");

			if(BasicStringUtil.isNullString(KaiShiChaXunDate,jieShuChaXunDate))
			{
//				KaiShiChaXunDate = BasicDateUtil.getCurrentDateString();
				KaiShiChaXunDate = BasicDateUtil.getCurrentYearString()+"-"+ BasicDateUtil.getCurrentMonthString()+"-"+BasicDateUtil.getCurrentDayString();
				
//				jieShuChaXunDate = BasicDateUtil.getCurrentDateString();
				jieShuChaXunDate = BasicDateUtil.getCurrentYearString()+"-"+ BasicDateUtil.getCurrentMonthString()+"-"+BasicDateUtil.getCurrentDayString();
			}
			
			
			String getDzdaMxUrlPath = systemConfigMgr.getConfigString("whgjj.dzdamx");
			
//			getDzdaMxUrlPath =  "http://192.169.11.102:8028/EAMS/business/dacj$m=mxxxquery.service";
			logger.info("本地调用业务系统获取档案明细接口，接口url为："+getDzdaMxUrlPath);
			
			
			getDzdaMxData(getDzdaMxUrlPath, KaiShiChaXunDate, jieShuChaXunDate, dbTran);
			
		}
		catch(Exception e)
		{
			logger.error("系统接口异常001",e);
		}
		
		logger.info("-----------业务系统调用明细数据获取接口结束！----------");
		
		
		
		return 0;
	}

	private boolean getDzdaMxData(String getDzdaMxUrlPath, String KaiShiChaXunDate, String jieShuChaXunDate, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		try
		{
			getDzdaMxUrlPath = getDzdaMxUrlPath ; //+"?kscxrq="+KaiShiChaXunDate+"&jscxrq="+jieShuChaXunDate;
			Map dataMap = new HashMap();
			dataMap.put("kscxrq", KaiShiChaXunDate);
			dataMap.put("jscxrq", jieShuChaXunDate);
			String data = JSONObject.fromObject(dataMap).toString();
			String ywReturnData = "";
			if(getDzdaMxUrlPath.startsWith("https") || getDzdaMxUrlPath.startsWith("HTTPS"))
			{
				ywReturnData = interfaceUtilHttps(getDzdaMxUrlPath);
			}
			else
			{
				ywReturnData = interfaceUtilHttp(getDzdaMxUrlPath, data);
			}
			
			logger.info("业务档案明细接口回参为："+ywReturnData);
			
			Map returnMap = getMapFromJson(ywReturnData);
			
			if("1".equals(returnMap.get("code")))
			{
				retFlag = true;
				logger.info("接口调用成功了！KaiShiChaXunDate:"+KaiShiChaXunDate+"; jieShuChaXunDate:"+jieShuChaXunDate);
				
				getMxFromData(returnMap,dbTran);
			}
			else
			{
				logger.error("接口调用失败了！KaiShiChaXunDate:"+KaiShiChaXunDate+"; jieShuChaXunDate:"+jieShuChaXunDate);
			}
		}
		catch(Exception e)
		{
			logger.error("异常002",e);
		}
		
		return retFlag;
	}
	

	private void getMxFromData(Map returnMap, DBExecuteTranMgr dbTran)
	{
		try
		{
			List list = new ArrayList();
			list = JSONArray.fromObject(returnMap.get("data")) ;
			Map listMap = new HashMap();
			String field01 = "";
			String businessCode = "";
			for(int i=0;i<list.size();i++)
			{
				listMap = (Map) list.get(i);
				field01 = (String) listMap.get("ywlsh");
				businessCode = (String) listMap.get("ywlxdm");
				if(markDzdaTable(field01,businessCode, dbTran))
				{
					logger.info("一条明细记表成功！field01:"+field01+",数量："+i+1);
				}
				else
				{
					logger.error("一条明细记表是失败了！");
					break;
				}
			}
			logger.info("处理数据明细循环结束！");
			
		}
		catch(Exception e)
		{
			logger.error("异常001",e);
		}
	}

	private boolean markDzdaTable(String field01, String businessCode, DBExecuteTranMgr dbTran)
	{
		// TODO Auto-generated method stub
		boolean retFlag = false;
		
		if(dbTran.isExistsData("select field01 from basic_guidang_mx_info where field01 = '"+field01+"' and business_code = '"+businessCode+"' "))
		{
			if(!(dbTran.ExecuteUpdateSQL("delete from basic_guidang_mx_info where field01 = '"+field01+"' and business_code = '"+businessCode+"' ")>0))
			{
				logger.error("插入前，删除已存在数据失败了！field01:"+field01+";businessCode:"+businessCode);
			}
		}
		
		String id = dbTran.getSequence("S_BASIC_GUIDANG_MX_INFO");
		String insertSql = "insert into basic_guidang_mx_info (id,field01,business_code) values ("+id+",'"+field01+"','"+businessCode+"') ";
		if(dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
		{
			logger.info("记录数据成功！field01:"+field01);
			retFlag = true;
		}
		else
		{
			logger.error("记录一条明细数据到表中失败了！"+insertSql);
		}
		
		return retFlag;
		
	}

	private  Map getMapFromJson(String jsonData)
	{
	
		Map<String, Object> dataMap = null;
		try
		{
			System.out.println("完整结束");
			if (BasicStringUtil.isNotNullString(jsonData))
			{
				dataMap = JSONObject.fromObject(jsonData);
			}
		}
		catch(Exception e)
		{
			logger.error("异常002",e);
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
			
			 
//			 conn.connect();
			 
			 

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
			br = new BufferedReader(new InputStreamReader(is,"UTF-8"));// 从源头解决中文乱码问题
			String str = "";
			String retStr = "";
			while ((str = br.readLine()) != null)
			{
//				str = new String(str.getBytes(), "UTF-8");// 解决中文乱码问题
//				System.out.println(str);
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
