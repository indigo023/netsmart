package wt;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONArray;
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
import wt.EnterpriseToCa.EnterpriseCa;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class GetSingerCAFileAction implements AjaxJsonInterface {
    public static String url = systemConfigMgr.getConfigString("ca.url") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=CertPdfAction&vailduserlogin=false";
    private static final Logger logger = Logger.getLogger("wt.GetSingerCAFileAction");
    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
    private final String isCA = systemConfigMgr.getConfigString("ca.isCa");

    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private String rootPath = "";

    private String tempPath = "";

    private String workPath = "";

    private String code = "0";

    private String message = "操作失败";

    private final String Caurl = "https://dsjj.dezhou.gov.cn/dzyz/api";

    private final String expirationTime = systemConfigMgr.getConfigString("expirationTime");

    private final double height = 120.0D;

    private final double width = 120.0D;

    public static boolean signPdf(Map<String, String> reqMap) throws IOException {
        String pdfPath = reqMap.get("PDFPRINTOUTFILE");
        String type = reqMap.get("CA_TYPE");
        String zx = reqMap.get("CA_X");
        String zy = reqMap.get("CA_Y");
        String pageNum = reqMap.get("CA_INDEX");
        System.out.println(pdfPath);
        System.out.println("type:" + type + "zx:" + zx + "zy:" + zy + "pageNum:" + pageNum);
        JSONObject object = new JSONObject();
        object.put("baseStr", CommonUtil.fileToBase64(pdfPath));
        object.put("pdfType", "/X=" + zx + "/Y=" + zy);
        object.put("pageNum", pageNum);
        JSONObject jsonObject = CommonUtil.postJson(url, object);
        String message1 = (String) jsonObject.get("message");
        CommonUtil.base64ToFile(message1, pdfPath);
        return true;
    }

    public static void main(String[] args) throws IOException {
        Calendar nowTime = Calendar.getInstance();
        nowTime.add(12, 60);
        System.out.println(nowTime.getTimeInMillis());
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        this.rootPath = getClass().getResource("").getPath();
        this.rootPath = this.rootPath.substring(0, this.rootPath.indexOf("WEB-INF"));
        this.tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        HashMap<Object, Object> resultMap = new HashMap<>();
        HashMap<String, String> enterpriseMap = new HashMap<>();
        try {
            JSONObject reqJson = CommonUtil.getPostParameters(arg1);
            System.out.println("reqJson:" + reqJson);
            String encodeData = "";
            if (reqJson == null) {
                encodeData = arg1.getParameter("encodeData");
            } else {
                JSONObject jSONObject = JSONObject.fromObject(reqJson);
                encodeData = (String) jSONObject.get("encodeData");
            }
            System.out.println("encodeData:" + encodeData);
            Map<String, String> decodeMap = CommonUtil.getRSAdecodeData(encodeData);
            System.out.println("decodeMap:" + decodeMap);
            if (createAjxx(decodeMap)) {
                if (createQMAjxx(decodeMap)) {
                    String uuid = UUID.randomUUID().toString();
                    decodeMap.put("UUID", uuid);
                    if (insertData(decodeMap)) {
                        if (insertSignPersonData(decodeMap)) {
                            if (makepdf(decodeMap)) {
                                String pdfType = decodeMap.get("PDF_TYPE");
                                if ("DWDKJCXY".equals(pdfType)) {
                                    String pdfPath = BasicFileUtil.getMakeFilePath(this.workPath, decodeMap.get("PDF_FILENAME"));
                                    enterpriseMap.put("pdfPath", pdfPath);
                                    enterpriseMap.put("uuid", uuid);
                                    Map pdfMap = this.dbTran.ExecuteSelectAllSQL("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "-SIGN'");
                                    Map pdfMapCell = (Map) pdfMap.get(String.valueOf(1));
                                    Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE UUID = '" + decodeMap.get("UUID") + "'");
                                    String signName = (String) transMap.get(pdfMapCell.get("SIGN_NAME_FIELD"));
                                    String idCard = (String) transMap.get(pdfMapCell.get("ID_CARD_FIELD"));
                                    EnterpriseCa ca = new EnterpriseCa();
                                    String token = ca.getToken();
                                    enterpriseMap.put("token", token);
                                    JSONObject enterpriseInfo = ca.getToEnterpriseInfo(signName, idCard, token);
                                    String resultMessage = (String) enterpriseInfo.get("return_message");
                                    String resultCode = (String) enterpriseInfo.get("result_code");
                                    String returnCode = (String) enterpriseInfo.get("return_code");
                                    if (!"1000".equals(returnCode) || !"success".equals(resultMessage) || !"0".equals(resultCode)) {
                                        resultMap.put("code", "-1");
                                        resultMap.put("message", "获取企业信息失败");
                                        if ("1008".equals(enterpriseInfo.get("return_code")))
                                            resultMap.put("message", "未注册该企业信息");
                                        System.out.println(resultMap);
                                        arg0.setAjaxReturnMap(resultMap);
                                        return false;
                                    }
                                    String userId = (String) JSONObject.fromObject(enterpriseInfo.get("data")).get("user_id");
                                    enterpriseMap.put("user_id", userId);
                                    JSONObject user_id = new JSONObject();
                                    user_id.put("user_id", userId);
                                    JSONObject object = ca.postCA(user_id, this.Caurl + "/v1/seal/getSealInfos", token);
                                    returnCode = (String) object.get("return_code");
                                    resultMessage = (String) object.get("return_message");
                                    resultCode = (String) object.get("result_code");
                                    System.out.println("=====" + object + "=====");
                                    if (!"1000".equals(returnCode) || !"success".equals(resultMessage) || !"0".equals(resultCode)) {
                                        this.message = "获取企业印章信息出错";
                                        System.out.println("=====" + this.message + "=====");
                                        resultMap.put("code", this.code);
                                        resultMap.put("message", this.message);
                                        arg0.setAjaxReturnMap(resultMap);
                                        return false;
                                    }
                                    JSONArray data = JSONArray.fromObject(object.get("data"));
                                    String status = "";
                                    for (int i = 0; i < data.size(); i++) {
                                        JSONObject SealInfoData = (JSONObject) data.get(i);
                                        String sealType = (String) SealInfoData.get("seal_type");
                                        if ("01".equals(sealType)) {
                                            status = String.valueOf(SealInfoData.get("status"));
                                            String seal_id = (String) SealInfoData.get("seal_id");
                                            enterpriseMap.put("seal_id", seal_id);
                                        }
                                    }
                                    if ("".equals(status)) {
                                        resultMap.put("code", "-4");
                                        resultMap.put("message", "未找到该企业公章信息");
                                        System.out.println(resultMap);
                                        arg0.setAjaxReturnMap(resultMap);
                                        return false;
                                    }
                                    if ("0".equals(status)) {
                                        resultMap.put("code", "-3");
                                        resultMap.put("message", "该企业印章被锁定");
                                        System.out.println(resultMap);
                                        arg0.setAjaxReturnMap(resultMap);
                                        return false;
                                    }
                                    Map<String, String> pdfMapCAInfo = (Map<String, String>) this.dbTran.ExecuteSelectAllSQL("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "'").get(String.valueOf(1));
                                    pdfMapCAInfo.put("PDFPRINTOUTFILE", pdfPath);
                                    signPdf(pdfMapCAInfo);
                                }
                                if (insertQR(decodeMap)) {
                                    Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "'");
                                    if (CommonUtil.appendFile(decodeMap.get("QM_AJ_CODE"), (String) transMap.get("JNXX_NO"), (String) transMap.get("JNXX_TITLE"), decodeMap.get("PDF_FILENAME"), this.workPath)) {
                                        if (updateSignData(decodeMap)) {
                                            this.code = "1";
                                            this.message = "固化文件成功";
                                            List pdfImageList = null;
                                            if (!"DWDKJCXY".equals(pdfType))
                                                pdfImageList = CommonUtil.pdfToImagePath(decodeMap.get("QM_AJ_CODE"), BasicFileUtil.getMakeFilePath(this.tempPath, decodeMap.get("QM_AJ_CODE"), decodeMap.get("PDF_FILENAME")), this.tempPath);
                                            String pageCount = "";
                                            if (pdfImageList != null)
                                                pageCount = "&pageCount=" + pdfImageList.size();
                                            String url = this.hostAddr + "/scanH5/signBef.jsp?uuid=" + decodeMap.get("UUID") + "&pdfType=" + decodeMap.get("PDF_TYPE") + pageCount;
                                            String qrUrl = url.replace("signBef", "sign");
                                            if ("DWDKJCXY".equals(pdfType)) {
                                                logger.info("DWDKJCXY----->" + enterpriseMap);
                                                qrUrl = corporateSeal(enterpriseMap.get("pdfPath"), enterpriseMap.get("user_id"), enterpriseMap.get("token"), enterpriseMap.get("seal_id"), pdfType, enterpriseMap.get("uuid"), decodeMap.get("FIELD01"));
                                                url = url.replace("jsp", "html");
                                            }
                                            CommonUtil.createQRImg(uuid, qrUrl, this.tempPath);
                                            resultMap.put("url", url);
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
        } catch (Exception var13) {
            logger.error("程序未知异常，异常信息为：", var13);
            this.message = "程序未知异常";
        }
        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }

    private boolean insertSignPersonData(Map decodeMap) {
        boolean blnFlag = false;
        Map pdfMap = this.dbTran.ExecuteSelectAllSQL("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "-SIGN'");
        for (int i = 1; i < pdfMap.size(); i++) {
            blnFlag = false;
            Map<String, String> pdfMapCell = (Map) pdfMap.get(String.valueOf(i));
            Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE UUID = '" + decodeMap.get("UUID") + "'");
            String signName = (String) transMap.get(pdfMapCell.get("SIGN_NAME_FIELD"));
            String idCard = (String) transMap.get(pdfMapCell.get("ID_CARD_FIELD"));
            if (BasicStringUtil.isNotNullString(idCard) && !"/".equals(idCard)) {
                pdfMapCell.put("SIGN_NAME", signName);
                pdfMapCell.put("ID_CARD", idCard);
                String inSignPersonnSql = "INSERT INTO SIGN_PERSON_INFO(AJ_CODE,QM_AJ_CODE,UUID,SIGN_NAME,ID_CARD,JNXX_NO,PDF_TYPE,RELATION_NAME)VALUES('{:AJ_CODE}','{:QM_AJ_CODE}','{:UUID}','{:SIGN_NAME}','{:ID_CARD}','{:JNXX_NO}','{:PDF_TYPE}','{:RELATION_NAME}')";
                if (!this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSignPersonnSql, pdfMapCell, decodeMap)))
                    return false;
                blnFlag = true;
            } else {
                blnFlag = true;
            }
        }
        return blnFlag;
    }

    private boolean updateSignData(Map decodeMap) {
        String tableName = "TRANS_PDF_DATA";
        String upSql = "UPDATE " + tableName + " SET AJ_CODE = '{:AJ_CODE}',QM_AJ_CODE='{:QM_AJ_CODE}' WHERE UUID = '{:UUID}'";
        System.out.println(BasicParamString.getParseString(upSql, decodeMap));
        return this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(upSql, decodeMap));
    }

    private boolean createQMAjxx(Map<String, String> decodeMap) {
        Map<Object, Object> qmMap = new HashMap<>();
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
        }
        System.out.println("档案创建失败" + ajxxJnxx.getMessage());
        return false;
    }

    private boolean insertQR(Map decodeMap) {
        String uuid = (String) decodeMap.get("UUID");
        if (this.dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '0'"))
            return true;
        return this.dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '1'") ? this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE QRCODE SET FLAG = '0' WHERE UUID = '" + uuid + "'") : this.dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO QRCODE(UUID)VALUES('" + uuid + "')");
    }

    private boolean insertData(Map<String, String> reqJson) {
        String tableName = "TRANS_PDF_DATA";
        String id = databaseIDMgr.getSequence(this.dbTran, "S_" + tableName);
        reqJson.put("ID", id);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
        dbField.addInsertField(new DbField("ID", id));
        dbField.addInsertField(new DbField("UUID", reqJson.get("UUID")));
        dbField.addInsertField(new DbField("AJ_DATE", reqJson.get("AJ_DATE")));
        dbField.addInsertField(new DbField("AJ_NAME", reqJson.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_BRANCH", reqJson.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", reqJson.get("AJ_SCANBRANCH")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", reqJson.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("PDF_TYPE", reqJson.get("PDF_TYPE")));
        dbField.addInsertField(new DbField("CALLBACK_URL", reqJson.get("CALLBACK_URL")));
        dbField.addInsertField(new DbField("USER_CODE", reqJson.get("USER")));
        int i;
        for (i = 1; i < 30; i++) {
            String signTmp = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString(reqJson.get(signTmp)))
                dbField.addInsertField(new DbField(signTmp, reqJson.get(signTmp)));
        }
        for (i = 1; i < 100; i++) {
            String signTmp = "SIGN_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString(reqJson.get(signTmp))) {
                dbField.addInsertField(new DbField(signTmp, reqJson.get(signTmp)));
            } else {
                dbField.addInsertField(new DbField(signTmp, "/"));
            }
        }
        System.out.println(dbField.getInsertSql());
        return this.dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    private boolean makepdf(Map<String, String> decodeMap) {
        boolean bRet = false;
        String id = decodeMap.get("PDF_TYPE");
        String pdfFileName = decodeMap.get("UUID") + ".pdf";
        System.out.println("reqJson:" + decodeMap);
        PdfTemplateField tmpField = null;
        tmpField = PdfTemplateUtil.getTemplateField(id);
        if (tmpField == null)
            tmpField = PdfTemplateUtil.getTemplateFieldByCode(id);
        this.workPath = BasicFileUtil.getMakeFilePath(this.tempPath, decodeMap.get("QM_AJ_CODE"));
        if (!BasicFileUtil.isExistFolder(this.workPath))
            BasicFileUtil.makeDirectory(this.workPath);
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

    private boolean createAjxx(Map<String, String> decodeMap) {
        String field01 = decodeMap.get("FIELD01");
        String businessCode = decodeMap.get("BUSINESS_CODE");
        String isExistSql = "SELECT AJ_CODE FROM  LOAN_MAIN_AJXX WHERE FIELD01 ='" + field01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))  ";
        if (this.dbTran.isExistsData(isExistSql)) {
            decodeMap.put("AJ_CODE", this.dbTran.getFirstSQLFieldValue(isExistSql));
            return true;
        }
        String ajType = this.dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + decodeMap.get("BUSINESS_CODE") + "')");
        String ajNo = databaseIDMgr.getFieldNextValue(this.dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", BasicDateUtil.getCurrentYearString() + "-" + decodeMap.get("AJ_BRANCH") + "-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String newAjCode = "22" + BasicDateUtil.getCurrentYearString() + decodeMap.get("AJ_BRANCH") + ajType + ajNo;
        decodeMap.put("AJ_CODE", newAjCode);
        decodeMap.put("AJ_SCANMAN", decodeMap.get("USER"));
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (ajxxJnxx.createDocument(decodeMap.get("BUSINESS_CODE"), decodeMap, null))
            return true;
        System.out.println("档案创建失败" + ajxxJnxx.getMessage());
        return false;
    }

    public String corporateSeal(String pdfPath, String user_id, String token, String seal_id, String pdfType, String uuid, String field01) throws IOException {
        EnterpriseCa ca = new EnterpriseCa();
        JSONObject contract = ca.uploadToEnterpriseCa(pdfPath, "contract", user_id, token);
        System.out.println("contract----->" + contract);
        JSONObject data1 = (JSONObject) contract.get("data");
        String fileId = (String) data1.get("file_id");
        JSONObject contracts = new JSONObject();
        contracts.put("name", "住房公积金单位代扣缴存协议");
        contracts.put("user_id", user_id);
        contracts.put("file_id", fileId);
        contracts.put("description", "德州公积金企业印章");
        JSONObject contractJson = ca.postCA(contracts, "https://dsjj.dezhou.gov.cn/dzyz/api/v1/contract/add", token);
        System.out.println("contractJson----->" + contractJson);
        JSONObject data2 = (JSONObject) contractJson.get("data");
        this.dbTran.ExecuteUpdateSQL("update sign_person_info set CONTRACTFILE_ID = '" + fileId + "' where uuid = '" + uuid + "'");
        JSONObject add = new JSONObject();
        add.put("contract_id", data2.get("contract_id"));
        add.put("user_id", user_id);
        System.out.println("回调地址：" + this.hostAddr + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=GetCorporateSealFlagAction&vailduserlogin=false&uuid=" + uuid);
        add.put("url", this.hostAddr + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=GetCorporateSealFlagAction&vailduserlogin=false&uuid=" + uuid);
        Calendar nowTime = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        nowTime.add(12, Integer.parseInt(this.expirationTime));
        System.out.println(sdf.format(nowTime.getTime()));
        add.put("expire_time", sdf.format(nowTime.getTime()));
        add.put("qr_code_width", Integer.valueOf(90));
        add.put("qr_code_height", Integer.valueOf(90));
        add.put("remark", "德州公积金企业印章");
        JSONArray fields = new JSONArray();
        Map sqlFieldMap = this.dbTran.getSelectSQLFieldMap("select * from pdf_custom_jnxx where code = '" + pdfType + "-SIGN'");
        double horizontal = Double.parseDouble((String) sqlFieldMap.get("CA_X"));
        double vertical = Double.parseDouble((String) sqlFieldMap.get("CA_Y"));
        sqlFieldMap.get("CA_TYPE");
        int page_number = Integer.parseInt((String) sqlFieldMap.get("CA_INDEX"));
        JSONObject field = new JSONObject();
        field.put("height", Double.valueOf(this.height));
        field.put("horizontal", Double.valueOf(horizontal));
        field.put("page_number", Integer.valueOf(page_number));
        field.put("seal_id", seal_id);
        field.put("vertical", Double.valueOf(vertical));
        field.put("width", Double.valueOf(this.width));
        fields.add(field);
        add.put("fields", fields);
        JSONObject postCA = ca.postCA(add, "https://dsjj.dezhou.gov.cn/dzyz/api/v1/scan/contract/add", token);
        JSONObject data4 = (JSONObject) postCA.get("data");
        data4.get("prepare_id");
        JSONObject prepareIdJson = new JSONObject();
        prepareIdJson.put("type", "2");
        prepareIdJson.put("user_id", user_id);
        prepareIdJson.put("contract_id", data2.get("contract_id"));
        prepareIdJson.put("expiration_time", Long.valueOf(nowTime.getTimeInMillis()));
        prepareIdJson.put("notify_url", add.get("url"));
        prepareIdJson.put("business_id", field01);
        JSONArray info = new JSONArray();
        JSONObject infoOne = new JSONObject();
        infoOne.put("x", String.valueOf(horizontal));
        infoOne.put("y", String.valueOf(vertical));
        infoOne.put("page", String.valueOf(page_number));
        infoOne.put("w", String.valueOf(this.width));
        infoOne.put("h", String.valueOf(this.height));
        info.add(infoOne);
        prepareIdJson.put("info", info.toString());
        return prepareIdJson.toString();
    }
}
