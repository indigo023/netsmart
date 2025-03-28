package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SourceCheckToDoSelect implements ToDoSelectInterface{

	@Override
	public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		Map chartMap = dbTranMgr.getSelectSQLFieldMap("");
		return chartMap;
	}

	@Override
	public Map getDataList(Map paramMap, String paramString1, String paramString2) {
		
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

/*
		String sb="SELECT A.AJ_DATE, A.A TOTAL, B.B COMPLETE FROM  \r\n" + 
				"(select AJ_DATE,count(1) A from loan_main_ajxx where AJ_DATE between '{:START_DATE}' and '{:END_DATE}' and SOURCE_CHECK_FLAG in ('0','10','20')  group by AJ_DATE)  A LEFT JOIN  \r\n" + 
				"(select AJ_DATE,count(1) B from loan_main_ajxx where AJ_DATE between '{:START_DATE}' and '{:END_DATE}' and SOURCE_CHECK_FLAG in ('10','20')  group by AJ_DATE) B ON A.AJ_DATE = B.AJ_DATE";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

		// 执行逻辑
		String allSql ="select AJ_DATE, SOURCE_CHECK_FLAG from loan_main_ajxx where AJ_DATE between '{:START_DATE}' and '{:END_DATE}' and SOURCE_CHECK_FLAG in ('0','10','20')";

		List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

		Map<String, Map<String, Object>> res = new HashMap<>();

		for(Map<String,Object> map : sqlList) {

			Map<String, Object> temp;
			String ajDate = (String)map.get("AJ_DATE");
			if (!res.containsKey(ajDate)) {
				temp = new HashMap<>();
				temp.put("AJ_DATE", ajDate);
				temp.put("TOTAL", 0);
				temp.put("COMPLETE", 0);
				res.put(ajDate, temp);
			}
			temp = res.get(ajDate);

			int total = Integer.valueOf(temp.get("TOTAL")+"");
			int complate = Integer.valueOf(temp.get("COMPLETE")+"");

			if ("0".equals(map.get("SOURCE_CHECK_FLAG")) || "10".equals(map.get("SOURCE_CHECK_FLAG")) || "20".equals(map.get("SOURCE_CHECK_FLAG")) ) {
				total ++;
			}

			if ("10".equals(map.get("SOURCE_CHECK_FLAG")) || "20".equals(map.get("SOURCE_CHECK_FLAG")) ) {
				complate ++;
			}

			temp.put("TOTAL", total);
			temp.put("COMPLETE", complate);
			res.put(ajDate, temp);
		}
		return	res;
	}
}
