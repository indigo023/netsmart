package netsmart.jiaojie;

import UserMgr.UserLoginSessionParam;
import basic.BasicDateUtil;
import basic.BasicJsonUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import httpvardefine.SessionDefine;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import netsmart.calendarChart.CalendarChartController;
import netsmart.jiaojie.service.JiaojieService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//import org.jfree.util.Log;

/**
 * 简易档案交接
 *
 * @author PengWenLong JiaojieController 2021年03月01日
 */
@Controller
@RequestMapping(value = "/netsmart/jiaojie/JiaojieController")
public class JiaojieController
{
	private Logger logger = Logger.getLogger(JiaojieController.class.getName());

	@RequestMapping(value = "/allReceive")
	@ResponseBody
	// public Map<String, Object> allReceive (HttpServletRequest request,Model
	// model)
	public String allReceive(HttpServletRequest request, Model model)
	{

		String startDate = request.getParameter("startDate");
		String endDate = request.getParameter("endDate");
		HttpSession session = request.getSession();
		String userCode = (String) session.getAttribute(SessionDefine.UserCode);
		String userBranchCode = (String) session.getAttribute(SessionDefine.UserBranchCode);

		Map<String, Object> result = JiaojieService.allReceive(startDate, endDate, userCode, userBranchCode);

		// return result;
		return JSONObject.fromObject(result).toString();

	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/getInitData", produces = "text/html;charset=UTF-8")
	@ResponseBody
	public String getInitData(HttpServletRequest request)
	{
		String user = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		request.getSession().getAttribute(SessionDefine.UserBranchCode);
		// 模拟数据
		Map<String, Object> res = new HashMap<String, Object>();
		res.put("userCode", request.getSession().getAttribute(SessionDefine.UserCode));
		res.put("excuteAction", true);
		Map<String, Object> data = new HashMap<String, Object>();
		res.put("data", data);

		Map<String, String> temp = null;
		
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());

		String ajxxTotalSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE FLAG<>-10 AND AJ_DATE='{:AJ_DATE}' AND AJ_SCANMAN='" + user + "'";
		String treatedSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE FLAG>0 AND AJ_DATE='{:AJ_DATE}' AND AJ_SCANMAN='" + user + "'";

		Map<String, Object> dateMap = dbTranMgr.ExecuteSelectAllSQL("SELECT DISTINCT AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_SCANMAN='" + user + "'");

		Map<String, String> tmpMap = null;
		for (int i = 1; i < dateMap.size(); i++)
		{
			tmpMap = (Map<String, String>) dateMap.get(String.valueOf(i));

			int ajxxTotalNum = dbTranMgr.getRowCount(BasicParamString.getParseString(ajxxTotalSql, tmpMap));
			int treatedNum = dbTranMgr.getRowCount(BasicParamString.getParseString(treatedSql, tmpMap));

			temp = new HashMap<String, String>();
			temp.put("ajxxTotalNum", String.valueOf(ajxxTotalNum));
			temp.put("treatedNum", String.valueOf(treatedNum));
			data.put(tmpMap.get("AJ_DATE"), temp);
		}
		logger.info("data:" + data);
		return JSONObject.fromObject(res).toString();
	}

