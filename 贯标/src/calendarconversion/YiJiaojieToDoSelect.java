package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class YiJiaojieToDoSelect implements ToDoSelectInterface{

	@Override
	public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM\r\n" +
				"(SELECT count(1) notCompleteByYear  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 10  AND HAND_DATE >= ({:CHECK_YEAR} || '0101')  AND HAND_DATE < (({:CHECK_YEAR}+1) || '0101')) a,\r\n" + 
				"(SELECT count(1) completeByYear  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 20  AND HAND_DATE >= ({:CHECK_YEAR} || '0101')  AND HAND_DATE < (({:CHECK_YEAR}+1) || '0101')) b,\r\n" + 
				"(SELECT count(1) notCompleteBySelected  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 20  AND HAND_DATE >= '{:START_DATE}'  AND HAND_DATE <= '{:END_DATE}') c");*/
		Map chartMap = new HashMap();

		String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 10  AND HAND_DATE >= ({:CHECK_YEAR} || '0101')  AND HAND_DATE < (({:CHECK_YEAR}+1) || '0101')",paramMap));
		String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 20  AND HAND_DATE >= ({:CHECK_YEAR} || '0101')  AND HAND_DATE < (({:CHECK_YEAR}+1) || '0101')",paramMap));
		String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected  FROM NEW_DOC_HANDTAKE_WKBL  WHERE OPER_FLAG = 20  AND HAND_DATE >= '{:START_DATE}'  AND HAND_DATE <= '{:END_DATE}'",paramMap));
		chartMap.put("NOTCOMPLETEBYYEAR",notCompleteByYear);
		chartMap.put("COMPLETEBYYEAR",completeByYear);
		chartMap.put("NOTCOMPLETEBYSELECTED",notCompleteBySelected);


		return chartMap;
	}

	@Override
	public Map getDataList(Map paramMap, String paramString1, String paramString2) {
		
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT A.HAND_DATE, A.A TOTAL, B.B COMPLETE FROM \r\n" +
				"(SELECT HAND_DATE, COUNT(*) A FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG = 20 AND HAND_DATE >= '{:START_DATE}' AND HAND_DATE <= '{:END_DATE}' GROUP BY HAND_DATE) A LEFT JOIN \r\n" + 
				"(SELECT HAND_DATE, COUNT(*) B FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG IN (10,20) AND HAND_DATE >= '{:START_DATE}' AND HAND_DATE <= '{:END_DATE}' GROUP BY HAND_DATE) B ON A.HAND_DATE = B.HAND_DATE\r\n" + 
				"";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

		// 执行逻辑
		String allSql ="SELECT HAND_DATE, OPER_FLAG FROM NEW_DOC_HANDTAKE_WKBL WHERE  HAND_DATE >= '{:START_DATE}' AND HAND_DATE <= '{:END_DATE}'";

		List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

		Map<String, Map<String, Object>> res = new HashMap<>();

		for(Map<String,Object> map : sqlList) {

			Map<String, Object> temp;
			String ajDate = (String)map.get("HAND_DATE");
			if (!res.containsKey(ajDate)) {
				temp = new HashMap<>();
				temp.put("HAND_DATE", ajDate);
				temp.put("TOTAL", 0);
				temp.put("COMPLETE", 0);
				res.put(ajDate, temp);
			}
			temp = res.get(ajDate);

			int total = Integer.valueOf(temp.get("TOTAL")+"");
			int complate = Integer.valueOf(temp.get("COMPLETE")+"");

			if ("10".equals(map.get("OPER_FLAG")) || "20".equals(map.get("OPER_FLAG"))) {
				total ++;
			}

			if ("20".equals(map.get("OPER_FLAG"))) {
				complate ++;
			}

			temp.put("TOTAL", total);
			temp.put("COMPLETE", complate);
			res.put(ajDate, temp);
		}
		return	res;
	}

}
