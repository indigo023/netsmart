package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.util.Map;

public class YujingEtl implements EtlCustomRunInterface {
    public DBExecuteTranMgr dbTran = new DBExecuteTranMgr("etl.YujingEtl");

    public int etlRun(EtlField arg0) {
        System.out.println("YujingEtl start------");
        long sTime = System.currentTimeMillis();
        createInfo();
        System.out.println("YujingEtl end------");
        long eTime = System.currentTimeMillis();
        System.out.print("YujingEtl time period:");
        System.out.println(eTime - sTime);
        return 1;
    }

    private boolean createInfo() {
        String docInfoSql = "SELECT AJ_TYPE,TYPE,NAME,DAY_NUMBER,INITIAL_DATE FROM DOC_MONITOR_CONFIG WHERE IS_USE=1";
        Map dataAllMap = this.dbTran.ExecuteSelectAllSQL(docInfoSql);
        Map tmpMap = null;
        String yujingType = null;
        String yujingDate = null;
        int yujingPeriod = 0;
        for (int iNum = 1; iNum < dataAllMap.size(); iNum++) {
            tmpMap = (Map) dataAllMap.get(String.valueOf(iNum));
            yujingType = (String) tmpMap.get("TYPE");
            yujingDate = (String) tmpMap.get("DAY_NUMBER");
            yujingPeriod = BasicNumberUtil.getNumber(yujingDate);
            if ("yqwjd".equals(yujingType)) {
                createGuidangInfo(tmpMap, yujingPeriod);
            } else if ("yqwzh".equals(yujingType)) {
                createZhuangheInfo(tmpMap, yujingPeriod);
            }
        }
        return true;
    }

    private boolean createGuidangInfo(Map tmpMap, int yujingPeriod) {
        boolean bRet = false;
        String currentDate = BasicDateUtil.getCurrentDateString();
        String lastOperDate = BasicDateUtil.getDateBeforeDayDateString(currentDate, yujingPeriod);
        if (BasicStringUtil.isNotNullString(currentDate, lastOperDate)) {
            String getOwnStringSql = " SELECT OWNSTRING AS BIG_OWNSTRING FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}'";
            String selSql = "SELECT AJ_CODE,AJ_TYPE,AJ_DATE,AJ_SCANMAN,AJ_SCANBRANCH,AJ_BRANCH,AJ_NAME,AJ_SCANDATE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '{:BIG_OWNSTRING}%') AND DEL_FLAG=0 AND FLAG=0 AND AJ_SCANDATE>='{:INITIAL_DATE}' AND AJ_SCANDATE<'" + lastOperDate + "'";
            String insSql = "INSERT INTO OVERDUE_NOREGISTER(OVERDUE_TYPE,AJ_CODE,AJ_TYPE,AJ_SCANMAN,AJ_SCANBRANCH,AJ_BRANCH,AJ_NAME,AJ_DATE,AJ_SCANDATE,CREATE_DATE,OVER_DATE) VALUES('{:TYPE}','{:AJ_CODE}','{:AJ_TYPE}','{:AJ_SCANMAN}','{:AJ_SCANBRANCH}','{:AJ_BRANCH}','{:AJ_NAME}','{:AJ_DATE}','{:AJ_SCANDATE}','{:CURR_DATE}',{:OVER_DATE})";
            Map owstringMap = this.dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getOwnStringSql, tmpMap));
            Map allMap = this.dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selSql, owstringMap, tmpMap));
            Map<String, String> allTmpMap = null;
            String operDate = null;
            int overDate = 0;
            for (int iNum = 1; iNum < allMap.size(); iNum++) {
                allTmpMap = (Map) allMap.get(String.valueOf(iNum));
                operDate = (String) allTmpMap.get("AJ_SCANDATE");
                overDate = BasicDateUtil.getDayInterval(operDate, lastOperDate);
                allTmpMap.put("CURR_DATE", currentDate);
                allTmpMap.put("OVER_DATE", String.valueOf(overDate));
                if (BasicStringUtil.isNullString(allTmpMap.get("AJ_SCANMAN"))) {
                    allTmpMap.put("AJ_SCANMAN", "sys");
                }
                dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString("delete from OVERDUE_NOREGISTER where AJ_CODE='{:AJ_CODE}',OVERDUE_TYPE='{:TYPE}',CREATE_DATE='{:CURR_DATE}'", allTmpMap, tmpMap));
                if (this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, allTmpMap, tmpMap)))
                    bRet = true;
            }
        }
        return true;
    }

    private boolean createZhuangheInfo(Map tmpMap, int yujingPeriod) {
        boolean bRet = false;
        String currentDate = BasicDateUtil.getCurrentDateString();
        String lastOperDate = BasicDateUtil.getDateBeforeDayDateString(currentDate, yujingPeriod);
        if (BasicStringUtil.isNotNullString(currentDate, lastOperDate)) {
            String getOwnStringSql = "  SELECT OWNSTRING AS BIG_OWNSTRING FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}'";
            String selSql = "SELECT AJ_CODE,AJ_TYPE,AJ_DATE,AJ_SCANMAN,AJ_SCANBRANCH,AJ_BRANCH,AJ_NAME,AJ_SCANDATE,TAKE_DATE FROM V_LOAN_MAIN_AJXXTAKE WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE OWNSTRING LIKE '{:BIG_OWNSTRING}%') AND FLAG=20 AND AJ_SCANDATE>='{:INITIAL_DATE}' AND TAKE_DATE<'" + lastOperDate + "'";
            String insSql = "INSERT INTO OVERDUE_NOREGISTER(OVERDUE_TYPE,AJ_CODE,AJ_TYPE,AJ_SCANMAN,AJ_SCANBRANCH,AJ_BRANCH,AJ_NAME,AJ_DATE,AJ_SCANDATE,CREATE_DATE,OVER_DATE) VALUES('{:TYPE}','{:AJ_CODE}','{:AJ_TYPE}','{:AJ_SCANMAN}','{:AJ_SCANBRANCH}','{:AJ_BRANCH}','{:AJ_NAME}','{:AJ_DATE}','{:AJ_SCANDATE}','{:CURR_DATE}',{:OVER_DATE})";
            Map owstringMap = this.dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getOwnStringSql, tmpMap));
            Map allMap = this.dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selSql, owstringMap, tmpMap));
            Map<String, String> allTmpMap = null;
            String operDate = null;
            int overDate = 0;
            for (int iNum = 1; iNum < allMap.size(); iNum++) {
                allTmpMap = (Map) allMap.get(String.valueOf(iNum));
                operDate = (String) allTmpMap.get("TAKE_DATE");
                overDate = BasicDateUtil.getDayInterval(operDate, lastOperDate);
                allTmpMap.put("CURR_DATE", currentDate);
                allTmpMap.put("OVER_DATE", String.valueOf(overDate));
                if (BasicStringUtil.isNullString(allTmpMap.get("AJ_SCANMAN"))) {
                    allTmpMap.put("AJ_SCANMAN", "sys");
                }
                dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString("delete from OVERDUE_NOREGISTER where AJ_CODE='{:AJ_CODE}',OVERDUE_TYPE='{:TYPE}',CREATE_DATE='{:CURR_DATE}'", allTmpMap, tmpMap));
                if (this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, allTmpMap, tmpMap)))
                    bRet = true;
            }
        }
        return true;
    }
}