	public boolean insertHand(HttpServletRequest request, DBExecuteTranMgr dbTranMgr, Map jjMap, String id, String AJ_TYPE_OWNSTRING, String boxDocType)
	{
//		logger.info("SELECT DISTINCT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE IN (SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE) AND DOCTYPE_CODE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '" + AJ_TYPE_OWNSTRING + "%')");
//		String docType = dbTranMgr.getFirstSQLFieldValue("SELECT DISTINCT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE IN (SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE) AND DOCTYPE_CODE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '" + AJ_TYPE_OWNSTRING + "%')");

//		String docType = (String) jjMap.get("BIG_AJ_TYPE");

//		logger.info("docType:" + docType);

		DbFieldSqlUtil dbField = new DbFieldSqlUtil("NEW_DOC_HANDTAKE_WKBL");

		dbField.addInsertField(new DbField("ID", id));
		dbField.addInsertField(new DbField("HAND_TITLE", (String) jjMap.get("DESC")));
		dbField.addInsertField(new DbField("HAND_DATE", BasicDateUtil.getCurrentDateString()));
		dbField.addInsertField(new DbField("DOC_BRANCHCODE", (String) UserLoginSessionParam.getUserLoginSessionParamMap(request.getSession()).get("docmanagerbranchcode")));
		dbField.addInsertField(new DbField("HAND_BRANCHCODE", (String) request.getSession().getAttribute(SessionDefine.UserBranchCode)));
		dbField.addInsertField(new DbField("HAND_MAN", (String) request.getSession().getAttribute(SessionDefine.UserCode)));
		dbField.addInsertField(new DbField("HAND_COUNT", "0", "NUMBER"));
		dbField.addInsertField(new DbField("OPER_FLAG", "10", "NUMBER"));
		dbField.addInsertField(new DbField("DOC_TYPE", boxDocType));

		return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
	}
	
	
	public boolean insertZhengli(HttpServletRequest request, DBExecuteTranMgr dbTranMgr, Map jjMap, String id, String AJ_TYPE_OWNSTRING, String boxDocType)
	{
//		logger.info("SELECT DISTINCT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE IN (SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE) AND DOCTYPE_CODE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '" + AJ_TYPE_OWNSTRING + "%')");
//		String docType = dbTranMgr.getFirstSQLFieldValue("SELECT DISTINCT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE BOXTYPE_CODE IN (SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE) AND DOCTYPE_CODE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '" + AJ_TYPE_OWNSTRING + "%')");

//		String docType = (String) jjMap.get("BIG_AJ_TYPE");

//		logger.info("docType:" + docType);

		DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_ZHENGLI_INFO");

		dbField.addInsertField(new DbField("ID", id));
		dbField.addInsertField(new DbField("ZHENGLI_TITLE", (String) jjMap.get("DESC")));
		dbField.addInsertField(new DbField("ZHENGLI_DATE", BasicDateUtil.getCurrentDateString()));
		dbField.addInsertField(new DbField("DOC_BRANCHCODE", (String) UserLoginSessionParam.getUserLoginSessionParamMap(request.getSession()).get("docmanagerbranchcode")));
		dbField.addInsertField(new DbField("ZHENGLI_BRANCHCODE", (String) request.getSession().getAttribute(SessionDefine.UserBranchCode)));
		dbField.addInsertField(new DbField("ZHENGLI_MAN", (String) request.getSession().getAttribute(SessionDefine.UserCode)));
		dbField.addInsertField(new DbField("ZHENGLI_COUNT", "0", "NUMBER"));
		dbField.addInsertField(new DbField("OPER_FLAG", "10", "NUMBER"));
		dbField.addInsertField(new DbField("DOC_TYPE", boxDocType));

		return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
	}	
	
	

	@RequestMapping(value = "/ScanCodeReceive")
	@ResponseBody
	public String ScanCodeReceive(HttpServletRequest request, Model model)
	{
		String id = request.getParameter("id");
		HttpSession session = request.getSession();
		String userCode = (String) session.getAttribute(SessionDefine.UserCode);
		String userBranchCode = (String) session.getAttribute(SessionDefine.UserBranchCode);

		Map<String, Object> result = JiaojieService.ScanCodeReceive(id, userCode, userBranchCode);

		// return result;
		return JSONObject.fromObject(result).toString();
	}

	@RequestMapping(value = "/subJiaojieData", produces = "text/html;charset=UTF-8")
	@ResponseBody
	public String subJiaojieData(HttpServletRequest request)
	{
		boolean flag = false;
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		String message = "";
		// 1、接收数据进行处理
		String data = request.getParameter("data");

		Map mapFromJson = BasicJsonUtil.getMapFromJson(data);

		String AJ_TYPE_OWNSTRING = (String) mapFromJson.get("AJ_TYPE_OWNSTRING");

		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());

		Map jjMap = (Map) mapFromJson.get("jiaojiedan");

		String[] ajCodes = ((String) mapFromJson.get("ajCodes")).split(",");

		String id = "";
		
