package ajax;

import basic.*;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;
import util.FuncUtil;
import util.Wutil;
import util.XmlUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class SolidiFicationAction
        implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(SolidiFicationAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr arg2) {
        logger.info("start---------- .ajax.SolidiFicationAction");

        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        ajaxJsonActionItem.response.setHeader("Content-type", "text/html;charset=UTF-8");
        String code = "0";
        String message = "";
        Map resultMap = new HashMap();
        String field01 = request.getParameter("FIELD01");
        String businessCode = request.getParameter("BUSINESS_CODE");
        String fileType = request.getParameter("FILE_TYPE");
        String fileData = request.getParameter("FILE_DAT");
        logger.info("请求参数--------------------busiCode:" + businessCode + ",field01:" + field01 + ",fileType:" + fileType);
        boolean bRet = false;
        Map rtMap = new HashMap();
        if (BasicStringUtil.isNotNullString(businessCode, field01, fileType, fileData)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(SolidiFicationAction.class.getName());
            cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr(SolidiFicationAction.class.getName(), "ZJB");
            String ajType = "";
            String newAjCode = "";
            Map docMap = new HashMap();
            docMap.put("BUSINESS_CODE", businessCode);
            if (getAjTypeByBusiness(docMap)) {
                ajType = (String) docMap.get("AJ_TYPE");
                logger.info("1111");
                String ajCode = "";
                Map flzlGdMap = new TreeMap();
                String jnxxNo = "22121401";
                String keyinfoJnxxTitle ="电子合同";
                if ("DKYW_001".equals(fileType)) {
                    jnxxNo = "2022031";
                    keyinfoJnxxTitle="贷款审批表";
                }
                if ("DKYW_002".equals(fileType)) {
                    jnxxNo = "2022033";
                    keyinfoJnxxTitle="面签笔录";
                }

                String xmlPath = BasicFileUtil.getMakeFilePath(Wutil.getRootPath(), "temp", field01, jnxxNo);
                String xmlName = "FLZLGD.xml";
                if (!BasicFileUtil.isExistFolder(xmlPath)) {
                    BasicFileUtil.makeDirectory(xmlPath);
                }
                Map gdMap = null;
                String userCode = "";
                if (XmlUtil.generateFile(fileData, BasicFileUtil.getMakeFilePath(xmlPath, xmlName))) {
                    logger.info("xml落地成功:" + xmlPath);
                    gdMap = XmlUtil.getDataFromXml(xmlPath, xmlName, ajType, dbTran, cnfTran, field01, bRet);
                    logger.info("gdMap：" + gdMap);
                    userCode = (String) gdMap.get("czgyzh");
                    System.out.println("userCode--------:" + userCode);
                    bRet = true;
                } else {
                    bRet = false;
                    logger.info("xml落地失败:" + xmlPath);
                }

                if (bRet) {
                    synchronized ("onlyOne"){
                        ajCode = (String) gdMap.get("AJ_CODE");
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            if (JnxxNo(dbTran, jnxxNo, ajCode,keyinfoJnxxTitle)) {
                                Map hMap = (Map) gdMap.get("signMap");
                                Map makePdfFile = makePdfFile(flzlGdMap, fileType, hMap);
                                String fileName = (String) makePdfFile.get("FILE_NAME");
                                String filePath = (String) makePdfFile.get("FILE_PATH");
                                System.out.println("fileName:" + fileName + "--filePath:" + filePath);
                                ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "'");
                                if ((BasicStringUtil.isNotNullString(filePath)) && (BasicStringUtil.isNotNullString(fileName))) {
                                    String fileDesc = "operLog";
                                    if (appendAjxxFile(dbTran, ajCode, jnxxNo, fileName, fileDesc, filePath)) {
                                        bRet = true;
                                        logger.info("***文件上传成功，***");
                                        code = "1";
                                        message = "电子合同上传成功！";
                                    } else {
                                        logger.error("###文件上传失败！");
                                        message = "电子合同上传失败！";
                                    }
                                } else {
                                    logger.info("固化表单" + fileType + "失败");
                                    message = "固化表单" + fileType + "失败";
                                    bRet = false;
                                }
                            }
                        } else {
                            logger.info("未查询到外网推送过来的档案!" + field01 + "   " + businessCode);
                            message = "未查询到外网推送过来的档案!" + field01 + "   " + businessCode;
                        }
                    }

                }

            } else {
                bRet = false;
                logger.info("该业务代码在档案系统未配置!");
                message = "该业务代码在档案系统未配置!";
            }
        } else {
            bRet = false;
            logger.info("参数中存在空值！");
            message = "参数中存在空值！";
        }

        resultMap.put("code", code);
        resultMap.put("message", message);
        ajaxJsonActionItem.setAjaxReturnMap(resultMap);
        return false;
    }




    public  static boolean appendAjxxFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath) {
        boolean bRet = false;

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            logger.info("文档服务连接成功");

            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {
                //  client.setLocalDirectory(localPath);
                logger.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
                logger.info("fileName:" + fileName + "--localPath:" + localPath);
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    client.setFileDescUTF(fileDesc);
                    System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                    if (client.appendFile(localPath)) {
                        System.out.println(fileName + "上传成功");
                        bRet = true;
                    } else {
                        logger.info("文件上传失败了：" + client.getMessage());
                    }
                    client.closeDocument();
                } else {
                    logger.info("打开案卷失败!" + client.getMessage());
                }
            } else {
                System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
            }
            client.disConnectServer();
        } else {
            logger.info("文档服务连接失败了。。。。");
        }

        return bRet;
    }

    public static boolean getAjTypeByBusiness(Map reqMap) {
        boolean bRet = false;

        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            System.out.println(ajType);
            reqMap.put("AJ_TYPE", ajType);
            bRet = true;
        }
        return bRet;
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    public Map makePdfFile(Map flzlGdMap, String fileType, Map hMap) {
        Map fileMap = new HashMap();
        String filenName = BasicStringUtil.getRandomTimeString(4) + ".pdf";

        String filePath = BasicFileUtil.getMakeFilePath(Wutil.getRootPath(), "temp", filenName);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileType);
        if (tmpField == null) {
            tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileType);
        }
        logger.info("tmpField---" + tmpField);
        File outFile = new File(filePath);
        System.out.println("hMap:" + hMap);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, hMap);
        if (bRet) {
            System.out.println("PDF固化成功");
            fileMap.put("FILE_NAME", filenName);
            fileMap.put("FILE_PATH", filePath);
            return fileMap;
        }

        return fileMap;
    }

    public static boolean insertFile(DBExecuteTranInterface dbTran, String makePdfFile, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;

        docClient client = getDocClient();

        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }

        String ajCode = (String) flzlGdMap.get("AJ_CODE");

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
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

        if ((bRet) && (client.openDocument(ajCode, jnxxNum, 1))) {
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
            String srcFolder = systemConfigMgr.getConfigString("ca.tempPath") + "/" + ajCode;

            System.out.println("srcFolder:" + srcFolder);

            String newPdfName3 = "new-" + BasicDateUtil.getCurrentDateSeriesString() + "3.pdf";

            Map paraMap = new HashMap();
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

        docClient client = getDocClient();

        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }

        String ajCode = (String) flzlGdMap.get("NEW_AJ_CODE");

        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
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

        if ((bRet) && (client.openDocument(ajCode, jnxxNum, 1))) {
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
            System.out.println("sql:" + BasicParamString.getParseString(addCombineSql, paraMap));
            bRet = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(addCombineSql, paraMap));
        }

        System.out.println("bRet:" + bRet);

        return bRet;
    }

    public static boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajCode, String flzlNo, String flzlMc) {
        boolean bRet = false;

        String selSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;

        if (dbTran.isExistsData(selSql)) {
            System.out.println("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
            bRet = true;
        } else {
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT NVL(MAX(ITEM_ORDER),0)+1 FROM  WHERE AJ_CODE='" + ajCode + "'");

            if (BasicStringUtil.isNullString(itemOrder)) {
                itemOrder = "1";
            }

            Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

            System.out.println("-----------------------------------fieldMap:" + fieldMap);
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

    public boolean isExistSignInfo(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran, String field01, String ajType) {
        return dbTran.isExistsData("SELECT AJ_CODE FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
    }

    public static Map<String, String> getStringToMap(String str) {
        String[] strings = str.split("&");
        Map dataMap = new HashMap();
        for (int i = 0; i < strings.length; i++) {
            String a01 = strings[i];
            String aKey = a01.substring(0, a01.indexOf("="));
            String aValue = a01.substring(a01.indexOf("=") + 1, a01.length());
            dataMap.put(aKey, aValue);
        }
        return dataMap;
    }

    private String getJnxxNo(DBExecuteTranMgr dbTran, String ajType, String typeCode) {
        String sql = "SELECT JNXX_TITILE,JNXX_NO FROM LC_BAOWEN_JNXX WHERE FILE_TYPE='" + typeCode + "'";
        Map jnxxInfoMap = DBExecuteMgr.getSelectSQLFieldMap(sql);

        System.out.println("sql:" + sql);
        System.out.println("jnxxInfoMap:" + jnxxInfoMap);
        String keyinfoJnxxNo = (String) jnxxInfoMap.get("JNXX_NO");
        String keyinfoJnxxTitle = (String) jnxxInfoMap.get("JNXX_TITILE");
        System.out.println("keyinfoJnxxNo:" + keyinfoJnxxNo + "--keyinfoJnxxTitle:" + keyinfoJnxxTitle);

        return keyinfoJnxxNo;
    }

    private boolean JnxxNo(DBExecuteTranMgr dbTran, String jnxxNO, String ajCode,String keyinfoJnxxTitle) {
        String seljnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  where aj_code = '" + ajCode + "' and jnxx_no = '" + jnxxNO + "' ");
        if (BasicStringUtil.isNullString(seljnxxNo)) {
            dbTran.ExecuteUpdateSQL("delete from  where aj_code = '" + ajCode + "' and jnxx_title ='"+keyinfoJnxxTitle+"' and file_num=0");
            if (createJnxx(ajCode, jnxxNO, keyinfoJnxxTitle, dbTran)) {
                logger.info("创建目录成功！");
                return true;
            }

            logger.error("创建电子合同目录失败！ajCode：" + ajCode + ",keyinfoJnxxNo:" + jnxxNO);
        } else {
            logger.info("电子合同目录已创建！");
            return true;
        }
        return false;
    }

    public boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        if (!dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo)) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_branch,aj_type,aj_date from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();
            ajxxMap.put("JNXX_DATE", (String) ajxxMap.get("AJ_DATE"));
            ajxxMap.put("JNXX_TITLE", jnxxTitle);
            ajxxMap.put("JNXX_NO", jnxxNo);
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM  WHERE AJ_CODE='" + ajCode + "'");
            ajxxMap.put("ITEM_ORDER", itemOrder);
            String insertSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}','{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap);
            System.out.println("insertSql11******:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                logger.info("-创建目录失败了，insertSql :" + insertSql);
            }
        } else {
            logger.info("案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }

        return retFlag;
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

    public static boolean addSignPersonInfo(DBExecuteTranInterface dbTran, Map flzlGdMap, String jnxxNum) {
        boolean bRet = false;

        String insertSql = "INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_CARD,SIGN_NAME,RELATION_NAME,UUID,CARD_TYPE,JNXX_NO) VALUES('{:AJ_CODE}','{:SFZH}','{:XINGMING}','{:SFBM}','{:UUID}','1',{:JNXX_NO})";
        String existSql = "SELECT UUID FROM COMBINE_PERSON_INFO WHERE UUID='{:UUID}'";

        Map personMap = new HashMap();

        String sfzh = "";
        String xingMing = "";
        String sfbm = "";

        String ajCode = (String) flzlGdMap.get("AJ_CODE");
        String flzlSize = (String) flzlGdMap.get("FLZL_SIZE");

        System.out.println(flzlSize);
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
}