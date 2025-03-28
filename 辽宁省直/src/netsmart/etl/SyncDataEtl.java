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

public class SyncDataEtl implements EtlCustomRunInterface {
    final static Logger logger = Logger.getLogger(SyncDataEtl.class.getName());

    @Override
    public int etlRun(EtlField field) {
        DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(SyncDataEtl.class.getName());
        String selSql = "SELECT DISTINCT FIELD01,FIELD06 FROM MLAJXX WHERE FLAG=0 ORDER BY FIELD01";

        if (BasicStringUtil.isNotNullString(field.etlRunDesc)) {
            selSql = "SELECT DISTINCT FIELD01,FIELD06 FROM MLAJXX WHERE FLAG=0 AND FIELD01='" + field.etlRunDesc + "' ORDER BY FIELD01";
        }

        logger.info("selSql:" + selSql);


        BasicLoadDbDynamicFileUtil fileUtil = new BasicLoadDbDynamicFileUtil(dbExecute, SyncDataEtl.class.getName());
        if (fileUtil.loadDbData(selSql, 200)) {
            Map fieldMap = null;
            while (fileUtil.hasNext()) {
                fieldMap = fileUtil.next();
                if (fieldMap != null) {
                    logger.info("fieldMap:" + fieldMap);
                    if (addAjxx(dbExecute, fieldMap)) {
                        if (addJnxx(dbExecute, fieldMap)) {
                            dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=1 WHERE FIELD01='" + fieldMap.get("FIELD01") + "' AND FIELD06='" + fieldMap.get("FIELD06") + "'");
                        } else {
                            logger.error("目录或文件迁移失败, 更新中间表数据FIELD01: " + fieldMap.get("FIELD01"));
                            dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=2 WHERE FIELD01='" + fieldMap.get("FIELD01") + "' AND FIELD06='" + fieldMap.get("FIELD06") + "'");
//                            dbExecute.ExecuteUpdateSQL("UPDATE TPAJXX SET FLAG=0 WHERE FIELD01 IN (SELECT FIELD04 FROM MLAJXX WHERE FIELD01 = '" + fieldMap.get("FIELD01") + "')");
                        }
                    } else {
                        dbExecute.ExecuteUpdateSQL("UPDATE MLAJXX SET FLAG=-1 WHERE FIELD01='" + fieldMap.get("FIELD01") + "'");
                        logger.error("创建档案数据失败！");
                    }
                }
            }
        }

        return 1;
    }