		String boxDocType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[0] + "')");
		if (dbTranMgr.beginTran(JiaojieController.class.getName()))
		{

			String nextValue = databaseIDMgr.getFieldNextValue(dbTranMgr, "NEW_DOC_HANDTAKE_WKBL", "ID", "day", BasicDateUtil.getCurrentDateString());
			nextValue = BasicStringUtil.fillLeftString(nextValue, 3, "0");

			id = "111" + BasicDateUtil.getCurrentDateString() + nextValue;

			if (insertHand(request, dbTranMgr, jjMap, id, AJ_TYPE_OWNSTRING, boxDocType))
			{
				String boxType = "";
				for (int i = 0; i < ajCodes.length; i++)
				{
					boxType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[i] + "')");
					// 测试所有的档案类型，是否都是在同一个归档类型中。
					if (BasicStringUtil.isNotNullString(boxDocType) && boxDocType.equals(boxType))
					{
						if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET HANDTAKE_WKBL='" + id + "',FLAG=10 WHERE AJ_CODE='" + ajCodes[i] + "'"))
						{
							dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE NEW_DOC_HANDTAKE_WKBL SET HAND_COUNT=HAND_COUNT+1 WHERE ID='" + id + "'");
							// 20210805添加
							String inssql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) " + "select aj_code,'" + userCode + "',aj_name,'30',sysdate from loan_main_ajxx where aj_code = '" + ajCodes[i] + "' ";
							if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(inssql))
							{
								logger.info("操作日志插入案卷交接信息成功！");
							}
							flag = true;
						} else
						{
							flag = false;
							logger.error("将档案装入交接单中失败了！sql:" + "UPDATE LOAN_MAIN_AJXX SET HANDTAKE_WKBL='" + id + "',FLAG=10 WHERE AJ_CODE='" + ajCodes[i] + "'");
							message = "将档案装入交接单中，更新AJXX的交接单ID失败了！";
							break;
						}
					} else
					{
						logger.error("勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！");
						message = "勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！";
						flag = false;
						break;
					}
				}
			} else
			{
				message = "创建交接单失败了！";
			}
		} else
		{
			message = "开启数据库事物失败了！";
		}

		Map<String, Object> res = new HashMap<String, Object>();
		Map<String, Object> data1 = new HashMap<String, Object>();
		data1.put("JJD_ID", id);
		res.put("data", data1);

		if (flag)
		{
			dbTranMgr.commitTran();
			res.put("excuteAction", true);
			message = "成功！";

//			String user = (String) request.getSession().getAttribute(SessionDefine.UserCode);
//
//			Map<String, String> temp = null;
//
//			String ajxxTotalSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_DATE='{:AJ_DATE}' AND AJ_SCANMAN='" + user + "'";
//			String treatedSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE FLAG>0 AND AJ_DATE='{:AJ_DATE}' AND AJ_SCANMAN='" + user + "'";
//
//			Map dateMap = dbTranMgr.ExecuteSelectAllSQL("SELECT DISTINCT AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_SCANMAN='" + user + "'");
//			logger.info("dateMap:" + dateMap);
//			Map tmpMap = null;
//			for (int i = 1; i < dateMap.size(); i++)
//			{
//				tmpMap = (Map) dateMap.get(String.valueOf(i));
//
//				int ajxxTotalNum = dbTranMgr.getRowCount(BasicParamString.getParseString(ajxxTotalSql, tmpMap));
//				int treatedNum = dbTranMgr.getRowCount(BasicParamString.getParseString(treatedSql, tmpMap));
//
//				temp = new HashMap<String, String>();
//				temp.put("ajxxTotalNum", String.valueOf(ajxxTotalNum));
//				temp.put("treatedNum", String.valueOf(treatedNum));
//				data1.put((String) tmpMap.get("AJ_DATE"), temp);
//
//			}

		} else
		{
			dbTranMgr.roolbackTran();
			res.put("excuteAction", false);
		}

		res.put("message", message);

		logger.info("data1:" + data);

		return JSONObject.fromObject(res).toString();
	}

	
	
	//该接口为，创建整理单，并将档案装入整理单中。
	@RequestMapping(value = "/subZhengliData", produces = "text/html;charset=UTF-8")
	@ResponseBody
	public String subZhengliData(HttpServletRequest request)
	{
		boolean flag = false;
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		String message = "";
		// 1、接收数据进行处理
		String data = request.getParameter("data");

		Map mapFromJson = BasicJsonUtil.getMapFromJson(data);

//		String AJ_TYPE_OWNSTRING = (String) mapFromJson.get("AJ_TYPE_OWNSTRING");

		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());

		Map jjMap = (Map) mapFromJson.get("jiaojiedan");

		String[] ajCodes = ((String) mapFromJson.get("ajCodes")).split(",");

		String id = "";
		
		String boxDocType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[0] + "')");
		if (dbTranMgr.beginTran(JiaojieController.class.getName()))
		{
			String nextValue = databaseIDMgr.getFieldNextValue(dbTranMgr, "BASIC_ZHENGLI_INIFO", "ID", "always", BasicDateUtil.getCurrentDateString());
			nextValue = BasicStringUtil.fillLeftString(nextValue, 3, "0");

			id = "215" + BasicDateUtil.getCurrentDateString() + nextValue;
			
			if (insertZhengli(request, dbTranMgr, jjMap, id, null, boxDocType))
			{
				String boxType = "";
				for (int i = 0; i < ajCodes.length; i++)
				{
					boxType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[i] + "')");
					// 测试所有的档案类型，是否都是在同一个归档类型中。
					if (BasicStringUtil.isNotNullString(boxDocType) && boxDocType.equals(boxType))
					{
						if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET ZHENGLI_WKBL='" + id + "',FLAG=5 WHERE AJ_CODE='" + ajCodes[i] + "'"))
						{
							dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE BASIC_ZHENGLI_INFO SET ZHENGLI_COUNT=ZHENGLI_COUNT+1 WHERE ID='" + id + "'");
							// 20210805添加
							String inssql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) " + "select aj_code,'" + userCode + "',aj_name,'25',sysdate from loan_main_ajxx where aj_code = '" + ajCodes[i] + "' ";
							if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(inssql))
							{
								logger.info("操作日志插入案卷整理信息成功！");
							}
							flag = true;
						} else
						{
							flag = false;
							logger.error("将档案装入整理单中失败了！sql:" + "UPDATE LOAN_MAIN_AJXX SET ZHENGLI_WKBL='" + id + "',FLAG=5 WHERE AJ_CODE='" + ajCodes[i] + "'");
							message = "将档案装入整理单中，更新AJXX的整理单ID失败了！";
							break;
						}
					} else
					{
						logger.error("勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！");
						message = "勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！";
						flag = false;
						break;
					}
				}
			} else
			{
				message = "创建整理单失败了！";
			}
		} else
		{
			message = "开启数据库事物失败了！";
		}

		Map<String, Object> res = new HashMap<String, Object>();
		Map<String, Object> data1 = new HashMap<String, Object>();
		
		data1.put("ZHENGLI_ID", id);
		
		res.put("data", data1);

		if (flag)
		{
			dbTranMgr.commitTran();
			res.put("excuteAction", true);
			message = "成功！";
		} else
		{
			dbTranMgr.roolbackTran();
			res.put("excuteAction", false);
		}

		res.put("message", message);

		logger.info("data1:" + data);

		return JSONObject.fromObject(res).toString();
	}
	
	
	
	
	//这个是 批量勾选整理单，然后系统自动创建交接单，并将整理单中的档案装入到 交接单中。
	@RequestMapping(value = "/subZhengliYijiaoData", produces = "text/html;charset=UTF-8")
	@ResponseBody
	public String subZhengliYijiaoData(HttpServletRequest request)
	{
		boolean flag = false;
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		String message = "";
		// 1、接收数据进行处理
		String data = request.getParameter("data");

		Map mapFromJson = BasicJsonUtil.getMapFromJson(data);
		String AJ_TYPE_OWNSTRING = (String) mapFromJson.get("AJ_TYPE_OWNSTRING");
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());
		Map jjMap = (Map) mapFromJson.get("jiaojiedan");

		String[] ids = ((String) mapFromJson.get("ids")).split(",");
		
