package netsmart.etl;

import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class UpdateJnxxDateEtl implements EtlCustomRunInterface {
     Logger logger = Logger.getLogger(UpdateJnxxDateEtl.class.getName());

    @Override
    public int etlRun(EtlField field) {


//        checkFileNum(field);
        checkAjxxFileNum();
        return 1;
    }

    private void checkAjxxFileNum() {
        DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(UpdateJnxxDateEtl.class.getName());

        logger.info("核对档案文件数量");

        String selSql = "SELECT * from loan_main_jnxx where CHECK_DUPLICAT_FLAG=1 order by aj_code,jnxx_no";

        logger.info("selSql:" + selSql);

        String field01 = "";
        Map<String, String> ajMap = new HashMap<>();
        String aj_file = "";
        BasicLoadDbDynamicFileUtil fileUtil = new BasicLoadDbDynamicFileUtil(dbExecute, UpdateJnxxDateEtl.class.getName());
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
