package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookPacKingToDoSelect implements ToDoSelectInterface {

    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM\r\n" +
				"(SELECT count(*) notCompleteByYear FROM LOAN_BOOK_INFO WHERE FLAG=0 AND YEAR='{:CHECK_YEAR}' AND JUAN_ID IN (SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG in (10,20))) a,\r\n" + 
				"(SELECT count(*) completeByYear FROM LOAN_BOOK_INFO WHERE FLAG=10 AND YEAR='{:CHECK_YEAR}' AND JUAN_ID IN (SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG  in (10,20))) b,\r\n" + 
				"(SELECT count(*) notCompleteBySelected FROM LOAN_BOOK_INFO WHERE FLAG=0 AND JUAN_ID IN (SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG=10) AND CREATE_TIME >= '{:START_DATE}' AND CREATE_TIME <= '{:END_DATE}') c");*/


        Map chartMap = new HashMap();
        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG in (10,20)");
        String code = "";
		if (codeList.size()>0){

			for (Map<String, Object> map : codeList) {
            code += "'" + map.get("LJ_ID") + "',";
        }
            code = code.substring(0, code.length() - 1);
        }
        System.out.println("1111111111111111111111111111111111111111111");
        System.out.println("1111111111111111111111111111111111111111111");
        System.out.println("1111111111111111111111111111111111111111111");


        String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear FROM LOAN_BOOK_INFO WHERE FLAG=0 AND YEAR='{:CHECK_YEAR}' AND JUAN_ID IN (" + code + ")", paramMap));
        String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear FROM LOAN_BOOK_INFO WHERE FLAG=10 AND YEAR='{:CHECK_YEAR}' AND JUAN_ID IN (" + code + ")", paramMap));
        String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected FROM LOAN_BOOK_INFO WHERE FLAG=0 AND JUAN_ID IN (" + code + ") AND CREATE_TIME >= '{:START_DATE}' AND CREATE_TIME <= '{:END_DATE}'", paramMap));
        chartMap.put("NOTCOMPLETEBYYEAR", notCompleteByYear);
        chartMap.put("COMPLETEBYYEAR", completeByYear);
        chartMap.put("NOTCOMPLETEBYSELECTED", notCompleteBySelected);
        System.out.println("chartMap:" + chartMap);

        return chartMap;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {

        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT A.CREATE_TIME, A.A TOTAL, B.B COMPLETE FROM \r\n" +
				"(SELECT CREATE_TIME, COUNT(*) A FROM LOAN_BOOK_INFO WHERE FLAG IN (0, 10) AND JUAN_ID IN (SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG IN (10,20) ) AND CREATE_TIME >= '{:START_DATE}' AND CREATE_TIME <= '{:END_DATE}' GROUP BY CREATE_TIME) A LEFT JOIN \r\n" + 
				"(SELECT CREATE_TIME, COUNT(*) B FROM LOAN_BOOK_INFO WHERE FLAG = 10 AND JUAN_ID IN (SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG IN (10,20)) AND CREATE_TIME >= '{:START_DATE}' AND CREATE_TIME <= '{:END_DATE}' GROUP BY CREATE_TIME) B ON A.CREATE_TIME = B.CREATE_TIME";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT LJ_ID FROM LOAN_LJ_INFO WHERE LJ_FLAG in (10,20)");
        String code = "";
        if (codeList.size() > 0) {

            for (Map<String, Object> map : codeList) {
                code += "'" + map.get("LJ_ID") + "',";
            }
            code = code.substring(0, code.length() - 1);
        }
        System.out.println("2222222222222222222222222222222222222");
        System.out.println("2222222222222222222222222222222222222");
        System.out.println("2222222222222222222222222222222222222");


        // 执行逻辑
        String allSql = "SELECT FLAG, CREATE_TIME FROM LOAN_BOOK_INFO WHERE FLAG IN (0, 10)  AND JUAN_ID IN (" + code + ")  AND CREATE_TIME >= '{:START_DATE}' AND CREATE_TIME <= '{:END_DATE}'";
        allSql = BasicParamString.getParseString(allSql, paramMap);
        System.out.println("allSql:" + allSql);
        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(allSql);

        Map<String, Map<String, Object>> res = new HashMap<>();

        for (Map<String, Object> map : sqlList) {

            Map<String, Object> temp;
            String ajDate = (String) map.get("CREATE_TIME");
            if (!res.containsKey(ajDate)) {
                temp = new HashMap<>();
                temp.put("CREATE_TIME", ajDate);
                temp.put("TOTAL", 0);
                temp.put("COMPLETE", 0);
                res.put(ajDate, temp);
            }
            temp = res.get(ajDate);

            int total = Integer.valueOf(temp.get("TOTAL") + "");
            int complate = Integer.valueOf(temp.get("COMPLETE") + "");

            if ("0".equals(map.get("FLAG")) || "10".equals(map.get("FLAG"))) {
                total++;
            }

            if ("10".equals(map.get("FLAG"))) {
                complate++;
            }

            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            res.put(ajDate, temp);
        }
        return res;
    }

}
