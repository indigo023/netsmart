package netsmart.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.*;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class SyncDateEtlBAK implements EtlCustomRunInterface {
    class SqlThread implements Runnable {
        Map sqlMap;

        public SqlThread(Map tmpMap) {
            this.sqlMap = tmpMap;
        }

        public boolean addAjxx(DBExecuteTranMgr dbExecute, Map fieldMap) {
            boolean flag = false;

            String ajType = dbExecute.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + fieldMap.get("BUSINESS_CODE") + "')");

            String ajCode = dbExecute.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + fieldMap.get("FIELD01") + "'");
            if (BasicStringUtil.isNullString(ajCode)) {
                String ajDate = (String) fieldMap.get("AJ_DATE");
                String ajYear = ajDate.substring(0, 4);
                String ajNo = databaseIDMgr.getFieldNextValue(dbExecute, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
                ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");

                ajCode = ajYear + "000" + ajType + ajNo;

                DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
                dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                dbField.addInsertField(new DbField("AJ_NAME", (String) fieldMap.get("AJ_NAME")));
                dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
                dbField.addInsertField(new DbField("AJ_DATE", (String) fieldMap.get("AJ_DATE")));
                dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String) fieldMap.get("AJ_BRANCH")));
                dbField.addInsertField(new DbField("AJ_NO", ajNo));
                dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
                dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) fieldMap.get("AJ_SCANBRANCH")));
                dbField.addInsertField(new DbField("AJ_SCANMAN", (String) fieldMap.get("AJ_SCANMAN")));
                dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
                dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));

                String field = "";
                String value = "";
                for (int i = 1; i < 46; i++) {
                    field = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                    value = (String) fieldMap.get(field);
                    if (BasicStringUtil.isNotNullString(value)) {
                        dbField.addInsertField(new DbField(field, value));
                    }
                }

                if (dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {
                    flag = false;
                    logger.error("添加案卷数据失败！" + dbField.getInsertSql());
                }
            } else {
                flag = true;
            }

            fieldMap.put("AJ_CODE", ajCode);

            return flag;
        }

        public void addJnxx(DBExecuteTranMgr dbExecute, Map fieldMap, String tableName) {
            String ajCode = (String) fieldMap.get("AJ_CODE");
            Map ajxxMap = dbExecute.getSelectSQLFieldMap("SELECT AJ_YEAR,AJ_BRANCH,AJ_DATE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

            DbFieldSqlUtil dbField = null;

            String ywlsh = (String) fieldMap.get("FIELD01");
            String jnxxNo = "";
            String jnxxTitle = "";
            Map allJnxxMap = dbExecute.ExecuteSelectAllSQL("SELECT FIELD02,FIELD03,FIELD04,FIELD05 FROM MLAJXX WHERE FIELD01='" + ywlsh + "' AND FLAG=0 ORDER BY FIELD05");
            if (allJnxxMap.size() > 1) {
                Map jnxxMap = null;
                for (int i = 1; i < allJnxxMap.size(); i++) {
                    jnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
                    jnxxTitle = (String) jnxxMap.get("FIELD03");

                    jnxxNo = dbExecute.getFirstSQLFieldValue("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='" + jnxxTitle + "'");
                    if (BasicStringUtil.isNullString(jnxxNo)) {
                        jnxxNo = String.valueOf(i);
                        dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
                        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                        dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
                        dbField.addInsertField(new DbField("ITEM_ORDER", (String) jnxxMap.get("FIELD05"), "NUMBER"));
                        dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
                        dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
                        dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
                        dbField.addInsertField(new DbField("JNXX_DATE", (String) jnxxMap.get("FIELD02")));
                        dbField.addInsertField(new DbField("JNXX_TITLE", (String) jnxxMap.get("FIELD03")));

                        if (!dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                            logger.error("添加目录数据失败！" + dbField.getInsertSql());
                            break;
                        }
                    }

                    if (appendFile(dbExecute, ajCode, jnxxNo, (String) jnxxMap.get("FIELD04"))) {
                        dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=1 WHERE FIELD01='" + ywlsh + "' AND FIELD04='" + jnxxMap.get("FIELD04") + "'");
                    } else {
                        dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=2 WHERE FIELD01='" + ywlsh + "' AND FIELD04='" + jnxxMap.get("FIELD04") + "'");
                    }
                }

                if (!dbExecute.isExistsData("SELECT * FROM MLAJXX WHERE FIELD01='" + ywlsh + "' AND FLAG=0")) {
                    dbExecute.ExecuteUpdateSQL("UPDATE " + tableName + " SET FLAG=1 WHERE FIELD01='" + ywlsh + "' AND BUSINESS_CODE='" + fieldMap.get("BUSINESS_CODE") + "'");
                } else {
                    dbExecute.ExecuteUpdateSQL("UPDATE " + tableName + " SET FLAG=3 WHERE FIELD01='" + ywlsh + "' AND BUSINESS_CODE='" + fieldMap.get("BUSINESS_CODE") + "'");
                }
            } else {
                dbExecute.ExecuteUpdateSQL("UPDATE " + tableName + " SET FLAG=2 WHERE FIELD01='" + ywlsh + "' AND BUSINESS_CODE='" + fieldMap.get("BUSINESS_CODE") + "'");
                logger.error("无目录数据！" + "SELECT FIELD02,FIELD03,FIELD04,FIELD05 FROM MLAJXX WHERE FIELD01='" + ywlsh + "' AND FLAG=0 ORDER BY FIELD05");
            }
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

        public boolean appendFile(DBExecuteTranMgr dbExecute, String ajCode, String jnxxNo, String sid) {
            boolean flag = false;

            docClient client = new docClient();
            String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
            int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

            logger.info("ip:" + ip + ",port:" + port);

            if (client.connectServer(ip, port, "libo", "888888")) {
                client.cleanDocument(ajCode, jnxxNo);

                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    String filePath = "";

                    Map allFileMap = dbExecute.ExecuteSelectAllSQL("SELECT * FROM TPAJXX WHERE FIELD01='" + sid + "' AND FLAG=0 ORDER BY FIELD05");
                    if (allFileMap.size() > 1) {
                        Map fileMap = null;
                        for (int i = 1; i < allFileMap.size(); i++) {
                            fileMap = (Map) allFileMap.get(String.valueOf(i));
                            filePath = BasicFileUtil.getMakeStandardFilePath("/nfs/data1/EcmFiles", (String) fileMap.get("FIELD02"));
                            if (client.appendFile(filePath)) {
                                flag = true;
                                dbExecute.ExecuteUpdateSQL("UPDATE TPAJXX SET FLAG=1 WHERE FIELD01='" + fileMap.get("FIELD01") + "'");
                            } else {
                                logger.error("文件上传失败！" + client.getMessage());
                                flag = false;
                                break;
                            }
                        }
                    } else {
                        flag = true;
                        logger.error("无文件数据！" + "SELECT * FROM TPAJXX WHERE FIELD01='" + sid + "' AND FLAG=0 ORDER BY FIELD05");
                    }

                    client.closeDocument();
                } else {
                    logger.error("打开案卷目录失败！" + client.getMessage());
                }

                client.disConnectServer();
            } else {
                logger.error("文档服务连接失败！" + client.getMessage());
            }

            return flag;
        }

        public void execute(Map sqlMap) {
            String selSql = (String) sqlMap.get("SEL_SQL");
            logger.info("selSql:" + selSql);

            String tableName = selSql.substring(selSql.indexOf("FROM") + 4, selSql.indexOf("WHERE"));
            System.out.println(tableName);

            DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(SyncDateEtlBAK.class.getName());
            BasicLoadDbFileUtil fileUtil = new BasicLoadDbFileUtil(dbExecute, SyncDateEtlBAK.class.getName());
            if (fileUtil.loadDbData(selSql, 200)) {
                Map fieldMap = null;
                while (fileUtil.hasNext()) {
                    fieldMap = fileUtil.next();
                    if (fieldMap != null) {
                        if (addAjxx(dbExecute, fieldMap)) {
                            addMxData(dbExecute, fieldMap, (String) sqlMap.get("FIELD_TABLE"));
                            addJnxx(dbExecute, fieldMap, tableName);
                        } else {
                            dbExecute.ExecuteUpdateSQL("UPDATE " + tableName + " SET FLAG=-1 WHERE FIELD01='" + fieldMap.get("FIELD01") + "' AND BUSINESS_CODE='" + fieldMap.get("BUSINESS_CODE") + "'");
                            logger.error("创建档案数据失败！");
                        }
                    }
                }
            }
        }

        @Override
        public void run() {
            execute(sqlMap);
        }
    }

    Logger logger = Logger.getLogger(getClass());

    @Override
    public int etlRun(EtlField field) {
        DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(SyncDateEtlBAK.class.getName());
        Map allSqlMap = dbExecute.ExecuteSelectAllSQL("SELECT * FROM BASIC_SYNCDATE_INFO WHERE FLAG=0");
        Map tmpMap = null;
        for (int i = 1; i < allSqlMap.size(); i++) {
            tmpMap = (Map) allSqlMap.get(String.valueOf(i));
            System.out.println(tmpMap);

            new Thread(new SqlThread(tmpMap)).start();
        }

        return 1;
    }
}