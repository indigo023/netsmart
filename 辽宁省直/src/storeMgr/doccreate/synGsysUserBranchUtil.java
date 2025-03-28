package storeMgr.doccreate;

import basic.BasicClass;
import basic.BasicHmacMd5;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import org.apache.log4j.Logger;

public class synGsysUserBranchUtil extends BasicClass {
    public static Logger logger = Logger.getLogger(synGsysUserBranchUtil.class);

    private DBExecuteTranMgr dbTran = new DBExecuteTranMgr("synGsysUserBranchUtil");

    public boolean isExistUser(String name) {
        return this.dbTran.isExistsData("SELECT * FROM USERS WHERE NAME='" + name + "'");
    }

    public boolean insertUser(String userName, String ajScanbranch) {
        boolean bRet = false;
        String sequenceId = databaseIDMgr.getSequence((DBExecuteTranInterface) this.dbTran, "S_USERS");
        logger.info("sequenceId:" + sequenceId);
        if (BasicStringUtil.isNotNullString(userName)) {
            String name = userName;
            if (!isExistUser(name)) {
                logger.info("name1:" + name);
                String passWordStr = "";
                DbFieldSqlUtil sqlUtilObj = new DbFieldSqlUtil("USERS", "ID");
                try {
                    passWordStr = BasicHmacMd5.HMAC_MD5(name, "888888");
                    logger.info("passWordStr:" + passWordStr);
                } catch (Exception localException) {
                    localException.printStackTrace();
                }
                sqlUtilObj.addInsertField(new DbField("ID", sequenceId, "NUMBER"));
                sqlUtilObj.addInsertField(new DbField("NAME", name));
                sqlUtilObj.addInsertField(new DbField("USERNAME", name));
                sqlUtilObj.addInsertField(new DbField("BRANCH_CODE", ajScanbranch));
                sqlUtilObj.addInsertField(new DbField("PASSWORD", passWordStr));
                sqlUtilObj.addInsertField(new DbField("MEMO", "SYNC"));
                logger.info("sqlUtilObj.getInsertSql():" + sqlUtilObj.getInsertSql());
                if (this.dbTran.ExecuteUpdateOnlyoneSQL(sqlUtilObj.getInsertSql())) {
                    bRet = true;
                } else {
                    actionMessage("插入用户信息失败");
                }
            } else {
                logger.info("name2:" + name);
                bRet = true;
            }
        } else {
            actionMessage("用户代码user[" + userName + "]为空!");
            logger.error("用户代码user[" + userName + "]为空!");
        }
        return bRet;
    }

    public String getClassName() {
        return "storeMgr.doccreate.synGsysUserBranchUtil";
    }
}
