package netsmart.shanghai.custom;

import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class InsertAjxxEncryptCustom implements customBasicSqlRunInterface {
    private Logger logger = Logger.getLogger(InsertAjxxEncryptCustom.class.getName());

    public int sqlExecute(RSMemoryMgr rsmgr, String custDesc) {
        logger.info("开始案卷信息字段数据初始加密...");

        String ajCode = rsmgr.getRowChangeSqlParseValue("new", "AJ_CODE");
        /*String key = systemConfigMgr.getConfigString("sign.key");
        if (BasicStringUtil.isNotNullString(key)) {
            key = key.toUpperCase();
            rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD07=CFALGORITHMSENCRYPT(FIELD07,514,'" + key + "'),FIELD08=CFALGORITHMSENCRYPT(FIELD08,514,'" + key + "'), FIELD10=CFALGORITHMSENCRYPT(FIELD10,514,'" + key + "'),ENCRYPT_FLAG=1 WHERE AJ_CODE='" + ajCode + "' AND ENCRYPT_FLAG=0");
        } else {
            logger.error("配置文件未配置字段加密密钥！");
        }*/


        return 1;
    }
}
