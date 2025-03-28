package netsmart.shanghai.docTrigger;

import basic.BasicDateUtil;
import database.databaseIDMgr;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;
import org.apache.log4j.Logger;

public class recordJnxx implements CustomFileTriggerInterface {
    private final Logger log = Logger.getLogger(recordJnxx.class.getName());

    public boolean fileTriggerExecute(FileTriggerField field) {
        log.info("----文件修改成功，开始记录目录修改数据---");
        String ajCode = field.env.getDocId();
        String jnxxNo = field.env.getDocNo();
        log.info("ajCode = " + ajCode);
        log.info("jnxxNo = " + jnxxNo);
        if (!"900000".equals(jnxxNo)) {
            String jnxxTitle = field.dbExecTran.getFirstSQLFieldValue("select jnxx_title from loan_main_jnxx where jnxx_no ='" + jnxxNo + "'");
            String date = BasicDateUtil.getCurrentDateString();
            String boxId = field.dbExecTran.getFirstSQLFieldValue("select BOX_WKBL from loan_main_ajxx where aj_code ='" + ajCode + "'");
            String user = field.env.getParameter("user");//libo 登录用户名
            String userCode = field.env.getUserCode();

            log.info("ajCode = " + ajCode);
            log.info("jnxxNo = " + jnxxNo);
            log.info("jnxxTitle = " + jnxxTitle);
            log.info("date = " + date);
            log.info("user = " + user);
            log.info("userCode = " + userCode);

            String id = databaseIDMgr.getFieldNextValue(field.dbExecTran, "BKB_PDF", "ID", "always", "ID");
            field.dbExecTran.ExecuteUpdateSQL("insert into BKB_PDF (ID,CODE,JNXX_TITLE,AJ_SCANMAN,AJ_SCANDATE,BOX_ID)values('" + id + "','" + ajCode + "','" + jnxxTitle + "','" + user + "','" + date + "','" + boxId + "')");

        } else {
            log.info("该目录为四性检测报告不需要记录目录修改数据");
        }

        return true;
    }
}
