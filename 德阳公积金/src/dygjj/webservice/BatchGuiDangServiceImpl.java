package dygjj.webservice;

import basic.BasicJsonUtil;
import database.DBExecuteTranMgr;

import javax.activation.DataHandler;
import java.util.HashMap;
import java.util.Map;

public class BatchGuiDangServiceImpl implements BatchGuiDangService
{
	@Override
	public String guiDangBatchFile(DataHandler gdwjb)
	{
		BatchGuiDangServiceUtil util = new BatchGuiDangServiceUtil();

		return util.guiDangBatchFile(gdwjb);
	}

	@Override
	public String guiDangRequest(String QQSJ, String QQBS)
	{
		Map resultMap = new HashMap();
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		if (dbTran.isExistsData("SELECT MARK_FLAG FROM BASIC_BATCH_GUIDANGMARK_INFO WHERE MARK_FLAG='0'"))
		{
			resultMap.put("code", "2");
			resultMap.put("message", "不接收批量归档");
		}
		else
		{
			resultMap.put("code", "1");
			resultMap.put("message", "可接受批量归档");
		}

		return BasicJsonUtil.getJsonFromMap(resultMap);
	}
}