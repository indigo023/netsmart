package wt.dzgjjwt;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.databaseIDMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import wt.dzgjj.util.WTUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 德州网厅电子合同视频面签接口
 * 注意！测试与生产环境此接口逻辑不一样，生产环境内外网之间有中转服务器，测试环境没有。
 *
 * @author Administrator
 */
public class getSingerContract implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger("wt.dzgjjwt.getSingerContract");
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
    private String rootPath = "";
    private String tempPath = "";
    private String workPath = "";
    private String code = "0";
    private String message = "操作失败";
    //private static String urlstr = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=CheckUpDataAction&vailduserlogin=false";
    private final String urlstr = systemConfigMgr.getConfigString("nwhostAddr")
            + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=TransDataToNWAction&JsFrame=miniui&vailduserlogin=false";

    public static void main(String[] args) {
    }

    public static void renameFile(String filePath, String fileName, String fileNameNew) {
        String oldFileName = filePath + "/" + fileName;
        File oldFile = new File(oldFileName);
        String newFileName = filePath + "/" + fileNameNew;
        File newFile = new File(newFileName);
        if (oldFile.exists() && oldFile.isFile()) {
            oldFile.renameTo(newFile);
        }
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("进入视频面签。。。");

        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        arg0.response.setHeader("Content-type", "text/html;charset=UTF-8");
        rootPath = getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        HashMap<String, String> resultMap = new HashMap<>();
        JSONObject reqJson = CommonUtil.getPostParameters(arg1);
        String encodeData = "";
        if (reqJson == null) {
            encodeData = arg1.getParameter("encodeData");
        } else {
            Map reqMap = JSONObject.fromObject(reqJson);
            encodeData = (String) reqMap.get("encodeData");
        }
        logger.info("encodeData--->" + encodeData);
        Map<String, String> decodeMap = CommonUtil.getRSAdecodeData(encodeData);
        logger.info("decodeMap:" + decodeMap);
        String field01 = decodeMap.get("FIELD01");
        String businessCode = decodeMap.get("BUSINESS_CODE");
        String pdfType = decodeMap.get("PDF_TYPE");
        String callback_url = decodeMap.get("CALLBACK_URL");


        /*if (dbTran.isNotExistsData("select * from loan_main_ajxx where aj_code ='" + ajcode + "' and flag = '9'")) {
            resultMap.put("code", code);
            resultMap.put("message", "流程执行有误");
            logger.info();(resultMap);
            arg0.setAjaxReturnMap(resultMap);
            return false;
        }*/


        try {
            if (transData(decodeMap)) {
                logger.info("请求中转服务器成功!");
                logger.info("decodeMap：" + decodeMap);
            } else {
                resultMap.put("code", code);
                resultMap.put("message", "请求异常");
                logger.error("请求中转服务器失败！");
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
//            JSONObject json = CommonUtil.getJson(urlstr);
//            logger.info("urlstr："+urlstr);
//
//            logger.info("内网返回信息："+json.toString());
        } catch (Exception e) {
            resultMap.put("code", code);
            resultMap.put("message", "网络异常,请求失败");
            logger.info("resultMap:" + resultMap);
            arg0.setAjaxReturnMap(resultMap);
            return false;
        }


        String ajcode = getAjcode(dbTran, businessCode, field01);
        logger.info("ajcode---->" + ajcode);
        if (ajcode == null) {
            resultMap.put("code", code);
            resultMap.put("message", "该笔档案不存在");
            logger.info(resultMap);
            arg0.setAjaxReturnMap(resultMap);
            return false;
        }
        decodeMap.put("AJ_CODE", ajcode);


        if (createQMAjxx(decodeMap)) {
            String uuid = UUID.randomUUID().toString();
            decodeMap.put("UUID", uuid);
            if ("DKHT_001".equals(pdfType)) {
                logger.info("进入电子合同视频面签");
                boolean flag = true;
                String[] strings = new String[]{"GJJDKSQB", "MQBL", "DKHT_001"};
                if (insertSignPersonData(decodeMap)) {
                    for (String PDF_TYPE : strings) {
                        logger.info("进入循环，PDF_TYPE：" + PDF_TYPE);
                        this.workPath = BasicFileUtil.getMakeFilePath(this.tempPath, decodeMap.get("QM_AJ_CODE"));
                        if (!BasicFileUtil.isExistFolder(this.workPath))
                            BasicFileUtil.makeDirectory(this.workPath);
                        String contractJnxx = this.dbTran.getFirstSQLFieldValue("select JNXX_NO from PDF_CUSTOM_JNXX where code = '" + PDF_TYPE + "'");
                        String downloadDKWTFile = CommonUtil.downloadDKWTFile(this.workPath, decodeMap.get("AJ_CODE"), contractJnxx);
                        renameFile(this.workPath, (new File(downloadDKWTFile)).getName(), (new StringBuilder()).append(decodeMap.get("UUID")).append("-" + PDF_TYPE).append(".pdf").toString());
                        if (insertQR(decodeMap)) {
                            Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + PDF_TYPE + "'");
                            if (CommonUtil.appendFile(decodeMap.get("QM_AJ_CODE"), (String) transMap.get("JNXX_NO"), (String) transMap.get("JNXX_TITLE"), (new StringBuilder()).append(decodeMap.get("UUID")).append("-" + PDF_TYPE).append(".pdf").toString(), this.workPath)) {

                            } else {

                                flag = false;
                                this.message = "1006-归档文件失败";
                                break;
                            }
                        } else {
                            flag = false;
                            this.message = "1005-插入QR表失败";
                            break;
                        }
                    }
                    if (flag) {
                        if (updateSignData(decodeMap)) {
                            this.code = "1";
                            this.message = "固化文件成功";
                            String transUrl = this.hostAddr + "/scanH5/spmqBef.jsp?field01=" + field01 + "&uuid=" + uuid + "&time=" + System.currentTimeMillis() + "&callback_url=" + callback_url;
                            resultMap.put("url", transUrl);
                        } else {
                            flag = false;
                            this.message = "1007-添加数据集数据失败";
                        }
                    } else {
                        logger.error("合同文件获取失败！");
                    }
                } else {
                    this.message = "1002-签字人信息添加失败";
                }


            } else {
                logger.info("进入其他表单签字环节");

                if (insertSignPersonData(decodeMap)) {
                    this.workPath = BasicFileUtil.getMakeFilePath(this.tempPath, decodeMap.get("QM_AJ_CODE"));
                    if (!BasicFileUtil.isExistFolder(this.workPath))
                        BasicFileUtil.makeDirectory(this.workPath);
                    String contractJnxx = this.dbTran.getFirstSQLFieldValue("select JNXX_NO from PDF_CUSTOM_JNXX where code = '" + decodeMap.get("PDF_TYPE") + "'");
                    String downloadDKWTFile = CommonUtil.downloadDKWTFile(this.workPath, decodeMap.get("AJ_CODE"), contractJnxx);
                    renameFile(this.workPath, (new File(downloadDKWTFile)).getName(), (new StringBuilder()).append(decodeMap.get("UUID")).append(".pdf").toString());
                    if (insertQR(decodeMap)) {
                        Map transMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "'");
                        if (CommonUtil.appendFile(decodeMap.get("QM_AJ_CODE"), (String) transMap.get("JNXX_NO"), (String) transMap.get("JNXX_TITLE"), (new StringBuilder()).append(decodeMap.get("UUID")).append(".pdf").toString(), this.workPath)) {
                            if (updateSignData(decodeMap)) {
                                String url = hostAddr + "/scanH5/signBef.jsp?uuid=" + decodeMap.get("UUID") + "&pdfType=" + decodeMap.get("PDF_TYPE");
                                String qrUrl = url.replace("signBef", "sign");
                                CommonUtil.createQRImg(uuid, qrUrl, tempPath);
                                resultMap.put("url", url);
                            } else {
                                this.message = "1007-添加数据集数据失败";
                            }
                        } else {
                            this.message = "1006-归档文件失败";
                        }
                    } else {
                        this.message = "1005-插入QR表失败";
                    }
                } else {
                    this.message = "1002-签字人信息添加失败";
                }
            }

        } else {
            this.message = "1001-签名档案创建失败";
        }
        resultMap.put("code", this.code);
        resultMap.put("message", this.message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }

    private boolean transData(Map transMap) {
        transMap.put("ACTION_NAME", "CheckUpDataAction");
        transMap.put("field01", transMap.get("FIELD01"));
        transMap.put("business_code", transMap.get("BUSINESS_CODE"));
        JSONObject dataJson = JSONObject.fromObject(transMap);
        logger.info("urlstr:" + urlstr);
        logger.info("dataJson:" + dataJson);
        JSONObject jsonText = WTUtil.postJson(urlstr, dataJson);
        logger.info("jsonText:" + jsonText);
        if ("1".equals(jsonText.get("code").toString())) {
            transMap.putAll(jsonText);
            return true;
        } else {
            return false;
        }
    }

    private boolean updateSignData(Map decodeMap) {
        String tableName = "TRANS_PDF_DATA";
        if (dbTran.isExistsData("SELECT * FROM " + tableName + " WHERE FIELD01='" + decodeMap.get("FIELD01") + "' AND PDF_TYPE ='" + decodeMap.get("PDF_TYPE") + "'")) {
            dbTran.ExecuteUpdateSQL("UPDATE " + tableName + " SET "
                    + " FIELD01 = '" + decodeMap.get("FIELD01") + "_BAK' WHERE FIELD01 = '" + decodeMap.get("FIELD01") + "' AND PDF_TYPE ='" + decodeMap.get("PDF_TYPE") + "'");
        }
        String id = databaseIDMgr.getSequence(this.dbTran, "S_" + tableName);
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
        dbField.addInsertField(new DbField("ID", id));
        dbField.addInsertField(new DbField("UUID", (String) decodeMap.get("UUID")));
        dbField.addInsertField(new DbField("PDF_TYPE", (String) decodeMap.get("PDF_TYPE")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", (String) decodeMap.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("AJ_CODE", (String) decodeMap.get("AJ_CODE")));
        dbField.addInsertField(new DbField("QM_AJ_CODE", (String) decodeMap.get("QM_AJ_CODE")));
        dbField.addInsertField(new DbField("QM_AJ_CODE", (String) decodeMap.get("QM_AJ_CODE")));
        dbField.addInsertField(new DbField("USER_CODE", (String) decodeMap.get("USER")));
        dbField.addInsertField(new DbField("CALLBACK_URL", (String) decodeMap.get("CALLBACK_URL")));
        /*dbField.addInsertField(new DbField("SIGN_01", (String) decodeMap.get("SIGN_01")));
        dbField.addInsertField(new DbField("SIGN_02", (String) decodeMap.get("SIGN_02")));
        dbField.addInsertField(new DbField("SIGN_03", (String) decodeMap.get("SIGN_03")));
        dbField.addInsertField(new DbField("SIGN_04", (String) decodeMap.get("SIGN_04")));*/


        int i;
        String signTmp;
        for (i = 1; i < 30; ++i) {
            signTmp = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString((String) decodeMap.get(signTmp))) {
                dbField.addInsertField(new DbField(signTmp, (String) decodeMap.get(signTmp)));
            }
        }

        for (i = 1; i < 100; ++i) {
            signTmp = "SIGN_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            if (BasicStringUtil.isNotNullString((String) decodeMap.get(signTmp))) {
                dbField.addInsertField(new DbField(signTmp, (String) decodeMap.get(signTmp)));
            } else {
                dbField.addInsertField(new DbField(signTmp, "/"));
            }
        }

        String insertSql = dbField.getInsertSql();
        logger.info(insertSql);
        return dbTran.ExecuteUpdateOnlyoneSQL(insertSql);
    }

    private boolean insertQR(Map decodeMap) {
        String uuid = (String) decodeMap.get("UUID");
        if (dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '0'")) {
            return true;
        } else {
            return dbTran.isExistsData("SELECT * FROM QRCODE WHERE UUID = '" + uuid + "' AND FLAG = '1'") ? dbTran.ExecuteUpdateOnlyoneSQL("UPDATE QRCODE SET FLAG = '0' WHERE UUID = '" + uuid + "'") : dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO QRCODE(UUID)VALUES('" + uuid + "')");
        }
    }


    //通过 BUSINESS_CODE 去获取 Aj_type
    private String getAjTypeByBusiness(DBExecuteTranMgr dbTran, String business_code) {
        String ajtypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        return dbTran.getFirstSQLFieldValue(ajtypeSql);
    }

    //通过获取的 AJ_type 去查找表中 Aj_code
    private String getAjcode(DBExecuteTranMgr dbTran, String business_code, String field01) {
        String aj_type = getAjTypeByBusiness(dbTran, business_code);
        logger.info("aj_type:" + aj_type);
        String ajcodesql = "";
        if (BasicStringUtil.isNotNullString(aj_type)) {
            ajcodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + aj_type + "' AND FIELD01='" + field01 + "'";
        }
        return dbTran.getFirstSQLFieldValue(ajcodesql);
    }

    private boolean insertSignPersonData(Map decodeMap) {
        boolean blnFlag = false;
        Map pdfMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + decodeMap.get("PDF_TYPE") + "-SIGN'");

        for (int i = 1; i < pdfMap.size(); ++i) {
            blnFlag = false;
            Map pdfMapCell = (Map) pdfMap.get(String.valueOf(i));
            String signName = (String) decodeMap.get(pdfMapCell.get("SIGN_NAME_FIELD"));
            String idCard = (String) decodeMap.get(pdfMapCell.get("ID_CARD_FIELD"));
            logger.info("signName------>" + signName);
            logger.info("idCard------>" + idCard);
            if (BasicStringUtil.isNotNullString(idCard) && !"/".equals(idCard)) {
                pdfMapCell.put("SIGN_NAME", signName);
                pdfMapCell.put("ID_CARD", idCard);
                String inSignPersonnSql = "INSERT INTO SIGN_PERSON_INFO(AJ_CODE,QM_AJ_CODE,UUID,SIGN_NAME,ID_CARD,JNXX_NO,PDF_TYPE,RELATION_NAME)VALUES('{:AJ_CODE}','{:QM_AJ_CODE}','{:UUID}','{:SIGN_NAME}','{:ID_CARD}','{:JNXX_NO}','{:PDF_TYPE}','{:RELATION_NAME}')";
                if (!dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSignPersonnSql, pdfMapCell, decodeMap))) {
                    return false;
                }

                blnFlag = true;
            } else {
                blnFlag = true;
            }
        }

        return blnFlag;
    }

    private boolean createQMAjxx(Map decodeMap) {
        Map qmMap = new HashMap();
        qmMap.put("BUSINESS_CODE", "QMZL");
        qmMap.put("AJ_BRANCH", "000000");
        qmMap.put("AJ_SCANBRANCH", "000000");
        qmMap.put("AJ_NAME", "签名资料档案");
        qmMap.put("AJ_DATE", new SimpleDateFormat("yyyyMMdd").format(new Date()));
        qmMap.put("AJ_SCANMAN", "system");
        qmMap.put("FIELD01", decodeMap.get("FIELD01") + "_QMZL");
        qmMap.put("FIELD02", new SimpleDateFormat("yyyyMMdd").format(new Date()));
        qmMap.put("FIELD03", "QMZL");
        qmMap.put("FIELD04", decodeMap.get("BUSINESS_CODE"));
        qmMap.put("AJ_LINK_CODE", decodeMap.get("AJ_CODE"));
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (ajxxJnxx.createDocument("QMZL", qmMap, null)) {
            decodeMap.put("QM_AJ_CODE", ajxxJnxx.getAjCode());
            return true;
        } else {
            logger.error("档案创建失败" + ajxxJnxx.getMessage());
            return false;
        }
    }
}
