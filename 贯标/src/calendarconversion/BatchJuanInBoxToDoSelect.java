package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BatchJuanInBoxToDoSelect implements ToDoSelectInterface{

	@Override
	public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM\r\n" +
				"(SELECT count(*) notCompleteByYear FROM LOAN_LJ_INFO WHERE LJ_FLAG = 10 AND CREATE_DATE LIKE '{:CHECK_YEAR}' || '%') a,\r\n" + 
				"(SELECT count(*) completeByYear FROM LOAN_LJ_INFO WHERE LJ_FLAG = 20 AND CREATE_DATE LIKE '{:CHECK_YEAR}' || '%') b,\r\n" + 
				"(SELECT count(*) notCompleteBySelected FROM LOAN_LJ_INFO WHERE LJ_FLAG = 10 AND CREATE_DATE >= '{:START_DATE}' AND CREATE_DATE <= '{:END_DATE}') c");*/


		Map chartMap = new HashMap();
		String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear FROM LOAN_LJ_INFO WHERE LJ_FLAG = 10 AND CREATE_DATE LIKE '{:CHECK_YEAR}' || '%'",paramMap));
		String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear FROM LOAN_LJ_INFO WHERE LJ_FLAG = 20 AND CREATE_DATE LIKE '{:CHECK_YEAR}' || '%'",paramMap));
		String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected FROM LOAN_LJ_INFO WHERE LJ_FLAG = 10 AND CREATE_DATE >= '{:START_DATE}' AND CREATE_DATE <= '{:END_DATE}'",paramMap));
		chartMap.put("NOTCOMPLETEBYYEAR",notCompleteByYear);
		chartMap.put("COMPLETEBYYEAR",completeByYear);
		chartMap.put("NOTCOMPLETEBYSELECTED",notCompleteBySelected);



		return chartMap;
	}

	@Override
	public Map getDataList(Map paramMap, String paramString1, String paramString2) {
		
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT B.COMPLETE COMPLETE,A.TOTAL TOTAL,A.CREATE_DATE FROM " +
				"(SELECT COUNT(*) TOTAL,CREATE_DATE FROM LOAN_LJ_INFO WHERE LJ_FLAG IN (10, 20) AND CREATE_DATE >= '{:START_DATE}' AND CREATE_DATE <= '{:END_DATE}' GROUP BY CREATE_DATE) A" +
				" LEFT JOIN (SELECT COUNT(*) COMPLETE,CREATE_DATE FROM LOAN_LJ_INFO WHERE LJ_FLAG = 20 AND CREATE_DATE >= '{:START_DATE}' AND CREATE_DATE <= '{:END_DATE}'  GROUP BY CREATE_DATE) B " +
				"ON A.CREATE_DATE=B.CREATE_DATE";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

		// 执行逻辑
		String allSql ="SELECT LJ_FLAG, CREATE_DATE FROM LOAN_LJ_INFO WHERE LJ_FLAG IN (10,20)  AND CREATE_DATE >= '{:START_DATE}' AND CREATE_DATE <= '{:END_DATE}'";

		List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

		Map<String, Map<String, Object>> res = new HashMap<>();

		for(Map<String,Object> map : sqlList) {

			Map<String, Object> temp;
			String ajDate = (String)map.get("CREATE_DATE");
			if (!res.containsKey(ajDate)) {
				temp = new HashMap<>();
				temp.put("CREATE_DATE", ajDate);
				temp.put("TOTAL", 0);
				temp.put("COMPLETE", 0);
				res.put(ajDate, temp);
			}
			temp = res.get(ajDate);

			int total = Integer.valueOf(temp.get("TOTAL")+"");
			int complate = Integer.valueOf(temp.get("COMPLETE")+"");

			if ("10".equals(map.get("LJ_FLAG")) || "20".equals(map.get("LJ_FLAG"))) {
				total ++;
			}

			if ("20".equals(map.get("LJ_FLAG"))) {
				complate ++;
			}

			temp.put("TOTAL", total);
			temp.put("COMPLETE", complate);
			res.put(ajDate, temp);
		}
		return	res;
		
	}

}
