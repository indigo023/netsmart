package docftp.docTrigger;

import database.DBExecuteTranMgr;

import java.util.Map;

public class TakeAwayFileDesc implements CustomFileTriggerInterface{
    @Override
    public boolean fileTriggerExecute(FileTriggerField fileTriggerField) {
        DBExecuteTranMgr dbExecTran = fileTriggerField.dbExecTran;
        System.out.println("---进入取走权证控件后触发器---");
        String ajCode = fileTriggerField.env.docId;
        System.out.println("----ajCode:----"+ajCode);
        Map jnxxMap = dbExecTran.getSelectSQLFieldMap("SELECT * FROM  WHERE AJ_CODE = '" + ajCode + "' AND JNXX_TITLE = '客户取走权证'");
        if (jnxxMap.size()==0){
            return true;
        }
        //Map map = (Map) jnxxMap.get("1");
        String jnxxNo = (String) jnxxMap.get("JNXX_NO");
        System.out.println("111");
        Map fileMap = dbExecTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '"+ajCode+"' AND JNXX_NO = '" + jnxxNo + "'");
        if (fileMap.size()==0){
            return true;
        }else {
            System.out.println("222");
            //通过个贷档案去查询的
            Map ajxxMap = dbExecTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'");
            Map map2 = ajxxMap;
            String HTH = (String) map2.get("FIELD08");

//            Map infoMap = dbExecTran.ExecuteSelectAllSQL("SELECT * FROM BASIC_DOC_INFO WHERE NAME = '权证档案'");
//            Map map1= (Map) infoMap.get("1");
//            String ajType= (String) map1.get("CODE");

//            Map map3 = dbExecTran.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_AJXX WHERE  AJ_TYPE = '" + ajType + "' AND FIELD04 = '" + HTH + "'");
            Map map3 = dbExecTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE FIELD04 = '" + HTH + "'");
            Map map4 = map3;
            if (map4.get("FLAG").equals("300")){
                return true;
            }

//            String sql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '300' WHERE AJ_TYPE = '"+ajType+"' AND FIELD04 = '"+HTH+"'";
            String sql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '300' WHERE FIELD04 = '"+HTH+"'";
            if (dbExecTran.ExecuteUpdateOnlyoneSQL(sql)){
                System.out.println("权证档案下架成功！");
                String ajCode1 = (String) map4.get("AJ_CODE");
                String field01 = (String) map4.get("FIELD01");
                String field02 = (String) map4.get("FIELD02");
                String field03 = (String) map4.get("FIELD03");
                String field04 = (String) map4.get("FIELD04");
                String field05 = (String) map4.get("FIELD05");
                String field06 = (String) map4.get("FIELD06");
                String field07 = (String) map4.get("FIELD07");
                String field08 = (String) map4.get("FIELD08");
                String field09 = (String) map4.get("FIELD09");
                String field10 = (String) map4.get("FIELD10");
                String field11 = (String) map4.get("FIELD11");
                String SQL = "INSERT INTO SUPPLEMENT_WARRANT (AJ_CODE,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11) VALUES ('"+
                        ajCode1+"','"+field01+"','"+field02+"','"+field03+"','"+field04+"','"+field05+"','"+field06+"','"+field07+"','"+field08+"','"+field09+"','"+field10+"','"+field11+"')";
                if (dbExecTran.ExecuteUpdateOnlyoneSQL(SQL)){
                    System.out.println("添加权证信息成功！！");
                }else {
                    System.out.println("添加权证信息失败，sql："+SQL);
                }
            }else {
                System.out.println("权证档案下架失败，sql："+sql);
            }
        }

        return true;
    }
}
