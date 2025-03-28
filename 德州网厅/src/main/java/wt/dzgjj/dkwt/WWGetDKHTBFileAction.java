package wt.dzgjj.dkwt;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;
import util.CommonUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WWGetDKHTBFileAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger("wt.bzgjj.dkwt.WWGetDKHTBFileAction");
    private static String rootPath = "";
    private static String tempPath = "";
    private String workPath = "";
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private final String serverUrl = systemConfigMgr.getConfigString("hostAddr");
    private String code = "0";
    private String message = "fail";
    private final String urlstr = systemConfigMgr.getConfigString("nwhostAddr")
            + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=TransDataToNWAction&JsFrame=miniui&vailduserlogin=false";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("进入---WWGetDKHTBFileAction");

        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        Map resultMap = new HashMap();

        rootPath = WWGetDKHTBFileAction.class.getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = BasicFileUtil.getMakeFilePath(rootPath, "temp");

        try {
            JSONObject reqJson = CommonUtil.getPostParameters(arg1);
            String encodeData = "";
            if (reqJson != null) {
                encodeData = (String) reqJson.get("encodeData");
            } else {
                encodeData = arg1.getParameter("encodeData");
            }
            logger.info("获取到数据：" + encodeData);
            String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");

            //Map decodeMap = CommonUtil.getRSAdecodeData(encodeData);
            Map decodeMap = CommonUtil.getRSAdecodeData(encodeData, privateKey);

            logger.info("解密后数据：" + decodeMap);
            // {FIELD01=WT_DK_QFZH0128, FLOW_CODE=0, ID=10120201103002, user=wt,USER=wt}
            String field01 = (String) decodeMap.get("FIELD01");
            String businessCode = (String) decodeMap.get("BUSINESS_CODE");
            String pdfType = "DKHTB";
            String id = (String) decodeMap.get("ID");
            if (createAjxx(decodeMap)) {
                if (createQMAjxx(decodeMap)) {
                    String uuid = UUID.randomUUID().toString();
                    decodeMap.put("UUID", uuid);
                    if (insertData(decodeMap)) {
                        if (insertSignPersonData(decodeMap)) {
                            if (makepdf(decodeMap)) {
                                if (insertQR(decodeMap)) {
                                    Map transMap = dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "'");
                                    if (CommonUtil.appendFile((String) decodeMap.get("QM_AJ_CODE"), (String) transMap.get("JNXX_NO"), (String) transMap.get("JNXX_TITLE"), (String) decodeMap.get("PDF_FILENAME"), workPath)) {
                                        if (updateSignData(decodeMap)) {
                                            code = "1";
                                            message = "固化文件成功";
                                        }
                                    } else {
                                        this.message = "1006-归档文件失败";
                                    }
                                } else {
                                    this.message = "1005-插入QR表失败";
                                }
                            } else {
                                this.message = "1004-固化文件失败";
                            }
                        } else {
                            this.message = "1003-插入签名人信息失败";
                        }
                    } else {
                        this.message = "1002-插入数据失败";
                    }
                } else {
                    this.message = "1001-签名档案创建失败";
                }
            } else {
                this.message = "1000-创建业务档案失败";
            }
        } catch (Exception e) {
            logger.error("程序未知异常，异常信息为：", e);
            message = "9999-程序未知异常";
        }

        resultMap.put("code", code);
        resultMap.put("message", message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }


    private boolean insertSignPersonData(Map decodeMap) {
        boolean blnFlag = false;
        Map pdfMap = this.dbTran.ExecuteSelectAllSQL("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "-SIGN'");

        for (int i = 1; i < pdfMap.size(); ++i) {
            blnFlag = false;
            Map pdfMapCell = (Map) pdfMap.get(String.valueOf(i));
            Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE UUID = '" + decodeMap.get("UUID") + "'");
            String signName = (String) transMap.get(pdfMapCell.get("SIGN_NAME_FIELD"));
            String idCard = (String) transMap.get(pdfMapCell.get("ID_CARD_FIELD"));
            if (BasicStringUtil.isNotNullString(idCard) && !"/".equals(idCard)) {
                pdfMapCell.put("SIGN_NAME", signName);
                pdfMapCell.put("ID_CARD", idCard);
                String inSignPersonnSql = "INSERT INTO SIGN_PERSON_INFO(AJ_CODE,QM_AJ_CODE,UUID,SIGN_NAME,ID_CARD,JNXX_NO,PDF_TYPE,RELATION_NAME)VALUES('{:AJ_CODE}','{:QM_AJ_CODE}','{:UUID}','{:SIGN_NAME}','{:ID_CARD}','{:JNXX_NO}','{:PDF_TYPE}','{:RELATION_NAME}')";
                if (!this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSignPersonnSql, pdfMapCell, decodeMap))) {
                    return false;
                }

                blnFlag = true;
            } else {
                blnFlag = true;
            }
        }

        return blnFlag;
    }

    private boolean updateSignData(Map decodeMap) {
        //String tableName = "TRANS_" + (String)decodeMap.get("PDF_TYPE");
        String tableName = "TRANS_PDF_DATA";
        String upSql = "UPDATE " + tableName + " SET AJ_CODE = '{:AJ_CODE}',QM_AJ_CODE='{:QM_AJ_CODE}' WHERE UUID = '{:UUID}'";
        System.out.println(BasicParamString.getParseString(upSql, decodeMap));
        return this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(upSql, decodeMap));
    }

    private boolean createQMAjxx(Map decodeMap) {
        Map qmMap = new HashMap();
        qmMap.put("BUSINESS_CODE", "QMZL");
        qmMap.put("AJ_BRANCH", decodeMap.get("AJ_BRANCH"));
        qmMap.put("AJ_SCANBRANCH", decodeMap.get("AJ_SCANBRANCH"));
        qmMap.put("AJ_NAME", "签名资料档案");
        qmMap.put("AJ_DATE", decodeMap.get("AJ_DATE"));
        qmMap.put("AJ_SCANMAN", "system");
        qmMap.put("FIELD01", decodeMap.get("FIELD01") + "_QMZL");
        qmMap.put("FIELD02", decodeMap.get("FIELD02"));
        qmMap.put("FIELD03", "QMZL");
        qmMap.put("FIELD04", decodeMap.get("FIELD04"));
        qmMap.put("AJ_LINK_CODE", decodeMap.get("AJ_CODE"));
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (ajxxJnxx.createDocument("QMZL", qmMap, null)) {
            decodeMap.put("QM_AJ_CODE", ajxxJnxx.getAjCode());
            return true;
        } else {
            System.out.println("档案创建失败" + ajxxJnxx.getMessage());
            return false;
        }
    }

    /*private boolean insertQR(Map decodeMap) {
        String uuid = (String)decodeMap.get("UUID");
        if (this.dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '0'")) {
            return true;
        } else {
            return this.dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '1'") ? this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE QRCODE SET FLAG = '0' WHERE UUID = '" + uuid + "'") : this.dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO QRCODE(UUID)VALUES('" + uuid + "')");
        }
    }*/

    private boolean insertQR(Map decodeMap) {
        String uuid = (String) decodeMap.get("UUID");
        if (dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '0'")) {
            return true;
        }
        if (dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '1'")) {
            return dbTran.ExecuteUpdateOnlyoneSQL("UPDATE QRCODE SET FLAG = '0' WHERE UUID = '" + uuid + "'");
        }

        return dbTran.ExecuteUpdateOnlyoneSQL(
                "INSERT INTO QRCODE(UUID,AJ_CODE)VALUES('" + uuid + "','" + decodeMap.get("AJ_CODE") + "')");
    }

    private boolean insertData(Map reqJson) {
        //String tableName = "TRANS_" + (String)reqJson.get("PDF_TYPE");
        String tableName = "TRANS_PDF_DATA";
        String id = databaseIDMgr.getSequence(this.dbTran, "S_" + tableName);
        dbTran.ExecuteUpdateSQL("UPDATE " + tableName + " SET "
                + " FIELD01 = '" + reqJson.get("FIELD01") + "_BAK' WHERE FIELD01 = '" + reqJson.get("FIELD01") + "'");
        System.out.println(reqJson);
        reqJson.put("ID", id);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
        dbField.addInsertField(new DbField("ID", id));
        dbField.addInsertField(new DbField("UUID", (String) reqJson.get("UUID")));
        dbField.addInsertField(new DbField("AJ_DATE", (String) reqJson.get("AJ_DATE")));
        dbField.addInsertField(new DbField("AJ_NAME", (String) reqJson.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) reqJson.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) reqJson.get("AJ_SCANBRANCH")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", (String) reqJson.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("PDF_TYPE", (String) reqJson.get("PDF_TYPE")));
        dbField.addInsertField(new DbField("CALLBACK_URL", (String) reqJson.get("CALLBACK_URL")));
        dbField.addInsertField(new DbField("USER_CODE", (String) reqJson.get("USER")));

        int i;
        String signTmp;
        for (i = 1; i < 30; ++i) {
            signTmp = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString((String) reqJson.get(signTmp))) {
                dbField.addInsertField(new DbField(signTmp, (String) reqJson.get(signTmp)));
            }
        }

        for (i = 1; i < 100; ++i) {
            signTmp = "SIGN_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString((String) reqJson.get(signTmp))) {
                dbField.addInsertField(new DbField(signTmp, (String) reqJson.get(signTmp)));
            } else {
                dbField.addInsertField(new DbField(signTmp, "/"));
            }
        }

        System.out.println(dbField.getInsertSql());
        return dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    private boolean makepdf(Map decodeMap) {
        boolean bRet = false;
        String id = (String) decodeMap.get("PDF_TYPE");
        String pdfFileName = decodeMap.get("UUID") + ".pdf";
        System.out.println("reqJson:" + decodeMap);
        PdfTemplateField tmpField = null;
        tmpField = PdfTemplateUtil.getTemplateField(id);
        if (tmpField == null) {
            tmpField = PdfTemplateUtil.getTemplateFieldByCode(id);
        }

        workPath = BasicFileUtil.getMakeFilePath(tempPath, (String) decodeMap.get("QM_AJ_CODE"));
        if (!BasicFileUtil.isExistFolder(this.workPath)) {
            BasicFileUtil.makeDirectory(this.workPath);
        }

        if (tmpField != null) {
            String oldPdfFilepath = BasicFileUtil.getMakeFilePath(this.workPath, pdfFileName);
            File outFile = new File(oldPdfFilepath);
            System.out.println("outFile:" + outFile);
            if (tmpField.writePdfTemplateFile(outFile, decodeMap)) {
                logger.info("创建pdf成功");
                decodeMap.put("PDF_FILENAME", pdfFileName);
                bRet = true;
            }
        }

        return bRet;
    }


    private boolean createAjxx(Map decodeMap) {
        String field01 = (String) decodeMap.get("FIELD01");
        String businessCode = (String) decodeMap.get("BUSINESS_CODE");
        String isExistSql = "SELECT AJ_CODE FROM  LOAN_MAIN_AJXX WHERE FIELD01 ='" + field01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))  ";
        if (dbTran.isExistsData(isExistSql)) {
            decodeMap.put("AJ_CODE", dbTran.getFirstSQLFieldValue(isExistSql));
            return true;
        } else {
            String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + decodeMap.get("BUSINESS_CODE") + "')");
            String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", BasicDateUtil.getCurrentYearString() + "-" + decodeMap.get("AJ_BRANCH") + "-" + ajType);
            ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
            String newAjCode = "22" + BasicDateUtil.getCurrentYearString() + decodeMap.get("AJ_BRANCH") + ajType + ajNo;
            decodeMap.put("AJ_CODE", newAjCode);
            decodeMap.put("AJ_SCANMAN", decodeMap.get("USER"));
            docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
            if (ajxxJnxx.createDocument((String) decodeMap.get("BUSINESS_CODE"), decodeMap, null)) {
                return true;
            } else {
                System.out.println("档案创建失败" + ajxxJnxx.getMessage());
                return false;
            }
        }
    }


}
