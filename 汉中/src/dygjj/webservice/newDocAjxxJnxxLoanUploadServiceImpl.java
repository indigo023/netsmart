package dygjj.webservice;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import com.webservice.util.BusinessUtil;
import com.webservice.util.GetBusiUtil;
import com.webservice.util.ZipUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import dygjj.webservice.util.NumberToCN;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.apache.log4j.Logger;
import org.codehaus.xfire.util.Base64;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

public class newDocAjxxJnxxLoanUploadServiceImpl {
    public static final Logger logger = Logger.getLogger("dygjj.webservice.newDocAjxxJnxxLoanUploadServiceImpl");

    private String zipPath = null;

    private String destDir = null;

    public final String scanJnxxTitle = "合成图片";

    public static final String combineScanJnxxNo = "150000";

    public final String bakSignFileJnxxTitle = "签名备份文件";

    public static final String bakSignFileJnxxNo = "1";

    private final String newAjBranch = "dzk";

    private final String newAjType = "999";

    private final String uniCode = "UTF-8";

    public String uploadCaFile(String field01, String jnxxNo, String businessCode, String zipFileBase) {
        logger.info("请求参数--------------------busiCode:" + businessCode + ",field01:" + field01 + ",jnxxno:" + jnxxNo + ",baselength:" + zipFileBase.length());
        boolean bRet = false;
        Map<String, String> rtMap = new HashMap<String, String>();
        if (BasicStringUtil.isNotNullString(businessCode, field01)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(newDocAjxxJnxxLoanUploadServiceImpl.class.getName());
            String ajType = "";
            String newAjCode = "";
            Map<String, String> docMap = new HashMap<String, String>();
            docMap.put("BUSINESS_CODE", businessCode);
            if (BusinessUtil.getAjTypeByBusiness(docMap)) {
                ajType = (String)docMap.get("AJ_TYPE");
                String checkAjxxSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'";
                Map oldAjxxMap = DBExecuteMgr.getSelectSQLFieldMap(checkAjxxSql);
                System.out.println("1111");
                String ajCode = "";
                Map<Object, Object> flzlGdMap = new TreeMap<Object, Object>();
                if (oldAjxxMap.size() > 0) {
                    ajCode = (String)oldAjxxMap.get("AJ_CODE");
                    System.out.println("222:" + ajCode);
                    if (isExistSignInfo(ajCode, jnxxNo)) {
                        bRet = true;
                        rtMap.put("code", "1");
                        rtMap.put("message", "抓取成功!");
                    } else if (zipFileBase != null) {
                        if (dbTran.beginTran("dygjj.webservice.newDocAjxxJnxxLoanUploadServiceImpl.uploadCaFile")) {
                            if (GetBusiUtil.getHaveAjNoDocCode((DBExecuteTranInterface)dbTran, docMap, "dzk", "999", BasicDateUtil.getCurrentYearString())) {
                                newAjCode = (String)docMap.get("AJ_CODE");
                                String newAjNo = (String)docMap.get("AJ_NO");
                                System.out.println("333:" + newAjCode + "===" + newAjNo);
                                if (addNewAjxx((DBExecuteTranInterface)dbTran, docMap, "dzk", "999", newAjCode, newAjNo, ajCode)) {
                                    newAjCode = (String)docMap.get("NEW_AJ_CODE");
                                    if (UncompressZipSource((DBExecuteTranInterface)dbTran, zipFileBase, flzlGdMap, rtMap, ajType, ajCode, newAjCode, jnxxNo)) {
                                        System.out.println("flzlGdMap2:" + flzlGdMap);
                                        flzlGdMap.put("NEW_AJ_CODE", newAjCode);
                                        if (addJnxxRecord((DBExecuteTranInterface)dbTran, newAjCode, "1", "签名备份文件")) {
                                            if (addPdfField((DBExecuteTranInterface)dbTran, flzlGdMap)) {
                                                bRet = true;
                                            } else {
                                                rtMap.put("code", String.valueOf(0));
                                                rtMap.put("message", "5009-5--插入凭证打印数据失败!");
                                            }
                                        } else {
                                            logger.error("在备份案卷" + newAjCode + "上添加合成目录信息失败!");
                                        }
                                    } else {
                                        bRet = false;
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
                                if (BasicStringUtil.isNotNullString(makePdfFile)) {
                                    bRet = true;
                                    if (insertFile((DBExecuteTranInterface)dbTran, makePdfFile, flzlGdMap, jnxxNo)) {
                                        bRet = true;
                                        rtMap.put("code", "1");
                                        rtMap.put("message", "抓取成功!");
                                    } else {
                                        bRet = false;
                                        rtMap.put("code", "0");
                                        rtMap.put("message", "1007--存在文件追加失败!");
                                        logger.error("1007--存在文件追加失败！");
                                    }
                                } else {
                                    bRet = false;
                                    rtMap.put("code", "0");
                                    rtMap.put("message", "1007--生成提取凭证失败!");
                                    logger.error("1007--生成提取凭证失败!");
                                }
                            }
                        }
                    }
                } else {
                    rtMap.put("code", "0");
                    rtMap.put("message", "5002-该业务未采集，档案系统不存在该档案【FIELD01】=" + field01);
                }
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "该业务代码在档案系统未配置！");
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "业务代码或流水号为空");
        }
        Element root = DocumentHelper.createElement("root");
        root.addElement("code").addText((String)rtMap.get("code"));
        root.addElement("msg").addText((String)rtMap.get("message"));
        Document document = DocumentHelper.createDocument(root);
        System.out.println("返回报文=" + document.asXML());
        return document.asXML();
    }

    public static boolean insertFile(DBExecuteTranInterface dbTran, String makePdfFile, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;
        docClient client = BusinessUtil.getDocClient();
        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }
        String ajCode = (String)flzlGdMap.get("AJ_CODE");
        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  成功！");
                bRet = true;
            } else {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  失败！" + client.getMessage());
                bRet = false;
            }
        } else {
            bRet = true;
        }
        if (bRet && client.openDocument(ajCode, jnxxNum, 1)) {
            if (BasicFileUtil.isExistFile(makePdfFile)) {
                client.setFileDesc(pdfName3);
                if (client.appendFile(makePdfFile)) {
                    bRet = true;
                    System.out.println("文件上传成功！");
                } else {
                    System.out.println("文件上传失败！" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                System.out.println("文件不存在！" + makePdfFile);
            }
        } else {
            System.out.println("打开文档失败！" + client.getMessage());
            bRet = false;
        }
        client.closeDocument();
        client.disConnectServer();
        if (bRet) {
            String srcFolder = String.valueOf(systemConfigMgr.getConfigString("ca.tempPath")) + "/" + ajCode;
            System.out.println("srcFolder:" + srcFolder);
            String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";
            Map<Object, Object> paraMap = new HashMap<Object, Object>();
            paraMap.put("AJ_CODE", flzlGdMap.get("NEW_AJ_CODE"));
            paraMap.put("JNXX_NO", jnxxNum);
            paraMap.put("FILE_TYPE", "pdf");
            paraMap.put("PDF_PATH", srcFolder);
            paraMap.put("PDF_NAME", pdfName3);
            paraMap.put("PDF_NEWNAME", newPdfName3);
            paraMap.put("SIGN_FLAG", "0");
            System.out.println("paraMap:" + paraMap);
            if (addCombineInfo(dbTran, paraMap)) {
                bRet = backAjxxAppendFile(dbTran, flzlGdMap, makePdfFile, jnxxNum, pdfName3);
            } else {
                bRet = false;
            }
        }
        return bRet;
    }

    public static boolean backAjxxAppendFile(DBExecuteTranInterface dbTran, Map flzlGdMap, String makePdfFile, String jnxxNum, String pdfName3) {
        boolean bRet = false;
        docClient client = BusinessUtil.getDocClient();
        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }
        String ajCode = (String)flzlGdMap.get("NEW_AJ_CODE");
        if (dbTran.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  成功！");
                bRet = true;
            } else {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNum + "  失败！" + client.getMessage());
                bRet = false;
            }
        } else {
            bRet = true;
        }
        if (bRet && client.openDocument(ajCode, jnxxNum, 1)) {
            if (BasicFileUtil.isExistFile(makePdfFile)) {
                client.setFileDesc(pdfName3);
                if (client.appendFile(makePdfFile)) {
                    bRet = true;
                    System.out.println("备份文件上传成功！");
                } else {
                    System.out.println("备份文件上传失败！" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                System.out.println("文件不存在！" + makePdfFile);
            }
        } else {
            System.out.println("打开文档失败！" + client.getMessage());
            bRet = false;
        }
        client.closeDocument();
        client.disConnectServer();
        return bRet;
    }

    private static boolean addCombineInfo(DBExecuteTranInterface dbTran, Map paraMap) {
        boolean bRet = false;
        String existSql = "SELECT AJ_CODE FROM COMBINE_PDF_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String updateSql = "UPDATE COMBINE_PDF_INFO SET FILE_TYPE='{:FILE_TYPE}',PDF_NEWNAME='{:PDF_NEWNAME}',PDF_NAME='{:PDF_NAME}',SIGN_FLAG={:SIGN_FLAG} WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        String addCombineSql = "INSERT INTO COMBINE_PDF_INFO(AJ_CODE,JNXX_NO,FILE_TYPE,PDF_NAME,SIGN_FLAG,PDF_NEWNAME,PDF_PATH) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:FILE_TYPE}','{:PDF_NAME}',{:SIGN_FLAG},'{:PDF_NEWNAME}','{:PDF_PATH}')";
        System.out.println(BasicParamString.getParseString(addCombineSql, paraMap));
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, paraMap))) {
            System.out.println("COMBINE_PDF_INFO表存在数据！");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, paraMap));
        } else {
            System.out.println("COMBINE_PDF_INFO表不存在数据！");
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
        }
        System.out.println("bRet:" + bRet);
        return bRet;
    }

    public static String getRootPath() {
        String classpath = newDocAjxxJnxxLoanUploadServiceImpl.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public String makePdfFile(Map flzlGdMap) {
        String filenName = String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf";
        String filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", filenName);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode("tqpz");
        File outFile = new File(filePath);
        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);
        if (bRet)
            return filePath;
        return "";
    }

    private boolean addPdfField(DBExecuteTranInterface dbTran, Map flzlGDMap) {
        if (dbTran.isExistsData("SELECT FIELD01 FROM BASIC_PDF_INFO WHERE FIELD01='" + (String)flzlGDMap.get("FIELD01") + "'"))
            return true;
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_PDF_INFO", "FIELD01");
        dbField.addInsertField(new DbField("FIELD01", (String)flzlGDMap.get("FIELD01")));
        dbField.addInsertField(new DbField("FIELD02", BasicDateUtil.getGBDateWeekString((String)flzlGDMap.get("FIELD02")).substring(0, 11)));
        dbField.addInsertField(new DbField("FIELD03", (String)flzlGDMap.get("FIELD03")));
        dbField.addInsertField(new DbField("FIELD04", (String)flzlGDMap.get("FIELD04")));
        dbField.addInsertField(new DbField("FIELD05", (String)flzlGDMap.get("FIELD05")));
        dbField.addInsertField(new DbField("FIELD06", (String)flzlGDMap.get("FIELD06")));
        dbField.addInsertField(new DbField("FIELD07", (String)flzlGDMap.get("FIELD07")));
        dbField.addInsertField(new DbField("FIELD08", (String)flzlGDMap.get("FIELD08")));
        dbField.addInsertField(new DbField("FIELD09", (String)flzlGDMap.get("FIELD09")));
        dbField.addInsertField(new DbField("FIELD10", (String)flzlGDMap.get("FIELD10")));
        dbField.addInsertField(new DbField("FIELD11", (String)flzlGDMap.get("FIELD11")));
        dbField.addInsertField(new DbField("FIELD12", (String)flzlGDMap.get("FIELD12")));
        dbField.addInsertField(new DbField("FIELD13", (String)flzlGDMap.get("FIELD13")));
        dbField.addInsertField(new DbField("FIELD14", (String)flzlGDMap.get("FIELD14")));
        dbField.addInsertField(new DbField("FIELD15", (String)flzlGDMap.get("FIELD15")));
        dbField.addInsertField(new DbField("FIELD16", (String)flzlGDMap.get("FIELD16")));
        dbField.addInsertField(new DbField("FIELD17", NumberToCN.number2CNMontrayUnit(new BigDecimal((String)flzlGDMap.get("FIELD13")))));
        return dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    private boolean UncompressZipSource(DBExecuteTranInterface dbTran, String fileSourceByBase64, Map flzlGdMap, Map<String, String> rtMap, String ajType, String ajCode, String newAjCode, String jnxxNo) {
        boolean bRet = false;
        String tempPath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootPath(), "temp");
        this.zipPath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(tempPath), BasicFileUtil.getSingleFileName(".zip"));
        System.out.println("newDocAjxxJnxxLoanUploadServiceImpl.appendZipSource.zipPath-->" + this.zipPath);
        try {
            fileSourceByBase64 = URLDecoder.decode(fileSourceByBase64, "gbk");
            System.out.println("fileSourceByBase64:" + fileSourceByBase64.length());
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            rtMap.put("code", String.valueOf(0));
            rtMap.put("message", "5009-4--接收压缩包失败！");
            logger.error("5009-4--接收压缩包失败！");
            return bRet;
        }
        byte[] fileSource = Base64.decode(fileSourceByBase64);
        BasicFileUtil.writeFileByte(this.zipPath, fileSource);
        if (this.zipPath != null) {
            this.destDir = BasicStringUtil.cutRightString(this.zipPath, ".zip".length());
            this.destDir = BasicFileUtil.getMakeFilePath(this.destDir, ajCode);
            BasicFileUtil.makeDirectory(this.destDir);
            System.out.println("zipPath:" + this.zipPath + " destDir:" + this.destDir);
            if (BasicFileUtil.isExistFile(this.zipPath)) {
                ZipUtil zip = new ZipUtil();
                if (zip.unZip(this.zipPath, this.destDir, "UTF-8")) {
                    System.out.println("解压成功:" + this.destDir);
                    Map gdMap = getDataFromXml(dbTran, this.destDir, ajCode);
                    if (gdMap != null && gdMap.size() > 0) {
                        flzlGdMap.putAll(gdMap);
                        System.out.println("UncompressZipSource.flzlGdMap:" + flzlGdMap);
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
                    rtMap.put("message", "1003--解压缩.zip文件失败!");
                    logger.error("1003--解压缩.zip文件失败!");
                }
            } else {
                rtMap.put("code", "0");
                rtMap.put("message", "1004--.zip接收路径不存在!");
                logger.error("1004--.zip接收路径不存在!");
            }
        } else {
            rtMap.put("code", "0");
            rtMap.put("message", "1005--.zip文件接收失败!");
            logger.error("1005--.zip文件接收失败!");
        }
        return bRet;
    }

    public static Map getDataFromXml(DBExecuteTranInterface dbTran, String xmlPath, String ajCode) {
        HashMap<Object, Object> zipDataMap = new HashMap<Object, Object>();
        try {
            SAXReader reader = new SAXReader();
            Document document = reader.read(new File(BasicFileUtil.getMakeFilePath(xmlPath, "FLZLGD.xml")));
            if (document != null) {
                String sfzh = null;
                String zjlx = "";
                String xingming = null;
                String sfbm = "";
                Element flzlElement = null;
                String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
                zipDataMap.put("FIELD01", field01);
                zipDataMap.put("AJ_CODE", ajCode);
                List<Element> flzlList1 = document.selectNodes("/flzlGD/person/signperson");
                zipDataMap.put("FLZL_SIZE", String.valueOf(flzlList1.size()));
                for (int i = 0; i < flzlList1.size(); i++) {
                    flzlElement = flzlList1.get(i);
                    sfzh = flzlElement.elementTextTrim("sfzh");
                    zipDataMap.put("SFZH-" + i, sfzh);
                    zjlx = flzlElement.elementTextTrim("zjlx");
                    zipDataMap.put("ZJLX-" + i, zjlx);
                    xingming = flzlElement.elementTextTrim("xingming");
                    zipDataMap.put("XINGMING-" + i, xingming);
                    sfbm = flzlElement.elementTextTrim("sfbm");
                    zipDataMap.put("SFBM-" + i, sfbm);
                }
                List<Element> pdfList = document.selectNodes("/flzlGD/pdfinfo");
                for (int j = 0; j < pdfList.size(); j++) {
                    flzlElement = pdfList.get(j);
                    zipDataMap.put("FIELD01", flzlElement.elementTextTrim("field01"));
                    zipDataMap.put("FIELD02", flzlElement.elementTextTrim("field02"));
                    zipDataMap.put("FIELD03", flzlElement.elementTextTrim("field03"));
                    zipDataMap.put("FIELD04", flzlElement.elementTextTrim("field04"));
                    zipDataMap.put("FIELD05", flzlElement.elementTextTrim("field05"));
                    zipDataMap.put("FIELD06", flzlElement.elementTextTrim("field06"));
                    zipDataMap.put("FIELD07", flzlElement.elementTextTrim("field07"));
                    zipDataMap.put("FIELD08", flzlElement.elementTextTrim("field08"));
                    zipDataMap.put("FIELD09", flzlElement.elementTextTrim("field09"));
                    zipDataMap.put("FIELD10", flzlElement.elementTextTrim("field10"));
                    zipDataMap.put("FIELD11", flzlElement.elementTextTrim("field11"));
                    zipDataMap.put("FIELD12", flzlElement.elementTextTrim("field12"));
                    zipDataMap.put("FIELD13", flzlElement.elementTextTrim("field13"));
                    zipDataMap.put("FIELD14", flzlElement.elementTextTrim("field14"));
                    zipDataMap.put("FIELD15", flzlElement.elementTextTrim("field15"));
                    zipDataMap.put("FIELD16", flzlElement.elementTextTrim("field16"));
                }
                System.out.println("FileMergingUtil.getDataFromXml.zipDataMap:" + zipDataMap);
            }
        } catch (DocumentException e) {
            e.printStackTrace();
            zipDataMap = null;
        }
        return zipDataMap;
    }

    public static boolean addSignPersonInfo(DBExecuteTranInterface dbTran, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;
        String insertSql = "INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_CARD,SIGN_NAME,RELATION_NAME,UUID,CARD_TYPE,JNXX_NO) VALUES('{:AJ_CODE}','{:SFZH}','{:XINGMING}','{:SFBM}','{:UUID}','1',{:JNXX_NO})";
        String existSql = "SELECT UUID FROM COMBINE_PERSON_INFO WHERE UUID='{:UUID}'";
        Map<String, String> personMap = new HashMap<String, String>();
        String sfzh = "";
        String xingMing = "";
        String sfbm = "";
        String ajCode = (String)flzlGdMap.get("AJ_CODE");
        String flzlSize = (String)flzlGdMap.get("FLZL_SIZE");
        System.out.println(flzlSize);
        for (int i = 0; i < BasicNumberUtil.getNumber(flzlSize); i++) {
            sfzh = (String)flzlGdMap.get("SFZH-" + i);
            xingMing = (String)flzlGdMap.get("XINGMING-" + i);
            sfbm = (String)flzlGdMap.get("SFBM-" + i);
            personMap.put("SFZH", sfzh);
            personMap.put("XINGMING", xingMing);
            personMap.put("SFBM", sfbm);
            personMap.put("AJ_CODE", ajCode);
            personMap.put("JNXX_DATE", BasicDateUtil.getCurrentDateString());
            personMap.put("JNXX_NO", jnxxNum);
            System.out.println("appendFlzl.jnxxMap:" + personMap);
            personMap.put("UUID", UUID.randomUUID().toString());
            if (dbTran.isExistsData(BasicParamString.getParseString(existSql, personMap))) {
                bRet = true;
            } else if (BasicStringUtil.isNotNullString(xingMing)) {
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

    private boolean addXmlJnxxInfo(DBExecuteTranInterface dbTran, Map flzlGdMap, String ajCode, String newAjCode, String jnxxNo) {
        boolean bRet = false;
        String getAjxxSql = "SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}' ";
        String insJnxxSql1 = "INSERT INTO LOAN_MAIN_JNXX(AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql1 = "SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO='{:JNXX_NO}'";
        String insJnxxSql2 = "INSERT INTO LOAN_MAIN_JNXX(AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH) VALUES('{:NEW_AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:JNXX_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}')";
        String exiJnxxSql2 = "SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='{:NEW_AJ_CODE}' AND JNXX_NO='{:JNXX_NO}'";
        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getAjxxSql, flzlGdMap));
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        Map<Object, Object> jnxxMap = new TreeMap<Object, Object>();
        jnxxMap.put("AJ_CODE", ajCode);
        jnxxMap.put("NEW_AJ_CODE", newAjCode);
        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("ITEM_ORDER", fieldMap.get("ITEM_ORDER"));
        jnxxMap.put("JNXX_TITLE", fieldMap.get("NAME"));
        if (ajxxMap.size() > 0) {
            if (dbTran.isExistsData(BasicParamString.getParseString(exiJnxxSql1, jnxxMap))) {
                bRet = true;
            } else {
                System.out.println(BasicParamString.getParseString(insJnxxSql1, jnxxMap, ajxxMap));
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
                    System.out.println(BasicParamString.getParseString(insJnxxSql2, jnxxMap, ajxxMap));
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

    private boolean addCombineAjxxInfo(DBExecuteTranInterface dbTran, Map jnxxMap, String ajCode, String newAjCode) {
        boolean bRet = false;
        String existSql = "SELECT NEW_AJ_CODE FROM COMBINE_AJXX_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";
        if (dbTran.isExistsData(BasicParamString.getParseString(existSql, jnxxMap))) {
            bRet = true;
        } else {
            String insertSql = "INSERT INTO COMBINE_AJXX_INFO(AJ_CODE,NEW_AJ_CODE,JNXX_NO) VALUES('{:AJ_CODE}', '{:NEW_AJ_CODE}',{:JNXX_NO})";
            System.out.println("insertSql1:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, jnxxMap))) {
                bRet = true;
            } else {
                bRet = false;
                logger.info(BasicParamString.getParseString("插入表【COMBINE_AJXX_INFO】数据中AJ_CODE{:AJ_CODE},JNXX_NO{:JNXX_NO}失败!", jnxxMap));
            }
        }
        return bRet;
    }

    private boolean addNewAjxx(DBExecuteTranInterface dbTran, Map<String, String> fieldMap, String ajBranch, String ajType, String newAjCode, String ajNo, String oldAjCode) {
        boolean bRet = false;
        fieldMap.put("NEW_AJ_CODE", newAjCode);
        fieldMap.put("NEW_AJ_BRANCH", ajBranch);
        fieldMap.put("NEW_AJ_TYPE", ajType);
        fieldMap.put("NEW_AJ_NO", ajNo);
        String insertSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15) ";
        insertSql = String.valueOf(insertSql) + " SELECT '{:NEW_AJ_CODE}',AJ_NAME,AJ_YEAR,AJ_DATE,'{:NEW_AJ_TYPE}','{:NEW_AJ_BRANCH}','{:NEW_AJ_NO}',AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15 ";
        insertSql = String.valueOf(insertSql) + " FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + oldAjCode + "' ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, fieldMap))) {
            bRet = true;
            fieldMap.put("NEW_AJ_CODE", newAjCode);
        } else {
            bRet = false;
        }
        return bRet;
    }

    public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajCode, String flzlNo, String flzlMc) {
        boolean bRet = false;
        String selSql = "SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;
        if (dbTran.isExistsData(selSql)) {
            System.out.println("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
            bRet = true;
        } else {
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT IFNULL(MAX(ITEM_ORDER),0)+1 FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'");
            if (BasicStringUtil.isNullString(itemOrder))
                itemOrder = "1";
            Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            System.out.println("-----------------------------------fieldMap:" + fieldMap);
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX", "AJ_CODE,JNXX_NO");
            dbField.addInsertField(new DbField("AJ_CODE", (String)fieldMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String)fieldMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String)fieldMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String)fieldMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("AJ_ONEEVENT", (String)fieldMap.get("AJ_ONEEVENT")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String)fieldMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("JNXX_NO", flzlNo));
            dbField.addInsertField(new DbField("JNXX_TITLE", flzlMc));
            dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder));
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }
        return bRet;
    }

    public boolean isExistSignInfo(String ajCode, String jnxxNo) {
        return DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
    }
}
