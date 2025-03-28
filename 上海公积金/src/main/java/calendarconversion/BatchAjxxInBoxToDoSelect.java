package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BatchAjxxInBoxToDoSelect implements ToDoSelectInterface {
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        Map<Object, Object> chartMap = new HashMap<>();
        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=1");
        StringBuilder code = new StringBuilder();
        if (!codeList.isEmpty()) {
            for (Map<String, Object> map : codeList)
                code.append("'").append(map.get("CODE")).append("',");
            code = new StringBuilder(code.substring(0, code.length() - 1));
        }
        String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND SOURCE_CHECK_FLAG =10 AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_TYPE IN (" + code + ") ", paramMap));
        String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear FROM LOAN_MAIN_AJXX WHERE FLAG=30 AND SOURCE_CHECK_FLAG =10 AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_TYPE IN (" + code + ") ", paramMap));
        String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND SOURCE_CHECK_FLAG =10 AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_TYPE IN (" + code + ") ", paramMap));
        chartMap.put("NOTCOMPLETEBYYEAR", notCompleteByYear);
        chartMap.put("COMPLETEBYYEAR", completeByYear);
        chartMap.put("NOTCOMPLETEBYSELECTED", notCompleteBySelected);
        return chartMap;
    }

    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=1");
        StringBuilder code = new StringBuilder();
        for (Map<String, Object> map : codeList)
            code.append(map.get("CODE")).append(",");
        if (!code.toString().isEmpty())
            code = new StringBuilder(code.substring(0, code.length() - 1));
        String allSql = "SELECT FLAG, AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG IN (0,30)  AND SOURCE_CHECK_FLAG =10 AND AJ_TYPE IN (" + code + ")  AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}'";
        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql, paramMap));
        Map<String, Map<String, Object>> res = new HashMap<>();
        for (Map<String, Object> map : sqlList) {
            String ajDate = (String)map.get("AJ_DATE");
            if (!res.containsKey(ajDate)) {
                Map<String, Object> map1 = new HashMap<>();
                map1.put("AJ_DATE", ajDate);
                map1.put("TOTAL", 0);
                map1.put("COMPLETE", 0);
                res.put(ajDate, map1);
            }
            Map<String, Object> temp = res.get(ajDate);
            int total = Integer.parseInt(temp.get("TOTAL") + "");
            int complate = Integer.parseInt(temp.get("COMPLETE") + "");
            if ("0".equals(map.get("FLAG")) || "30".equals(map.get("FLAG")))
                total++;
            if ("30".equals(map.get("FLAG")))
                complate++;
            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            res.put(ajDate, temp);
        }
        return res;
    }
}
