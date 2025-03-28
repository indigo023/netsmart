package netsmart.jieyue;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import netsmart.jieyue.service.JieyueService;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/jieyue/jieyueController"})
public class JieyueController
{
	private final Logger logger = Logger.getLogger(JieyueController.class.getName());

	@RequestMapping(value={"/addJieyueAjxx"}, produces={"application/json;charset=UTF-8"})
	@ResponseBody
	public String addJieyueAjxx(HttpServletRequest request)
	{
		try {
			String userCode = (String)request.getSession().getAttribute("SessionUserCode");
			Map resultMap = new HashMap();
			String ajCodeData = request.getParameter("ajCodeData");
			int borrowFlag = Integer.parseInt(request.getParameter("borrowFlag"));

			JieyueService jy = new JieyueService();
			if (jy.addJieyueData(ajCodeData, userCode, borrowFlag))
			{
				resultMap.put("flag", "true");
				resultMap.put("message", "操作成功！");
				this.logger.info("添加操作成功！");
			}
			else {
				resultMap.put("flag", "false");
				resultMap.put("message", "操作失败！");
				this.logger.error("添加操作失败了！");
			}
			return JSONObject.fromObject(resultMap).toString();
		}
		catch (Exception e) {
			e.printStackTrace();
			this.logger.error("接收参数处理异常", e);
		}
		return null;
	}

	@RequestMapping(value={"/addJieyueAndAjxx"}, produces={"application/json;charset=UTF-8"})
	@ResponseBody
	public String addJieyueAndAjxx(HttpServletRequest request)
	{
		try {
			String userCode = (String)request.getSession().getAttribute("SessionUserCode");
			Map resultMap = new HashMap();

			String borrowBran = request.getParameter("BORROW_BRAN");

			String borrowDate = request.getParameter("BORROW_DATE");
			String backDate = request.getParameter("BACK_DATE");

			String borrowMan = userCode;
			String borrowType = request.getParameter("BORROW_TYPE");
			String docBranchCode = request.getParameter("DOC_BRANCH_CODE");
			String operFlag = request.getParameter("OPER_FLAG");
			String operMan = request.getParameter("OPER_MAN");
			String userType = request.getParameter("USER_TYPE");
			int flag = Integer.parseInt(request.getParameter("FLAG"));
			String processKey = request.getParameter("PROCESS_KEY");

			JieyueService jy = new JieyueService();
			String borrowWkbl = jy.addJieyueAndAjxxData(userCode, backDate, borrowBran, borrowDate, borrowMan, borrowType, docBranchCode, operFlag, operMan, userType, flag, processKey);
			if (BasicStringUtil.isNotNullString(borrowWkbl))
			{
				Map jieyueDataMap = new HashMap();
				jieyueDataMap.put("BORROW_MAN", borrowMan);
				jieyueDataMap.put("JIECHU_DAYS", Integer.valueOf(BasicDateUtil.getDayInterval(borrowDate, backDate)));

				String rsmemoryName = request.getParameter("rsmemoryname");
				String childRsmemoryName = request.getParameter("childrsmemoryname");
				String businessKey = rsmemoryName + ":" + borrowWkbl + ":" + childRsmemoryName;
//				if (startProcessJieyue(userCode, processKey, businessKey, jieyueDataMap))
//				{

					resultMap.put("ID", borrowWkbl);
					resultMap.put("flag", "true");
					resultMap.put("message", "操作成功！");
					this.logger.info("添加操作成功！");
				//}
//				else
//				{
//					resultMap.put("ID", borrowWkbl);
//					resultMap.put("flag", "false");
//					resultMap.put("message", "操作失败了！");
//					this.logger.info("添加操作失败了！");
//				}

			}
			else
			{
				resultMap.put("flag", "false");
				resultMap.put("message", "操作失败！");
				this.logger.error("添加操作失败了！");
			}

			return JSONObject.fromObject(resultMap).toString();
		}
		catch (Exception e) {
			e.printStackTrace();
			this.logger.error("接收参数处理异常", e);
		}
		return null;
	}

