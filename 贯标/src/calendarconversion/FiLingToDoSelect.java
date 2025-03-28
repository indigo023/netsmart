package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FiLingToDoSelect implements ToDoSelectInterface {
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        Map<Object, Object> chartMap = new HashMap<>();
        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID='{:USER_ID}' AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID", paramMap));
        StringBuilder code = new StringBuilder();
        if (codeList.size() > 0) {
            code.append("'");
            for (Map<String, Object> map : codeList)
                code.append(map.get("CODE")).append("','");
            code = new StringBuilder(code.substring(0, code.length() - 2));
        }
        String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) notCompleteByYear FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + code + ")", paramMap));
        String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) completeByYear FROM LOAN_MAIN_AJXX WHERE DANG_HAO_FLAG=1 AND LJ_TYPE_FLAG=1 AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + code + ")", paramMap));
        String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_BRANCH in (" + code + ")", paramMap));
        chartMap.put("NOTCOMPLETEBYYEAR", notCompleteByYear);
        chartMap.put("COMPLETEBYYEAR", completeByYear);
        chartMap.put("NOTCOMPLETEBYSELECTED", notCompleteBySelected);
        return chartMap;
    }

    public Map getDataList(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
        String allSql = "SELECT AJ_DATE, DANG_HAO_FLAG, FLAG FROM LOAN_MAIN_AJXX WHERE AJ_DATE>='{:START_DATE}' AND AJ_DATE<='{:END_DATE}' ";
        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql, paramMap));
        Map<String, Map<String, Object>> res = new HashMap<>();
        for (Map<String, Object> map : sqlList) {
            String ajDate = (String) map.get("AJ_DATE");
            if (!res.containsKey(ajDate)) {
                Map<String, Object> map1 = new HashMap<>();
                map1.put("AJ_DATE", ajDate);
                map1.put("TOTAL", Integer.valueOf(0));
                map1.put("COMPLETE", Integer.valueOf(0));
                res.put(ajDate, map1);
            }
            Map<String, Object> temp = res.get(ajDate);
            int total = Integer.parseInt(String.valueOf(temp.get("TOTAL")));
            int complate = Integer.parseInt(String.valueOf(temp.get("COMPLETE")));
            if ("0".equals(map.get("FLAG")) || "1".equals(map.get("DANG_HAO_FLAG")))
                total++;
            if (!("0".equals(map.get("FLAG"))) && "1".equals(map.get("DANG_HAO_FLAG")))
                complate++;
            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            res.put(ajDate, temp);
        }
        return res;
    }
}
