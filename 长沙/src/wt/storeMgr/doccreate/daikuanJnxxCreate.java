package wt.storeMgr.doccreate;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import storeMgr.doccreate.docAjxxJnxxCreateField;
import storeMgr.doccreate.docJnxxCreateInterface;

public class daikuanJnxxCreate implements docJnxxCreateInterface {
    public boolean paramExecute(docAjxxJnxxCreateField field) {
        boolean bRet = true;
        cnfDBExecuteTranMgr huaxinDbTran = new cnfDBExecuteTranMgr("storeMgr.doccreate.daikuanJnxx.daikuanJnxxErshoufang", "huaxin");
        String instanceId = (String)field.reqMap.get("FIELD01");
        String strSql = "SELECT LOANTYPE FROM WORKFLOW.ARCH_DETAIL WHERE INSTANCEID='" + instanceId + "'";
        String houseType = huaxinDbTran.getFirstSQLFieldValue(strSql);
        if (BasicStringUtil.isNullString(houseType)) {
            String nowField01 = DBExecuteMgr.getFirstSQLFieldValue("select now_field01 from loan_main_ajxx where aj_type ='111' and field01='" + instanceId + "'");
            if (BasicStringUtil.isNotNullString(nowField01)) {
                String selSql = "SELECT LOANTYPE FROM WORKFLOW.ARCH_DETAIL WHERE INSTANCEID='" + nowField01 + "'";
                houseType = huaxinDbTran.getFirstSQLFieldValue(selSql);
            }
        }
        String customDesc = (String)field.jnxxMap.get("CUSTOM_DESC");
        if (BasicStringUtil.isNotNullString(houseType)) {
            if (customDesc.equals(houseType)) {
                bRet = true;
            } else {
                bRet = false;
            }
        } else {
            bRet = true;
        }
        return bRet;
    }
}
