package rsmemory.json.bjca;

import basic.BasicEndecrypt;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import cn.org.bjca.anysign.components.bean.message.ExternalAnyWriteInfo;
import cn.org.bjca.anysign.components.bean.message.ExternalEncryptPackageInfo;
import cn.org.bjca.anysign.components.bean.message.MessageBodyReference;
import cn.org.bjca.common.model.DocumentExtType;
import cn.org.bjca.common.model.GeneratePDFInfo;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import hfgjj.webservice.util.BusinessUtil;
import junit.framework.Assert;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.util.StrCutUtil;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.*;

public class UploadSignPdfAction
        implements AjaxJsonInterface
{
    static final Logger logger = Logger.getLogger("rsmemory.json.bjca.UploadSignPdfAction");
    public static final String bakSignFileJnxxNo = "1";
    private static String actionMessage = "";

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2)
    {
        Map retMap = new TreeMap();

        logger.info("ajaxExecute---UploadSignPdfAction:");

        boolean bRet = false;

        Map paraMap = new HashMap();
        Map combineMap = new HashMap();
        List fileList = new ArrayList();

        String data = arg1.getParameter("data");

        String uuidStr = arg1.getParameter("uuid");
        String sign = arg1.getParameter("sign");
        String encryption = arg1.getParameter("encryption");
        String imgBase64 = arg1.getParameter("imgBase64");
        String finger = arg1.getParameter("finger");

        String randomStr = "";

        String strSql = "SELECT LINK_UUID,UUID,RAND_STR,AJ_CODE FROM COMBINE_MAKE_UUID WHERE LINK_UUID= '" + uuidStr + "' ";
        System.out.println("sql------------------" + strSql);

        Map linkMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);

        if (linkMap.size() > 0)
        {
            uuidStr = (String)linkMap.get("UUID");
            randomStr = (String)linkMap.get("RAND_STR");

            logger.info("GetSignPdfListAction--uuidStr:" + uuidStr);
            logger.info("GetSignPdfListAction--randomStr:" + randomStr);

            if (BasicStringUtil.isNullString(uuidStr))
            {
                return false;
            }

            List vcFile = new ArrayList();
            vcFile.add(sign);
            vcFile.add(encryption);
            vcFile.add(imgBase64);
            vcFile.add(finger);

            if ((vcFile != null) && (vcFile.size() >= 1))
            {
                String ajCode = "";
                String jnxxNo = "";
                DBExecuteTranMgr dbTran = new DBExecuteTranMgr("rsmemory.json.bjca.UploadSignPdfAction");

                if (dbTran.beginTran(UploadSignPdfAction.class.getName()))
                {
                    String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER,JNXX_NO,SIGN_FLAG FROM COMBINE_PERSON_INFO WHERE UUID='" + uuidStr + "' ";

                    Map personMap = dbTran.getSelectSQLFieldMap(selSql);

                    ajCode = (String)personMap.get("AJ_CODE");
                    jnxxNo = (String)personMap.get("JNXX_NO");

                    logger.info("ajCode:" + ajCode + "jnxxNo:" + jnxxNo);

                    if (BasicStringUtil.isNotNullString(ajCode))
                    {
                        selSql = "SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} ";

                        String newAjCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(selSql, personMap));
                        logger.info("newAjCode:" + newAjCode);
                        if (BasicStringUtil.isNotNullString(newAjCode))
                        {
                            selSql = "SELECT PDF_PATH,PDF_NAME,PDF_NEWNAME,JNXX_NO FROM COMBINE_PDF_INFO WHERE AJ_CODE='" + newAjCode + "' AND SIGN_FLAG=0 ";

                            Map pathTmpMap = dbTran.getSelectSQLFieldMap(selSql);

                            if (pathTmpMap.size() > 0)
                            {
                                String pdfTmpPath = (String)pathTmpMap.get("PDF_PATH");
                                String pdfTmpOldName = (String)pathTmpMap.get("PDF_NAME");
                                String pdfTmpNewName = (String)pathTmpMap.get("PDF_NEWNAME");

                                logger.info("pdfTmpPath:" + pdfTmpPath);

                                String pdfTmpJnxxNo = (String)pathTmpMap.get("JNXX_NO");

                                String oldSignedPdfPath = BasicFileUtil.getMakeStandardFilePath(pdfTmpPath, pdfTmpOldName);

                                String newSignedPdfPath = BasicFileUtil.getMakeStandardFilePath(pdfTmpPath, pdfTmpNewName);

                                String insSql = "INSERT INTO COMBINE_PERSON_FILE(UUID,FILE_TYPE,FILE_PATH) VALUES('{:UUID}','{:FILE_TYPE}','{:FILE_PATH}') ";
                                String updSql = "UPDATE COMBINE_PERSON_FILE SET FILE_PATH='{:FILE_PATH}' WHERE UUID='{:UUID}' AND FILE_TYPE='{:FILE_TYPE}' ";
                                String exiSql = "SELECT UUID FROM COMBINE_PERSON_FILE WHERE UUID='{:UUID}' AND  FILE_TYPE='{:FILE_TYPE}' ";

                                String fileType = "";
                                String filePath = "";

                                String secretFilePath = "";

                                String absFileName = "";

                                logger.info("vcFile.size():" + vcFile.size());
                                combineMap.put("VC_FILE_SIZE", String.valueOf(vcFile.size()));

                                for (int i = 0; i < vcFile.size(); i++)
                                {
                                    if (i == 0)
                                    {
                                        fileType = "0";
                                        String baseSign = (String)vcFile.get(0);

                                        filePath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".gif");

                                        if (BasicEndecrypt.getFileFromStringBASE64(filePath, baseSign))
                                        {
                                            fileList.add(filePath);
                                            logger.info("filePath0:" + filePath);
                                        }
                                        else
                                        {
                                            logger.info("filePath0: 文件转换异常!!!");
                                        }
                                    }
                                    else if (i == 1)
                                    {
                                        fileType = "1";
                                        String baseEncryption = (String)vcFile.get(1);

                                        filePath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".txt");

                                        File file = writeString2File(baseEncryption, filePath, logger);
                                        secretFilePath = filePath;

                                        if (file != null)
                                        {
                                            fileList.add(filePath);
                                            logger.info("filePath1:" + filePath);
                                        }
                                        else
                                        {
                                            logger.info("filePath1: 文件转换异常!!!");
                                        }
                                    }
                                    else if (i == 2)
                                    {
                                        fileType = "2";
                                        String baseImg = (String)vcFile.get(2);
                                        String replace = baseImg.replace(" ", "+");

                                        filePath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".jpg");

                                        if (BasicEndecrypt.getFileFromStringBASE64(filePath, replace))
                                        {
                                            fileList.add(filePath);
                                            logger.info("filePath2:" + filePath);
                                        }
                                        else
                                        {
                                            logger.info("filePath2: 文件转换异常!!!");
                                        }
                                    }
                                    else if (i == 3)
                                    {
                                        fileType = "3";
                                        String baseFinger = (String)vcFile.get(3);

                                        filePath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".jpg");

                                        if (BasicEndecrypt.getFileFromStringBASE64(filePath, baseFinger))
                                        {
                                            fileList.add(filePath);
                                            logger.info("filePath3:" + filePath);
                                        }
                                        else
                                        {
                                            logger.info("filePath3: 文件转换异常!!!");
                                        }
                                    }

                                    paraMap.put("FILE_TYPE", fileType);
                                    paraMap.put("UUID", uuidStr);

                                    paraMap.put("FILE_PATH", filePath);
                                    combineMap.put(fileType, filePath);
                                    logger.info("exiSql:" + BasicParamString.getParseString(exiSql, paraMap));

                                    if (dbTran.isExistsData(BasicParamString.getParseString(exiSql, paraMap)))
                                    {
                                        logger.info("updSql:" + BasicParamString.getParseString(updSql, paraMap));

                                        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql, paraMap)))
                                        {
                                            logger.info("updSql1");
                                            bRet = true;
                                        }
                                        else
                                        {
                                            bRet = false;
                                            break;
                                        }
                                    }
                                    else
                                    {
                                        logger.info("insSql:" + BasicParamString.getParseString(insSql, paraMap));

                                        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap)))
                                        {
                                            logger.info("updSql2");
                                            bRet = true;
                                        }
                                        else
                                        {
                                            bRet = false;
                                            break;
                                        }
                                    }
                                }

                                if (bRet)
                                {
                                    bRet = false;

                                    if (!BasicFileUtil.isExistFile(oldSignedPdfPath)) {
                                        downloadFileUtil.downloadSignFile(dbTran, pdfTmpPath, ajCode, pdfTmpJnxxNo, pdfTmpOldName);
                                    }
                                    try
                                    {
                                        logger.info("----------签字准备!");

                                        if (signPdf(secretFilePath, oldSignedPdfPath, newSignedPdfPath))
                                        {
                                            logger.info("----------签字完成");
                                            System.out.println("----------签字完成");

                                            String signOrder = "";

                                            String newCachedPdfPath = BasicFileUtil.getMakeFilePath(pdfTmpPath, BasicStringUtil.getRandomTimeString(4) + ".pdf");
                                            logger.info("newCachedPdfPath:" + newCachedPdfPath);

                                            System.out.println("newCachedPdfPath:" + newCachedPdfPath);

                                            insSql = "SELECT SIGN_FLAG FROM COMBINE_PERSON_INFO WHERE SIGN_FLAG=0 AND AJ_CODE = '" + ajCode + "' AND JNXX_NO=" + pdfTmpJnxxNo + " AND UUID !='" + uuidStr + "'  ";

                                            logger.info("insSql1:" + insSql);
                                            logger.info("dbTran.getRowCount()1:" + dbTran.getRowCount(insSql));
                                            logger.info("dbTran.isExistsData(insSql)1:" + dbTran.isExistsData(insSql));

                                            Map allSignMap = dbTran.ExecuteSelectAllSQL(insSql);

                                            logger.info("allSignMap:" + allSignMap.toString());

                                            if (!dbTran.isExistsData(insSql))
                                            {
                                                logger.info("dbTran.isExistsData(insSql)2:" + dbTran.isExistsData(insSql));

                                                //bRet = certPdf(dbTran, combineMap, newSignedPdfPath, newCachedPdfPath, pdfTmpJnxxNo, pdfTmpPath);

                                                //新增只签字不盖章表单
                                                String file_type=dbTran.getFirstSQLFieldValue("SELECT FILE_TYPE FROM LOAN_MAIN_AJXXNAME WHERE ID="+jnxxNo+"");
                                                if("QZ_010,QZ_020_1,QZ_020_2,QZ_020_3".contains(file_type))
                                                {
                                                    newCachedPdfPath = newSignedPdfPath;
                                                    bRet=true;
                                                }
                                                else
                                                {
                                                    bRet = certPdf(dbTran, combineMap, newSignedPdfPath, newCachedPdfPath, pdfTmpJnxxNo, pdfTmpPath);
                                                }



                                                logger.info("---签章完成");
                                            }
                                            else
                                            {
                                                bRet = true;
                                            }

                                            if (bRet)
                                            {
                                                String caSignFlag = (String)combineMap.get("CA_SIGN");

                                                if ("0".equals(caSignFlag))
                                                {
                                                    newSignedPdfPath = newCachedPdfPath;
                                                }

                                                insSql = "SELECT NVL(MAX(SIGN_ORDER),0)+1 AS SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO=" + pdfTmpJnxxNo + " AND UUID !='" + uuidStr + "'  ";

                                                signOrder = dbTran.getFirstSQLFieldValue(insSql);

                                                logger.info("signOrder:" + signOrder + "--ajCode:" + ajCode + "--uuidStr:" + uuidStr);
                                                if (BasicStringUtil.isNotNullString(signOrder))
                                                {
                                                    insSql = "UPDATE COMBINE_PERSON_INFO SET SIGN_ORDER=" + signOrder + ",SIGN_FLAG=1 WHERE UUID='" + uuidStr + "' AND AJ_CODE = '" + ajCode + "' ";
                                                    if (dbTran.ExecuteUpdateOnlyoneSQL(insSql))
                                                    {
                                                        logger.info("insSql:" + insSql);

                                                        if (createImgJnxx(ajCode, "1"))
                                                        {
                                                            if (appendSignList(ajCode, "1", fileList))
                                                            {
                                                                if (appendSignedFile(ajCode, pdfTmpJnxxNo, newSignedPdfPath, pdfTmpOldName))
                                                                {
                                                                    if (appendSignedFile(newAjCode, pdfTmpJnxxNo, newSignedPdfPath, pdfTmpOldName))
                                                                    {
                                                                        bRet = true;
                                                                        if (bRet)
                                                                        {
                                                                            String getSignSql = "SELECT SIGN_FLAG FROM COMBINE_PERSON_INFO WHERE SIGN_FLAG=0 AND AJ_CODE = '" + ajCode + "'";
                                                                            Map allSignMap1 = dbTran.ExecuteSelectAllSQL(getSignSql);

                                                                            logger.info("allSignMap1:" + allSignMap1.toString());

                                                                            Map jnxxMap = dbTran.getSelectSQLFieldMap("SELECT FIELD01,FIELD03 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                                                                            Map signInfo = new HashMap();
                                                                            signInfo.put("FIELD01", (String)jnxxMap.get("FIELD01"));
                                                                            signInfo.put("BUSINESS_CODE", (String)jnxxMap.get("FIELD03"));
                                                                        }

                                                                    }
                                                                    else
                                                                    {
                                                                        System.out.println("4444444444444444");
                                                                    }
                                                                }
                                                                else System.out.println("3333333333333333");
                                                            }
                                                            else
                                                                System.out.println("222222222222222");
                                                        }
                                                        else
                                                            System.out.println("11111111111111111");
                                                    }
                                                }
                                            }
                                            else
                                            {
                                                System.out.println("签章失败");
                                            }
                                        }
                                        else
                                        {
                                            System.out.println("合成签字文件失败");
                                        }
                                    }
                                    catch (Exception ex)
                                    {
                                        bRet = false;
                                        logger.error("PDF电子签字出错!", ex);
                                        ex.printStackTrace();
                                    }
                                }
                            }
                        }
                    }
                }

                if (bRet)
                {
                    System.out.println(ajCode + "-提交!");
                    dbTran.commitTran();
                }
                else
                {
                    System.out.println(ajCode + "-回滚!");
                    dbTran.roolbackTran();
                }
            }
        }
        if (bRet)
        {
            retMap.put("result", String.valueOf(1));
            retMap.put("message", "上传加密包信息成功!");
        }
        else
        {
            String errMessage = "签名报错:" + actionMessage;
            retMap.put("result", String.valueOf(0));
            retMap.put("message", errMessage);
        }

        arg0.setAjaxContentType("text/html;charset=utf-8");
        arg0.setAjaxReturnMap(retMap);

        return bRet;
    }

    private static boolean createImgJnxx(String ajCode, String jnxxNo) {
        boolean flag = true;

        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr();
        String selectJnxxsql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO = 1";
        String selectAjsql = "SELECT AJ_YEAR,AJ_TYPE,AJ_BRANCH FROM  WHERE AJ_CODE='" + ajCode + "'";
        Map ajMap = dbExecuteTranMgr.getSelectSQLFieldMap(selectAjsql);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("");

        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
        dbField.addInsertField(new DbField("ITEM_ORDER", "99", "NUMBER"));
        dbField.addInsertField(new DbField("AJ_YEAR", (String)ajMap.get("AJ_YEAR")));
        dbField.addInsertField(new DbField("AJ_TYPE", (String)ajMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String)ajMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("JNXX_TITLE", "签字人信息"));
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

        if (dbExecuteTranMgr.isNotExistsData(selectJnxxsql)) {
            if (dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(createJnxx)) {
                logger.info("签字人图片信息目录创建成功!");
                flag = true;
            }
            else {
                logger.info("签字人图片信息目录创建失败---sql:" + createJnxx);
                flag = false;
            }
        }
        else logger.info("无签字人图片信息目录!无需创建");

        return flag;
    }

    public static boolean appendSignedFile(String oldAjCode, String jnxxNo, String signedFilePath, String signedFileName)
    {
        boolean bRet = false;

        docClient clientUtil = StrCutUtil.getDocClient();

        if (clientUtil == null)
        {
            logger.info("文档服务器连接失败!");
            return false;
        }

        logger.info("signedFilePath:" + signedFilePath);
        logger.info("oldAjCode:" + oldAjCode + "---jnxxNo:" + jnxxNo + "---signedFileName:" + signedFileName);

        if (BasicFileUtil.isExistFile(signedFilePath))
        {
            if (clientUtil.openDocument(oldAjCode, jnxxNo, 1))
            {
                clientUtil.setFileDesc(signedFileName);

                if (clientUtil.replaceFile(1, signedFilePath))
                {
                    bRet = true;
                    logger.info("文件上传成功!");
                }
                else
                {
                    logger.info("文件上传失败!" + clientUtil.getMessage());
                    bRet = false;
                }
            }
            else
            {
                logger.info("打开文档失败!" + clientUtil.getMessage());
                bRet = false;
            }

            clientUtil.closeDocument();
        }

        clientUtil.disConnectServer();

        return bRet;
    }

    public static boolean appendSignList(String newAjCode, String jnxxNo, List fileList)
    {
        boolean bRet = false;

        docClient clientUtil = StrCutUtil.getDocClient();

        if (clientUtil == null)
        {
            logger.info("文档服务器连接失败!");
            return false;
        }

        for (int i = 0; i < fileList.size(); i++)
        {
            if (i != 1)
            {
                String field = (String)fileList.get(i);
                logger.info("UploadSignPdfAction1:" + field);

                if (BasicFileUtil.isExistFile(field))
                {
                    if (clientUtil.openDocument(newAjCode, jnxxNo, 1))
                    {
                        if (clientUtil.appendFile(field))
                        {
                            bRet = true;
                            logger.info("文件上传成功!");
                        }
                        else
                        {
                            logger.info("文件上传失败!" + clientUtil.getMessage());
                            bRet = false;
                            break;
                        }
                    }
                    else
                    {
                        logger.info("打开文档失败!" + clientUtil.getMessage());
                        bRet = false;
                        break;
                    }

                    clientUtil.closeDocument();
                }
            }
        }

        clientUtil.disConnectServer();

        return bRet;
    }

    public static boolean certPdf(DBExecuteTranMgr dbTran, Map combineMap, String newPdfPath, String signPdf, String pdfTmpJnxxNo, String pdfTmpPath)
    {
        boolean bRet = false;

        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        String newPdf = signPdf;

        String selectCertNoSql = "SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfTmpJnxxNo;
        String certSN = dbTran.getFirstSQLFieldValue(selectCertNoSql);

        if (BasicStringUtil.isNullString(certSN))
        {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }

        try
        {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());

            if (BasicStringUtil.isNotNullString(certSN))
            {
                String[] split = certSN.split(",");

                for (int i = 0; i < split.length; i++)
                {
                    byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));

                    logger.info("签章规则编号:" + split[i]);

                    ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

                    logger.info("签章状态码：" + pdfSign.getStatusCode());
                    logger.info("签章状态信息：" + pdfSign.getStatusInfo());

                    System.out.println("签章状态码：" + pdfSign.getStatusCode());
                    System.out.println("签章状态信息：" + pdfSign.getStatusInfo());

                    if ("200".equals(pdfSign.getStatusCode()))
                    {
                        ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());

                        bRet = true;

                        newPdfPath = signPdf;
                    }
                    else
                    {
                        bRet = false;
                        break;
                    }
                }
            }
            else
            {
                System.out.println("签章规则编号未配置");
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        if (bRet)
        {
            combineMap.put("CA_SIGN", "0");
        }

        String certSnTwo = dbTran.getFirstSQLFieldValue("SELECT CERT_SN_TWO FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfTmpJnxxNo);
        if (BasicStringUtil.isNotNullString(certSnTwo))
        {
            logger.info(" 开始添加第二个签章-----------------------sql:  SELECT CERT_SN_TWO FROM LOAN_MAIN_AJXXNAME WHERE ID= " + pdfTmpJnxxNo);
            bRet = certTwoPdf(dbTran, combineMap, signPdf, newPdf, pdfTmpJnxxNo);
        }
        return bRet;
    }

    public static boolean certTwoPdf(DBExecuteTranMgr dbTran, Map combineMap, String newPdfPath, String signPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;
        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");

        String selectCertNoSql = "SELECT CERT_SN_TWO FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfTmpJnxxNo;
        String certSN = dbTran.getFirstSQLFieldValue(selectCertNoSql);
        if (BasicStringUtil.isNullString(certSN))
        {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }

        try
        {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());

            if (BasicStringUtil.isNotNullString(certSN))
            {
                String[] split = certSN.split(",");

                for (int i = 0; i < split.length; i++)
                {
                    byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));

                    logger.info("签章规则编号:" + split[i]);

                    ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

                    logger.info("签章状态码：" + pdfSign.getStatusCode());
                    logger.info("签章状态信息：" + pdfSign.getStatusInfo());

                    System.out.println("签章状态码：" + pdfSign.getStatusCode());
                    System.out.println("签章状态信息：" + pdfSign.getStatusInfo());

                    if ("200".equals(pdfSign.getStatusCode()))
                    {
                        ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());

                        bRet = true;

                        newPdfPath = signPdf;
                    }
                    else
                    {
                        bRet = false;
                        break;
                    }
                }
            }
            else
            {
                System.out.println("签章规则编号未配置");
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        if (bRet)
        {
            combineMap.put("CA_SIGN", "0");
        }

        return bRet;
    }

    public static boolean signPdf(String secretFilePath, String oldPdfPath, String newPdfPath)
    {
        boolean bRet = false;

        logger.info("加密包文件:" + secretFilePath);
        logger.info("源PDF文件:" + oldPdfPath);
        logger.info("新PDF文件:" + newPdfPath);

        System.out.println("加密包文件:" + secretFilePath);
        System.out.println("源PDF文件:" + oldPdfPath);
        System.out.println("新PDF文件:" + newPdfPath);
        try
        {
            String add = systemConfigMgr.getConfigString("ca.address");
            String port = systemConfigMgr.getConfigString("ca.port");
            String Channel = systemConfigMgr.getConfigString("ca.Channel");

            AnySignClientTool anySignClientTool = new AnySignClientTool(add, Integer.valueOf(port).intValue());
            List externalAnyWriteInfoList = new ArrayList();

            byte[] encDataBty = ClientUtil.readFileToByteArray(new File(secretFilePath));
            ExternalAnyWriteInfo externalAnyWriteInfo = null;
            externalAnyWriteInfo = new ExternalAnyWriteInfo();
            externalAnyWriteInfo.setChannel(Channel);

            ExternalEncryptPackageInfo encryptPackageInfo = new ExternalEncryptPackageInfo(encDataBty);

            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(oldPdfPath));
            List generatePDFInfoList = new ArrayList();
            GeneratePDFInfo generatePDFInfo1 = new GeneratePDFInfo();
            generatePDFInfo1.setDocContent(pdfBty);
            generatePDFInfo1.setDocumentExtType(DocumentExtType.PDF);
            generatePDFInfoList.add(generatePDFInfo1);

            List encryptPackageInfoList = new ArrayList();
            encryptPackageInfoList.add(encryptPackageInfo);
            externalAnyWriteInfo.setEncryptPackageInfoList(encryptPackageInfoList);
            externalAnyWriteInfo.setGeneratePDFInfoList(generatePDFInfoList);
            externalAnyWriteInfoList.add(externalAnyWriteInfo);

            long begin = System.currentTimeMillis();
            ChannelMessage message = anySignClientTool.anyWritePDFSignFacade(externalAnyWriteInfoList);

            long end = System.currentTimeMillis();

            logger.info("********************运行时间:" + (float)(end - begin) / 1000.0F + "s");
            logger.info("状态码：" + message.getStatusCode());

            System.out.println("********************运行时间:" + (float)(end - begin) / 1000.0F + "s");
            System.out.println("状态码：" + message.getStatusCode());

            Assert.assertEquals("200", message.getStatusCode());
            if ("200".equals(message.getStatusCode()))
            {
                logger.info("成功,PDF保存路径:" + newPdfPath);
                System.out.println("成功,PDF保存路径:" + newPdfPath);

                List messageBodyReferenceList = message.getMessageBodyReferenceList();
                MessageBodyReference messageBodyReference = null;

                for (int i = 0; i < messageBodyReferenceList.size(); i++)
                {
                    messageBodyReference = (MessageBodyReference)messageBodyReferenceList.get(i);
                    ClientUtil.writeByteArrayToFile(new File(newPdfPath), messageBodyReference.getFileBty());
                }
                bRet = true;
            }
            else
            {
                actionMessage = message.getStatusInfo();
                return false;
            }
        }
        catch (Exception ex)
        {
            logger.error("电子签名有误!");
            bRet = false;
        }

        return bRet;
    }

    public static boolean verifyPdf(String newPdfPath, String signOrder)
    {
        try
        {
            String address = systemConfigMgr.getConfigString("ca.pdfVerifyaddress");
            String port = systemConfigMgr.getConfigString("ca.pdfVerifyport");

            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());

            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));
            ChannelMessage message = anySignClientTool.pdfVerify(pdfBty);

            logger.info("状态码：" + message.getStatusCode());
            logger.info("状态信息：" + message.getStatusInfo());

            System.out.println("verifyPdf状态码：" + message.getStatusCode());
            System.out.println("verifyPdf状态信息：" + message.getStatusInfo());
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return true;
    }

    public File writeString2File(String Data, String filePath, Logger log)
    {
        BufferedReader bufferedReader = null;

        BufferedWriter bufferedWriter = null;

        File distFile = null;
        try
        {
            distFile = new File(filePath);

            if (!distFile.getParentFile().exists()) distFile.getParentFile().mkdirs();

            bufferedReader = new BufferedReader(new StringReader(Data));

            bufferedWriter = new BufferedWriter(new FileWriter(distFile));

            char[] buf = new char[1024];
            int len;
            while ((len = bufferedReader.read(buf)) != -1)
            {
                bufferedWriter.write(buf, 0, len);
            }

            bufferedWriter.flush();

            bufferedReader.close();

            bufferedWriter.close();
        }
        catch (Exception e)
        {
            log.info("信息写入临时文件出错" + e.toString());

            e.printStackTrace();
        }

        return distFile;
    }

    public boolean addJnxx(DBExecuteTranMgr dbTran, String ajCode, String signJnxxNo, String uuidStr, Vector vcFile)
    {
        boolean flag = false;

        String jnxxTitle = dbTran.getFirstSQLFieldValue("SELECT SIGN_NAME FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND UUID='" + uuidStr + "'");

        jnxxTitle = jnxxTitle + "签字文件";

        String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='" + jnxxTitle + "'");

        if (BasicStringUtil.isNullString(jnxxNo))
        {
            Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT MAX(JNXX_NO)+1 AS JNXX_NO,MAX(ITEM_ORDER)+1 AS ITEM_ORDER FROM  WHERE AJ_CODE='" + ajCode + "'");

            Map ajxxMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            String insSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_TITLE,FIELD01) VALUES('" + ajxxMap.get("AJ_CODE") + "'," + fieldMap.get("JNXX_NO") + "," + fieldMap.get("ITEM_ORDER") + ",'" + ajxxMap.get("AJ_YEAR") + "','" + ajxxMap.get("AJ_TYPE") + "','" + ajxxMap.get("AJ_BRANCH") + "','" + jnxxTitle + "','" + signJnxxNo + "')";

            if (dbTran.ExecuteUpdateOnlyoneSQL(insSql))
            {
                flag = true;
                jnxxNo = (String)fieldMap.get("JNXX_NO");
            }
            else
            {
                logger.error("添加签字文件目录失败！");
                flag = false;
            }
        }
        else
        {
            flag = true;
        }

        if (flag)
        {
            if (appendSignList(ajCode, jnxxNo, vcFile)) {
                flag = true;
            }
            else {
                flag = false;
            }
        }

        return flag;
    }

    public JSONObject getParameters(HttpServletRequest request) throws UnsupportedEncodingException, IOException
    {
        BufferedReader br = new BufferedReader(new InputStreamReader(request.getInputStream(), "utf-8"));
        StringBuffer sb = new StringBuffer("");
        String temp;
        while ((temp = br.readLine()) != null)
        {
            System.out.println(temp);
            sb.append(temp);
        }

        br.close();
        String acceptjson = sb.toString();
        logger.info("acceptjson:" + acceptjson);
        JSONObject jo = null;

        if (acceptjson != "")
        {
            jo = JSONObject.fromObject(acceptjson);
        }

        return jo;
    }

    public boolean isNeedQz(String ajCode)
    {
        return !DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND SIGN_FLAG=1");
    }

    public boolean delTempFile(List pdfList)
    {
        boolean res = false;
        for (int i = 0; i < pdfList.size(); i++)
        {
            BasicFileUtil.deleteFile((String)pdfList.get(i));
            res = true;
        }

        return res;
    }
}