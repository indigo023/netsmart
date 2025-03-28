package tangshan.webservice;

import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class batchGuiDangRequestImplUtil
{
	public String getGuiDangRequestResult(String reqTime, String reqMan)
	{
		Map resultMap = new HashMap();
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		if(dbTran.isExistsData("select mark_flag from basic_batch_guidangmark_info where mark_flag='0' "))
		{
			resultMap.put("code", "2");
			resultMap.put("message", "不接收批量归档");
		}
		else
		{
			resultMap.put("code", "1");
			resultMap.put("message", "可接受批量归档");
		}

		JSONObject jsobj = new JSONObject();
		jsobj.putAll(resultMap);

		return jsobj.toString();
	}

}