	public boolean startProcessJieyue(String userMan, String processKey, String businessKey, Map jieyueDataMap)
	{
		                boolean flag = false;
						String actMainId = businessKey.split(":")[1];
						DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
							if (jieyueDzdaUtil(actMainId, dbTran))
							{
								System.out.println("档案借阅发起成功！");
								flag = true;
							}
							else
							{
								System.out.println("借出档案发起时，更改档案的状态为已借出时失败了！");
							}
//
		return flag;
	}
	public boolean startProcessJieyue_old(String userMan, String processKey, String businessKey, Map jieyueDataMap)
	{
		boolean flag = false;

		Map paraMap = new HashMap();
		paraMap.put("jieyue_user", userMan);
		paraMap.put("description", userMan + "申请借阅档案" + jieyueDataMap.get("JIECHU_DAYS") + "天");

		String bumenLingdaoData = DBExecuteMgr.getSelectSQLFieldManyValue("select name from users where id in (select user_id from groups_users where group_id = 1029)", "NAME");
		String[] split = bumenLingdaoData.split("\r\n");
		paraMap.put("bumen_lingdao", split);

		String zhongxinLingdaoData = DBExecuteMgr.getSelectSQLFieldManyValue("select name from users where id in (select user_id from groups_users where group_id = 1031)", "NAME");
		split = zhongxinLingdaoData.split("\r\n");
		paraMap.put("zhongxin_lingdao", split);

		String danganshiGuanliyuanData = DBExecuteMgr.getSelectSQLFieldManyValue("select name from users where id in (select user_id from groups_users where group_id = 6)", "NAME");
		split = danganshiGuanliyuanData.split("\r\n");
		paraMap.put("danganshi_guanliyuan", split);

		String jsonParams = JSONObject.fromObject(paraMap).toString();
		Map actProcessIpPortMap = DBExecuteMgr.getSelectSQLFieldMap("select ACT_IP,ACT_PORT from ACT_IP_PORT_INFO ");
		if ((actProcessIpPortMap != null) && (!actProcessIpPortMap.isEmpty()))
		{
			String url = "http://" + actProcessIpPortMap.get("ACT_IP") + ":" + actProcessIpPortMap.get("ACT_PORT") + "/act/process/startProcess/" + processKey + "/" + businessKey + "/" + userMan;
			try
			{
				HttpClient httpClient = new HttpClient();
				PostMethod postMethod = new PostMethod(url);

				postMethod.addRequestHeader("accept", "*/*");
				postMethod.addRequestHeader("connection", "Keep-Alive");
				postMethod.addRequestHeader("Content-Type", "application/json;charset=utf-8");
				postMethod.addRequestHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.81 Safari/537.36");

				RequestEntity se = new StringRequestEntity(jsonParams, "application/json", "utf-8");

				postMethod.setRequestEntity(se);

				httpClient.executeMethod(postMethod);

				String res = IOUtils.toString(postMethod.getResponseBodyAsStream(), "UTF-8");
				System.out.println(res);

				if (BasicStringUtil.isNotNullString(res))
				{
					Map retMap = JSONObject.fromObject(res);
					System.out.println("------------retMap----:" + retMap);

					if ("200".equals(String.valueOf(retMap.get("code"))))
					{
						Map dataMap = (Map)retMap.get("data");
						String actMainId = businessKey.split(":")[1];
						String updateSql = "UPDATE DOC_BORROW_WKBL SET PROCESS_DESC = '" + dataMap.get("PROCESS_PROMPT") + "' ,TASK_DEFINITION_KEY = '" + dataMap.get("taskDefinitionKey") + "' WHERE ID = '" + actMainId + "'  ";
						DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
						if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
						{
							if (jieyueDzdaUtil(actMainId, dbTran))
							{
								System.out.println("档案借阅发起成功！");
								flag = true;
							}
							else
							{
								System.out.println("借出档案发起时，更改档案的状态为已借出时失败了！");
							}
						}
						else
						{
							System.out.println("借阅发起时，标记借阅单的描述信息和流程节点失败了！");
						}
					}
					else
					{
						System.out.println("借阅发起失败了01！");
					}
				}
				else
				{
					System.out.println("借阅发起失败了02！");
				}
			}
			catch (Exception e) {
				e.printStackTrace();
			}
		}
		return flag;
	}
	private boolean jieyueDzdaUtil(String actMainId, DBExecuteTranMgr dbTran)
	{
		boolean flag = false;

		String updateSql = "update LOAN_MAIN_AJXX set FLAG ='60'  where AJ_CODE IN (SELECT AJ_CODE FROM DOC_BORROW_AJXX WHERE ID ='" + actMainId + "' ) ";
		if (dbTran.ExecuteUpdateSQL(updateSql) > 0)
		{
			flag = true;
		}
		else
		{
			System.out.println("---更新失败了！updateSql:" + updateSql);
		}

		return flag;
	}

	public static void main(String[] args)
	{
		int dayInterval = BasicDateUtil.getDayInterval("20220411", "20220416");
		System.out.println(dayInterval);
	}
}