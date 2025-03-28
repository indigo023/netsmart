package netsmart.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class CheckAndUpdateTpajxxData implements EtlCustomRunInterface {
    final Logger logger = Logger.getLogger(SyncDataEtl.class.getName());
    final DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(SyncDataEtl.class.getName());

    @Override
    public int etlRun(EtlField field) {


//        checkFileNum(field);
        checkAjxxFileNum();
        return 1;
    }

    private void checkFileNum(EtlField field) {
        logger.info("核对中间表文件数量");

        String selSql = "SELECT DISTINCT FIELD01,FIELD06 FROM MLAJXX WHERE FLAG=1 ORDER BY FIELD01";

        if (BasicStringUtil.isNotNullString(field.etlRunDesc)) {
            selSql = "SELECT DISTINCT FIELD01,FIELD06 FROM MLAJXX WHERE FLAG=1 AND FIELD01='" + field.etlRunDesc + "' ORDER BY FIELD01";
        }

        logger.info("selSql:" + selSql);

        String field01 = "";
        String tpNumber = "";
        Map<String, String> ajMap = new HashMap<>();
        String aj_file = "";
        BasicLoadDbFileUtil fileUtil = new BasicLoadDbFileUtil(dbExecute, SyncDataEtl.class.getName());
        if (fileUtil.loadDbData(selSql, 1000)) {
            Map fieldMap = null;
            while (fileUtil.hasNext()) {
                fieldMap = fileUtil.next();
                if (fieldMap != null) {
                    logger.info("fieldMap:" + fieldMap);

                    field01 = String.valueOf(fieldMap.get("FIELD06"));
                    ajMap = dbExecute.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_FILE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'");
                    logger.info("ajMap: " + ajMap);

                    if (ajMap != null && !ajMap.isEmpty()) {
                        aj_file = String.valueOf(ajMap.get("AJ_FILE"));
                        tpNumber = dbExecute.getFirstSQLFieldValue("select COUNT(1) from tpajxx WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + fieldMap.get("FIELD01") + "')");
                        if (!(aj_file.equals(tpNumber))) {
                            System.out.println("文件迁移不全，档案系统迁移数量：" + aj_file + "，中间表文件数量: " + tpNumber + ", 目录表更新数量： " + dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=0 WHERE FIELD01='" + fieldMap.get("FIELD01") + "'"));
                            System.out.println("文件迁移不全，档案系统迁移数量：" + aj_file + "，中间表文件数量: " + tpNumber + ", 文件表更新数量： " + dbExecute.ExecuteUpdateSQL("update  tpajxx set  flag='0' WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + fieldMap.get("FIELD01") + "')"));

                        }
                    } else {
                        System.out.println("档案未迁移，目录表更新数量： " + dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=0 WHERE FIELD01='" + fieldMap.get("FIELD01") + "'"));
                        System.out.println("档案未迁移，文件表更新数量： " + dbExecute.ExecuteUpdateSQL("update  tpajxx set  flag='0' WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + fieldMap.get("FIELD01") + "')"));
                    }

                }
            }
        }
    }

    private void checkAjxxFileNum() {
        logger.info("核对档案文件数量");

        String selSql = "SELECT SZ_FIELD01,AJ_FILE,AJ_CODE,FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='4020' AND SZ_FIELD01 IS NOT NULL ORDER BY AJ_CODE";

        logger.info("selSql:" + selSql);

        String field01 = "";
        Map<String, String> ajMap = new HashMap<>();
        String aj_file = "";
        BasicLoadDbFileUtil fileUtil = new BasicLoadDbFileUtil(dbExecute, SyncDataEtl.class.getName());
        if (fileUtil.loadDbData(selSql, 1000)) {
            Map fieldMap = null;
            while (fileUtil.hasNext()) {
                fieldMap = fileUtil.next();
                if (fieldMap != null) {
                    logger.info("fieldMap:" + fieldMap);
                    field01 = String.valueOf(fieldMap.get("SZ_FIELD01"));
                    ajMap = dbExecute.getSelectSQLFieldMap("SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + field01 + "'");
                    logger.info("MlMap: " + ajMap);
                    if (ajMap != null && !ajMap.isEmpty()) {
                        String tpNum = dbExecute.getFirstSQLFieldValue("select COUNT(1) from tpajxx WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + field01 + "')");
                        aj_file = String.valueOf(fieldMap.get("AJ_FILE"));
                        if (!(aj_file.equals(tpNum))) {
                            System.out.println("文件迁移不全，档案系统迁移数量：" + aj_file + "，中间表文件数量: " + tpNum + ", 目录表更新数量： " + dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=0 WHERE FIELD01='" + field01 + "'"));
                            System.out.println("文件迁移不全，档案系统迁移数量：" + aj_file + "，中间表文件数量: " + tpNum + ", 文件表更新数量： " + dbExecute.ExecuteUpdateSQL("update  tpajxx set  flag='0' WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + field01 + "')"));

                        }
                    } else {
                        System.out.println("档案未迁移，目录表更新数量： " + dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=0 WHERE FIELD01='" + field01 + "'"));
                        System.out.println("档案未迁移，文件表更新数量： " + dbExecute.ExecuteUpdateSQL("update  tpajxx set  flag='0' WHERE FIELD01 in(SELECT FIELD04 FROM MLAJXX WHERE FIELD01='" + field01 + "')"));
                    }

                }
            }
        }
    }
}
