package etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.*;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import hfgjj.webservice.util.BusinessUtil;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class WTLiuhenEtl implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(WTLiuhenEtl.class.getName());

    private static ArrayList<String> tableList = new ArrayList<String>();

    private boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode, String fullPath) {
        boolean flag = false;
        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(fullPath)) {
                logger.info("文件上传成功！");
                flag = true;
            } else {
                logger.info("文件上传失败！" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("打开案卷失败！" + client.getMessage());
        }
        return flag;
    }

    public boolean createAJ(String field01, String business_code, String aj_branch, String aj_name, String aj_scanman, DBExecuteTranMgr dbTran) {
        boolean isSuccess = false;
        Map<Object, Object> ajMap = new HashMap<Object, Object>();
        ajMap.put("AJ_DATE", BusinessUtil.getSysDate());
        ajMap.put("AJ_YEAR", BusinessUtil.getSysYear());
        ajMap.put("AJ_NAME", aj_name);
        ajMap.put("AJ_BRANCH", aj_branch);
        ajMap.put("AJ_SCANBRANCH", aj_branch);
        ajMap.put("AJ_SCANMAN", aj_scanman);
        ajMap.put("user", aj_scanman);
        ajMap.put("FLOW_CODE", "1");
        ajMap.put("mode", "SCAN");
        ajMap.put("FIELD01", field01);
        ajMap.put("business_code", business_code);
        docAjxxJnxxCreateUtil sc = new docAjxxJnxxCreateUtil(dbTran);
        if (sc.createDocument(business_code, ajMap, null))
            isSuccess = true;
        return isSuccess;
    }

    private boolean createJN(String field01, String aj_branch, String business_code, DBExecuteTranMgr dbTran, String fileType, String liuhenTableName, Map<String, String> ajMap, String ajType) {
        boolean flag = true;
        String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'AND AJ_TYPE = '" + ajType + "'");
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT ID,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajType + "' AND FILE_TYPE ='shujuliuhen'");
        String jnxxNo = (String)fieldMap.get("ID");
        String itemOrder = (String)fieldMap.get("ITEM_ORDER");
        if (BasicStringUtil.isNullString(ajType, jnxxNo, ajCode)) {
            logger.info("参数有误！：ajType" + ajType + ",jnxxNo" + jnxxNo + ",ajCode" + ajCode);
            return false;
        }
        if (dbTran.isNotExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO = '" + jnxxNo + "' ")) {
            String sysYear = BusinessUtil.getSysYear();
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode));
            dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
            dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder, "NUMBER"));
            dbField.addInsertField(new DbField("AJ_YEAR", sysYear));
            dbField.addInsertField(new DbField("AJ_TYPE", ajType));
            dbField.addInsertField(new DbField("AJ_BRANCH", aj_branch));
            dbField.addInsertField(new DbField("JNXX_TITLE", "留痕目录"));
            dbField.addInsertField(new DbField("JNXX_PAPER", "1", "NUMBER"));
            dbField.addInsertField(new DbField("JNXX_PAGES", "1", "NUMBER"));
            dbField.addInsertField(new DbField("JNXX_PAGESNO", "0", "NUMBER"));
            dbField.addInsertField(new DbField("FILE_NUM", "0", "NUMBER"));
            dbField.addInsertField(new DbField("DOC_SIZE", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SVR_CODE", "0", "NUMBER"));
            dbField.addInsertField(new DbField("VOLUME_ID", "0", "NUMBER"));
            dbField.addInsertField(new DbField("DOC_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("IMAGE_FLAG", "1", "NUMBER"));
            dbField.addInsertField(new DbField("PROCESS_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("MODIFY_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SHARE_JNXX_NO", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SHARE_FILE_NUM", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SHARE_USE_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SHARE_OWNER_FLAG", "0", "NUMBER"));
            dbField.addInsertField(new DbField("SHARE_INIT_FLAG", "0", "NUMBER"));
            String createJnxx = dbField.getInsertSql();
            if (dbTran.ExecuteUpdateOnlyoneSQL(createJnxx)) {
                logger.info("---------创建留痕目录成功！！！" + createJnxx);
                flag = true;
            } else {
                logger.info("创建案卷目录失败!sql为：" + createJnxx);
                flag = false;
            }
        }
        String tempPath = BusinessUtil.getRootTempPath();
        String addFilePath = BasicFileUtil.getMakeStandardFilePath(tempPath, BasicDateUtil.getCurrentDateString());
        BasicFileUtil.makeDirectory(addFilePath);
        String pdfName = String.valueOf(ajCode) + "-" + BasicStringUtil.getRandomString(4) + ".pdf";
        String pdfPath = BasicFileUtil.getMakeStandardFilePath(addFilePath, pdfName);
        ajMap.put("pdfPath", pdfPath);
        ajMap.put("AJ_CODE", ajCode);
        ajMap.put("JNXX_NO", jnxxNo);
        return flag;
    }

    public int etlRun(EtlField etlField) {
        System.out.println("ETL开始执行---");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(WTLiuhenEtl.class.getName());
        tableList.add("BS_001_INFO");
        tableList.add("BS_002_INFO");
        tableList.add("BS_003_INFO");
        tableList.add("BS_004_INFO");
        tableList.add("BS_005_INFO");
        tableList.add("BS_006_INFO");
        tableList.add("BS_007_INFO");
        tableList.add("BS_008_INFO");
        tableList.add("BS_009_INFO");
        tableList.add("BS_010_INFO");
        tableList.add("BS_011_INFO");
        tableList.add("BS_012_INFO");
        tableList.add("BS_013_INFO");
        tableList.add("BS_014_INFO");
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil((DBExecuteTranInterface)dbTran, WTLiuhenEtl.class.getName());
        Map ywTempMap = null;
        Map<String, String> ajMap = new HashMap<>();
        String field01 = "";
        String business_code = "";
        String aj_branch = "";
        String fileType = "";
        String liuhenTableName = "";
        for (int i = 0; i < tableList.size(); i++) {
            liuhenTableName = tableList.get(i);
            logger.info("当前固化表单" + liuhenTableName);
            String selectSql = "SELECT * FROM " + liuhenTableName + " WHERE FLAG=0 AND FIELD01 IS NOT NULL ORDER BY CREATE_TIME DESC";
            if (dbFileUtil.loadDbData(selectSql, 1000))
                while (dbFileUtil.hasNext()) {
                    ywTempMap = dbFileUtil.next();
                    field01 = (String)ywTempMap.get("FIELD01");
                    business_code = (String)ywTempMap.get("BUSINESS_CODE");
                    aj_branch = (String)ywTempMap.get("AJ_BRANCH");
                    fileType = (String)ywTempMap.get("FILE_TYPE");
                    String typeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
                    String aj_type = dbTran.getFirstSQLFieldValue(typeSql);
                    if (BasicStringUtil.isNotNullString(aj_type)) {
                        if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE = '" + aj_type + "'"))
                            if (dbTran.beginTran()) {
                                boolean tranFlag = false;
                                if (createJN(field01, aj_branch, business_code, dbTran, fileType, liuhenTableName, ajMap, aj_type)) {
                                    tranFlag = true;
                                } else {
                                    logger.info("创建目录失败!");
                                }
                                if (tranFlag) {
                                    dbTran.commitTran();
                                    String pdfPath = (String)ajMap.get("pdfPath");
                                    String ajCode = (String)ajMap.get("AJ_CODE");
                                    String jnxxNo = (String)ajMap.get("JNXX_NO");
                                    System.out.println("ajMap" + ajMap);
                                    if (guhuaPdfFile(field01, liuhenTableName, dbTran, fileType, pdfPath, ajCode)) {
                                        int mode = 1;
                                        docClient client = BusinessUtil.getServiceCon();
                                        if (client != null) {
                                            if (client.cleanDocument(ajCode, jnxxNo)) {
                                                if (appendFileNoDir(client, ajCode, jnxxNo, mode, pdfPath)) {
                                                    if (dbTran.ExecuteUpdateSQL("UPDATE " + liuhenTableName + " SET FLAG=1,AJ_CODE='" + ajCode + "' WHERE FIELD01='" + field01 + "'") > 0) {
                                                        logger.info("------------------留痕成功！");
                                                    } else {
                                                        logger.info("留痕数据表状态更新失败!sql:UPDATE " + liuhenTableName + " SET FLAG=1,AJ_CODE='" + ajCode + "' WHERE FIELD01='" + field01 + "'");
                                                    }
                                                } else {
                                                    logger.info("------------------案卷目录上传文件失败！请检查文件路径！");
                                                }
                                            } else {
                                                logger.info("------------------清空目录失败！");
                                            }
                                            client.disConnectServer();
                                            continue;
                                        }
                                        logger.info("----------文档服务连接失败！");
                                        continue;
                                    }
                                    logger.info("------------------固化失败，请检查目录对应模板代码！");
                                    continue;
                                }
                                dbTran.rollbackTran();
                            }
                        continue;
                    }
                    logger.info("此业务不存在!sql:" + typeSql);
                }
        }
        System.out.println("ETL执行完毕---");
        return 1;
    }

    private boolean guhuaPdfFile(String field01, String liuhenTableName, DBExecuteTranMgr dbTran, String fileType, String pdfPath, String ajCode) {
        boolean flag = false;
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileType);
        File outFile = new File(pdfPath);
        Map<Object, Object> dataMap = new HashMap<Object, Object>();
        String sql = "UPDATE " + liuhenTableName + " SET AJ_CODE ='" + ajCode + "'  WHERE FIELD01='" + field01 + "'";
        if (dbTran.ExecuteUpdateSQL(sql) > 0) {
            dataMap.put("AJ_CODE", ajCode);
            if (dataMap.size() > 0) {
                boolean bRet = tmpField.writePdfTemplateFile(outFile, dataMap);
                if (bRet) {
                    logger.info("固化PDF状态---:" + bRet);
                    flag = true;
                }
            } else {
                logger.info("留痕数据表中未找到此业务序号：field01" + field01);
            }
        } else {
            logger.info("中间表数据更新失败，sql：" + sql);
        }
        return flag;
    }
}
