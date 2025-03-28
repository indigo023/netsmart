package util;

import basic.BasicInterfaceUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class GetArchiveCodeUtil {
    public boolean getArchiveOtherDesc(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        boolean bRet = false;
        bRet = GetArchiveCode(dbTran, reqMap);
        String getReguSql = "SELECT ITEM_ORDER,REGU_DESC,REGU_CLASS FROM ARCHIVE_REGULATION WHERE AJ_TYPE='{:AJ_TYPE}' AND REGU_TYPE=0 ORDER BY ITEM_ORDER ASC ";
        String reguDesc = null;
        String reguClass = null;
        String classDesc = null;
        Map tmpMap = null;
        reqMap.put("ARCHIVE_OTHER_DESC", "");
        Map reguMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(getReguSql, reqMap));
        if (reguMap.size() > 1) {
            for (int iNum = 1; iNum < reguMap.size(); iNum++) {
                tmpMap = (Map)reguMap.get(String.valueOf(iNum));
                reguDesc = (String)tmpMap.get("REGU_DESC");
                reguClass = (String)tmpMap.get("REGU_CLASS");
                if (makeResult(dbTran, reqMap, reguClass, reguDesc)) {
                    bRet = true;
                } else {
                    bRet = false;
                }
            }
        } else {
            System.out.println("未配置档号参数");
            bRet = false;
        }
        return bRet;
    }

    public boolean makeResult(DBExecuteTranInterface dbTran, Map<String, String> reqMap, String className, String reguDesc) {
        boolean bRet = false;
        if (BasicStringUtil.isNotNullString(className)) {
            Object[] methodArgs = { dbTran, reqMap, reguDesc };
            bRet = BasicInterfaceUtil.RunMethodReturnBoolean(className, "makeResult", methodArgs);
        } else {
            String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
            resultDesc = (new StringBuilder()).append(reqMap.get("ARCHIVE_OTHER_DESC")).append(resultDesc).toString();
            if (BasicStringUtil.isNotNullString(resultDesc)) {
                reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
                bRet = true;
            }
        }
        return bRet;
    }

    public boolean GetArchiveCode(DBExecuteTranInterface dbTran, Map<String, String> reqMap) {
        boolean bRet = true;
        String quanZongHao = systemConfigMgr.getConfigString("BRANCH_VOLUMN");
        reqMap.put("BRANCH_VOLUMN", quanZongHao);
        String selectSql = "SELECT AJ_TYPE,AJ_YEAR,AJ_DESC FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'";
        Map newMap = dbTran.getSelectSQLFieldMap(selectSql);
        reqMap.put("AJ_TYPE", (String)newMap.get("AJ_TYPE"));
        reqMap.put("AJ_YEAR", (String)newMap.get("AJ_YEAR"));
        reqMap.put("AJ_DESC", (String)newMap.get("AJ_DESC"));
        String ajBranch = dbTran.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'");
        reqMap.put("AJ_BRANCH", ajBranch);
        String ajSaveTime = dbTran.getFirstSQLFieldValue("SELECT NAME FROM CNF_DOC_SAVETIME WHERE CODE =(SELECT AJ_SAVETIME FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "')");
        reqMap.put("AJ_SAVETIME", ajSaveTime);
        String FirstName = dbTran.getFirstSQLFieldValue("SELECT SHORTHAND FROM BASIC_DOC_INFO WHERE CODE =(SELECT PARENT_ID FROM BASIC_DOC_INFO WHERE CODE =(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'))");
        if (BasicStringUtil.isNotNullString(FirstName)) {
            System.out.println("name:" + FirstName);
            reqMap.put("FIRST_NAME", FirstName);
        }
        String SecondName = dbTran.getFirstSQLFieldValue("SELECT SHORTHAND FROM BASIC_DOC_INFO WHERE CODE =(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "')");
        if (BasicStringUtil.isNotNullString(SecondName)) {
            System.out.println("name:" + SecondName);
            reqMap.put("SECOND_NAME", SecondName);
        }
        return bRet;
    }
}
