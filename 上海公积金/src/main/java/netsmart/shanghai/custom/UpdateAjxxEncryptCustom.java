package netsmart.shanghai.custom;

import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class UpdateAjxxEncryptCustom implements customBasicSqlRunInterface {
    private Logger logger = Logger.getLogger(UpdateAjxxEncryptCustom.class.getName());


    public int sqlExecute(RSMemoryMgr rsmgr, String custDesc) {
        logger.info("开始案卷信息字段数据加密更新...");

        String ajCode = rsmgr.getRowChangeSqlParseValue("new", "AJ_CODE");
        String FIELD07 = rsmgr.getRowChangeSqlParseValue("new", "FIELD07");
        String FIELD08 = rsmgr.getRowChangeSqlParseValue("new", "FIELD08");
        String FIELD10 = rsmgr.getRowChangeSqlParseValue("new", "FIELD10");

    /*    String key = systemConfigMgr.getConfigString("sign.key");
        if (BasicStringUtil.isNotNullString(key)) {
            key = key.toUpperCase();
            if (BasicStringUtil.isNotNullString(FIELD07)) {
                if (BasicStringUtil.isNullString(rsmgr.dbExecTran.getFirstSQLFieldValue("SELECT CFALGORITHMSDECRYPT(FIELD07, 514, '" + key + "') FIELD07 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' AND ENCRYPT_FLAG=1"))) {
                    rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD07=CFALGORITHMSENCRYPT(FIELD07,514,'" + key + "') WHERE AJ_CODE='" + ajCode + "'");
                }
            }

            if (BasicStringUtil.isNotNullString(FIELD08)) {
                if (BasicStringUtil.isNullString(rsmgr.dbExecTran.getFirstSQLFieldValue("SELECT CFALGORITHMSDECRYPT(FIELD08, 514, '" + key + "') FIELD08 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' AND ENCRYPT_FLAG=1"))) {
                    rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD08=CFALGORITHMSENCRYPT(FIELD08,514,'" + key + "') WHERE AJ_CODE='" + ajCode + "'");
                }
            }
            if (BasicStringUtil.isNotNullString(FIELD10)) {
                if (BasicStringUtil.isNullString(rsmgr.dbExecTran.getFirstSQLFieldValue("SELECT CFALGORITHMSDECRYPT(FIELD10, 514, '" + key + "') FIELD10 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "' AND ENCRYPT_FLAG=1"))) {
                    rsmgr.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD10=CFALGORITHMSENCRYPT(FIELD10,514,'" + key + "') WHERE AJ_CODE='" + ajCode + "'");
                }
            }
        } else {
            logger.error("配置文件未配置字段加密密钥！");
        }
*/
        return 1;
    }
}