//		String boxDocType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[0] + "')");
		
		String boxDocType = dbTranMgr.getFirstSQLFieldValue("select doc_type from basic_zhengli_info where id = '"+ids[0]+"'");
		String jjdid = "";
		
		if (dbTranMgr.beginTran(JiaojieController.class.getName()))
		{
			String nextValue = databaseIDMgr.getFieldNextValue(dbTranMgr, "NEW_DOC_HANDTAKE_WKBL", "ID", "always", BasicDateUtil.getCurrentDateString());
			nextValue = BasicStringUtil.fillLeftString(nextValue, 3, "0");
			
			jjdid = "101" + BasicDateUtil.getCurrentDateString() + nextValue;
			
			if (insertHand(request, dbTranMgr, jjMap, jjdid, AJ_TYPE_OWNSTRING, boxDocType))
			{
				String boxType = "";
				for (int i = 0; i < ids.length; i++)
				{
					
					if(dbTranMgr.isExistsData("select id from  basic_zhengli_info where  oper_flag ='10'  and id = '"+ids[i]+"'  "))
					{
						boxType = dbTranMgr.getFirstSQLFieldValue("select doc_type from basic_zhengli_info where id = '"+ids[i]+"'");
						// 测试所有的档案类型，是否都是在同一个归档类型中。
						if (BasicStringUtil.isNotNullString(boxDocType) && boxDocType.equals(boxType))
						{
							
//							if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET HANDTAKE_WKBL='" + jjdid + "',FLAG=10 WHERE AJ_CODE='" + ajCodes[i] + "'"))
							int updatecount =dbTranMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET HANDTAKE_WKBL='" + jjdid + "',FLAG=10 WHERE ZHENGLI_WKBL = '" + ids[i] + "'"); 
							if(updatecount>0)
							{
								if(dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE NEW_DOC_HANDTAKE_WKBL SET HAND_COUNT=(HAND_COUNT+"+updatecount+") WHERE ID='" + jjdid + "'"))
								{
									if(dbTranMgr.ExecuteUpdateOnlyoneSQL("update basic_zhengli_info set oper_flag ='20' where id = '"+ids[i]+"'  "))
									{
										
										flag = true;
										
										Map allSqlMap = dbTranMgr.ExecuteSelectAllSQL("select aj_code from  loan_main_ajxx where zhengli_wkbl = '"+ids[i]+"' ");
										for(int k=1; k<allSqlMap.size(); k++)
										{
											String ajCode = (String) ((Map)allSqlMap.get(String.valueOf(k))).get("AJ_CODE");
											String inssql = "insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) " + "select aj_code,'" + userCode + "',aj_name,'30',sysdate from loan_main_ajxx where aj_code = '" + ajCode + "' ";
											if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(inssql))
											{
												logger.info("操作日志插入案卷交接信息失败！");
											}
										}
									}
									else
									{
										logger.error("更改整理单的状态失败了！sql:"+"update basic_zhengli_info set oper_flag ='20' where id = '"+ids[i]+"'  ");
										message = "更改整理单的状态失败了！"+ ids[i];
										flag = false;
										break;
									}
								}
								else
								{
									logger.error("更新交接单的档案数量失败了！"+ ids[i]);
									message = "更新交接单的档案数量失败了！"+ ids[i];
									flag = false;
									break;
								}
								
							} else
							{
								flag = false;
								logger.error("将档案装入交接单中失败了！sql:" + "UPDATE LOAN_MAIN_AJXX SET HANDTAKE_WKBL='" + jjdid + "',FLAG=10 WHERE ZHENGLI_WKBL='" + ids[i] + "'");
								message = "将档案装入交接单中，更新AJXX的交接单ID失败了！";
								break;
							}
						} else
						{
							logger.error("勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！");
							message = "勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！";
							flag = false;
							break;
						}
					}
					else
					{
						logger.error("勾选的数据中，有整理单已经提交，请刷新页面重新操作！整理单号："+ids[i]);
						message = "勾选的数据中，有整理单已经提交，请刷新页面重新操作！"+ids[i];
						flag = false;
						break;
					}
				}
			} else
			{
				message = "创建交接单失败了！";
			}
		} else
		{
			message = "开启数据库事物失败了！";
		}

		Map<String, Object> res = new HashMap<String, Object>();
		Map<String, Object> data1 = new HashMap<String, Object>();
		
		data1.put("JJD_ID", jjdid);
		
		res.put("data", data1);

		if (flag)
		{
			dbTranMgr.commitTran();
			res.put("excuteAction", true);
			message = "成功！";
		} else
		{
			dbTranMgr.roolbackTran();
			res.put("excuteAction", false);
		}

		res.put("message", message);

		logger.info("data1:" + data);

		return JSONObject.fromObject(res).toString();
	}
	
	
	
	
	
