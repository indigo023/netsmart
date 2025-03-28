import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;

public class NongKenDeleteFileBeforeOperator implements CustomFileTriggerInterface {
    public boolean fileTriggerExecute(FileTriggerField fileTrriger) {
        DBExecuteTranMgr tranMgr = fileTrriger.dbExecTran;
        String ajCode = fileTrriger.env.docId;
        String jnxxNo = fileTrriger.env.docNo;
        int pageNo = fileTrriger.env.pageNo;
        String userCode = fileTrriger.env.getUserCode();
        System.out.println("------------------userCode:" + userCode);

        String gdTime = tranMgr.getFirstSQLFieldValue("select time from DELETE_FILE_TIME_CONTROL where ywlx='GD'");
        String gjTqTime = tranMgr.getFirstSQLFieldValue("select time from DELETE_FILE_TIME_CONTROL where ywlx='QT'");

        String userGroup = tranMgr.getFirstSQLFieldValue("select user_id from groups_users where group_id=0 and user_id =(select id from users where name ='" + userCode + "') ");
        if (BasicStringUtil.isNotNullString(userGroup)) {
            System.out.println("该操作人员userCode：" + userCode + ";拥有库房修改档案岗的权限，可以改动档案图片。");
            return true;
        }
        String ownstring = tranMgr.getFirstSQLFieldValue("select ownstring from basic_doc_info where code = (select aj_type from loan_main_ajxx where aj_code ='" + ajCode + "')");
        System.out.println("---------------------ownstring:" + ownstring);
        boolean retFlag = true;
        if (BasicStringUtil.isNotNullString(ownstring)) {
            if (ownstring.startsWith("9-12-") || ownstring.startsWith("9-14-")|| ownstring.startsWith("9-1082-")) {
                if (tranMgr.isExistsData("select aj_code from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no='" + jnxxNo + "' and page_no='" + pageNo + "' and sysdate-create_time>"+gjTqTime+"/1440")) {
                    fileTrriger.actionMessage("该业务不为贷款业务，"+gjTqTime+"分钟后不允许删除任何要件！");
                    retFlag = false;
                }
            }
            if (ownstring.startsWith("9-13-")) {
                if (tranMgr.isExistsData("select aj_code from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no='" + jnxxNo + "' and page_no='" + pageNo + "' and sysdate-create_time>"+gdTime+"/1440")) {
                    fileTrriger.actionMessage("该业务为贷款业务，"+gdTime+"分钟后不允许删除任何要件！");
                    retFlag = false;
                }

            }
            System.out.println("走完了--------------------");
        }
        return retFlag;
    }
}
