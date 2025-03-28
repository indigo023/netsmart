package netsmart.jieyue.etl;

import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.jieyue.JieyueShenpiProcess;
import org.apache.log4j.Logger;

import java.util.Map;

public class JieyueAutoGuihuanEtl implements EtlCustomRunInterface
{
	
	private Logger logger = Logger.getLogger(JieyueAutoGuihuanEtl.class.getName());
	
	@Override
	public int etlRun(EtlField arg0)
	{
		logger.info("--------------开始进入到电子借阅档案自动归还etl--------------begin--------");
		
		String flag = "1";
		String spCaozuo = "借出到期，自动归还";
		String userMan = "libo";
		String businessKey = "";
		String actMainId = "";
		String taskId = "";
		
		String selSql = "select id from doc_borrow_wkbl where flag =20 and oper_flag =30 and (str_to_date(back_date,'%Y%m%d') - now())<0  ";
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		Map allMap = dbTran.ExecuteSelectAllSQL(selSql);
		
		if(allMap.size()>1)
		{
			String id = null;
			String getTaskIdSql = "";
			for(int i=1;i<allMap.size();i++)
			{
				id = (String) ((Map)allMap.get(String.valueOf(i))).get("ID");
				businessKey = "DOC_BORROW_INFO:"+id+":DOC_BORROW_DETAILS";
				actMainId = businessKey.split(":")[1];
				getTaskIdSql = "select ID_ from  V_ACT_DAIBAN_INFO where BUSINESS_KEY_ = '"+businessKey+"'";
				taskId = dbTran.getFirstSQLFieldValue(getTaskIdSql);
				
				if(jieyueProcess(flag,spCaozuo,userMan,businessKey,actMainId,taskId,dbTran))
				{
					logger.info("电子借阅到期，自动归还成功！businessKey："+businessKey);
				}
				else
				{
					logger.error("电子借阅到期，自动归还成功！businessKey："+businessKey);
				}
			}
		}
		logger.info("--------------到电子借阅档案自动归还etl--------------end--------");
		return 1;
	}
	
	
	
	public boolean jieyueProcess(String flag, String spCaozuo, String userMan, String businessKey, String actMainId, String taskId, DBExecuteTranMgr dbTran)
	{
		JieyueShenpiProcess jsp = new JieyueShenpiProcess();
		Map actProcessIpPortMap = DBExecuteMgr.getSelectSQLFieldMap("select ACT_IP,ACT_PORT from ACT_IP_PORT_INFO ");
		if (actProcessIpPortMap != null && !actProcessIpPortMap.isEmpty())
		{
			// 自动认领任务。
			if (jsp.renLingTask(taskId, userMan, actProcessIpPortMap))
			{
				String processKey = dbTran.getFirstSQLFieldValue("select process_key from  doc_borrow_wkbl where id ='" + actMainId + "'");
				//审批流程操作。
				Map shenpiRetMap = jsp.shenpiTask(processKey, businessKey, userMan, actProcessIpPortMap, flag);
				if(shenpiRetMap != null)
				{
					String updateSql = "UPDATE DOC_BORROW_WKBL SET PROCESS_DESC = '" + shenpiRetMap.get("PROCESS_PROMPT") + "' ,TASK_DEFINITION_KEY = '" + shenpiRetMap.get("taskDefinitionKey") + "' WHERE ID = '" + actMainId + "'";
					if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
					{
						String detailId = dbTran.getSequence("S_DOC_BORROW_DETAILS");
						String insertDetailSql = "INSERT INTO DOC_BORROW_DETAILS(ID,ACT_MAIN_ID,SP_USER,SP_CAOZUO,SP_FLAG) values (" + detailId + ",'" + actMainId + "','" + userMan + "','" + spCaozuo + "','" + flag + "')";
						if (dbTran.ExecuteUpdateOnlyoneSQL(insertDetailSql))
						{
							/**
							 * 根据特定流程任务相关的其他处理： 比如借阅流程的最后一个任务，档案室确认借出
							 * 需要做另外的处理。（借阅借出后，需要对案卷进行标记，防止在收回后，被再次借出。）
							 */
							if ("danganshi_huanhui".equals(shenpiRetMap.get("taskDefinitionKey")) )
							{
								// 需要对案卷状态进行变更：借阅借出后，需要对案卷进行标记，防止在收回后，被再次借出。
								// 还回时，我们需要将案卷的状态进行变更。变更为 装盒状态。，
								if (jsp.jieyueHuanhuiJieChuDzdaUtil(actMainId, dbTran))
								{
									return true;
								}
								else
								{
									logger.error("档案借阅还回时，档案状态变更为装盒状态失败了！");
								}
							}
							
							logger.info("当前审批完成，" + shenpiRetMap.get("PROCESS_PROMPT"));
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
					if(!jsp.renLingGuiHuanTask(taskId, userMan, actProcessIpPortMap))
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
		
		return false;
	}
	
}