//这个是检查当前勾选整理单的类型，是否都是同一种类型，否则给出提示。
@RequestMapping(value = "/checkZhengliJiaojieDanType", produces = "text/html;charset=UTF-8")
@ResponseBody
public String checkZhengliJiaojieDanType(HttpServletRequest request)
{
	boolean flag = false;
	String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
	String message = "";
	// 1、接收数据进行处理
	String data = request.getParameter("data");
	Map mapFromJson = BasicJsonUtil.getMapFromJson(data);
	DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());
	
	String[] ids = ((String) mapFromJson.get("ids")).split(",");

//	String boxDocType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[0] + "')");
	String boxDocType = dbTranMgr.getFirstSQLFieldValue("select doc_type from  basic_zhengli_info  where  id = '"+ids[0]+"'");
	
//	logger.info("boxDocType---------:"+boxDocType);
	
	String boxType = "";
	for (int i = 0; i < ids.length; i++)
	{
		boxType = dbTranMgr.getFirstSQLFieldValue("select doc_type from  basic_zhengli_info  where  id = '"+ids[i]+"'");
		
		// 测试所有的档案类型，是否都是在同一个归档类型中。
		if (BasicStringUtil.isNotNullString(boxDocType) && boxDocType.equals(boxType))
		{
//			if(dbTranMgr.isExistsData("select aj_code from loan_main_ajxx where aj_code = '"+ ids[i] +"'  and HANDTAKE_wkbl is null"))
//			{
				flag = true;
				message = "成功！";
//			}
//			else
//			{
//				logger.error("该笔档案已整理，请重新操作！");
//				message = "该笔档案已整理，请重新操作！";
//				flag = false;
//				break;
//			}
			
		} else
		{
			logger.error("勾选的整理单不在同一个归档类型中，请选择业务类型后，重新操作！");
			message = "勾选的整理单不在同一个归档类型中，请选择业务类型后，重新操作！";
			flag = false;
			break;
		}
	}
	String docTypeName = dbTranMgr.getFirstSQLFieldValue("select boxtype_name from basic_box_type where boxtype_code = '" + boxDocType + "'");

	Map<String, Object> res = new HashMap<String, Object>();

	res.put("flag", flag);
	if (flag)
	{
		res.put("doc_type", boxDocType);
		res.put("doc_type_name", docTypeName);
	}
	res.put("message", message);

	return JSONObject.fromObject(res).toString();
}




	
@RequestMapping(value = "/checkJiaojieDanType", produces = "text/html;charset=UTF-8")
@ResponseBody
public String checkJiaojieDanType(HttpServletRequest request)
{
	boolean flag = false;
	String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
	String message = "";
	// 1、接收数据进行处理
	String data = request.getParameter("data");
	Map mapFromJson = BasicJsonUtil.getMapFromJson(data);
	DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());

	String[] ajCodes = ((String) mapFromJson.get("ajCodes")).split(",");

	String boxDocType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[0] + "')");
	String boxType = "";
	for (int i = 0; i < ajCodes.length; i++)
	{
		boxType = dbTranMgr.getFirstSQLFieldValue("select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCodes[i] + "')");
		// 测试所有的档案类型，是否都是在同一个归档类型中。
		if (BasicStringUtil.isNotNullString(boxDocType) && boxDocType.equals(boxType))
		{
			
			if(dbTranMgr.isExistsData("select aj_code from loan_main_ajxx where aj_code = '"+ ajCodes[i] +"'  and handtake_wkbl is null"))
			{
				flag = true;
				message = "成功！";
			}
			else
			{
				logger.error("该笔档案已登记，请重新操作！");
				message = "该笔档案已登记，请重新操作！";
				flag = false;
				break;
			}
		} else
		{
			logger.error("勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！");
			message = "勾选的档案不在同一个归档类型中，请选择业务类型后，重新操作！";
			flag = false;
			break;
		}
	}
	String docTypeName = dbTranMgr.getFirstSQLFieldValue("select boxtype_name from basic_box_type where boxtype_code = '" + boxDocType + "'");

	Map<String, Object> res = new HashMap<String, Object>();

	res.put("flag", flag);
	if (flag)
	{
		res.put("doc_type", boxDocType);
		res.put("doc_type_name", docTypeName);
	}
	res.put("message", message);

	return JSONObject.fromObject(res).toString();
}

	@RequestMapping(value = "/getAjTypeData", produces = "application/json;charset=UTF-8")
	@ResponseBody
	// public List getAjTypeData(HttpServletRequest request)
	public String getAjTypeData(HttpServletRequest request)
	{
		String pid = request.getParameter("CODE");
		logger.info("-------------------------------");
		logger.info(pid);
		String selSqlStr = "SELECT ID,PARENT_ID,OWNSTRING,CODE,NAME,HAS_CHILD FROM BASIC_DOC_INFO WHERE ";
		if (BasicStringUtil.isNotNullString(pid))
		{
			selSqlStr += "PARENT_ID=" + pid;
		} else
		{
			selSqlStr += "PARENT_ID=0";
		}
		selSqlStr += " ORDER BY PARENT_ID,ITEM_ORDER,ID";

		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(CalendarChartController.class.getName());
		List listDatas = dbTran.ExecuteSelectAllSQL2List(selSqlStr);
		for (int i = 0, l = listDatas.size(); i < l; i++)
		{

			Map<String, Object> listData = (Map<String, Object>) listDatas.get(i);

			listData.put("isLeaf", Integer.parseInt((String) listData.get("HAS_CHILD")) == 0 ? true : false);
			listData.put("expanded", false);

		}

		// return listDatas;
		return JSONArray.fromObject(listDatas).toString();

	}
	
	
	
