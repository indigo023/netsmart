package util;

import basic.BasicInterfaceUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class GetArchiveCodeUtil {

    public GetArchiveCodeUtil() {
    }

    public boolean getArchiveOtherDesc(DBExecuteTranInterface dbTran, Map reqMap) {
        boolean bRet = false;
        bRet = GetArchiveCode(dbTran, reqMap);

        String getReguSql = "SELECT ITEM_ORDER,REGU_DESC,REGU_CLASS FROM ARCHIVE_REGULATION WHERE AJ_TYPE='{:AJ_TYPE}' AND REGU_TYPE=0 ORDER BY ITEM_ORDER ASC ";

        String reguDesc = null;
        String reguClass = null;
        String classDesc = null;
        Map tmpMap = null;

        reqMap.put("ARCHIVE_OTHER_DESC", "");


        Map reguMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(getReguSql, reqMap));
        if (reguMap.size()>1) {

            for (int iNum = 1; iNum < reguMap.size(); iNum++) {
                tmpMap = (Map) reguMap.get(String.valueOf(iNum));

                reguDesc = (String) tmpMap.get("REGU_DESC");
                reguClass = (String) tmpMap.get("REGU_CLASS");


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

    /**
     * @param dbTran    数据库
     * @param reqMap    取值map值
     * @param className 类名
     * @param reguDesc  档号规则
     * @return
     */
    public boolean makeResult(DBExecuteTranInterface dbTran, Map reqMap, String className, String reguDesc) {
        boolean bRet = false;

        if (BasicStringUtil.isNotNullString(className)) {
            //如果REGU_CLASS不是空的，那么调用自定义方法
            Object methodArgs[] = {dbTran, reqMap, reguDesc};
            bRet = BasicInterfaceUtil.RunMethodReturnBoolean(className, "makeResult", methodArgs);
        } else {
            //如果REGU_CLASS是空的，那么直接得到reguDesc，拼接到"ARCHIVE_OTHER_DESC"后面
            String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
            resultDesc = reqMap.get("ARCHIVE_OTHER_DESC") + resultDesc;

            if (BasicStringUtil.isNotNullString(resultDesc)) {
                reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
                bRet = true;
            }
        }
        return bRet;
    }

    //获取档号参数值
    public boolean GetArchiveCode(DBExecuteTranInterface dbTran, Map reqMap) {
        boolean bRet = true;
        //获取机构全宗号
        String quanZongHao = systemConfigMgr.getConfigString("BRANCH_VOLUMN");
        reqMap.put("BRANCH_VOLUMN", quanZongHao);//全宗号

        String selectSql = "SELECT AJ_TYPE,AJ_YEAR,AJ_DESC FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'";
        Map newMap = dbTran.getSelectSQLFieldMap(selectSql);
        reqMap.put("AJ_TYPE", newMap.get("AJ_TYPE"));//案卷类型
        reqMap.put("AJ_YEAR", newMap.get("AJ_YEAR"));//案卷年度
        reqMap.put("AJ_DESC", newMap.get("AJ_DESC"));//案卷备注

        String ajBranch = dbTran.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'");
        reqMap.put("AJ_BRANCH", ajBranch);//案卷机构

        String ajSaveTime = dbTran.getFirstSQLFieldValue("SELECT NAME FROM CNF_DOC_SAVETIME WHERE CODE =(SELECT AJ_SAVETIME FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "')");
        reqMap.put("AJ_SAVETIME", ajSaveTime);//保管期限


        String FirstName = dbTran.getFirstSQLFieldValue("SELECT SHORTHAND FROM BASIC_DOC_INFO WHERE CODE =(SELECT PARENT_ID FROM BASIC_DOC_INFO WHERE CODE =(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "'))");
        if (BasicStringUtil.isNotNullString(FirstName)) {
            System.out.println("name:" + FirstName);
            reqMap.put("FIRST_NAME", FirstName);//一级分类
        }

        String SecondName = dbTran.getFirstSQLFieldValue("SELECT SHORTHAND FROM BASIC_DOC_INFO WHERE CODE =(SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + reqMap.get("AJ_CODE") + "')");
        if (BasicStringUtil.isNotNullString(SecondName)) {
            System.out.println("name:" + SecondName);
            reqMap.put("SECOND_NAME", SecondName);//二级分类
        }
        return bRet;
    }
}
