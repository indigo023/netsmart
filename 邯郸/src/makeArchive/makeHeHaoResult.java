package makeArchive;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.databaseIDMgr;

import java.util.Map;


public class makeHeHaoResult implements makeArchiveInterface {

    @Override
    public boolean makeResult(DBExecuteTranInterface dbTran, Map reqMap, String reguDesc, String classDesc) {
        boolean bRet = false;

        System.out.println("reguDesc:" + reguDesc);

        String hehao = dbTran.getFirstSQLFieldValue("SELECT HEHAO FROM DOC_BOX_WKBL WHERE BOX_ID=(SELECT BOX_WKBL FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "')");

        if (BasicStringUtil.isNullString(hehao)){
            String ajyear = (String) reqMap.get("AJ_YEAR");
            String ajBranch = dbTran.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + reqMap.get("AJ_CODE") + "'");
            String ajType= (String) reqMap.get("AJ_TYPE");

            if (BasicStringUtil.isNotNullString(ajyear, ajBranch)) {
                String tableName = "DOC_BOX_WKBL";
                String fieldDbName = "HEHAO";
                String fieldType = "alaways";
                String strOtherDesc = ajyear + "-" + ajBranch+"-"+ ajType;

                String heHaostr = databaseIDMgr.getFieldNextValue(dbTran, tableName, fieldDbName, fieldType, strOtherDesc);
                String heHaoNew = BasicStringUtil.fillLeftString(heHaostr, 4, "0");
                System.out.println("heHaoNew:" + heHaoNew);

                if (BasicStringUtil.isNotNullString(heHaoNew)) {
                    reqMap.put("HEHAO", heHaoNew);

                    String updSql = "UPDATE DOC_BOX_WKBL SET HEHAO='{:HEHAO}' WHERE BOX_ID =(SELECT BOX_WKBL FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '{:AJ_CODE}')";
                    String parseString = BasicParamString.getParseString(updSql, reqMap);

                    if(dbTran.ExecuteUpdateOnlyoneSQL(parseString)){
                        String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
                        System.out.println("resultDesc:" + resultDesc);

                        resultDesc = reqMap.get("ARCHIVE_OTHER_DESC") + resultDesc;

                        if (BasicStringUtil.isNotNullString(resultDesc)) {
                            reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
                            bRet = true;
                        }
                    }else {
                        System.out.println("盒号生成失败");
                    }
                }
            }
        }else {
            reqMap.put("HEHAO", hehao);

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
