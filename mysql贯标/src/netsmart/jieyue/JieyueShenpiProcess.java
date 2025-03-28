package netsmart.jieyue;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class JieyueShenpiProcess implements customBasicSqlRunInterface
{
	private Logger logger = Logger.getLogger(JieyueShenpiProcess.class.getName());

	@Override
	public int sqlExecute(RSMemoryMgr arg0, String arg1)
	{
		String flag = arg0.getRowChangeSqlParseValue("req", "SP_FLAG");
		String spCaozuo = arg0.getRowChangeSqlParseValue("req", "SP_CAOZUO");
		String userMan = arg0.getRowChangeSqlParseValue("log", "user");
		String businessKey = arg0.getRowChangeSqlParseValue("row", "BUSINESS_KEY_");
		String taskId = arg0.getRowChangeSqlParseValue("row", "ID_");
		String actMainId = businessKey.split(":")[1];

		Map actProcessIpPortMap = DBExecuteMgr.getSelectSQLFieldMap("select ACT_IP,ACT_PORT from ACT_IP_PORT_INFO ");
		if (actProcessIpPortMap != null && !actProcessIpPortMap.isEmpty())
		{
			// 自动认领任务。
			if (renLingTask(taskId, userMan, actProcessIpPortMap))
			{
				String processKey = arg0.dbExecTran.getFirstSQLFieldValue("select process_key from  doc_borrow_wkbl where id ='" + actMainId + "'");
				//审批流程操作。
				Map shenpiRetMap = shenpiTask(processKey, businessKey, userMan, actProcessIpPortMap, flag);
				if(shenpiRetMap != null)
				{
					
					String updateSql = "UPDATE DOC_BORROW_WKBL SET PROCESS_DESC = '" + shenpiRetMap.get("PROCESS_PROMPT") + "' ,TASK_DEFINITION_KEY = '" + shenpiRetMap.get("taskDefinitionKey") + "' WHERE ID = '" + actMainId + "'";
					if (arg0.dbExecTran.ExecuteUpdateOnlyoneSQL(updateSql))
					{
						String detailId = arg0.dbExecTran.getSequence("S_DOC_BORROW_DETAILS");
						String insertDetailSql = "INSERT INTO DOC_BORROW_DETAILS(ID,ACT_MAIN_ID,SP_USER,SP_CAOZUO,SP_FLAG) values (" + detailId + ",'" + actMainId + "','" + userMan + "','" + spCaozuo + "','" + flag + "')";
						if (arg0.dbExecTran.ExecuteUpdateOnlyoneSQL(insertDetailSql))
						{
							/**
							 * 根据特定流程任务相关的其他处理： 比如借阅流程的最后一个任务，档案室确认借出
							 * 需要做另外的处理。（借阅借出后，需要对案卷进行标记，防止在收回后，被再次借出。）
							 */
							if ("danganshi_huanhui".equals(shenpiRetMap.get("taskDefinitionKey")) )
							{
								// 需要对案卷状态进行变更：借阅借出后，需要对案卷进行标记，防止在收回后，被再次借出。
								// 还回时，我们需要将案卷的状态进行变更。变更为 装盒状态。，
								DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
								if (!jieyueHuanhuiJieChuDzdaUtil(actMainId, dbTran))
								{
									logger.error("档案借阅还回时，档案状态变更为装盒状态失败了！");
								}
							}
							else if("bumenlingdao".equals(shenpiRetMap.get("taskDefinitionKey")) && "1".equals(flag))
							{
								//借出审批中。
								if (!jieyueShenpiZhong(actMainId, arg0,"5"))
								{
									logger.error("档案借阅审批时，交接单状态更新失败了！");
								}
							}
							else if("jiechu_queren".equals(shenpiRetMap.get("taskDefinitionKey")) && "1".equals(flag))
							{
								//借出确认中。
								if (!jieyueShenpiZhong(actMainId, arg0,"30"))
								{
									logger.error("档案借阅审批借出确认时，交接单状态更新失败了！");
								}
								
								
							}
							else if("0".equals(flag))
							{
								//借出中。
								if (!jieyueShenpiZhong(actMainId, arg0,"100"))
								{
									logger.error("档案借阅审批驳回时，交接单状态更新失败了！");
								}
							}
								
							
							logger.info("当前审批完成，" + shenpiRetMap.get("PROCESS_PROMPT"));
							arg0.actionMessage("当前审批完成，" + shenpiRetMap.get("PROCESS_PROMPT"));
							return 1;
						} else
						{
							logger.error("审批操作时，将审批过程记入明细表时，失败了！insertDetailSql:" + insertDetailSql);
						}
					}
				}
				else
				{
					logger.error("审批流程失败了！无法进行后续操作！");
					//如果审批流程失败了，那么必须要归还认领的任务，否则这个任务就永远卡死在自己这里了。
					if(!renLingGuiHuanTask(taskId, userMan, actProcessIpPortMap))
					{
						logger.error("审批档案操作失败以后，自动进行‘归还认领任务’时，失败了！taskId："+taskId);
					}
				}
			} else
			{
				logger.error("档案借阅时，自动认领档案失败了！taskId：" + taskId + ";userMan:" + userMan);
			}
		} else
		{
			logger.error("档案流程未在ACT_IP_PORT_INFO表配置ACT服务ip端口");
		}

		return 0;
	}


	private boolean jieyueShenpiZhong(String actMainId, RSMemoryMgr arg0, String operFlag)
	{
		boolean flag = false;
		String updateSql = "update DOC_BORROW_WKBL set OPER_FLAG ='"+operFlag+"' WHERE ID ='" + actMainId + "'  ";
		if (arg0.dbExecTran.ExecuteUpdateSQL(updateSql) > 0)
		{
			flag = true;
		}
		
		return flag;
	}
	

	public Map shenpiTask(String processKey, String businessKey, String userMan, Map actProcessIpPortMap, String flag)
	{
		Map<String, Object> paraMap = new HashMap();
		/**
		 *
		 * 影响网关后面 分支走向的变量参数，需要在审批过程中根据用户的实际选择传参。
		 * 不是分支线上的变量，都可以在启动流程实例时，一次性传给他。比如本次流程的部门领导、中心领导、各种描述等。
		 *
		 */
		paraMap.put("flag", flag);
		String jsonParams = JSONObject.fromObject(paraMap).toString();
		logger.info("---------------jsonParams:" + jsonParams);

		String url = "http://" + actProcessIpPortMap.get("ACT_IP") + ":" + actProcessIpPortMap.get("ACT_PORT") + "/act/process/completeAudit/" + processKey + "/" + businessKey + "/" + userMan;
		// 发起审批流程。
		String res = doTaskProcess(jsonParams, url);
		if (BasicStringUtil.isNotNullString(res))
		{
			Map retMap = JSONObject.fromObject(res);
			logger.info("-----shenpiTask-------spMap----:" + retMap);
//					{"code":200,"message":"部门领导审批完成！","data":{"taskDefinitionKey":"Activity_0bueuuo","variables":{"flag":"1","jieyue_user":"libo","bumen_lingdao":["libo","yanjie","haoliang","hzc","zhouchenxi","ljp","yehui","cuixin","jl","wangqin","wanggan","chenhao","wuting","wenxiaoling","huangshanteng"],"description2":"部门领导审批！","zhongxin_lingdao":["libo","yanjie","haoliang","hzc","zhouchenxi","ljp","yehui","cuixin","jl","wangqin","wanggan","chenhao","wuting","wenxiaoling","huangshanteng"],"description1":"libo发起借阅！"},"PROCESS_OVER":false,"PROCESS_PROMPT":"等待中心领导 审批,"}}
			if ("200".equals(String.valueOf(retMap.get("code"))))
			{
				Map dataMap = (Map) retMap.get("data");
				return dataMap;
			} else
			{
				logger.error("借阅流程中，借阅审批流程失败,审批结果异常了！res：" + res);
			}
		} else
		{
			logger.error("借阅流程中，借阅审批流程失败了！res：" + res);
		}
		return null;
	}

	public boolean renLingGuiHuanTask(String taskId, String userMan, Map actProcessIpPortMap)
	{
		boolean renlingGuiHuanFlag = false;
		String renlingGuiHuanUrl = "http://" + actProcessIpPortMap.get("ACT_IP") + ":" + actProcessIpPortMap.get("ACT_PORT") + "/act/process/unclaimTask/" + taskId ;
		String renlingGuiHuanRes = interfaceUtilHttp(renlingGuiHuanUrl,null);
		if (BasicStringUtil.isNotNullString(renlingGuiHuanRes))
		{
			Map retMap = JSONObject.fromObject(renlingGuiHuanRes);
			logger.info("------renLingGuiHuanTask------retMap----:" + retMap);
//			{"code":200,"message":"任务领取成功??","data":null}
			if ("200".equals(String.valueOf(retMap.get("code"))))
			{
				renlingGuiHuanFlag = true;
			} else
			{
				logger.error("档案借阅，调用认领接口回参结果错误！回参renLingRes：" + renlingGuiHuanRes);
			}
		} else
		{
			logger.error("档案借阅，调用认领接口失败了！回参renLingRes：" + renlingGuiHuanRes);
		}
		return renlingGuiHuanFlag;
		
	}
	
	public boolean renLingTask(String taskId, String userMan, Map actProcessIpPortMap)
	{
		boolean renlingFlag = false;
		String renLingUrl = "http://" + actProcessIpPortMap.get("ACT_IP") + ":" + actProcessIpPortMap.get("ACT_PORT") + "/act/process/claimTask/" + taskId + "/" + userMan;
		String renLingRes = interfaceUtilHttp(renLingUrl,null);
		if (BasicStringUtil.isNotNullString(renLingRes))
		{
			Map retMap = JSONObject.fromObject(renLingRes);
			logger.info("-----renLingTask-------retMap----:" + retMap);
//			{"code":200,"message":"任务领取成功??","data":null}
			if ("200".equals(String.valueOf(retMap.get("code"))))
			{
				renlingFlag = true;
			} else
			{
				logger.error("档案借阅，调用认领接口回参结果错误！回参renLingRes：" + renLingRes);
			}
		} else
		{
			logger.error("档案借阅，调用认领接口失败了！回参renLingRes：" + renLingRes);
		}

		return renlingFlag;
	}

	public boolean jieyueHuanhuiJieChuDzdaUtil(String actMainId, DBExecuteTranMgr dbTran)
	{
		boolean flag = false;
		// 加入到借阅单中的档案，不再允许被借出操作！
		String updateSql = "update LOAN_MAIN_AJXX set FLAG ='30',jieyue_do_man = ''  where AJ_CODE IN (SELECT AJ_CODE FROM DOC_BORROW_AJXX WHERE ID ='" + actMainId + "' ) ";
		if (dbTran.ExecuteUpdateSQL(updateSql) > 0)
		{
			flag = true;
		}

		if(flag)
		{
			updateSql = "update DOC_BORROW_WKBL set OPER_FLAG ='40' WHERE ID ='" + actMainId + "'  ";
			if (dbTran.ExecuteUpdateSQL(updateSql) > 0)
			{
				flag = true;
			}
		}
		
		
		return flag;
	}

	public String doTaskProcess(String jsonParams, String url)
	{
		String res = null;
		try
		{
			HttpClient httpClient = new HttpClient();
			PostMethod postMethod = new PostMethod(url);

			// 设置请求头
			postMethod.addRequestHeader("accept", "*/*");
			postMethod.addRequestHeader("connection", "Keep-Alive");
			postMethod.addRequestHeader("Content-Type", "application/json;charset=utf-8");
			postMethod.addRequestHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.81 Safari/537.36");

			// 组织参数构造请求体
			RequestEntity se;

			se = new StringRequestEntity(jsonParams, "application/json", "utf-8");

			// 设置请求体
			postMethod.setRequestEntity(se);

			// 发起请求
			httpClient.executeMethod(postMethod);

			// 获取响应
			res = IOUtils.toString(postMethod.getResponseBodyAsStream(), "UTF-8");
			logger.info(res);
		} catch (UnsupportedEncodingException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (HttpException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return res;
	}

	
	public String interfaceUtilHttp(String urlPath, String data)
	{
		HttpURLConnection conn ;
		InputStream is = null;
		BufferedReader br = null;
		try
		{
			logger.info("调用的类型为----------------:"+urlPath);
			URL url = new URL(urlPath);
			// 打开和url之间的连接
			conn = (HttpURLConnection) url.openConnection();
			PrintWriter out = null;

			/** 设置URLConnection的参数和普通的请求属性****start ***/

			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

			/** 设置URLConnection的参数和普通的请求属性****end ***/

			// 设置是否向httpUrlConnection输出，设置是否从httpUrlConnection读入，此外发送post请求必须设置这两个
			// 最常用的Http请求无非是get和post，get请求可以获取静态页面，也可以把参数放在URL字串后面，传递给servlet，
			// post与get的 不同之处在于post的参数不是放在URL字串里面，而是放在http请求的正文内。
			conn.setDoOutput(true);
			conn.setDoInput(true);

			conn.setRequestMethod("GET");// GET和POST必须全大写
			/** GET方法请求*****start */
			/**
			 * 如果只是发送GET方式请求，使用connet方法建立和远程资源之间的实际连接即可；
			 * 如果发送POST方式的请求，需要获取URLConnection实例对应的输出流来发送请求参数。
			 * */
			conn.connect();

			/** GET方法请求*****end */

			/*** POST方法请求****start */

			/*
			 * out = new
			 * PrintWriter(conn.getOutputStream());//获取URLConnection对象对应的输出流
			 * 
			 * out.print(data);//发送请求参数即数据
			 * 
			 * out.flush();//缓冲数据
			 */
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
				logger.info(str);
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
