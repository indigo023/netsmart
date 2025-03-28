package netsmart.etl;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务系统机构同步接口
 * @author Administrator
 *
 */
public class BranchAndUserQueryEtl implements EtlCustomRunInterface
{
	private static final Logger log = Logger.getLogger(BranchAndUserQueryEtl.class.getName());

	public int etlRun(EtlField arg0)
	{
		log.info("-------------------------进入etl-------------------");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(BranchAndUserQueryEtl.class.getName());
		
		if(getDeptBranchData(dbTran))
		{
			if(getPersonData(dbTran))
			{
				log.info("同步成功！");
			}
			else
			{
				log.error("同步用户失败了");
			}
		}
		else
		{
			log.error("同步机构失败了");
		}
		log.info("-------------------------退出etl-------------------");		

		return 0;
	}

	
	
	private boolean getPersonData(DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		
		
		log.info("***1柜员查询接口开始运行***");
		
		String url = systemConfigMgr.getConfigString("whgjj.dzdagetuser");
		String product_id = "4306020015";

		Map dataMap = new HashMap();
		dataMap.put("product_id", product_id);
		dataMap.put("page", "0");
		dataMap.put("size", "0");
		String dataJson = JSONObject.fromObject(dataMap).toString();

		log.info("1---调用链接为：" + url + ",传递的参数为：" + dataJson);
		String resStr = interfaceUtilHttp(url, dataJson);
		if (BasicStringUtil.isNotNullString(resStr))
		{
			Map retMap = getMapFromJson(resStr);
			
			if("200".equals(retMap.get("state")) && (!"0".equals(retMap.get("totalcount"))) )
			{
				String jgbm = "";
				String xingming = "";
				String id = "";
				String sfzh = "";
				Map detpMap = new HashMap();
				
//				String results = (String) retMap.get("results");
				List dataList = new ArrayList();
				dataList = JSONArray.fromObject(retMap.get("results"));
				for(int i=0;i<dataList.size();i++)
				{
					log.info("1当前循环次数："+(1+i));
					detpMap = (Map) dataList.get(i);
					jgbm = (String) detpMap.get("jgbm");//机构代码
					id = (String) detpMap.get("id");//柜员ID
					xingming = (String) detpMap.get("xingming");//柜员名称
					sfzh = (String) detpMap.get("zjhm");//证件号码（登陆账号）
					
					if(!dbTran.isExistsData("select id from gjj_user_info where id='"+id+"' and jgbm = '"+jgbm+"' "))
					{
						
						if(dbTran.ExecuteUpdateSQL("delete from gjj_user_info where id = '"+id+"'")>0)
						{
							log.info("用户sfzh:"+sfzh+",已存在数据库，但是变更了机构，删除成功，重新获取");
						}
						
						String instsql = "insert into gjj_user_info(id,jgbm,xingming,sfzh) values('" + id + "','" + jgbm + "','" + xingming + "','"+sfzh+"')";
						if (dbTran.ExecuteUpdateOnlyoneSQL(instsql))
						{
							log.info("1插入一条数据成功！sfzh:"+sfzh);
							retFlag = true;
						} else
						{
							log.error("1插入数据失败！sql：" + instsql);
							retFlag = false;
							break;
						}
					}
					else
					{
						log.info("1已经存在，无需重复插入！sfzh:"+sfzh);
						retFlag = true;
					}
				}
			}
			else
			{
				log.error("1接口调用失败了！retStr:"+resStr);
			}
			
		} else
		{
			log.error("1调用接口失败或收到的返回字符串为空！");
		}
		log.info("***1柜员查询接口运行完成***");
		
		
		return retFlag;
	}
	
	
	private boolean getDeptBranchData(DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		log.info("***部门查询接口开始运行***");
		
		String url = systemConfigMgr.getConfigString("whgjj.dzdagetbranch");
//		String source_bm = "4306020015";
		String product_id = "4306020015";

		Map dataMap = new HashMap();
//		dataMap.put("bm", source_bm);
		dataMap.put("product_id", product_id);
		dataMap.put("page", "0");
		dataMap.put("size", "0");
		String dataJson = JSONObject.fromObject(dataMap).toString();

		log.info("10023---调用链接为：" + url + ",传递的参数为：" + dataJson);
		String resStr = interfaceUtilHttp(url, dataJson);
		if (BasicStringUtil.isNotNullString(resStr))
		{
			Map retMap = getMapFromJson(resStr);
			
//			log.info("获取返回参数成功！result:" + results);

			if("200".equals(retMap.get("state")) && (!"0".equals(retMap.get("totalcount"))) )
			{
//				String jgbh = "";
				String jgmc = "";
				String jgbm = "";
				String sjjgmc = "";
				String sjjgbm = "";
				
				Map detpMap = new HashMap();
				
//				String results = (String) retMap.get("results");
				List dataList = new ArrayList();
				dataList = JSONArray.fromObject(retMap.get("results"));
				for(int i=0;i<dataList.size();i++)
				{
					log.info("当前循环次数："+(1+i));
					detpMap = (Map) dataList.get(i);
					jgbm = (String) detpMap.get("jgbm");//机构代码
					jgmc = (String) detpMap.get("jgmc");//机构名称
					sjjgbm = (String) detpMap.get("gsbm");//上级机构代码
					sjjgmc = (String) detpMap.get("gsmc");//上级机构代码
					
					//先判断上级机构代码是否存在：
					if(!dbTran.isExistsData("select jgbm from gjj_branch_info where jgbm='"+sjjgbm+"' "))
					{
						String instsql = "insert into gjj_branch_info(jgbm,sjjgbh,mc) values('" + sjjgbm + "','','" + sjjgmc + "')";
						if (dbTran.ExecuteUpdateOnlyoneSQL(instsql))
						{
							log.info("插入一条数据成功！bm:"+sjjgbm);
							retFlag = true;
						} else
						{
							log.error("插入数据失败！sql：" + instsql);
							retFlag = false;
							break;
						}
					}
					else
					{
						log.info("已经存在，无需重复插入！jgbm:"+sjjgbm);
						retFlag = true;
					}

					
					if(!dbTran.isExistsData("select jgbm from gjj_branch_info where jgbm='"+jgbm+"' "))
					{
						String instsql = "insert into gjj_branch_info(jgbm,sjjgbh,mc) values('" + jgbm + "','" + sjjgbm + "','" + jgmc + "')";
						if (dbTran.ExecuteUpdateOnlyoneSQL(instsql))
						{
							log.info("插入一条数据成功！jgbm:"+jgbm);
							retFlag = true;
						} else
						{
							log.error("插入数据失败！sql：" + instsql);
							retFlag = false;
							break;
						}
					}
					else
					{
						log.info("已经存在，无需重复插入！jgbm:"+jgbm);
						retFlag = true;
					}
				}
			}
			else
			{
				log.error("接口调用失败了！retStr:"+resStr);
			}
			
		} else
		{
			log.error("调用接口失败或收到的返回字符串为空！");
		}
		log.info("***部门查询接口运行完成***");
		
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
		else
		{
			log.info("json转map失败了！");
		}
		return dataMap;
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

			conn.setRequestProperty("Content-Type","application/json;chartset=UTF-8");
			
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
			br = new BufferedReader(new InputStreamReader(is,"UTF-8"));  //从源头就设置编码。
			String str = "";
			String retStr = "";
			while ((str = br.readLine()) != null)
			{
//				str = new String(str.getBytes(), "UTF-8");// 解决中文乱码问题。在这里设置，经常出现 部分中文仍然乱码。
//				System.out.println(str);
				retStr = retStr + str;
				
			}
//			System.out.println(retStr);
			// 关闭流
			is.close();
			// 断开连接，最好写上，disconnect是在底层tcp socket链接空闲时才切断。如果正在被其他线程使用就不切断。
			// 固定多线程的话，如果不disconnect，链接会增多，直到收发不出信息。写上disconnect后正常一些。
			conn.disconnect();
			
			
			return retStr;
		} catch (Exception e)
		{
			e.printStackTrace();
			log.error("1050-调用接口时001，失败了", e);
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