    public boolean addAjxx(DBExecuteTranMgr dbExecute, Map fieldMap) {
        boolean flag = false;

        String ajType = "4020";
        String ajBranch = "2101000001";

        String ajCode = dbExecute.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + fieldMap.get("FIELD06") + "'");
        if (BasicStringUtil.isNullString(ajCode)) {
            String ajDate = BasicDateUtil.getCurrentDateString();
            String ajYear = ajDate.substring(0, 4);
            String ajNo = databaseIDMgr.getFieldNextValue(dbExecute, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
            ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");

            ajCode = ajYear + "000" + ajType + ajNo;

            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode));
            dbField.addInsertField(new DbField("AJ_NAME", "迁移数据"));
            dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
            dbField.addInsertField(new DbField("AJ_DATE", ajDate));
            dbField.addInsertField(new DbField("AJ_TYPE", ajType));
            dbField.addInsertField(new DbField("AJ_BRANCH", ajBranch));
            dbField.addInsertField(new DbField("AJ_NO", ajNo));
            dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
            dbField.addInsertField(new DbField("AJ_SCANBRANCH", ajBranch));
            dbField.addInsertField(new DbField("AJ_SCANMAN", "批量导入"));
            dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
            dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("FIELD01", (String) fieldMap.get("FIELD06")));
            dbField.addInsertField(new DbField("SZ_FIELD01", (String) fieldMap.get("FIELD01")));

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

    public boolean addJnxx(DBExecuteTranMgr dbExecute, Map fieldMap) {
        boolean flag = false;
        boolean delFlag = false;

        String ajCode = (String) fieldMap.get("AJ_CODE");
        Map ajxxMap = dbExecute.getSelectSQLFieldMap("SELECT AJ_YEAR,AJ_BRANCH,AJ_DATE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

        DbFieldSqlUtil dbField = null;

        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        if (client.connectServer(ip, port, "libo", "888888")) {
            client.cleanMultDocument(ajCode);
            client.disConnectServer();
        }


        String ywlsh = (String) fieldMap.get("FIELD01");
        String imageId = (String) fieldMap.get("FIELD06");
        String jnxxNo = "";
        String jnxxTitle = "";
        Map allJnxxMap = dbExecute.ExecuteSelectAllSQL("SELECT FIELD02,FIELD03,FIELD04,FIELD05 FROM MLAJXX WHERE FIELD01='" + ywlsh + "' AND FIELD06='" + imageId + "' AND FLAG=0 ORDER BY FIELD05");
        Map jnxxMap = null;
        for (int i = 1; i < allJnxxMap.size(); i++) {
            jnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
            jnxxTitle = (String) jnxxMap.get("FIELD03");

            jnxxNo = dbExecute.getFirstSQLFieldValue("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='" + jnxxTitle + "'");
            if (BasicStringUtil.isNullString(jnxxNo)) {
                jnxxNo = String.valueOf(i);
                jnxxNo = getJnxxNo(dbExecute, ajCode, jnxxNo);

                dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
                dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", (String) jnxxMap.get("FIELD05"), "NUMBER"));
                dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
                dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
                dbField.addInsertField(new DbField("JNXX_DATE", (String) jnxxMap.get("FIELD02")));
                dbField.addInsertField(new DbField("JNXX_TITLE", (String) jnxxMap.get("FIELD03")));

                if (dbExecute.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                    delFlag = true;
                } else {
                    logger.error("添加目录数据失败！" + dbField.getInsertSql());
                    flag = false;
                    break;
                }
            } else {
                logger.info("目录已存在" + "SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='" + jnxxTitle + "'");
                flag = true;
                delFlag = false;
            }

            if (!appendFile(dbExecute, ajCode, jnxxNo, (String) jnxxMap.get("FIELD04"))) {
                flag = false;
                break;
            }
        }

        return flag;
    }

    public boolean appendFile(DBExecuteTranMgr dbExecute, String ajCode, String jnxxNo, String sid) {
        boolean flag = false;

        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

//        logger.info("ip:" + ip + ",port:" + port);

        if (client.connectServer(ip, port, "libo", "888888")) {
            if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                String filePath = "";

                Map allFileMap = dbExecute.ExecuteSelectAllSQL("SELECT * FROM TPAJXX WHERE FIELD01='" + sid + "' ORDER BY FIELD05");
                if (allFileMap.size() > 1) {
                    Map fileMap = null;
                    for (int i = 1; i < allFileMap.size(); i++) {
                        fileMap = (Map) allFileMap.get(String.valueOf(i));
                        filePath = BasicFileUtil.getMakeStandardFilePath("/nfs/data1/EcmFiles", (String) fileMap.get("FIELD02"));
                        if (BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0) {
                            if (client.appendFile(filePath)) {
                                flag = true;
                                dbExecute.ExecuteUpdateSQL("UPDATE TPAJXX SET FLAG=1 WHERE FIELD01='" + fileMap.get("FIELD01") + "'");
                            } else {
                                logger.error("文件上传失败！" + client.getMessage());
//                            client.cleanMultDocument(ajCode);
                                flag = false;
                                break;
                            }
                        } else {
                            flag = true;
                            logger.error("实际文件不存在！");
                            dbExecute.ExecuteUpdateSQL("UPDATE TPAJXX SET FLAG=2 WHERE FIELD01='" + fileMap.get("FIELD01") + "'");
                        }

                    }
                } else {
                    flag = true;
                    logger.error("无文件数据！" + "SELECT * FROM TPAJXX WHERE FIELD01='" + sid + "' ORDER BY FIELD05");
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


    public String getJnxxNo(DBExecuteTranMgr dbExecute, String ajCode, String jnxxNo) {
        String res;
        if (dbExecute.isExistsData("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
            jnxxNo = String.valueOf(BasicNumberUtil.getNumber(jnxxNo) + 1);
            return getJnxxNo(dbExecute, ajCode, jnxxNo);
        } else {
            res = jnxxNo;
            return res;
        }

    }

    public static void main(String[] args) {
        System.out.println(getNumError("1"));
        System.out.println(getNum("1"));

    }

    public static String getNumError(String jnxxNo) {
        int a = Integer.parseInt(jnxxNo);
        String res;
        if (4 > a) {
            jnxxNo = String.valueOf(a + 1);
            return getNumError(jnxxNo);
        }
        res = jnxxNo;
        System.out.println("res:" + res);
        return res;

    }


    public static String getNum(String jnxxNo) {
        int a = Integer.parseInt(jnxxNo);
        if (a < 4) {
            jnxxNo = String.valueOf(a + 1);
            return getNum(jnxxNo); // 直接返回递归调用的结果，不进行额外的打印
        } else {
            return jnxxNo; // 当满足条件时，直接返回"4"
        }
    }
}