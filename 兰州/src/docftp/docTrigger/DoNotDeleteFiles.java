package docftp.docTrigger;

import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import org.apache.log4j.Logger;
public class DoNotDeleteFiles implements CustomFileTriggerInterface {
    private final Logger log = Logger.getLogger(DoNotDeleteFiles.class.getName());

    public static void main(String[] args) {
        BasicJsonUtil.getMapFromJson()
    }
    public boolean fileTriggerExecute(FileTriggerField field) {
        String user = field.env.getParameter("user");//libo 登录用户名
        String usercode = field.env.getParameter("usercode");//libo 登录用户名
//        String userCode = field.env.getUserCode();


        if (BasicStringUtil.isNullString(user)) {
            user = usercode;
        }

        log.info("user = " + user);
        log.info("usercode = " + usercode);

        if (field.dbExecTran.isNotExistsData("select * from groups_users where GROUP_ID=0 AND USER_ID=(select id from users where name='" + user + "')")) {
            log.error("该用户无删除档案文件权限!");
            field.actionMessage("该用户无删除档案文件权限!");
            return false;
        }
        return true;
    }


}
