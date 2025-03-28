package makeArchive;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.databaseIDMgr;

import java.util.Map;


public class makeJianHaoResult implements makeArchiveInterface {

    @Override
    public boolean makeResult(DBExecuteTranInterface dbTran, Map reqMap, String reguDesc, String classDesc) {
        boolean bRet = false;

        System.out.println("reguDesc:" + reguDesc);
        String jh = dbTran.getFirstSQLFieldValue("SELECT FIELD29 FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + reqMap.get("AJ_CODE") + "'");

        if (BasicStringUtil.isNullString(jh)) {
            String ajyear = (String) reqMap.get("AJ_YEAR");
            String ajBranch = dbTran.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + reqMap.get("AJ_CODE") + "'");
            String ajType= (String) reqMap.get("AJ_TYPE");

            if (BasicStringUtil.isNotNullString(ajyear, ajBranch)) {
                String tableName = "LOAN_MAIN_AJXX";
                String fieldDbName = "FIELD29";
                String fieldType = "alaways";
                String strOtherDesc = ajyear + "-" + ajBranch+"-"+ajType ;

                String field29 = databaseIDMgr.getFieldNextValue(dbTran, tableName, fieldDbName, fieldType, strOtherDesc);
                String field29New = BasicStringUtil.fillLeftString(field29, 5, "0");
                System.out.println("JIANHAO:" + field29New);

                if (BasicStringUtil.isNotNullString(field29New)) {
                    reqMap.put("JIANHAO", field29New);

                    String updSql = "UPDATE LOAN_MAIN_AJXX SET FIELD29='{:JIANHAO}' WHERE AJ_CODE='{:AJ_CODE}'";
                    String parseString = BasicParamString.getParseString(updSql, reqMap);

                    if (dbTran.ExecuteUpdateOnlyoneSQL(parseString)) {

                        String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
                        System.out.println("resultDesc:" + resultDesc);

                        resultDesc = reqMap.get("ARCHIVE_OTHER_DESC") + resultDesc;

                        if (BasicStringUtil.isNotNullString(resultDesc)) {
                            reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
                            bRet = true;
                        }
                    }
                }
            }
        } else {
            reqMap.put("JIANHAO", jh);
            String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
            System.out.println("resultDesc:" + resultDesc);

            resultDesc = reqMap.get("ARCHIVE_OTHER_DESC") + resultDesc;

            if (BasicStringUtil.isNotNullString(resultDesc)) {
                reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
                bRet = true;
            }
        }
        return bRet;
    }
}
