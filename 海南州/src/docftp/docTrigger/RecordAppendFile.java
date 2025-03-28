package docftp.docTrigger;

import basic.BasicDateUtil;
import database.databaseIDMgr;
import org.apache.log4j.Logger;

public class RecordAppendFile implements CustomFileTriggerInterface {

    public boolean fileTriggerExecute(FileTriggerField field) {
        final Logger log = Logger.getLogger(RecordAppendFile.class.getName());
        extracted(field, "上传文件", log);
        return true;
    }

    public static void extracted(FileTriggerField field, String desc, Logger log) {
        log.info("----记录档案操作日志---" + desc);
        String ajCode = field.env.getDocId();
        String jnxxNo = field.env.getDocNo();
        log.info("ajCode = " + ajCode);
        log.info("jnxxNo = " + jnxxNo);
        if (!"900000".equals(jnxxNo)) {
            String jnxxTitle = field.dbExecTran.getFirstSQLFieldValue("select jnxx_title from loan_main_jnxx where jnxx_no ='" + jnxxNo + "'");
            String date = BasicDateUtil.getCurrentDateString();
            String user = field.env.getParameter("user");//libo 登录用户名
            String userCode = field.env.getUserCode();
            userCode = field.dbExecTran.getFirstSQLFieldValue("select USERNAME from users where name='" + userCode + "'");
            log.info("ajCode = " + ajCode);
            log.info("jnxxNo = " + jnxxNo);
            log.info("jnxxTitle = " + jnxxTitle);
            log.info("date = " + date);
            log.info("user = " + user);
            log.info("userCode = " + userCode);

            if ("提交".equals(desc)) {
                jnxxTitle = " ";
            }
            String id = databaseIDMgr.getFieldNextValue(field.dbExecTran, "LOAN_MAIN_LOG", "ID", "always", "ID");
            field.dbExecTran.ExecuteUpdateSQL("INSERT INTO LOAN_MAIN_LOG (ID,AJ_CODE,JNXX_NO,OPER_USER,OPER_TYPE)VALUES('" + id + "','" + ajCode + "','" + jnxxTitle + "','" + userCode + "','" + desc + "')");

        } else {
            log.info("该目录为四性检测报告不需要记录目录修改数据");
        }
    }
}
