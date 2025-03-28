package hdgjj.action;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class DanghaoOverAction implements AjaxJsonInterface
{
	private static final Logger logger = Logger.getLogger("hbytgjj.ajax.DzdaOverAction");

	public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr)
	{
		actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
		Map rtmap = new HashMap();
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("hbytgjj.ajax.DzdaOverAction");
		JSONObject jsondata = null;
		try
		{
			jsondata = getParameters(request);
			logger.info("获取业务系统传递过来的json数据为-----------------------:" + jsondata);
		} catch (UnsupportedEncodingException e)
		{
			e.printStackTrace();
			logger.info("接收数据失败了,UnsupportedEncodingException 001--：" + jsondata);
			rtmap.put("code", Integer.valueOf(0));
			rtmap.put("message", "完结失败！");
			actionItem.setAjaxReturnMap(rtmap);
			return true;
		} catch (IOException e)
		{
			e.printStackTrace();
			logger.info("接收数据失败了,IOException 002--：" + jsondata);
			rtmap.put("code", Integer.valueOf(0));
			rtmap.put("message", "完结失败！");
			actionItem.setAjaxReturnMap(rtmap);
			return true;
		}

		Map parseMapString = JSONObject.fromObject(jsondata);
		logger.info("从业务系统获取的参数为："+parseMapString);
		

		String field01 =(String) parseMapString.get("field01"); 
		String businessCode = (String) parseMapString.get("business_code");
		
		if (BasicStringUtil.isNotNullString(businessCode, field01))
		{
			// 上面获取的参数，传递给如下方法，进行处理
			if (doOver(field01, businessCode))
			{
				logger.error("完结记录成功");
				rtmap.put("code", "1");
				rtmap.put("message", "完结成功");
			} else
			{
				logger.error("完结记录失败");
				rtmap.put("code", "0");
				rtmap.put("message", "完结记录失败,类型代码："+businessCode+";流水号："+field01);
			}
		} else
		{
			logger.error("业务系统所传部分数据为空，BUSINESS_CODE：" + businessCode + ";FIELD01" + field01);
			rtmap.put("code", "0");
			rtmap.put("message", "业务系统部分传值为空");
		}
		actionItem.setAjaxReturnMap(rtmap);
		return true;
	}

	private static boolean doOver(String field01, String businessCode)
	{
		boolean retFlag = false;
		String ajCodeSql  = "select aj_code from loan_main_ajxx where field01='"+field01+
				"' and aj_type =(select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='"+businessCode+"'))";
		String ajCode = DBExecuteMgr.getFirstSQLFieldValue(ajCodeSql);
		if(BasicStringUtil.isNotNullString(ajCode))
		{
			String updateAJxxSql = "update loan_main_ajxx set over_flag='1' where aj_code ='"+ajCode+"'";
			if(DBExecuteMgr.ExecuteUpdateOnlyoneSQL(updateAJxxSql))
			{
				retFlag  = true;
				System.out.println("完结标识记录成功了，档案aj_code："+ajCode);
			}
			else
			{
				retFlag  = false;
				logger.info("完结标识记录失败了，sql:"+updateAJxxSql);
			}
			
		}
		else
		{
			logger.info("该笔档案不存在，不需要完结");
			retFlag = true;
		}
		
		return retFlag ;
	}

	
	//获取参数信息
	public JSONObject getParameters(HttpServletRequest request) throws  IOException
	{
		BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
		StringBuffer sb = new StringBuffer("");
		String temp;
		while ((temp = br.readLine()) != null)
		{
			System.out.println(temp);
			sb.append(temp);
		}
		br.close();
		String acceptjson = sb.toString();
		System.out.println("acceptjson:" + acceptjson);
		JSONObject jo = null;
		if (acceptjson != "")
		{
			jo = JSONObject.fromObject(acceptjson);
		}
		return jo;
	}
}
