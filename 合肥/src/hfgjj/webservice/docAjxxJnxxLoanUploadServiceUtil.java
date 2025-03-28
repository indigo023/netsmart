package hfgjj.webservice;
import org.apache.commons.codec.binary.Base64;
import basic.*;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.*;
import docftp.javaclient.docClient;
import hfgjj.webservice.util.BusinessUtil;
import hfgjj.webservice.util.GetBusiUtil;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class docAjxxJnxxLoanUploadServiceUtil {
    public static final Logger logger = Logger.getLogger(docAjxxJnxxLoanUploadServiceUtil.class.getName());
    public static final String bakSignFileJnxxNo = "1";
    //这里需要到systemconfig.xml中进行配置 <serverIp>http://192.168.0.248:8080</serverIp>
    public static final String linkUrl = systemConfigMgr.getConfigString("serverIp");
    //public static final String linkUrl = "http://192.168.0.248:8080";
    public static final String caAjBranch = "6100000001";
    public static final String caAjType = "ca_qz";
    public static final String fileType006 = "QZ_006";
    public static final String fileType016 = "QZ_016";
    public static final String tableName = "BASIC_QZ_INFO";
    public static final String formTableName = "BASIC_FORM_INFO";

    public static Map pdfMap = new HashMap();


    public String uploadCaFile(String field01, String fileType, String businessCode, String xmlSignDataBase64, String xml, String ywdata, String ajBranch) {

        logger.info("77777:----------------field01:" + field01 + ";fileType:" + fileType + ";businessCode:" + businessCode + ";xmlSignDataBase64:" + xmlSignDataBase64 + ";ywdata:" + ywdata + ";ajBranch:" + ajBranch);
        String retStr = null;
//        if("QZ_016".equals(fileType) || "QZ_006".equals(fileType))
//        {
//            retStr = uploadSignStampCaFile( field01,  fileType,  businessCode,  xmlSignDataBase64,  ywdata);
//        }
//        else
//        {

        logger.info("进入签字签章流程");

        synchronized ("onlyTwo") {

            retStr = uploadSignCaFile(field01, fileType, businessCode, xmlSignDataBase64, xml, ywdata, ajBranch);
//        }
        }
        return retStr;

    }

    public String uploadCaFileStamp(String field01, String fileType, String businessCode, String xmlSignDataBase64, String ywdata, String ajBranch) {


        logger.info("进入只盖章流程");

//        if("QZ_016".equals(fileType) || "QZ_006".equals(fileType))
//////        {

        String retStr = "";
        synchronized ("onlyOne") {
            retStr = uploadSignStampCaFile(field01, fileType, businessCode, xmlSignDataBase64, ywdata, ajBranch);
        }

//       }

        return retStr;

    }

    public String uploadSignCaFile(String field01, String fileType, String businessCode, String xmlSignDataBase64, String xml, String ywdata, String ajBranch) {
        boolean bRet = false;

        Map rtMap = new HashMap();
        Map docMap = new HashMap();

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docAjxxJnxxLoanUploadServiceUtil.class.getName());

        if (BasicStringUtil.isNotNullString(xml)) {
            logger.info("---进入有xmldata处理---");
        }
        logger.info("field01：" + field01 + "fileType：" + fileType + "businessCode：" + businessCode);
        logger.info("请求参数--------------------busiCode:" + businessCode + ",field01:" + field01 + ",ajBranch:" + ajBranch + ",jnxxno:" + fileType + ",xmlSignDataBase64:" + xmlSignDataBase64 + ",ywdate:" + ywdata);
        docMap.put("BUSINESS_CODE", businessCode);

        boolean flag = true;
        String ajType = "";
        if (BasicStringUtil.isNotNullString(businessCode, field01, fileType, xml)) {


            pdfMap.put("FIELD01", field01);
            pdfMap.put("BUSINESS_CODE", businessCode);
            pdfMap.put("AJ_BRANCH", ajBranch);
            pdfMap.put("FILE_TYPE", fileType);


            if (BusinessUtil.getAjTypeByBusiness(docMap)) {
                ajType = (String) docMap.get("AJ_TYPE");
                logger.info("ajType：" + ajType);
                if ("0".equals(ywdata)) {
                    logger.info("ywdata内容为0!");
                } else {
                    if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01 ='" + field01 + "' AND AJ_BRANCH = '" + ajBranch + "'")) {
                        logger.info("案卷已经存在无需创建!");
                    } else {
                        logger.info("ywdata内容为：" + ywdata);

                        Map childMap = JSONObject.fromObject(ywdata);
                        Map upperMap = new HashMap();

                        if (reserveMap(childMap, upperMap)) {
                            childMap.putAll(upperMap);

                        } else {
                            logger.info("业务ywdata的json转大写失败!");

                        }

                        childMap.put("BUSINESS_CODE", businessCode);
                        childMap.put("FIELD01", field01);
                        childMap.put("AJ_TYPE", ajType);

                        if (createTempAJ(childMap, dbTran)) {
                            logger.info("创建成功!");
                            flag = true;
                        } else {
                            logger.info("创建失败!childMap:" + childMap);
                            flag = false;
                            //-----创建失败，需要有一个状态aii。后面根据这个状态，进行判断是否进行后续操作
                        }


                    }
                }

                //--------------非空判断放在使用之前。
                String newAjCode = "";

                String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajType + "' AND FILE_TYPE='" + fileType + "'");

                //-------------这里没有加aj_branch。。。
                String checkAjxxSql = "SELECT AJ_CODE,AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "' AND AJ_BRANCH = '" + ajBranch + "'";
                Map oldAjxxMap = dbTran.getSelectSQLFieldMap(checkAjxxSql);

                String ajCode = "";
                String user = "";
                Map flzlGdMap = new TreeMap();

                //这里以后 需要先进行非空判断，再进行 size判断，否则容易空指针。
                if (oldAjxxMap != null) {
                    if (oldAjxxMap.size() > 0) {
                        ajCode = (String) oldAjxxMap.get("AJ_CODE");
                        user = (String) oldAjxxMap.get("AJ_SCANMAN");
                        logger.info("正式业务的:" + ajCode);
                        if (isExistSignInfo(ajCode, jnxxNo)) {

                            if (fileType006.equals(fileType) || fileType016.equals(fileType)) {
                                bRet = true;
                                rtMap.put("restype", "2");
                                rtMap.put("url", "");
                            } else {
                                bRet = true;
                                rtMap.put("restype", "1");
                                rtMap.put("url", linkUrl + "/docLoanSignAction.do?user=" + user + "&business_code=" + businessCode + "&flow_code=0&field01=" + field01 + "&jnxxNo=" + jnxxNo + "&aj_branch=" + ajBranch);
                            }
                            rtMap.put("code", "1");
                            rtMap.put("message", "抓取成功!");

                        } else if (xml != null) {
                            //--------这个sxszgjj.webservice.docAjxx 地方写错了，可能会导致classnotFound 。建议直接写成 类名.class.getName();
                            if (dbTran.beginTran(docAjxxJnxxLoanUploadServiceUtil.class.getName())) {
                                if (GetBusiUtil.getHaveAjNoDocCode(dbTran, docMap, caAjBranch, caAjType, BasicDateUtil.getCurrentYearString())) {
                                    newAjCode = (String) docMap.get("AJ_CODE");
                                    String newAjNo = (String) docMap.get("AJ_NO");

                                    logger.info("333:" + newAjCode + "===" + newAjNo);

                                    if (addNewAjxx(dbTran, docMap, caAjBranch, caAjType, newAjCode, newAjNo, ajCode)) {
                                        newAjCode = (String) docMap.get("NEW_AJ_CODE");

                                        if (UncompressZipSource(dbTran, xml, flzlGdMap, rtMap, ajType, ajCode, newAjCode, jnxxNo, xmlSignDataBase64)) {
                                            logger.info("flzlGdMap2:" + flzlGdMap);
                                            flzlGdMap.put("NEW_AJ_CODE", newAjCode);

                                            if (addJnxxRecord(dbTran, newAjCode, "1", "签名备份文件"))
                                                bRet = true;
                                            else
                                                logger.error("在备份案卷" + newAjCode + "上添加合成目录信息失败!");
                                        } else {
                                            bRet = false;  //**********************************这里没有 code和　ｍｅｓｓａｇｅ．
                                            rtMap.put("code", "0");
                                            rtMap.put("message", "1008--解压压缩包失败!!");
                                            logger.error("1008--解压压缩包失败!!");
                                        }
                                    } else {
                                        rtMap.put("code", "0");
                                        rtMap.put("message", "1009--创建备用案卷信息失败!");
                                        logger.error("1009--创建备用案卷信息失败!");
                                    }
                                }

                                if (bRet) {
                                    dbTran.commitTran();
                                } else {
                                    dbTran.roolbackTran();

                                }

                                if (bRet) {
                                    bRet = false;

                                    String makePdfFile = makePdfFile(flzlGdMap);

                                    logger.info("makePdfFile:PDF存放路径：===" + makePdfFile);

                                    if ((BasicStringUtil.isNotNullString(makePdfFile)) && (BasicFileUtil.isExistFile(makePdfFile))) {
                                        bRet = true;

                                        if (insertFile(dbTran, makePdfFile, flzlGdMap, jnxxNo)) {
                                            bRet = true;
                                            rtMap.put("code", "1");
                                            rtMap.put("message", "抓取成功!");
                                            rtMap.put("restype", "1");
                                            rtMap.put("url", linkUrl + "/docLoanSignAction.do?user=" + user + "&business_code=" + businessCode + "&flow_code=0&field01=" + field01 + "&jnxxNo=" + jnxxNo + "&aj_branch=" + ajBranch);


                                        } else {
                                            bRet = false;

                                            rtMap.put("code", "0");
                                            rtMap.put("message", "1007--存在文件追加失败!");
                                            logger.error("1007--存在文件追加失败！");
                                        }
                                    } else {
                                        bRet = false;

                                        rtMap.put("code", "0");
                                        rtMap.put("message", "1007--生成回执凭证失败!");
                                        logger.error("1007--生成回执凭证失败!");
                                    }
                                }
                            }
                        } else {
                            rtMap.put("code", "0");
                            rtMap.put("message", "3000-传输xml为空!");
                        }
                    } else {
                        rtMap.put("code", "0");
                        rtMap.put("message", "5002-该业务未采集，档案系统不存在该档案[FIELD01]=" + field01 + ";sql:" + checkAjxxSql);
                    }
                } else {
                    rtMap.put("code", "0");
                    rtMap.put("message", "5002-该业务未采集，档案系统不存在该档案[FIELD01]=" + field01);
                }


            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "3000-该业务代码在档案系统未配置!");
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1004-业务代码或流水号等参数为空!");
        }

        Element root = DocumentHelper.createElement("root");

        root.addElement("code").addText((String) rtMap.get("code"));
        root.addElement("msg").addText((String) rtMap.get("message"));

        if ("1".equals(rtMap.get("code"))) {
            root.addElement("restype").addText((String) rtMap.get("restype"));
            root.addElement("url").addText((String) rtMap.get("url"));
        }

        Document document = DocumentHelper.createDocument(root);

        logger.info("返回报文=" + document.asXML());
        return document.asXML();
    }


    //---try chach + finlly
    private boolean downLoadByUrl(String urlStr, String fileName, String savePath)
            throws IOException {
        FileOutputStream fos = null;
        InputStream inputStream = null;
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setConnectTimeout(5000);

            conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");

            inputStream = conn.getInputStream();

            byte[] getData = readInputStream(inputStream);

            File saveDir = new File(savePath);
            if (!saveDir.exists()) {
                saveDir.mkdir();
            }

            //File file = new File(saveDir + File.separator + fileName);　　　***********************************不要拼接。
            File file = new File(BasicFileUtil.getMakeStandardFilePath(savePath, fileName));
            fos = new FileOutputStream(file);
            fos.write(getData);
            if (fos != null) {
                fos.close();
            }

            if (inputStream != null) {
                inputStream.close();
            }

            logger.info("info:" + url + " download success");
            return true;
        } catch (Exception localException) {
            logger.info("下载图片出现异常");
        } finally {


            try {
                if (fos != null) {
                    fos.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }


            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return false;
    }

    private byte[] readInputStream(InputStream inputStream) {
        byte[] buffer = new byte[1024];
        int len = 0;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            while ((len = inputStream.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            bos.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return bos.toByteArray();
    }

    public boolean isExistSignInfo(String ajCode, String jnxxNo) {
        return DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
    }

    private boolean addNewAjxx(DBExecuteTranInterface dbTran, Map fieldMap, String ajBranch, String ajType, String newAjCode, String ajNo, String oldAjCode) {
        boolean bRet = false;

        fieldMap.put("NEW_AJ_CODE", newAjCode);
        fieldMap.put("NEW_AJ_BRANCH", ajBranch);
        fieldMap.put("NEW_AJ_TYPE", ajType);
        fieldMap.put("NEW_AJ_NO", ajNo);


        String insertSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15) ";
        insertSql = insertSql + " SELECT '{:NEW_AJ_CODE}',AJ_NAME,AJ_YEAR,AJ_DATE,'{:NEW_AJ_TYPE}','{:NEW_AJ_BRANCH}','{:NEW_AJ_NO}',AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15 ";
        insertSql = insertSql + " FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + oldAjCode + "' ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, fieldMap))) {
            bRet = true;
            fieldMap.put("NEW_AJ_CODE", newAjCode);
        } else {
            bRet = false;
        }
        return bRet;
    }

    private boolean UncompressZipSource(DBExecuteTranInterface dbTran, String fileSourceByBase64, Map flzlGdMap, Map rtMap, String ajType, String ajCode, String newAjCode, String jnxxNo, String xmlSignDataBase64) {
        boolean bRet = false;

        String filePath = BusinessUtil.getRootTempPath();

        String addFilePath = BasicFileUtil.getMakeStandardFilePath(filePath, BasicDateUtil.getCurrentDateString());
        logger.info("addFilePath:====" + addFilePath);
        if (BasicFileUtil.makeDirectory(addFilePath)) {
            String xmlFilePathName = getxmlFileFromData(fileSourceByBase64, ajCode, addFilePath);

            if (BasicStringUtil.isNotNullString(xmlFilePathName)) {
                String pdfName = ajCode + "-" + BasicStringUtil.getRandomString(4) + ".pdf";  // ************************改下吧，唉，
                logger.info("pdfName===：" + pdfName);
                //boolean pdfflag = downLoadByUrl(xmlSignDataBase64, pdfName, addFilePath);


                boolean createPdfFlag = createPdf(xmlSignDataBase64, ajCode, pdfName, addFilePath, rtMap, dbTran);


                if (createPdfFlag) {
                    Map gdMap = getDataFromXml(dbTran, xmlFilePathName, ajCode, jnxxNo, pdfName);

                    if ((gdMap != null) && (gdMap.size() > 0)) {
                        flzlGdMap.putAll(gdMap);
                        flzlGdMap.put("PDFPath", addFilePath);
                        logger.info("UncompressZipSource.flzlGdMap:" + flzlGdMap);

                        if (addXmlJnxxInfo(dbTran, flzlGdMap, ajCode, newAjCode, jnxxNo)) {
                            bRet = true;
                        } else {
                            rtMap.put("code", "0");
                            rtMap.put("message", "1001--添加XML中目录失败!");
                            logger.error("1001--XML中目录插入失败!");
                        }
                    }
                } else {
                    rtMap.put("code", "0");
                    rtMap.put("message", "1001--PDF文件固化失败!");
                    logger.error("1001--PDF文件固化失败!");

                    //************这里加一个log输出。
                }
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "1001--接收xml文件失败了!");
                logger.error("1001--接收xml文件失败了!");
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1001--添加XMLPDF文件存放文件夹失败!");
            logger.error("1001--添加XMLPDF文件存放文件夹失败!");
        }

        return bRet;
    }

    private boolean createPdf(String xmlSignDataBase64, String ajCode, String pdfName, String addFilePath, Map rtMap, DBExecuteTranInterface dbTran) {
        boolean flag = false;
        String SignmlFilePathName = getxmlFileFromData(xmlSignDataBase64, ajCode, addFilePath);//签字数据base64转XML
        if (BasicFileUtil.isExistFile(SignmlFilePathName)) {
            if (getSingDataFromXml(SignmlFilePathName, rtMap, dbTran)) {//XML获取数据插入表
                if (guhuaPdfFile(pdfName, addFilePath,dbTran)) {//固化PDF
                    flag = true;
                } else {
                    rtMap.put("code", "0");
                    rtMap.put("message", "1001--PDF固化失败!");
                    logger.error("1001--PDF固化失败!");
                }
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "1001--XML获取数据插入表!");
                logger.error("1001--XML获取数据插入表!");
            }

        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1001--签字数据base64转XML失败!");
            logger.error("1001--签字数据base64转XML失败!");
        }


        return flag;
    }

    //固化pdf
    private boolean guhuaPdfFile(String pdfName, String addFilePath, DBExecuteTranInterface dbTran) {
        logger.info("---pdfMap---"+pdfMap);
        String Vname = (String) pdfMap.get("FILE_TYPE");

        String filePath = BasicFileUtil.getMakeStandardFilePath(addFilePath, pdfName);
        logger.info("---filePath---"+filePath);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(Vname);
        File outFile = new File(filePath);

        Map dataMap = new HashMap();
        String sql="SELECT * FROM " + tableName + " WHERE FIELD01='" + pdfMap.get("FIELD01") + "' AND AJ_BRANCH='" + pdfMap.get("AJ_BRANCH") + "' AND BUSINESS_CODE ='" + pdfMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '"+pdfMap.get("FILE_TYPE")+"'";
        logger.info("sql---"+sql);

        dataMap= dbTran.getSelectSQLFieldMap(sql);

        //通过map数据固化PDF
        logger.info("---dataMap---"+dataMap);
        boolean bRet = tmpField.writePdfTemplateFile(outFile, dataMap);

        if (bRet) {
            logger.info("固化PDF状态---:" + bRet);

            return true;
        }

        return false;
    }

    private boolean getSingDataFromXml(String signxmlFilePathName, Map rtMap, DBExecuteTranInterface dbTran) {

        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(signxmlFilePathName);
        } catch (DocumentException localDocumentException) {
            rtMap.put("code", Integer.valueOf(0));
            rtMap.put("message", "读取xml配置失败!");
            logger.info("读取xml配置文件失败");
        }


        List flzlList = document.selectNodes("/flzlGD/data");

        int dataNum = 0;
        Element flzlElement = (Element) flzlList.get(0);
        dataNum= flzlElement.elements().size();
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName, "ID");
        dbField.addInsertField(new DbField("FIELD01", (String) pdfMap.get("FIELD01")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", (String) pdfMap.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) pdfMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("FILE_TYPE", (String) pdfMap.get("FILE_TYPE")));

        String id = dbTran.getSequence("S_" + tableName);
        logger.info("------------------------插入ID-----------------------------"+id);
        dbField.addInsertField(new DbField("ID", id));

        String colName = "";
        String colValue = "";

        for (int i = 1; i <= dataNum; i++) {
            colName = "data" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            colValue = "data_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");

            dbField.addInsertField(new DbField(colName, flzlElement.elementTextTrim(colValue)));
        }

        String insertSql = dbField.getInsertSql();
        logger.info("获取到的插入sql为:" + insertSql);
        String selectSql = "SELECT ID FROM " + tableName + " WHERE FIELD01='" + pdfMap.get("FIELD01") + "' AND AJ_BRANCH='" + pdfMap.get("AJ_BRANCH") + "' AND BUSINESS_CODE ='" + pdfMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '"+pdfMap.get("FILE_TYPE")+"'";
        String updateSql = "UPDATE " + tableName + " SET FIELD01='" + pdfMap.get("FIELD01") + "-BAK' WHERE FIELD01='" + pdfMap.get("FIELD01") + "' AND AJ_BRANCH='" + pdfMap.get("AJ_BRANCH") + "' AND BUSINESS_CODE ='" + pdfMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '"+pdfMap.get("FILE_TYPE")+"'";

        boolean flag = false;
        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectSql))) {
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                logger.info("------历史数据作废");
            } else {
                logger.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateSql);
            }
        }
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            logger.info("------记录签字固化数据成功了");
            pdfMap.put("ID", id);
            flag = true;
        } else {
            logger.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
            flag = false;
        }


        //批量提取业务表格区数据
        if ("TIQU_BATCH".equals(pdfMap.get("BUSINESS_CODE"))){

            List formList = document.selectNodes("/flzlGD/form/form_data");
            Element formElement;
            int formDataNum;
            DbFieldSqlUtil dbFieldForm;

            String selectFormSql = "SELECT ID FROM " + formTableName + " WHERE FIELD01='" + pdfMap.get("FIELD01") + "' AND AJ_BRANCH='" + pdfMap.get("AJ_BRANCH") + "' AND BUSINESS_CODE ='" + pdfMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '"+pdfMap.get("FILE_TYPE")+"'";
            String updateFormSql = "UPDATE " + formTableName + " SET FIELD01='" + pdfMap.get("FIELD01") + "-BAK' WHERE FIELD01='" + pdfMap.get("FIELD01") + "' AND AJ_BRANCH='" + pdfMap.get("AJ_BRANCH") + "' AND BUSINESS_CODE ='" + pdfMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '"+pdfMap.get("FILE_TYPE")+"'";



            if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectFormSql))) {
                if (dbTran.ExecuteUpdateSQL(updateFormSql)>0) {
                    logger.info("------历史数据作废");
                } else {
                    logger.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateFormSql);
                }
            }
            for (int j = 0;j < formList.size();j++){
                formElement = (Element) formList.get(j);
                formDataNum= formElement.elements().size();

                dbFieldForm = new DbFieldSqlUtil(formTableName, "ID");
                String idForm = dbTran.getSequence("S_" + formTableName);
                dbFieldForm.addInsertField(new DbField("ID", idForm));
                dbFieldForm.addInsertField(new DbField("FIELD01", (String) pdfMap.get("FIELD01")));
                dbFieldForm.addInsertField(new DbField("BUSINESS_CODE", (String) pdfMap.get("BUSINESS_CODE")));
                dbFieldForm.addInsertField(new DbField("AJ_BRANCH", (String) pdfMap.get("AJ_BRANCH")));
                dbFieldForm.addInsertField(new DbField("FILE_TYPE", (String) pdfMap.get("FILE_TYPE")));


                String formColName = "";
                String formColValue = "";

                for (int k = 1; k <= formDataNum; k++) {
                    formColName = "data" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    formColValue = "data_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    dbFieldForm.addInsertField(new DbField(formColName, formElement.elementTextTrim(formColValue)));
                }

                String insertFormSql = dbFieldForm.getInsertSql();
                logger.info("获取到的表格区插入sql为:" + insertFormSql);


                if (dbTran.ExecuteUpdateOnlyoneSQL(insertFormSql)) {
                    logger.info("------记录签字固化数据成功了");
                    flag = true;
                } else {
                    logger.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertFormSql);
                    flag = false;
                    break;
                }
            }

        }

        return flag;


    }


    private boolean downloadxmlSignDataBase64(Map flzlGdMap, Map rtMap, String ajCode, String xmlSignDataBase64, DBExecuteTranMgr dbTran, String fileType) {
        boolean bRet = false;

        String filePath = BusinessUtil.getRootTempPath();   //--- 看下逻辑，如果可以，可以直接通过基类获取root路径，再拼接上temp。

        String addFilePath = BasicFileUtil.getMakeStandardFilePath(filePath, BasicDateUtil.getCurrentDateString());//-----改下
        logger.info("1111-addFilePath:====" + addFilePath);
        if (BasicFileUtil.makeDirectory(addFilePath)) {

            String pdfName = ajCode + "-" + BasicStringUtil.getRandomString(4) + ".pdf"; // -----改下

            //boolean pdfflag = downLoadByUrl(xmlSignDataBase64, pdfName, addFilePath);

            boolean createPdfFlag = createPdf(xmlSignDataBase64, ajCode, pdfName, addFilePath, rtMap, dbTran);

            logger.info("createPdfFlag---" + createPdfFlag);
            if (createPdfFlag) {
                flzlGdMap.put("PDF_PATH", addFilePath);
                flzlGdMap.put("PDF_NAME", pdfName);
                logger.info("1001--10011111--PDF文件下载成功!");
                bRet = true;
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "10011111--PDF文件下载失败了!");
                logger.error("1001--10011111--PDF文件下载失败了!");
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1001--添加XMLPDF文件存放文件夹失败!");
            logger.error("1001--添加XMLPDF文件存放文件夹失败!");
        }
        return bRet;
    }


    private boolean addXmlJnxxInfo(DBExecuteTranInterface dbTran, Map flzlGdMap, String ajCode, String newAjCode, String jnxxNo) {
        boolean bRet = false;

        String getAjxxSql = "SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}' ";
        String insJnxxSql1 = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql1 = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO='{:JNXX_NO}'";

        String insJnxxSql2 = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:NEW_AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql2 = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:NEW_AJ_CODE}' AND JNXX_NO='{:JNXX_NO}'";

        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getAjxxSql, flzlGdMap));
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);

        Map jnxxMap = new TreeMap();
        jnxxMap.put("AJ_CODE", ajCode);
        jnxxMap.put("NEW_AJ_CODE", newAjCode);
        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("ITEM_ORDER", fieldMap.get("ITEM_ORDER"));
        jnxxMap.put("JNXX_TITLE", fieldMap.get("NAME"));

        if (ajxxMap.size() > 0) {
            if (dbTran.isExistsData(BasicParamString.getParseString(exiJnxxSql1, jnxxMap))) {
                bRet = true;
            } else {
                logger.info(BasicParamString.getParseString(insJnxxSql1, jnxxMap, ajxxMap));
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql1, jnxxMap, ajxxMap))) {
                    logger.info("正常案卷[" + ajCode + "]目录插入成功");
                    bRet = true;
                } else {
                    bRet = false;
                }
            }

            if (bRet) {
                bRet = false;

                if (dbTran.isExistsData(BasicParamString.getParseString(exiJnxxSql2, jnxxMap))) {
                    bRet = true;
                } else {
                    logger.info(BasicParamString.getParseString(insJnxxSql2, jnxxMap, ajxxMap));
                    if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql2, jnxxMap, ajxxMap))) {
                        if (addCombineAjxxInfo(dbTran, jnxxMap, ajCode, newAjCode)) {
                            if (addSignPersonInfo(dbTran, flzlGdMap, jnxxNo)) {
                                bRet = true;
                            } else {
                                bRet = false;
                                logger.error("1002--添加XML中签名人数据信息失败!");
                            }
                        } else {
                            logger.error("添加备份案卷[" + newAjCode + "]的备份信息失败!");
                            bRet = false;
                        }
                    } else {
                        bRet = false;
                    }
                }
            }
        }
        return bRet;
    }

    public static Map getDataFromXml(DBExecuteTranInterface dbTran, String xmlPath, String ajCode, String jnxxnum, String filemc) {
        HashMap zipDataMap = new HashMap();
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(xmlPath));

            if (document != null) {
                String sfzh = null;
                String xingming = null;
                String sfbm = "";
                Element flzlElement = null;
                String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();

                zipDataMap.put("FIELD01", field01);
                zipDataMap.put("AJ_CODE", ajCode);

                List flzlList1 = document.selectNodes("/flzlGD/person/signperson");
                zipDataMap.put("FLZL_SIZE", String.valueOf(flzlList1.size()));

                for (int i = 0; i < flzlList1.size(); i++) {
                    flzlElement = (Element) flzlList1.get(i);

                    sfzh = flzlElement.elementTextTrim("sfzh");
                    zipDataMap.put("SFZH-" + i, sfzh);
                    xingming = flzlElement.elementTextTrim("xingming");
                    zipDataMap.put("XINGMING-" + i, xingming);
                    sfbm = flzlElement.elementTextTrim("sfbm");
                    zipDataMap.put("SFBM-" + i, sfbm);
                }

                zipDataMap.put("JNXX_NO_STR", jnxxnum);
                zipDataMap.put("FILE_NAME_STR", filemc);

                logger.info("FileMergingUtil.getDataFromXml.zipDataMap:" + zipDataMap);
            }
        } catch (DocumentException e) {
            e.printStackTrace();
            zipDataMap = null;
        }

        return zipDataMap;
    }

    private boolean addCombineAjxxInfo(DBExecuteTranInterface dbTran, Map jnxxMap, String ajCode, String newAjCode) {
        boolean bRet = false;

        String existSql = "SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, jnxxMap))) {
            bRet = true;
        } else {
            String insertSql = "INSERT INTO COMBINE_AJXX_INFO(AJ_CODE,NEW_AJ_CODE,JNXX_NO) VALUES('{:AJ_CODE}', '{:NEW_AJ_CODE}',{:JNXX_NO})";
            logger.info("insertSql1:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, jnxxMap))) {
                bRet = true;
            } else {
                bRet = false;
                logger.error(BasicParamString.getParseString("插入表【COMBINE_AJXX_INFO】数据中AJ_CODE{:AJ_CODE},JNXX_NO{:JNXX_NO}失败!", jnxxMap));
            }
        }
        return bRet;
    }

    public static boolean addSignPersonInfo(DBExecuteTranInterface dbTran, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;
        logger.info("1111111111111111111111111111");
        String insertSql = "INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_CARD,SIGN_NAME,RELATION_NAME,UUID,CARD_TYPE,JNXX_NO) VALUES('{:AJ_CODE}','{:SFZH}','{:XINGMING}','{:SFBM}','{:UUID}','1',{:JNXX_NO})";
        String existSql = "SELECT UUID FROM COMBINE_PERSON_INFO WHERE UUID='{:UUID}'";

        Map personMap = new HashMap();

        String sfzh = "";
        String xingMing = "";
        String sfbm = "";

        String ajCode = (String) flzlGdMap.get("AJ_CODE");
        String flzlSize = (String) flzlGdMap.get("FLZL_SIZE");
        logger.info("flzlGdMap:" + flzlGdMap);
        logger.info("flzlSize:" + flzlSize);

        for (int i = 0; i < BasicNumberUtil.getNumber(flzlSize); i++) {
            sfzh = (String) flzlGdMap.get("SFZH-" + i);
            xingMing = (String) flzlGdMap.get("XINGMING-" + i);
            sfbm = (String) flzlGdMap.get("SFBM-" + i);

            personMap.put("SFZH", sfzh);
            personMap.put("XINGMING", xingMing);
            personMap.put("SFBM", sfbm);
            personMap.put("AJ_CODE", ajCode);
            personMap.put("JNXX_DATE", BasicDateUtil.getCurrentDateString());
            personMap.put("JNXX_NO", jnxxNum);
            logger.info("appendFlzl.jnxxMap:" + personMap);

            personMap.put("UUID", UUID.randomUUID().toString());
            if (dbTran.isExistsData(BasicParamString.getParseString(existSql, personMap))) {
                bRet = true;
            } else if (BasicStringUtil.isNotNullString(xingMing)) {
                logger.info(BasicParamString.getParseString(insertSql, personMap));
                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, personMap))) {
                    bRet = true;
                    logger.info("插入表【COMBINE_PERSON_INFO】数据成功");
                } else {
                    bRet = false;
                    break;
                }
            }
        }

        return bRet;
    }

    public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajCode, String flzlNo, String flzlMc) {
        boolean bRet = false;

        String selSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;
        if (dbTran.isExistsData(selSql)) {
            logger.info("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
            bRet = true;
        } else {
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT NVL(MAX(ITEM_ORDER),0)+1 FROM  WHERE AJ_CODE='" + ajCode + "'");

            if (BasicStringUtil.isNullString(itemOrder)) {
                itemOrder = "1";
            }
            Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

            logger.info("-----------------------------------fieldMap:" + fieldMap);
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
            dbField.addInsertField(new DbField("AJ_CODE", (String) fieldMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) fieldMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) fieldMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) fieldMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("AJ_ONEEVENT", (String) fieldMap.get("AJ_ONEEVENT")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) fieldMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("JNXX_NO", flzlNo));
            dbField.addInsertField(new DbField("JNXX_TITLE", flzlMc));
            dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder));

            bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }

        return bRet;
    }

    public String makePdfFile(Map flzlGdMap) {
//        ((String)flzlGdMap.get("JNXX_NO_STR"));

        String fileNameStr = (String) flzlGdMap.get("FILE_NAME_STR");

        String pdfPath = (String) flzlGdMap.get("PDFPath");
        String filePath = BasicFileUtil.getMakeStandardFilePath(pdfPath, fileNameStr);

        logger.info("makePdfFile:" + filePath);

        return filePath;
    }

    public static boolean reserveMap(Map childMap, Map upperMap) {
        Iterator it = childMap.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry pairs = (Map.Entry) it.next();
            String entryKey = (String) pairs.getKey();
            String entryValue = (String) pairs.getValue();
            logger.info(entryKey + "---" + entryValue);

            upperMap.put(entryKey.toUpperCase(), entryValue);
        }

        return true;
    }

    public static boolean insertFile(DBExecuteTranInterface dbTran, String makePdfFile, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;

        docClient client = BusinessUtil.getDocClient();

        if (client == null) {
            logger.error("文档服务器连接失败");
            return false;
        }

        String ajCode = (String) flzlGdMap.get("AJ_CODE");

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + BasicStringUtil.getRandomString(4)+"3.pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                logger.info("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  成功!");
                bRet = true;
            } else {
                logger.error("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  失败!" + client.getMessage());
                bRet = false;
            }
        } else {
            bRet = true;
        }
        logger.info("ajCode-"+ajCode+"-jnxxNum-"+jnxxNum);
        if ((bRet) && (client.openDocument(ajCode, jnxxNum, 1))) {
            if (BasicFileUtil.isExistFile(makePdfFile)) {
                client.setFileDesc(pdfName3);
                if (client.appendFile(makePdfFile)) {
                    bRet = true;
                    logger.info("文件上传成功!");
                } else {
                    logger.error("文件上传失败!" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                logger.error("文件不存在!" + makePdfFile);
            }
            client.closeDocument();
            //********************************关闭要放在这儿。

        } else {
            logger.error("打开文档失败!" + client.getMessage());
            bRet = false;
        }


        client.disConnectServer();

        if (bRet) {
            //String srcFolder = systemConfigMgr.getConfigString("ca.tempPath") + "/" + ajCode;   **************不要用斜杠。
            String srcFolder = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootTempPath(), ajCode);
            logger.info("srcFolder:" + srcFolder);

            String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

            Map paraMap = new HashMap();
            paraMap.put("AJ_CODE", flzlGdMap.get("NEW_AJ_CODE"));
            paraMap.put("JNXX_NO", jnxxNum);
            paraMap.put("FILE_TYPE", "pdf");
            paraMap.put("PDF_PATH", srcFolder);
            paraMap.put("PDF_NAME", pdfName3);
            paraMap.put("PDF_NEWNAME", newPdfName3);
            paraMap.put("SIGN_FLAG", "0");

            logger.info("paraMap:" + paraMap);
            if (addCombineInfo(dbTran, paraMap)) {
                bRet = backAjxxAppendFile(dbTran, flzlGdMap, makePdfFile, jnxxNum, pdfName3);
            } else {
                bRet = false;
            }
        }

        return bRet;
    }

    private static boolean addCombineInfo(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;

        String existSql = "SELECT AJ_CODE FROM COMBINE_PDF_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String updateSql = "UPDATE COMBINE_PDF_INFO SET FILE_TYPE='{:FILE_TYPE}',PDF_NEWNAME='{:PDF_NEWNAME}',PDF_NAME='{:PDF_NAME}',SIGN_FLAG={:SIGN_FLAG} WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String addCombineSql = "INSERT INTO COMBINE_PDF_INFO(AJ_CODE,JNXX_NO,FILE_TYPE,PDF_NAME,SIGN_FLAG,PDF_NEWNAME,PDF_PATH) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:FILE_TYPE}','{:PDF_NAME}',{:SIGN_FLAG},'{:PDF_NEWNAME}','{:PDF_PATH}')";
        logger.info(BasicParamString.getParseString(addCombineSql, paraMap));
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
            logger.info("COMBINE_PDF_INFO表存在数据!");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, paraMap));
        } else {
            logger.info("COMBINE_PDF_INFO表不存在数据!");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
        }

        logger.info("bRet:" + bRet);

        return bRet;
    }

    public static boolean
    backAjxxAppendFile(DBExecuteTranInterface dbTran, Map flzlGdMap, String makePdfFile, String jnxxNum, String pdfName3) {
        boolean bRet = false;

        docClient client = BusinessUtil.getDocClient();

        if (client == null) {
            logger.error("文档服务器连接失败");
            return false;
        }

        String ajCode = (String) flzlGdMap.get("NEW_AJ_CODE");
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                logger.info("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  成功!");
                bRet = true;
            } else {
                logger.error("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  失败!" + client.getMessage());
                bRet = false;
            }
        } else {
            bRet = true;
        }
        if ((bRet) && (client.openDocument(ajCode, jnxxNum, 1))) {
            if (BasicFileUtil.isExistFile(makePdfFile)) {
                client.setFileDesc(pdfName3);
                if (client.appendFile(makePdfFile)) {
                    bRet = true;
                    logger.info("备份文件上传成功!");
                } else {
                    logger.error("备份文件上传失败!" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                logger.error("文件不存在!" + makePdfFile);
            }

            client.closeDocument();

            //*********************关闭放在这儿


        } else {
            logger.error("打开文档失败!" + client.getMessage());
            bRet = false;
        }

        client.disConnectServer();

        return bRet;
    }

    private String getxmlFileFromData(String xmlData, String aj_code, String addFilePath) {
        String filePath = "";
        try {
            filePath = addFilePath;

            String fileName = aj_code + "-" + BasicStringUtil.getRandomString(4) + ".xml";

            String filePathName = BasicFileUtil.getMakeStandardFilePath(filePath, fileName);

            decoderBase64File(xmlData, filePathName);
            if (BasicFileUtil.isExistFile(filePathName)) {
                return filePathName;
            }
            logger.info("接收xml文件失败了");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("程序未知异常002", e);
        }

        return null;
    }

    public static boolean decoderBase64File(String base64String, String outFilePath) {
        BufferedOutputStream out = null;
        try {
            out = new BufferedOutputStream(new FileOutputStream(outFilePath));
            out.write(Base64.decodeBase64(base64String));
            out.flush();
            out.close();//*********************************增加finally
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

        return false;
    }

    public boolean createTempAJ(Map dataMap, DBExecuteTranMgr dbExecuteTranMgr) {
        boolean isSuccess = false;
        Map ajxxMap = new HashMap();

        ajxxMap.putAll(dataMap);
        ajxxMap.put("mode", "SCAN");
        ajxxMap.put("AJ_YEAR", BasicDateUtil.getCurrentYearString());
        ajxxMap.put("AJ_DATE", (String) dataMap.get("aj_date"));
        ajxxMap.put("AJ_BRANCH", (String) dataMap.get("aj_branch"));
        ajxxMap.put("AJ_SCANBRANCH", (String) dataMap.get("aj_scanbranch"));
        ajxxMap.put("AJ_NAME", (String) dataMap.get("aj_name"));
        ajxxMap.put("FIELD01", (String) dataMap.get("FIELD01"));
        ajxxMap.put("BUSINESS_CODE", (String) dataMap.get("BUSINESS_CODE"));
        ajxxMap.put("user", (String) dataMap.get("aj_scanman"));
        ajxxMap.put("FLOW_CODE", "create");

        logger.info(ajxxMap.toString());

        String newBusinessCode = (String) dataMap.get("BUSINESS_CODE");

        docAjxxJnxxCreateUtil sc = new docAjxxJnxxCreateUtil(dbExecuteTranMgr);

        if (sc.createDocument(newBusinessCode, ajxxMap, null)) {
            isSuccess = true;
        } else {
            logger.error(sc.getMessage());
        }

        return isSuccess;
    }


    public String uploadSignStampCaFile(String field01, String fileType, String businessCode, String xmlSignDataBase64, String ywdata, String ajBranch) {
        boolean bRet = false;

        Map rtMap = new HashMap();
        Map docMap = new HashMap();

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docAjxxJnxxLoanUploadServiceUtil.class.getName());

        logger.info("---进入无xmldata处理---");
        logger.info("field01：" + field01 + "fileType：" + fileType + "businessCode：" + businessCode);
        logger.info("请求参数--------------------busiCode:" + businessCode + ",field01:" + field01 + ",ajBranch:" + ajBranch + ",jnxxno:" + fileType + ",xmlSignDataBase64:" + xmlSignDataBase64 + ",ywdate:" + ywdata);

        docMap.put("BUSINESS_CODE", businessCode);

        String ajType = "";
        if (BasicStringUtil.isNotNullString(businessCode, field01, fileType)) {

            pdfMap.put("FIELD01", field01);
            pdfMap.put("BUSINESS_CODE", businessCode);
            pdfMap.put("AJ_BRANCH", ajBranch);
            pdfMap.put("FILE_TYPE", fileType);

            if (BusinessUtil.getAjTypeByBusiness(docMap)) {
                ajType = (String) docMap.get("AJ_TYPE");

                logger.info("ajType：" + ajType);
                if ("0".equals(ywdata)) {
                    logger.info("ywdata内容为0!");
                } else {
                    if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01 ='" + field01 + "' AND AJ_BRANCH = '" + ajBranch + "'")) {
                        logger.info("案卷已经存在无需创建!");
                    } else {
                        logger.info("ywdata内容为：" + ywdata);

                        Map childMap = JSONObject.fromObject(ywdata);
                        Map upperMap = new HashMap();

                        if (reserveMap(childMap, upperMap)) {
                            childMap.putAll(upperMap);

                        } else {
                            logger.info("业务ywdata的json转大写失败!");

                        }

                        childMap.put("BUSINESS_CODE", businessCode);
                        childMap.put("FIELD01", field01);
                        childMap.put("AJ_TYPE", ajType);

                        if (createTempAJ(childMap, dbTran)) {
                            logger.info("创建成功!");
                        } else {
                            logger.info("创建失败!");
                        }


                    }
                }


                String jnxxSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajType + "' AND FILE_TYPE='" + fileType + "'";
                logger.info(jnxxSql);
                String jnxxNo = dbTran.getFirstSQLFieldValue(jnxxSql);
                logger.info("---");
                logger.info("---jnxxNo---" + jnxxNo);
                logger.info("---");


                String checkAjxxSql = "SELECT AJ_CODE,AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "' AND AJ_BRANCH ='" + ajBranch + "'";
                Map oldAjxxMap = dbTran.getSelectSQLFieldMap(checkAjxxSql);

                String ajCode = "";
                String user = "";
                Map flzlGdMap = new TreeMap();

                //---- 先判断空，再判断size。
                if (oldAjxxMap != null) {
                    if (oldAjxxMap.size() > 0) {

                        ajCode = (String) oldAjxxMap.get("AJ_CODE");
//                    user = (String)oldAjxxMap.get("AJ_SCANMAN");
                        logger.info("正式业务的:" + ajCode);

                        if (downloadxmlSignDataBase64(flzlGdMap, rtMap, ajCode, xmlSignDataBase64, dbTran,fileType)) {
                            String pdfPath = (String) flzlGdMap.get("PDF_PATH");
                            String pdfName = (String) flzlGdMap.get("PDF_NAME");
                            String oldPdfPath = BasicFileUtil.getMakeStandardFilePath(pdfPath, pdfName);

                            String newsignPdf = ajCode + BasicStringUtil.getRandomString(4) + ".pdf";
                            newsignPdf = BasicFileUtil.getMakeStandardFilePath(pdfPath, newsignPdf);
                            logger.info("newsignPdf---" + newsignPdf);
                            if (signPdfFile(dbTran, oldPdfPath, newsignPdf, jnxxNo)) {
                                if (appendSignPdf(dbTran, newsignPdf, ajCode, jnxxNo)) {
                                    bRet = true;
                                    rtMap.put("code", "1");
                                    rtMap.put("message", "抓取成功!");
                                    rtMap.put("restype", "2");
                                    rtMap.put("url", "");
                                    logger.info("文件追加成功！");
                                } else {
                                    bRet = false;

                                    rtMap.put("code", "0");
                                    rtMap.put("message", "1007--存在文件追加失败!");
                                    logger.error("1001231237--存在文件追加失败！");
                                }
                            } else {
                                rtMap.put("code", "0");
                                rtMap.put("message", "100453457--签章失败!");
                                logger.error("100453457--签章失败！");
                            }


                        } else {
                            rtMap.put("code", "0");
                            rtMap.put("message", "10012127--下载pdf文件失败!");
                            logger.error("10012127--下载pdf文件失败！");
                        }
                    } else {
                        rtMap.put("code", "0");
                        rtMap.put("message", "5002-该业务未采集，档案系统不存在该档案[FIELD01]=" + field01);
                        logger.error("10012127--5002-该业务未采集，档案系统不存在该档案[FIELD01]=\" + field01");

                        //*******************加个输出
                    }
                } else {
                    rtMap.put("code", "0");
                    rtMap.put("message", "5002-该业务未采集，档案系统不存在该档案[FIELD01]=" + field01);
                    logger.error("10012127--5002-该业务未采集，档案系统不存在该档案[FIELD01]=\" + field01");

                    //*******************加个输出
                }
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "3000-该业务代码在档案系统未配置!");
                logger.error("3000-该业务代码在档案系统未配置!");

                //*******************加个输出
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1004-业务代码或流水号等参数为空!");
            logger.error("1004-业务代码或流水号等参数为空!");

            //*******************加个输出
        }


        Element root = DocumentHelper.createElement("root");

        root.addElement("code").addText((String) rtMap.get("code"));
        root.addElement("msg").addText((String) rtMap.get("message"));

        if ("1".equals(rtMap.get("code"))) {
            root.addElement("restype").addText((String) rtMap.get("restype"));
            root.addElement("url").addText((String) rtMap.get("url"));
        }

        Document document = DocumentHelper.createDocument(root);

        logger.info("返回报文=" + document.asXML());
        return document.asXML();
    }

    private boolean appendSignPdf(DBExecuteTranMgr dbTran, String newsignPdf, String ajCode, String jnxxNo) {
        boolean bRet = false;
        docClient client = BusinessUtil.getDocClient();

        if (client == null) {
            logger.error("文档服务器连接失败");
            return false;
        }

        logger.info("ajCode" + ajCode + "---jnxxNo" + jnxxNo);
        if (client.openDocument(ajCode, jnxxNo, 1)) {
            logger.info("---newsignPdf---" + newsignPdf);
            if (BasicFileUtil.isExistFile(newsignPdf)) {

                if (client.appendFile(newsignPdf)) {
                    bRet = true;
                    logger.info("文件上传成功!");
                } else {
                    logger.error("文件上传失败!" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                logger.error("文件不存在!" + newsignPdf);
            }
            client.closeDocument();

            //*******************关闭要放在这儿。
        } else {
            logger.error("打开文档失败!" + client.getMessage());
            bRet = false;
        }


        client.disConnectServer();
        return bRet;


    }


    private boolean signPdfFile(DBExecuteTranMgr dbTran, String oldPdfPath, String newsignPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;
        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");

        String selectCertNoSql = "SELECT CERT_SN_TWO FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfTmpJnxxNo;
        String certSN = dbTran.getFirstSQLFieldValue(selectCertNoSql);
        if (BasicStringUtil.isNullString(certSN)) {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }

        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());

            if (BasicStringUtil.isNotNullString(certSN)) {
                String[] split = certSN.split(",");

                for (int i = 0; i < split.length; i++) {
                    byte[] pdfBty = ClientUtil.readFileToByteArray(new File(oldPdfPath));

                    logger.info("签章规则编号:" + split[i]);

                    ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

                    logger.info("签章状态码：" + pdfSign.getStatusCode());
                    logger.info("签章状态信息：" + pdfSign.getStatusInfo());

                    if ("200".equals(pdfSign.getStatusCode())) {
                        ClientUtil.writeByteArrayToFile(new File(newsignPdf), pdfSign.getBody());

                        bRet = true;

                    } else {
                        bRet = false;
                        break;
                    }
                }
            } else {
                logger.info("签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return bRet;
    }


}