package calendarconversion;

import basic.BasicParamString;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LiJuanToDoSelect implements ToDoSelectInterface {

    @Override
    public Map getDataMap(Map paramMap, String paramString1, String paramString2) {
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*Map chartMap = dbTranMgr.getSelectSQLFieldMap("SELECT a.notCompleteByYear notCompleteByYear, b.completeByYear completeByYear, c.notCompleteBySelected notCompleteBySelected FROM\r\n" +
				"(SELECT count(*) notCompleteByYear  FROM LOAN_MAIN_AJXX WHERE FLAG=20 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0)  AND (DANG_HAO_FLAG=0 or DANG_HAO_FLAG is null) AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID)) a,\r\n" + 
				"(SELECT count(*) completeByYear FROM LOAN_MAIN_AJXX WHERE FLAG in (20,30) AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0) AND DANG_HAO_FLAG = 1 AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID)) b,\r\n" + 
				"(SELECT count(*) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=20 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0) AND (DANG_HAO_FLAG=0 or DANG_HAO_FLAG is null) AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_BRANCH in (SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID={:USER_ID} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID)) c");*/
        Map chartMap = new HashMap();
        List<Map<String, Object>> ajTypeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0");
        String ajTypes = "";
        for (Map<String, Object> map : ajTypeList) {
            ajTypes += "'"+map.get("CODE") + "',";
        }


        if (!"".equals(ajTypes)) {
            ajTypes = ajTypes.substring(0, ajTypes.length() - 1);
        }

        List<Map<String, Object>> ajBranchList = dbTranMgr.ExecuteSelectAllSQL2List(BasicParamString.getParseString("SELECT CODE FROM USERS_BRANCHS,BASIC_BRANCH_INFO WHERE USER_ID='{:USER_ID}' AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID", paramMap));
        String ajBranches = "";
        for (Map<String, Object> map : ajBranchList) {
            ajBranches += "'"+map.get("CODE") + "',";
        }
        if (!"".equals(ajBranches)) {
            ajBranches = ajBranches.substring(0, ajBranches.length() - 1);
        }


        String notCompleteByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteByYear  FROM LOAN_MAIN_AJXX WHERE FLAG=20 AND AJ_TYPE IN (" + ajTypes + ")  AND (DANG_HAO_FLAG='0' or DANG_HAO_FLAG is null) AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + ajBranches + ")", paramMap));
        String completeByYear = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) completeByYear FROM LOAN_MAIN_AJXX WHERE FLAG in (20,30) AND AJ_TYPE IN (" + ajTypes + ") AND DANG_HAO_FLAG = '1' AND AJ_YEAR='{:CHECK_YEAR}' AND AJ_BRANCH in (" + ajBranches + ")", paramMap));
        String notCompleteBySelected = dbTranMgr.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT count(1) notCompleteBySelected FROM LOAN_MAIN_AJXX WHERE FLAG=20 AND AJ_TYPE IN (" + ajTypes + ") AND (DANG_HAO_FLAG='0' or DANG_HAO_FLAG is null) AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' AND AJ_BRANCH in (" + ajBranches + ")", paramMap));
        chartMap.put("NOTCOMPLETEBYYEAR", notCompleteByYear);
        chartMap.put("COMPLETEBYYEAR", completeByYear);
        chartMap.put("NOTCOMPLETEBYSELECTED", notCompleteBySelected);


        return chartMap;
    }


    @Override
    public Map getDataList(Map paramMap, String paramString1, String paramString2) {

        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();
		/*String sb="SELECT B.PRE_COUNT COMPLETE,A.COUNT_AJXX TOTAL,A.AJ_DATE FROM  " +
				"(SELECT COUNT(*) COUNT_AJXX,AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG = 20 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0) AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}' GROUP BY AJ_DATE) A  " +
				"LEFT JOIN " +
				"(SELECT COUNT(*) PRE_COUNT, AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG = 20 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0) AND DANG_HAO_FLAG = 1 AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}'  GROUP BY AJ_DATE) B " +
				"ON A.AJ_DATE=B.AJ_DATE";
		Map calendar = dbTranMgr.ExecuteSelectAllSQL(sb);
		System.out.println("calendar==================="+calendar);*/


        List<Map<String, Object>> ajTypeList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_DOC_INFO WHERE AUTO_ARCHIVE_FLAG=0");
        String ajTypes = "";
        if (ajTypeList.size() > 0) {
            for (Map<String, Object> map : ajTypeList) {
                ajTypes += map.get("CODE") + ",";
            }
            ajTypes = ajTypes.substring(0, ajTypes.length() - 1);

        }


        // 执行逻辑
        String allSql = BasicParamString.getParseString("SELECT DANG_HAO_FLAG,AJ_DATE FROM LOAN_MAIN_AJXX WHERE FLAG = 20 AND AJ_TYPE IN (" + ajTypes + ") AND AJ_DATE >= '{:START_DATE}' AND AJ_DATE <= '{:END_DATE}'", paramMap);

        List<Map<String, Object>> sqlList = dbTranMgr.ExecuteSelectAllSQL2List(allSql);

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

            if (!"1".equals(map.get("DANG_HAO_FLAG")) || "1".equals(map.get("DANG_HAO_FLAG"))) {
                total++;
            }

            if ("1".equals(map.get("DANG_HAO_FLAG"))) {
                complate++;
            }

            temp.put("TOTAL", total);
            temp.put("COMPLETE", complate);
            res.put(ajDate, temp);
        }
        return res;
    }

}
