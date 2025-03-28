package netsmart.etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.*;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class HistoryDataBefore2017_ajxxSyncEtl implements EtlCustomRunInterface {
    private static final String ajxxTableName = "ARCHIVE_FILES_2017";
    private static final Logger log = Logger.getLogger(HistoryDataBefore2017_ajxxSyncEtl.class.getName());
    private static final Map<String, String> glbMap = new HashMap<>();

    static {
        glbMap.put("01", "10035398");
        glbMap.put("02", "10035399");
        glbMap.put("03", "10035400");
        glbMap.put("04", "10035401");
        glbMap.put("05", "10035402");
        glbMap.put("06", "10035403");
        glbMap.put("07", "10035404");
        glbMap.put("08", "10035405");
        glbMap.put("09", "10035406");
        glbMap.put("10", "10035407");
        glbMap.put("11", "10035408");
        glbMap.put("12", "10035409");
        glbMap.put("13", "10035410");
        glbMap.put("14", "10035411");
        glbMap.put("15", "10035412");
        glbMap.put("16", "10035413");
        glbMap.put("17", "10035414");

    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("2017年前数据迁移同步开始>>>>>");

        // 获取数据库连接
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(HistoryDataBefore2017_ajxxSyncEtl.class.getName());

        String ajxxSql = "SELECT * FROM ARCHIVE_FILES_2017 WHERE FLAG = 0 ORDER BY ID";

        // 动态分页查询
        BasicLoadDbDynamicFileUtil dbLoadFile = new BasicLoadDbDynamicFileUtil(dbTranMgr, HistoryDataBefore2017_ajxxSyncEtl.class.getName());
        boolean flag = false;
        String ajCode = "";
        Map<String, String> mainMap;
        log.info("数据迁移同步开始查询数据>>>>>" + ajxxSql);
        if (dbLoadFile.loadDbData(ajxxSql, 200)) {
            while (dbLoadFile.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("数据迁移etl——————手动停止!");
                    return 1;
                }
                mainMap = dbLoadFile.next();
                if (mainMap != null && !mainMap.isEmpty()) {
                    log.info("迁移案卷 : ID=>>>>" + mainMap.get("ID"));
                    String field01 = mainMap.get("FIELD01");
                    String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE NAME='17年前历史数据'");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        ajCode = addAjxx(dbTranMgr, mainMap, ajType, field01);
                        // 添加案卷信息
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            log.info("案卷添加成功!");
                            // 添加目录信息
                            if (addJnxx(dbTranMgr, ajCode)) {
                                log.info("目录添加成功!");
                                if (appendDzdaFile(dbTranMgr, mainMap, ajCode)) {
                                    dbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='1' WHERE ID ='" + mainMap.get("ID") + "' ");
                                    flag = true;
                                    log.info("文件上传成功了");
                                } else {
                                    dbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='-1' WHERE ID ='" + mainMap.get("ID") + "' ");
                                    log.error("文件上传失败了！");
                                }
                            } else {
                                log.info("目录添加失败!");
                            }
                        } else {
                            log.info("案卷添加失败!");
                        }


                    } else {
                        log.error("档案系统无此业务类别 = 17年前历史数据");
                        dbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='-3' WHERE ID ='" + mainMap.get("ID") + "' ");
                    }


                } else {
                    log.info("没查询到案卷信息!");
                }
            }
        }

        log.info("<<<<<2017年前数据迁移同步结束");
        return 1;
    }



    private boolean appendDzdaFile(DBExecuteTranMgr dbTranMgr, Map<String, String> mainMap, String ajCode) {
        boolean flag = false;
        String jnxxNo = "1";
        String fullFilePath = mainMap.get("FILE_PATH");
        if (BasicFileUtil.isExistFile(fullFilePath)) {
            if (fileUpload(ajCode, jnxxNo, fullFilePath)) {
                dbTranMgr.ExecuteUpdateSQL("update " + ajxxTableName + " set flag ='1' where ID='" + mainMap.get("ID") + "'  ");
                flag = true;
            } else {
                dbTranMgr.ExecuteUpdateSQL("update " + ajxxTableName + " set flag ='-1' where ID='" + mainMap.get("ID") + "' ");
            }
        }
        return flag;
    }


    private boolean fileUpload(String ajCode, String jnxxNo, String filePath) {
        System.out.println(ajCode);
        System.out.println(jnxxNo);
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDesc(BasicFileUtil.getFileName(filePath));
                if (client.appendFile(filePath)) {
                    flag = true;
                    log.info("文件上传成功");
                } else {
                    log.info("文件上传失败!" + client.getMessage());
                }
                client.closeDocument();
            } else {
                log.error("档案目录打开失败!" + client.getMessage());
            }
            client.disConnectServer();
        } else {
            log.error("文档服务连接失败");
        }

        return flag;
    }

    private boolean addJnxx(DBExecuteTranMgr dbTranMgr, String ajCode) {
        boolean flag;
        if (dbTranMgr.isExistsData("SELECT 1 FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='材料附件' ")) {
            flag = true;
        } else {
            String ajxxSql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
            Map<String, String> ajxxMap = dbTranMgr.getSelectSQLFieldMap(ajxxSql);
            DbFieldSqlUtil dbFieldSql = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
            dbFieldSql.addInsertField(new DbField("AJ_CODE", ajxxMap.get("AJ_CODE")));
            dbFieldSql.addInsertField(new DbField("AJ_YEAR", ajxxMap.get("AJ_YEAR")));
            dbFieldSql.addInsertField(new DbField("AJ_TYPE", ajxxMap.get("AJ_TYPE")));
            dbFieldSql.addInsertField(new DbField("AJ_BRANCH", ajxxMap.get("AJ_BRANCH")));
            dbFieldSql.addInsertField(new DbField("JNXX_DATE", ajxxMap.get("JNXX_DATE")));
            dbFieldSql.addInsertField(new DbField("JNXX_NO", "1"));
            dbFieldSql.addInsertField(new DbField("JNXX_TITLE", "材料附件"));
            dbFieldSql.addInsertField(new DbField("ITEM_ORDER", "1"));
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbFieldSql.getInsertSql())) {
                flag = true;
            } else {
                log.error("目录插入失败！" + dbFieldSql.getInsertSql());
                flag = false;
            }
        }
        return flag;
    }

    private String addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, String> ajxxMap, String ajType, String field01) {

        String oldAjCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "' ");
        if (BasicStringUtil.isNotNullString(oldAjCode)) {
            log.info("---档案已存在---" + oldAjCode);
            return oldAjCode;
        }
        String dwmc = dbTranMgr.getFirstSQLFieldValue("SELECT DWMC FROM DWDM_DWMC WHERE DWDM='" + ajxxMap.get("DWDM") + "'ORDER BY DWDM,DWMC");
        if (BasicStringUtil.isNotNullString(dwmc)) {
            ajxxMap.put("AJ_NAME", dwmc + ajxxMap.get("YWLX") + ajxxMap.get("DABM"));
        } else {
            ajxxMap.put("AJ_NAME", ajxxMap.get("DWDM") + ajxxMap.get("YWLX") + ajxxMap.get("DABM"));
        }

        String ajBranch = glbMap.get(ajxxMap.get("GLBDM"));
        if (BasicStringUtil.isNotNullString(ajBranch)) {
            ajxxMap.put("AJ_BRANCH", ajBranch);
        } else {
            ajxxMap.put("AJ_BRANCH", ajxxMap.get("GLBDM"));
        }
        String ajDate = ajxxMap.get("FILE_NAME").substring(0, 8);
        String ajYear = ajDate.substring(0, 4);
        ajxxMap.put("AJ_YEAR", ajYear);
        ajxxMap.put("AJ_TYPE", ajType);
        String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "alaways", ajDate + "-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String ajCode = ajDate + "00" + ajType + ajNo;
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("AJ_NAME", ajxxMap.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
        dbField.addInsertField(new DbField("AJ_DATE", ajDate));
        dbField.addInsertField(new DbField("AJ_TYPE", ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH", ajxxMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_NO", ajNo));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", ajxxMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", "system"));
        dbField.addInsertField(new DbField("AJ_SCANDATE", ajDate));
        dbField.addInsertField(new DbField("FIELD01", ajxxMap.get("FIELD01")));
        dbField.addInsertField(new DbField("FIELD02", ajxxMap.get("GLBDM")));
        dbField.addInsertField(new DbField("FIELD03", ajxxMap.get("YWLX")));
        dbField.addInsertField(new DbField("FIELD04", ajxxMap.get("DWDM")));
        dbField.addInsertField(new DbField("FIELD05", ajxxMap.get("DABM")));
        dbField.addInsertField(new DbField("FIELD06", dwmc));
        dbField.addInsertField(new DbField("FIELD30", "2017年前历史数据"));
        if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            ajCode = "";
            log.error("创建档案失败了，sql:" + dbField.getInsertSql());
        }

        return ajCode;
    }


    public String getRootTempPath() {
        String classpath = HistoryDataBefore2017_ajxxSyncEtl.class.getClassLoader().getResource("/").getPath();
        String rootTempPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        rootTempPath = BasicFileUtil.getMakeFilePath(rootTempPath, "temp");
        if (!BasicFileUtil.isExistFolder(rootTempPath)) {
            if (!BasicFileUtil.makeDirectory(rootTempPath)) {
                rootTempPath = null;
            }
        }
        return rootTempPath;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        log.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

}
