package netsmart.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

public class UpdateFieldEtl implements EtlCustomRunInterface {

    static final Logger logger = Logger.getLogger(UpdateFieldEtl.class);
    static final DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(UpdateFieldEtl.class.getName());
    BasicLoadDbFileUtil fileUtil = new BasicLoadDbFileUtil(dbExecute, UpdateFieldEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("——————进入案卷字段同步程序——————");
        String selSql = "SELECT FIELD01,AJ_CODE FROM LOAN_MAIN_AJXX WHERE SZ_FIELD01 IS NULL ORDER BY FIELD01";

        if (BasicStringUtil.isNotNullString(etlField.etlRunDesc)) {
            selSql = "SELECT FIELD01,AJ_CODE FROM LOAN_MAIN_AJXX WHERE SZ_FIELD01 IS NULL AND FIELD01='" + etlField.etlRunDesc + "' ORDER BY FIELD01";
        }


        return 0;
    }



    public void addMxData(DBExecuteTranMgr dbExecute, Map dataMap, String tableName) {
        String dataType = "";
        String columnName = "";

        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);

        Map fieldMap = dbExecute.ExecuteSelectAllSQL("SELECT COLUMN_NAME,DATA_TYPE FROM USER_TAB_COLUMNS WHERE TABLE_NAME='" + tableName + "' ORDER BY TO_NUMBER(COLUMN_ID)");
        Map tmpMap = null;
        for (int i = 1; i < fieldMap.size(); i++) {
            tmpMap = (Map) fieldMap.get(String.valueOf(i));

            dataType = (String) tmpMap.get("DATA_TYPE");
            columnName = (String) tmpMap.get("COLUMN_NAME");

            if ("NUMBER".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) dataMap.get(columnName))) {
                    dbField.addInsertField(new DbField(columnName, (String) dataMap.get(columnName), "NUMBER"));
                }
            } else if ("DATE".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) dataMap.get(columnName))) {
                    dbField.addInsertField(new DbField(columnName, "TO_DATE('" + dataMap.get(columnName) + "','YYYY-MM-DD hh24:mi:ss')", "NUMBER"));
                }
            } else if ("VARCHAR2".equalsIgnoreCase(dataType) || "CHAR".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) dataMap.get(columnName))) {
                    dbField.addInsertField(new DbField(columnName, (String) dataMap.get(columnName)));
                }
            }
        }

        if (dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            logger.info("插入" + tableName + "数据成功！");
        } else {
            logger.info("插入" + tableName + "数据失败！" + dbField.getInsertSql());
        }
    }
}
