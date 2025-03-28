package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class YJToDoSelect implements ToDoSelectInterface{

	@Override
	public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM " +
				"(SELECT count(1) notCompleteByYear  FROM BASIC_ZHENGLI_INFO   WHERE  oper_flag = 10  AND ZHENGLI_MAN='{:SCANMAN}'   AND ZHENGLI_DATE >= ({:CHECK_YEAR} || '0101')  AND ZHENGLI_DATE < (({:CHECK_YEAR}+1) || '0101')) a," +
				"(SELECT count(1) completeByYear  FROM BASIC_ZHENGLI_INFO  WHERE oper_flag >= 10   AND ZHENGLI_MAN='{:SCANMAN}'   AND ZHENGLI_DATE >= ({:CHECK_YEAR} || '0101')  AND ZHENGLI_DATE < (({:CHECK_YEAR}+1) || '0101')) b," +
				"(SELECT count(1) notCompleteBySelected  FROM BASIC_ZHENGLI_INFO  WHERE oper_flag = 10   AND ZHENGLI_MAN='{:SCANMAN}'  AND ZHENGLI_DATE >= '{:START_DATE}'  AND ZHENGLI_DATE <= '{:END_DATE}') c");*/
		Map chartMap = new HashMap();
		String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear  FROM BASIC_ZHENGLI_INFO   WHERE  oper_flag = 10  AND ZHENGLI_MAN='{:SCANMAN}'   AND ZHENGLI_DATE >= ({:CHECK_YEAR} || '0101')  AND ZHENGLI_DATE < (({:CHECK_YEAR}+1) || '0101')",paramMap));
		String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear  FROM BASIC_ZHENGLI_INFO  WHERE oper_flag >= 10   AND ZHENGLI_MAN='{:SCANMAN}'   AND ZHENGLI_DATE >= ({:CHECK_YEAR} || '0101')  AND ZHENGLI_DATE < (({:CHECK_YEAR}+1) || '0101')",paramMap));
		String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected  FROM BASIC_ZHENGLI_INFO  WHERE oper_flag = 10   AND ZHENGLI_MAN='{:SCANMAN}'  AND ZHENGLI_DATE >= '{:START_DATE}'  AND ZHENGLI_DATE <= '{:END_DATE}'",paramMap));
		chartMap.put("NOTCOMPLETEBYYEAR",notCompleteByYear);
		chartMap.put("COMPLETEBYYEAR",completeByYear);
		chartMap.put("NOTCOMPLETEBYSELECTED",notCompleteBySelected);


		return chartMap;
	}

	@Override
	public Map getDataList(Map paramMap, String paramString1, String paramString2) {
		
		DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT A.TOTAL TOTAL, B.COMPLETE COMPLETE, A.ZHENGLI_DATE HAND_DATE FROM  " +
				"(SELECT COUNT(1) TOTAL,ZHENGLI_DATE FROM BASIC_ZHENGLI_INFO WHERE OPER_FLAG>=0    AND ZHENGLI_MAN='{:SCANMAN}' AND ZHENGLI_DATE >= '{:START_DATE}' AND ZHENGLI_DATE <= '{:END_DATE}' GROUP BY ZHENGLI_DATE) A  " +
				"LEFT JOIN  " +
				"(SELECT COUNT(1) COMPLETE,ZHENGLI_DATE FROM BASIC_ZHENGLI_INFO WHERE OPER_FLAG>10    AND ZHENGLI_MAN='{:SCANMAN}' AND ZHENGLI_DATE >= '{:START_DATE}' AND ZHENGLI_DATE <= '{:END_DATE}' GROUP BY ZHENGLI_DATE) B ON A.ZHENGLI_DATE=B.ZHENGLI_DATE ";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

		// 执行逻辑
		String allSql ="SELECT OPER_FLAG,ZHENGLI_DATE FROM BASIC_ZHENGLI_INFO WHERE ZHENGLI_MAN='{:SCANMAN}' AND ZHENGLI_DATE >= '{:START_DATE}' AND ZHENGLI_DATE <= '{:END_DATE}'";

		List<Map<String,Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql,paramMap));

		Map<String, Map<String, Object>> res = new HashMap<>();

		for(Map<String,Object> map : sqlList) {

			Map<String, Object> temp;
			String ajDate = (String)map.get("ZHENGLI_DATE");
			if (!res.containsKey(ajDate)) {
				temp = new HashMap<>();
				temp.put("ZHENGLI_DATE", ajDate);
				temp.put("TOTAL", 0);
				temp.put("COMPLETE", 0);
				res.put(ajDate, temp);
			}
			temp = res.get(ajDate);

			int total = Integer.valueOf(temp.get("TOTAL")+"");
			int complate = Integer.valueOf(temp.get("COMPLETE")+"");

			if (0<=(Integer.parseInt((String) map.get("OPER_FLAG")))) {
				total ++;
			}

			if (10<(Integer.parseInt((String) map.get("OPER_FLAG")))) {
				complate ++;
			}

			temp.put("TOTAL", total);
			temp.put("COMPLETE", complate);
			res.put(ajDate, temp);
		}
		return	res;
	}

}
