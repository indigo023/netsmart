package netsmart.shanghai.docTrigger;

import basic.BasicStringUtil;
import docftp.docTrigger.CustomFileTriggerInterface;
import docftp.docTrigger.FileTriggerField;
import netsmart.shanghai.etl.AutoSxjcEtl;
import org.apache.log4j.Logger;

public class sxjcAfterCommit implements CustomFileTriggerInterface {
    private final Logger log = Logger.getLogger(sxjcAfterCommit.class.getName());

    public boolean fileTriggerExecute(FileTriggerField field) {
        log.info("----录入提交后自动四性检测---");
        String ajCode = field.env.getDocId();
        String sxjc = AutoSxjcEtl.checkAjxxData(ajCode);
        if (BasicStringUtil.isNotNullString(sxjc)) {
            String SOURCE_CHECK_FLAG = field.dbExecTran.getFirstSQLFieldValue("SELECT SOURCE_CHECK_FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            if ("10".equals(SOURCE_CHECK_FLAG)) {
                field.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='1' WHERE AJBH ='" + ajCode + "'");
            } else if ("20".equals(SOURCE_CHECK_FLAG)) {
                log.error("该笔档案四性检测未通过，档案编号： " + ajCode);
                field.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='2' WHERE YWLSH ='" + ajCode + "'");
            }
        } else {
            log.error("档案" + ajCode + "四性检测请求异常！返回结果：   " + sxjc);
        }
        return true;
    }
}
