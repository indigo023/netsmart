package netsmart.etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.fileTransfer.util.FileDeCryptorUtil;
import netsmart.fileTransfer.util.HttpPostUtil;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class HistoryDataEtl implements EtlCustomRunInterface {
    private static final String ajxxTableName = "\"dangan\".EF_DAJBXX";
    private static final String jnxxTableName = "\"dangan\".EF_YWJNML_PRE";
    private static final String fileTableName = "\"dangan\".EF_JNML_FILE_PRE";
    private static final String ywlxbmTableName = "\"dangan\".YWLX_BM";
    private static final String descPath = "/old/res/home";
    private static final Logger log = Logger.getLogger(HistoryDataEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        log.info("数据迁移同步开始>>>>>");
        log.info("ajxxTableName = " + ajxxTableName);
        log.info("jnxxTableName = " + jnxxTableName);
        log.info("fileTableName = " + fileTableName);
        log.info("ywlxbmTableName = " + ywlxbmTableName);
        log.info("descPath = " + descPath);
        Map<String, String> descMap = new HashMap();
        String etlDesc = etlField.getEtlRunDesc();
        String startTime = "";
        String endTime = "";
        String ywlsh = "";
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("数据迁移程序运行备注信息 = " + etlDesc);
            descMap = HttpPostUtil.getMapFromString(etlDesc);
            if (!descMap.isEmpty()) {
                startTime = BasicStringUtil.isNotNullString(descMap.get("startTime")) ? descMap.get("startTime") : startTime;
                endTime = BasicStringUtil.isNotNullString(descMap.get("endTime")) ? descMap.get("endTime") : endTime;
                ywlsh = BasicStringUtil.isNotNullString(descMap.get("ywlsh")) ? descMap.get("ywlsh") : ywlsh;
            } else {
                log.error("数据迁移程序运行备注信息转换Map失败 = " + etlDesc);
            }
        }

        log.info("descMap = " + descMap);

        // 获取数据库连接
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(HistoryDataEtl.class.getName());
        cnfDBExecuteTranMgr cnfDbTranMgr = new cnfDBExecuteTranMgr("SYXT");
        String ajxxSql = "";
        String where = "ID,DAMC AS AJ_NAME,YWBLRY AS AJ_SCANMAN,YWLSH,YWLBMX,JGBM AS AJ_BRANCH,KHBH AS FIELD02,TO_CHAR(YWBLSJ,'YYYYMMDD') AS AJ_DATE";
        if (BasicStringUtil.isNotNullString(startTime, endTime)) {
            ajxxSql = "SELECT " + where + " FROM " + ajxxTableName + " WHERE FLAG = 0 AND TO_CHAR(YWBLSJ,'YYYYMMDD') >= '" + startTime + "' AND TO_CHAR(YWBLSJ,'YYYYMMDD') <= '" + endTime + "'  ORDER BY ID";
        } else if (BasicStringUtil.isNotNullString(ywlsh)) {
            ajxxSql = "SELECT " + where + " FROM " + ajxxTableName + " WHERE FLAG = 0 AND YWLSH = '" + ywlsh + "' ORDER BY ID";
        } else {
            ajxxSql = "SELECT " + where + " FROM " + ajxxTableName + " WHERE FLAG = 0 ORDER BY ID";
        }

        // 动态分页查询
        BasicLoadDbDynamicFileUtil dbLoadFile = new BasicLoadDbDynamicFileUtil(cnfDbTranMgr, HistoryDataEtl.class.getName());
        boolean flag = false;
        String ajCode = "";
        Map<String, String> mainMap;
        log.info("数据迁移同步开始查询数据>>>>>" + ajxxSql);
        int tol = 0;
        if (dbLoadFile.loadDbData(ajxxSql, 200)) {
            while (dbLoadFile.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("数据迁移etl——————手动停止!");
                    break;
                }
                mainMap = dbLoadFile.next();
                if (mainMap != null && !mainMap.isEmpty()) {
                    log.info("插入案卷 : FIELD01=>>>>" + mainMap.get("YWLSH"));
                    String YWLBMX = mainMap.get("YWLBMX");
                    String businessCode = getBusinessCode(cnfDbTranMgr, YWLBMX);
                    String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        String oldAjCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + mainMap.get("YWLSH") + "' AND AJ_TYPE='" + ajType + "' ");
                        if (BasicStringUtil.isNotNullString(oldAjCode)) {
                            log.info("---先删除旧档案---" + oldAjCode);

                            String updateSql = "update loan_main_ajxx set field01 = field01 || '_bak',aj_type = aj_type || '_bak' ,aj_branch = aj_branch || '_bak' ,aj_scanman = aj_scanman || '_bak'" +
                                    " WHERE FIELD01='" + mainMap.get("YWLSH") + "' AND AJ_TYPE='" + ajType + "' ";
                            log.info("作废数据sql：" + updateSql);
                            int i = dbTranMgr.ExecuteUpdateSQL(updateSql);
                            log.info("作废档案" + i + "笔");

                            docClient client = getDocClient();
                            if (client != null) {
                                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_LOG WHERE AJ_CODE='" + ajCode + "'");
                                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                                if (!client.deleteMultDocument(ajCode)) {
                                    log.error("---删除旧档案失败---" + client.getMessage());
                                } else {
                                    log.error("---删除旧档案成功---！");
                                }
                                client.disConnectServer();
                            } else {
                                log.error("文档服务器连接失败！");
                            }

                        }
                        mainMap.put("BUSINESS_CODE", businessCode);
                        if (dbTranMgr.beginTran()) {
                            ajCode = addAjxx(dbTranMgr, mainMap, ajType);
                            // 添加案卷信息
                            if (BasicStringUtil.isNotNullString(ajCode)) {
                                log.info("案卷添加成功!");
                                // 添加目录信息
                                if (addJnxx(dbTranMgr, cnfDbTranMgr, mainMap, ajCode)) {
                                    log.info("目录添加成功!");
                                    flag = true;
                                } else {
                                    flag = false;
                                    log.info("目录添加失败!");
                                }
                            } else {
                                flag = false;
                                log.info("案卷添加失败!");
                            }

                        } else {
                            flag = false;
                            log.info("事务开启失败!");
                        }

                        if (flag) {
                            dbTranMgr.commitTran();
                            if (appendDzdaFile(dbTranMgr, cnfDbTranMgr, mainMap, ajCode)) {
                                cnfDbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='1' WHERE YWLSH ='" + mainMap.get("YWLSH") + "' AND ID ='" + mainMap.get("ID") + "' ");
                                flag = true;
                                log.info("文件上传成功了");
                            } else {
                                cnfDbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='-1' WHERE YWLSH ='" + mainMap.get("YWLSH") + "' AND ID ='" + mainMap.get("ID") + "' ");
                                log.error("文件上传失败了！停止！");
                                flag = false;
                            }

                        } else {
                            log.error(mainMap.get("YWLSH") + "-回滚");
                            dbTranMgr.rollbackTran();
                            cnfDbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='-2' WHERE YWLSH ='" + mainMap.get("YWLSH") + "' AND ID ='" + mainMap.get("ID") + "' ");
                        }

                    } else {
                        log.error("档案系统无此业务类别 = " + YWLBMX);
                        cnfDbTranMgr.ExecuteUpdateSQL("UPDATE " + ajxxTableName + " SET FLAG ='-3' WHERE YWLSH ='" + mainMap.get("YWLSH") + "' AND ID ='" + mainMap.get("ID") + "' ");
                    }


                } else {
                    flag = false;
                    log.info("没查询到案卷信息!");

                }

                tol += 1;
            }
        }

        log.info("ETL执行结束----------------------------共处理数据：" + tol);
        return 1;
    }

    private boolean appendDzdaFile(DBExecuteTranMgr dbTranMgr, cnfDBExecuteTranMgr cnfDbTranMgr, Map<String, String> mainMap, String ajCode) {
        boolean flag = false;
        String jnxxNo = "";
        String jnxxSql = "SELECT ID,YWLSH,MATERIALNAME MLMC,MATERIALCODE MLBH,SERIALNUMBER MLXH FROM " + jnxxTableName + " WHERE YWLSH = '" + mainMap.get("YWLSH") + "'";
        log.info("jnxxSql = " + jnxxSql);

        Map jnxxMap = cnfDbTranMgr.ExecuteSelectAllSQL(jnxxSql);
        for (int i = 1; i < jnxxMap.size(); i++) {
            Map<String, String> jnxxTmpMap = (Map) jnxxMap.get(String.valueOf(i));
            String selSql = "SELECT ID,JNMLID,FILECONTEXT||FILENAME||'.'||FILETYPE AS WJLJ,SERIALNUMBER WJXH FROM " + fileTableName + " WHERE JNMLID ='" + jnxxTmpMap.get("ID") + "' ORDER BY WJXH";

            log.info("selSql = " + selSql);
            Map fileMap = cnfDbTranMgr.ExecuteSelectAllSQL(selSql);
            if (fileMap != null && fileMap.size() > 1) {
                for (int j = 1; j < fileMap.size(); j++) {
                    Map<String, String> fileTmpMap = (Map) fileMap.get(String.valueOf(j));
                    log.info("--------------------" + fileTmpMap);
                    jnxxNo = jnxxTmpMap.get("MLBH");
                    String fullFilePath = BasicFileUtil.getMakeFilePath(descPath, fileTmpMap.get("WJLJ"));
                    if (BasicFileUtil.isExistFile(fullFilePath)) {
                        File file = new File(fullFilePath);
                        FileDeCryptorUtil deCryptor = new FileDeCryptorUtil();
                        String newFilePath = getRootTempPath() + File.separator + file.getName();
                        try {
                            deCryptor.decryptFile(fullFilePath, newFilePath);
                        } catch (Exception e) {
                            log.error("解密异常");
                            e.printStackTrace();
                            flag = false;
                            break;
                        }
                        log.info("解密文件存放路径 = " + newFilePath);

                        if (BasicFileUtil.isExistFile(newFilePath)) {
                            if (fileUpload(ajCode, jnxxNo, newFilePath)) {
                                cnfDbTranMgr.ExecuteUpdateSQL("update " + fileTableName + " set flag ='1' where ID='" + fileTmpMap.get("ID") + "'  ");
                                flag = true;
                            } else {
                                cnfDbTranMgr.ExecuteUpdateSQL("update " + fileTableName + " set flag ='-1' where ID='" + fileTmpMap.get("ID") + "' ");
                            }
                            if (BasicFileUtil.deleteFile(newFilePath)) {
                                log.info("解密文件删除成功");
                            } else {
                                log.error("解密文件删除失败");
                            }
                        } else {
                            log.error("解密文件不存在");
                        }


                    } else {
                        log.error("磁盘中文件不存在！fullFilePath = " + fullFilePath);
                        cnfDbTranMgr.ExecuteUpdateSQL("update " + fileTableName + " set flag ='-2' where ID='" + fileTmpMap.get("ID") + "' ");
                        flag = false;
                        break;
                    }
                }
            } else {
                log.error("没有文件");
                flag = true;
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

    private boolean addJnxx(DBExecuteTranMgr dbTranMgr, cnfDBExecuteTranMgr cnfDbTranMgr, Map<String, String> mainMap, String ajCode) {
        boolean flag = false;

        String ajxxSql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
        String jnxxSql = "SELECT ID,YWLSH,MATERIALNAME MLMC,MATERIALCODE MLBH,SERIALNUMBER MLXH FROM " + jnxxTableName + " WHERE YWLSH = '" + mainMap.get("YWLSH") + "' ORDER BY MLXH,MLBH";

        log.info("jnxxSql = " + jnxxSql);
        Map<String, String> ajxxMap = dbTranMgr.getSelectSQLFieldMap(ajxxSql);

        Map jnxxMap = cnfDbTranMgr.ExecuteSelectAllSQL(jnxxSql);
        String itemOrder = "";
        if (jnxxMap != null && jnxxMap.size() > 1) {
            Map<String, String> jnxxTmpMap = null;
            for (int i = 1; i < jnxxMap.size(); i++) {
                jnxxTmpMap = (Map) jnxxMap.get(String.valueOf(i));
                if (dbTranMgr.isExistsData("SELECT * FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajxxMap.get("AJ_CODE") + "' AND JNXX_NO='" + jnxxTmpMap.get("MLBH") + "' ")) {
                    flag = true;
                } else {
                    //itemOrder = dbTranMgr.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'");
                    itemOrder = String.valueOf(i);
                    DbFieldSqlUtil dbFieldSql = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
                    dbFieldSql.addInsertField(new DbField("AJ_CODE", ajxxMap.get("AJ_CODE")));
                    dbFieldSql.addInsertField(new DbField("AJ_YEAR", ajxxMap.get("AJ_YEAR")));
                    dbFieldSql.addInsertField(new DbField("AJ_TYPE", ajxxMap.get("AJ_TYPE")));
                    dbFieldSql.addInsertField(new DbField("AJ_BRANCH", ajxxMap.get("AJ_BRANCH")));
                    dbFieldSql.addInsertField(new DbField("JNXX_DATE", ajxxMap.get("JNXX_DATE")));
                    dbFieldSql.addInsertField(new DbField("JNXX_NO", jnxxTmpMap.get("MLBH")));
                    dbFieldSql.addInsertField(new DbField("JNXX_TITLE", jnxxTmpMap.get("MLMC")));
                    dbFieldSql.addInsertField(new DbField("ITEM_ORDER", itemOrder));
                    if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbFieldSql.getInsertSql())) {
                        flag = true;
                    } else {
                        log.error("目录插入失败！" + dbFieldSql.getInsertSql());
                        flag = false;
                        break;
                    }
                }
            }
        } else {
            log.info("没有目录");
            flag = true;
        }
        return flag;
    }

    private String addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, String> ajxxMap, String ajType) {
        // 如果案卷题名为空直接返回
        if (BasicStringUtil.isNullString(ajxxMap.get("AJ_NAME"))) {
            log.error("案卷题名为空，ywlsh=" + ajxxMap.get("YWLSH"));
            return "";
        }


        String ajDate = ajxxMap.get("AJ_DATE");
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
        dbField.addInsertField(new DbField("AJ_SCANMAN", ajxxMap.get("AJ_SCANMAN")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", ajDate));


        dbField.addInsertField(new DbField("FIELD01", ajxxMap.get("YWLSH")));
        dbField.addInsertField(new DbField("FIELD02", ajxxMap.get("FIELD02")));
        dbField.addInsertField(new DbField("FIELD03", ajxxMap.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("FIELD30", "历史数据"));
//            dbField.addInsertField(new DbField("FIELD06", (String) ajxxMap.get("FIELD06")));
//            dbField.addInsertField(new DbField("FIELD07", (String) ajxxMap.get("FIELD07")));
//            dbField.addInsertField(new DbField("FIELD08", (String) ajxxMap.get("FIELD08")));
//            dbField.addInsertField(new DbField("FIELD09", (String) ajxxMap.get("FIELD09")));
//            dbField.addInsertField(new DbField("FIELD10", (String) ajxxMap.get("FIELD10")));
//            dbField.addInsertField(new DbField("FIELD11", (String) ajxxMap.get("FIELD11")));
//            dbField.addInsertField(new DbField("FIELD12", (String) ajxxMap.get("FIELD12")));
//            dbField.addInsertField(new DbField("FIELD13", (String) ajxxMap.get("FIELD13")));

        if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            ajCode = "";
            log.error("创建档案失败了，sql:" + dbField.getInsertSql());
        }


        return ajCode;
    }


    public String getRootTempPath() {
        String classpath = HistoryDataEtl.class.getClassLoader().getResource("/").getPath();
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


    public String getBusinessCode(cnfDBExecuteTranMgr cnfDbTranMgr, String YWLBMX) {
        return cnfDbTranMgr.getFirstSQLFieldValue("SELECT BUSINESS_CODE FROM " + ywlxbmTableName + " WHERE BM='" + YWLBMX + "'");
    }
}
