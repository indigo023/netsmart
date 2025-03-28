package Trigger;

import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;

import java.util.Map;

public class UpdateFlagTriggerOperator implements CustomFileTriggerInterface {

    @Override
    public boolean fileTriggerExecute(FileTriggerField paramFileTriggerField) {

        boolean Rebet = false;

        System.out.println("TestTriggerOperator cmdString:" + paramFileTriggerField.env.cmdString);

        System.out.println("TestTriggerOperator fileOperType:" + paramFileTriggerField.fileOperType);
        System.out.println("TestTriggerOperator fileoperTime:" + paramFileTriggerField.fileoperTime);

        System.out.println("TestTriggerOperator docId:" + paramFileTriggerField.env.docId);
        System.out.println("TestTriggerOperator docId:" + paramFileTriggerField.env.docNo);
        System.out.println("TestTriggerOperator pageNo:" + paramFileTriggerField.env.pageNo);

        System.out.println("TestTriggerOperator batchFilePath:" + paramFileTriggerField.batchFilePath);
        System.out.println("TestTriggerOperator scanFilePath:" + paramFileTriggerField.scanFilePath);

        String ajCode = paramFileTriggerField.env.docId;
        if (updatebusinessCodeFLag(ajCode)) {
            Rebet = true;
        }

        return Rebet;
    }

    public boolean updatebusinessCodeFLag(String ajCode) {
        boolean Rebet = false;
        //连接数据库
        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr(UpdateFlagTriggerOperator.class.getName());
        //连接配置数据库
        cnfDBExecuteTranMgr sourceDbTran = new cnfDBExecuteTranMgr("Trigger.UpdateFlagTriggerOperator", "ntgjj");
        System.out.println("sourceDbTran = " + sourceDbTran);

        String selectSql = "SELECT AJ_FILE,FIELD01,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'";
        Map sqlFieldMap = dbExecuteTranMgr.getSelectSQLFieldMap(selectSql);
        String ajTypeStr = (String) sqlFieldMap.get("AJ_TYPE");


        String field01 = (String) sqlFieldMap.get("FIELD01");
        System.out.println("field01 = " + field01);

        int ajType = Integer.valueOf(ajTypeStr);
        String BusinessSql = "SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=" + ajType;
        Map BusinessMap = dbExecuteTranMgr.getSelectSQLFieldMap(BusinessSql);
        String BusinessCode = (String) BusinessMap.get("BUSINESS_CODE");
        System.out.println("BusinessCode = " + BusinessCode);

        String updateSql = "UPDATE V_VIEW_BUSINESS SET FLAG='1' WHERE  FIELD01='" + field01 + "'AND BUSINESS_CODE='" + BusinessCode + "'";
        System.out.println("updateSql :" + updateSql);
        Rebet = sourceDbTran.ExecuteUpdateOnlyoneSQL(updateSql);
        //System.out.println("受影响的行数= " + i);
        //Rebet=i>0?true:false;


        return Rebet;

    }
}