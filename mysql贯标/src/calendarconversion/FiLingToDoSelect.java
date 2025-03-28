package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FiLingToDoSelect implements ToDoSelectInterface {

    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM\r\n" +
				"(SELECT COUNT(1) notCompleteByYear FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID))  a  ,\r\n" + 
				"(SELECT COUNT(1) completeByYear FROM LOAN_MAIN_AJXX WHERE DANG_HAO_FLAG=1 AND LJ_TYPE_FLAG IS NULL AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID)) b,\r\n" + 
				"(SELECT COUNT(1) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID)) c\r\n" + 
				"");*/


        Map chartMap = new HashMap();
        List<Map<String, Object>> codeList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID='{:USER_ID}' AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID", paramMap));
        String code = "";
        if (codeList.size() > 0) {

            for (Map<String, Object> map : codeList) {
                code += map.get("CODE") + ",";
            }
            code = code.substring(0, code.length() - 1);
        }

        String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) notCompleteByYear FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + code + ")", paramMap));
        String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) completeByYear FROM LOAN_MAIN_AJXX WHERE DANG_HAO_FLAG=1 AND LJ_TYPE_FLAG IS NULL AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + code + ")", paramMap));
        String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT COUNT(1) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=0 AND DANG_HAO_FLAG<>1 AND LJ_TYPE_FLAG IS NULL AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_BRANCH in (" + code + ")", paramMap));
        chartMap.put("NOTCOMPLETEBYYEAR", notCompleteByYear);
        chartMap.put("COMPLETEBYYEAR", completeByYear);
        chartMap.put("NOTCOMPLETEBYSELECTED", notCompleteBySelected);

        return chartMap;
    }

    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {

        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT A.TOTAL TOTAL, B.COMPLETE COMPLETE, A.AJ_DATE AJ_DATE FROM\r\n" +
				"(SELECT COUNT(1) TOTAL, AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG=0 OR DANG_HAO_FLAG=1 AND AJ_DATE>='{:START_DATE}' AND AJ_DATE<='{:END_DATE}' GROUP BY AJ_DATE) A LEFT JOIN \r\n" + 
				"(SELECT COUNT(1) COMPLETE, AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG<>0 AND DANG_HAO_FLAG=1 AND AJ_DATE>='{:START_DATE}' AND AJ_DATE<='{:END_DATE}' GROUP BY AJ_DATE) B ON A.AJ_DATE=B.AJ_DATE";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/

        // 执行逻辑
        String allSql = "SELECT AJ_DATE, DANG_HAO_FLAG, FLAG FROM LOAN_MAIN_AJXX WHERE AJ_DATE>='{:START_DATE}' AND AJ_DATE<='{:END_DATE}' ";

        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString(allSql, paramMap));

        Map<String, Map<String, Object>> res = new HashMap<>();

        for (Map<String, Object> map : sqlList) {

            Map<String, Object> temp;
            String ajDate = (String) map.get("AJ_DATE");
            if (!res.containsKey(ajDate)) {
                temp = new HashMap<>();
                temp.put("AJ_DATE", ajDate);
                temp.put("TOTAL", 0);
                temp.put("COMPLETE", 0);
                res.put(ajDate, temp);
            }
            temp = res.get(ajDate);

            int total = Integer.valueOf(temp.get("TOTAL") + "");
            int complate = Integer.valueOf(temp.get("COMPLETE") + "");

            if ("0".equals(map.get("FLAG")) || "1".equals(map.get("DANG_HAO_FLAG"))) {
                total++;
            }

            if (!"0".equals(map.get("FLAG")) && "1".equals(map.get("DANG_HAO_FLAG"))) {
                complate++;
            }

            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            res.put(ajDate, temp);
        }
        return res;
    }

}