//调用链接：  /netsmart/jiaojie/JiaojieController/HaveNoPaper  传formdata中有：  ajCodes=xxxx,xxxxx,xxxxx,xxxx;  paper_flag.
@RequestMapping(value = "/HaveNoPaper", produces = "text/html;charset=UTF-8")
@ResponseBody
public String HaveNoPaper(HttpServletRequest request)
{
	boolean flag = false;
	String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
	String message = "";
	DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(JiaojieController.class.getName());
	// 1、接收数据进行处理
//	String data = request.getParameter("data");
//	Map mapFromJson = BasicJsonUtil.getMapFromJson(data);
	
	String isHavePaperFlag = request.getParameter("paper_flag");
	String ajCodesData = request.getParameter("ajCodes");
	String caijiFlag = request.getParameter("caiji_flag");
	
	if("100".equals(caijiFlag))
	{
		String ywlsh = request.getParameter("ywlsh");
		String ywlxdm = request.getParameter("ywlxdm");
		
		String ajCode = dbTranMgr.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01 ='"+ywlsh+"' and aj_type =(select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code ='"+ywlxdm+"')) ");
		if(dbTranMgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx set paper_flag = '"+isHavePaperFlag+"' where aj_code = '"+ajCode+"' "))
		{
			flag = true;
			logger.info("同步标记成功02！");
			message = "成功！";
		}
		else
		{
			message = "采集页面--标记档案为无纸质，失败了！";
			logger.info("采集页面--标记档案为无纸质，失败了！sql:"+"update loan_main_ajxx set paper_flag = '"+isHavePaperFlag+"' where aj_code = '"+ajCode+"' ");
			flag = false;
		}
	}
	else
	{
		try
		{
			String[] ajCodes = ajCodesData.split(",");
			if(dbTranMgr.beginTran())
			{
				String ajCode = "";
				for (int i = 0; i < ajCodes.length; i++)
				{
					ajCode = ajCodes[i];
					if(dbTranMgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx set paper_flag = '"+isHavePaperFlag+"' where aj_code = '"+ajCode+"' "))
					{
						flag = true;
						logger.info("同步标记成功01！");
						message = "成功！";
					}
					else
					{
						message = "标记档案为无纸质，失败了！";
						logger.info("标记档案为无纸质，失败了！sql:"+"update loan_main_ajxx set paper_flag = '"+isHavePaperFlag+"' where aj_code = '"+ajCode+"' ");
						flag = false;
						break;
					}
				}
				
				if(flag)
				{
					dbTranMgr.commitTran();
				}
				else
				{
					dbTranMgr.roolbackTran();
				}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			logger.info("异常了！",e);
		}
	}
	
	
	Map<String, Object> res = new HashMap<String, Object>();
	res.put("flag", flag);
	res.put("message", message);
	return JSONObject.fromObject(res).toString();
}
	
	
	
	
	
	
	
	
	
	
	
	
}