package util;

import basic.*;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Wutil
{
    private static final Logger logger = Logger.getLogger(Wutil.class.getName());

    public static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    public static String getRootPath()
    {
        String classpath = Wutil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static String getAjTypeByBusiness(DBExecuteTranMgr dbTran, String ywlxdm)
    {
        return dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
    }

    public static String getAjCodeByAjType(DBExecuteTranMgr dbTran, String ajType, String ywlsh)
    {
        return dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
    }

    public static boolean getAjTypeByBusiness(DBExecuteTranMgr dbTran, Map docMap)
    {
        boolean bRet = false;
        String selAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";
        String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(selAjTypeSql, docMap));
        if (BasicStringUtil.isNotNullString(ajType))
        {
            docMap.put("AJ_TYPE", ajType);
            bRet = true;
        }

        return bRet;
    }

    public static String getAjCodeByAjType(DBExecuteTranMgr dbTran, Map docMap)
    {
        String selAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND AJ_TYPE='{:AJ_TYPE}'";

        return dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(selAjCodeSql, docMap));
    }

    public static boolean createAjxx(DBExecuteTranMgr dbTran, Map docMap, String businessCode, String ajCode) {
        boolean bRet = false;
        docAjxxJnxxCreateUtil ajxxUtil = new docAjxxJnxxCreateUtil(null);
        if (ajxxUtil.createDocument(businessCode, docMap, null))
        {
            ajCode = ajxxUtil.getAjCode();
            docMap.put("AJ_CODE", ajCode);
            bRet = true;
        }
        else
        {
            logger.info(ajxxUtil.getMessage());
        }
        return bRet;
    }

    public static boolean createJnxx(DBExecuteTranMgr dbTran, Map docMap)
    {
        boolean bRet = false;
        String ajCode = (String)docMap.get("AJ_CODE");
        String selJnxxNoSql = "SELECT ID,NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND VNAME='{:VNAME}'";
        Map jnxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(selJnxxNoSql, docMap));
        String jnxxNo = (String)jnxxMap.get("ID");
        String existSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
        if (dbTran.isExistsData(existSql))
        {
            return true;
        }
        String jnxxTitle = (String)jnxxMap.get("NAME");
        String itemOrder = (String)jnxxMap.get("ITEM_ORDER");
        Map tmpMap = dbTran.getSelectSQLFieldMap(
                "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" +
                        ajCode + "'");
        tmpMap.put("JNXX_NO", jnxxNo);
        tmpMap.put("ITEM_ORDER", itemOrder);
        tmpMap.put("JNXX_TITLE", jnxxTitle);
        String insertJnxxSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}',{:JNXX_NO}  ) ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxxSql, tmpMap)))
        {
            docMap.put("JNXX_NO", jnxxNo);
            bRet = true;
        }
        return bRet;
    }

    public static boolean copyAjxxJnxx(DBExecuteTranMgr dbTran, Map docMap) {
        boolean bRet = false;
        String ajCode = (String)docMap.get("AJ_CODE");
        if (dbTran.beginTran())
        {
            if (copyAjxx(dbTran, ajCode, docMap))
            {
                if (copyJnxx(dbTran, ajCode, docMap))
                {
                    bRet = true;
                }
            }
        }
        if (bRet)
        {
            dbTran.commitTran();
        }
        else
        {
            dbTran.rollbackTran();
        }
        return bRet;
    }

    private static boolean copyJnxx(DBExecuteTranMgr dbTran, String ajCode, Map docMap) {
        boolean bRet = false;
        String newAjCode = (String)docMap.get("NEWAJ_CODE");

        if (BasicStringUtil.isNullString(newAjCode))
        {
            newAjCode = dbTran.getFirstSQLFieldValue("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='" + ajCode + "'");
        }
        logger.info("newAjCode:" + newAjCode);
        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + newAjCode + "'")))
        {
            return true;
        }
        Map jnxxMap = dbTran.ExecuteSelectAllSQL("SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH, JNXX_DATE,JNXX_NO,ITEM_ORDER,JNXX_TITLE FROM  WHERE AJ_CODE ='" +
                ajCode + "'");
        String insertJnxxSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}',{:JNXX_NO} ) ";
        Map temMap = null;
        for (int i = 1; i < jnxxMap.size(); i++)
        {
            temMap = (Map)jnxxMap.get(String.valueOf(i));
            temMap.put("AJ_CODE", newAjCode);
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertJnxxSql, temMap)))
            {
                bRet = true;
            }
            else
            {
                bRet = false;
                break;
            }
        }
        if (bRet)
        {
            if (dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO COMBINE_AJXX_INFO (AJ_CODE,NEW_AJ_CODE) VALUES ('" + ajCode + "','" + newAjCode + "')"))
            {
                bRet = true;
            }
        }
        return bRet;
    }

    private static boolean copyAjxx(DBExecuteTranMgr dbTran, String ajCode, Map docMap) {
        if (dbTran.isExistsData("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE = '" + ajCode + "'"))
        {
            return true;
        }
        boolean bRet = false;
        Map tmpMap = dbTran.getSelectSQLFieldMap("SELECT AJ_NAME,AJ_YEAR,AJ_DATE,AJ_BRANCH,AJ_TYPE,AJ_SCANBRANCH,AJ_SCANMAN,FIELD01,FIELD02,FIELD03 FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "' ");
        String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always",
                BasicDateUtil.getCurrentYearString() + "-" + tmpMap.get("AJ_BRANCH") + "-" +
                        tmpMap.get("AJ_TYPE"));
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String newAjCode = BasicDateUtil.getCurrentYearString() + tmpMap.get("AJ_BRANCH") + tmpMap.get("AJ_TYPE") + ajNo;
        tmpMap.put("AJ_BRANCH", "999");
        tmpMap.put("AJ_SCANBRANCH", "999");
        tmpMap.put("AJ_SCANMAN", "copy");
        tmpMap.put("BUSINESS_CODE", "copy");
        tmpMap.put("AJ_NO", ajNo);
        tmpMap.put("AJ_CODE", newAjCode);
        String insertSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NO,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_BRANCH,AJ_TYPE,AJ_SCANBRANCH,AJ_SCANMAN,FIELD01,FIELD02,FIELD03) VALUES ('{:AJ_CODE}','{:AJ_NO}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_TYPE}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:FIELD01}','{:FIELD02}','{:FIELD03}')";
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap)))
        {
            docMap.put("NEWAJ_CODE", newAjCode);
            bRet = true;
        }
        return bRet;
    }

    public static boolean insertPdfData(DBExecuteTranMgr dbTran, String fileCode, String vName, boolean flag) {
        flag = false;

        return true;
    }

    public static boolean makePdfFromData(DBExecuteTranMgr dbTran, String fileCode, String vName, boolean flag, String filePath, String fileName, Map docMap) {
        flag = false;
        if (!BasicFileUtil.isExistFolder(filePath))
        {
            BasicFileUtil.makeDirectory(filePath);
        }
        docMap.put("FIELD01", "01-0075");
        docMap.put("KJPZBM", "2021030500000075");
        logger.info("docMap1::" + docMap);
        PdfTemplateField templateField = PdfTemplateUtil.getTemplateField(vName);
        if (templateField == null)
        {
            templateField = PdfTemplateUtil.getTemplateFieldByCode(vName);
            System.out.println("templateField:" + templateField);
        }

        if (templateField != null)
        {
            File outFile = new File(BasicFileUtil.getMakeFilePath(filePath, fileName));
            System.out.println("outFile:" + outFile);
            if (templateField.writePdfFile(outFile, docMap))
            {
                docMap.put("PDF_FILENAME", fileName);
                flag = true;
            }
        }
        return flag;
    }

    public static boolean appendFile(DBExecuteTranMgr dbTran, String filePath, String fileName, Map docMap, boolean flag, String vName) {
        flag = false;
        logger.info("docMap3:" + docMap);
        String ajCode = (String)docMap.get("AJ_CODE");
        String ajType = (String)docMap.get("AJ_TYPE");
        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
        String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND VNAME='" + vName + "'");
        if (dbTran.isExistsData("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo))
        {
            docMap.put("JNXX_NO", jnxxNo);
            docMap.put("PDFNAME3", pdfName3);
            return true;
        }
        docClient client = getDocClient();
        if (client != null)
        {
            if (client.setLocalDirectory(filePath))
            {
                logger.info("设置工作路径成功！" + filePath);
                if (client.openDocument(ajCode, jnxxNo, 1))
                {
                    client.setFileDesc(pdfName3);
                    if (client.appendFile(fileName))
                    {
                        docMap.put("JNXX_NO", jnxxNo);
                        docMap.put("PDFNAME3", pdfName3);
                        BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(filePath, fileName));
                        flag = true;
                    }
                    else
                    {
                        logger.info("文件上传失败！" + client.getMessage());
                    }
                    client.closeDocument();
                }
                else
                {
                    logger.info("打开案卷目录失败！" + client.getMessage());
                }
            }
            else
            {
                logger.info("设置工作路径失败！" + client.getMessage());
            }
            client.disConnectServer();
        }
        else
        {
            logger.info("链接文档服务器失败！");
        }
        return flag;
    }

    public static boolean addCombineInfo(DBExecuteTranMgr dbTran, Map docMap, boolean flag)
    {
        flag = false;
        String newAjCode = (String)docMap.get("NEWAJ_CODE");
        String ajCode = (String)docMap.get("AJ_CODE");
        if (BasicStringUtil.isNullString(newAjCode))
        {
            newAjCode = dbTran.getFirstSQLFieldValue("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='" + ajCode + "'");
        }
        String jnxxNo = (String)docMap.get("JNXX_NO");
        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", ajCode);
        logger.info("srcFolder:" + srcFolder);
        if (!BasicFileUtil.isExistFolder(srcFolder))
        {
            BasicFileUtil.makeDirectory(srcFolder);
        }
        String pdfName3 = (String)docMap.get("PDFNAME3");
        String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
        Map paraMap = new HashMap();
        paraMap.put("AJ_CODE", newAjCode);
        paraMap.put("JNXX_NO", jnxxNo);
        paraMap.put("FILE_TYPE", "pdf");
        paraMap.put("PDF_PATH", srcFolder);
        paraMap.put("PDF_NAME", pdfName3);
        paraMap.put("PDF_NEWNAME", newPdfName3);
        paraMap.put("SIGN_FLAG", "0");
        String existSql = "SELECT AJ_CODE FROM COMBINE_PDF_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String updateSql = "UPDATE COMBINE_PDF_INFO SET FILE_TYPE='{:FILE_TYPE}',PDF_NEWNAME='{:PDF_NEWNAME}',PDF_NAME='{:PDF_NAME}',SIGN_FLAG={:SIGN_FLAG} WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String addCombineSql = "INSERT INTO COMBINE_PDF_INFO(AJ_CODE,JNXX_NO,FILE_TYPE,PDF_NAME,SIGN_FLAG,PDF_NEWNAME,PDF_PATH) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:FILE_TYPE}','{:PDF_NAME}',{:SIGN_FLAG},'{:PDF_NEWNAME}','{:PDF_PATH}')";
        System.out.println(BasicParamString.getParseString(addCombineSql, paraMap));

        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap)))
        {
            System.out.println("COMBINE_PDF_INFO表存在数据！");
            flag = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, paraMap));
        }
        else
        {
            System.out.println("COMBINE_PDF_INFO表不存在数据！");
            flag = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
        }
        return flag;
    }

    public static boolean backAjxxAppendFile(DBExecuteTranMgr dbTran, Map docMap, String filePath, boolean flag) {
        flag = false;
        String newAjCode = (String)docMap.get("NEWAJ_CODE");
        String ajCode = (String)docMap.get("AJ_CODE");
        String jnxxNo = (String)docMap.get("JNXX_NO");
        if (BasicStringUtil.isNullString(newAjCode))
        {
            newAjCode = dbTran.getFirstSQLFieldValue("SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='" + ajCode + "'");
        }
        logger.info("filePath:" + filePath);
        logger.info("newAjCode:" + newAjCode + "--ajCode:" + ajCode + "--jnxxNo:" + jnxxNo);
        if (BasicStringUtil.isNotNullString(newAjCode))
        {
            docClient client = getDocClient();
            if (client != null)
            {
                client.setLocalDirectory(filePath);
                if (client.cleanDocument(newAjCode, jnxxNo))
                {
                    flag = true;
                }
                client.closeDocument();
            }
            else
            {
                logger.info("连接文档服务器失败！");
            }
            logger.info("flag:" + flag);
            if (flag)
            {
                if (client.openDocument(ajCode, jnxxNo, 1))
                {
                    String fileName = dbTran.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
                    logger.info("fileName:" + fileName);
                    if (client.loadFile(1, fileName))
                    {
                        logger.info("文件下载成功！");
                        filePath = BasicFileUtil.getMakeFilePath(filePath, fileName);
                        flag = true;
                    }
                    else
                    {
                        logger.info("文件下载失败！" + client.getMessage());
                    }
                    client.closeDocument();
                }
                else
                {
                    logger.info("打开案卷目录失败！" + client.getMessage());
                }
            }
        }

        return flag;
    }
}