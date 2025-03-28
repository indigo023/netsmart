package netsmart.caijipage.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import rsmemory.json.miniui.MiniBindEbsUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CaijiPageService
{

	public String getAjxxRsFieldData(String ajCode, HttpServletRequest request)
	{
		String retStr = null;
		if (BasicStringUtil.isNotNullString(ajCode))
		{
			String queryRsfieldDbStr = "";
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
			// 根据当前案卷的类型，判断显示那一批字段页面。
			String ywgdlx = dbTran.getFirstSQLFieldValue("select ywgdlx from basic_box_type where boxtype_code in" + " (select boxtype_code from basic_box_type_doc where doctype_code = (select aj_type from loan_main_ajxx where aj_code = '" + ajCode + "'))");

			if ("DK".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD04,FIELD07,FIELD08,FIELD09";
			} else if ("GJ".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD04,FIELD05";
			} else if ("TQ".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD04,FIELD06,FIELD07";
			} else if ("CW".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09";
			} else if ("WS".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07";
			} else if ("DH".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09";
			} else if ("KFS".equals(ywgdlx))
			{
				queryRsfieldDbStr = "FIELD01,FIELD02,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19";
			}

//			queryRsfieldDbStr = "AJ_CODE,AJ_NAME,AJ_TYPE,AJ_DATE,AJ_SCANMAN";
			
			
			String[] fieldDbNameList = queryRsfieldDbStr.split(",");
			Map ajxxMap = dbTran.getSelectSQLFieldMap("select " + queryRsfieldDbStr + " from loan_main_ajxx where aj_code = '" + ajCode + "' ");

			String rsMemoryName = "DOC_MODEL_QUERY_CAIJI";
			String dbName = "";
			String fieldNameStr = "";
			String fieldDisplayShow = "";
			String fieldNameValue = "";
			List retList = new ArrayList();
			for (int i = 0; i < fieldDbNameList.length; i++)
			{
				dbName = (String) fieldDbNameList[i];
//				System.out.println("-----------------dbName:"+dbName);
				Map dataMap = new HashMap();
				fieldNameValue = (String) ajxxMap.get(dbName);
				fieldNameStr = MiniBindEbsUtil.getRSFieldData(request, rsMemoryName, dbName);
				fieldDisplayShow = getDisplayShow(dbName, fieldNameValue, dbTran);
				Map fieldMap = JSONObject.fromObject(fieldNameStr);
				
				
				dataMap.put("FIELD_DB_NAME", dbName);
				dataMap.put("FIELD_DB_VALUE", fieldNameValue);
				dataMap.put("FIELD_SHOW_NAME", fieldMap.get("fieldShowName"));
				dataMap.put("FIELD_DISPLAY_SHOW", fieldDisplayShow);
//				System.out.println("dataMap~~~~~~~~~~~~~~~~~:"+dataMap);
				retList.add(dataMap);
			}
			return JSONArray.fromObject(retList).toString();
		}
		return null;
	}

	private String getDisplayShow(String dbName, String fieldNameValue, DBExecuteTranMgr dbTran)
	{
		String displayShowStr = "";
		if ("AJ_TYPE".equals(dbName))
		{
			displayShowStr = dbTran.getFirstSQLFieldValue("select name from basic_doc_info where code = '" + fieldNameValue + "'");
		} else if ("AJ_BRANCH".equals(dbName) || "AJ_SCANBRANCH".equals(dbName))
		{
			displayShowStr = dbTran.getFirstSQLFieldValue("select name from basic_branch_info where code = '" + fieldNameValue + "'");
		} else
		{
			displayShowStr = fieldNameValue;
		}
		return displayShowStr;
	}

	public static void main(String[] args)
	{
		Map fieldMap = JSONObject.fromObject("");
	}

}
