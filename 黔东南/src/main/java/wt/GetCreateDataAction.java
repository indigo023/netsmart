package wt;

import basic.*;
import database.*;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.LoanMainAjxxName;
import storeMgr.doccreate.dangAnFuYong;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import storeMgr.docindex.jnxxdir.ShareAjxxManager;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

public class GetCreateDataAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(getClass());

    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

    private String rootPath = "";

    private String tempPath = "";

    private String wtSource = "";

    private String wtUser = "";

    private DBExecuteTranMgr dbTran = new DBExecuteTranMgr("wt.GetCreateDataAction");

    private String checkUpBackUrlStr = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=NWCheckBackFlagAction&JsFrame=miniui&vailduserlogin=false";

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil((DBExecuteTranMgr)null);
        boolean debug = true;
        this.rootPath = getClass().getResource("").getPath();
        this.rootPath = this.rootPath.substring(0, this.rootPath.indexOf("WEB-INF"));
        this.tempPath = BasicFileUtil.getMakeFilePath(this.rootPath, "temp");
        String serverStr = systemConfigMgr.getConfigString("hostAddr");
        WriteErrorLogUtil.writeErrLog("GetCreateDataAction", "ajaxExecute", request.getQueryString(), "wtLog", "wtLog.txt");
        String ocrBln = systemConfigMgr.getConfigString("wt.ocr");
        this.wtSource = systemConfigMgr.getConfigString("RSA.source");
        String RSAtest = systemConfigMgr.getConfigString("RSA.testFlag");
        String timeOutFlag = systemConfigMgr.getConfigString("RSA.timeOutFlag");
        String timeOut = systemConfigMgr.getConfigString("RSA.time");
        String urlReFreshFlag = systemConfigMgr.getConfigString("RSA.urlReFreshFlag");
        String checkBackFlag = systemConfigMgr.getConfigString("RSA.checkBackFlag");
        String wtAjcodePrefix = systemConfigMgr.getConfigString("RSA.wtajcodeprefix");
        Map descMap = BasicStringUtil.getParseMapString(actionItem.ajaxRunDesc);
        if (BasicStringUtil.isNullString(timeOut))
            timeOut = "300";
        if (BasicStringUtil.isNullString(wtAjcodePrefix))
            wtAjcodePrefix = "22";
        new BasicSplitStringUtil();
        String encodeData = request.getParameter("encodeData");
        if (BasicStringUtil.isNullString(encodeData))
            encodeData = request.getParameter("encodedData");
        String user = request.getParameter("user");
        String uuid = "";
        Map decodeMap = new HashMap<>();
        Map<Object, Object> resultMap = new HashMap<>();
        String message = "";
        if (BasicStringUtil.isNullString(encodeData)) {
            System.out.println("encodeData为空，不进行RSA加解密");
            try {
                System.out.println("字符串转换前：" + request.getQueryString());
                String decode = URLDecoder.decode(request.getQueryString(), "UTF-8");
                System.out.println("字符串转换后：" + decode);
                if (!decode.startsWith("&"))
                    decode = "&" + decode;
                Map tempMap = BasicStringUtil.getParseMapString(decode, "&");
                Set<String> keySet = tempMap.keySet();
                Iterator<String> var26 = keySet.iterator();
                while (var26.hasNext()) {
                    String str1 = var26.next();
                    String str2 = str1.toUpperCase();
                    decodeMap.put(str2, tempMap.get(str1));
                }
                uuid = UUID.randomUUID().toString();
                decodeMap.put("UUID", uuid);
                decodeMap.put("mode", decodeMap.get("JKLX"));
                decodeMap.put("user", decodeMap.get("USER"));
            } catch (UnsupportedEncodingException var64) {
                var64.printStackTrace();
            }
        } else {
            System.out.println("encodeData不为空，进行RSA加解密");
            decodeMap = CommonUtil.getRSAdecodeData(encodeData.replaceAll(" ", "+"));
        }
        System.out.println(decodeMap);
        System.out.println(request.getParameterMap().toString());
        String msg = cheackParams(actionItem, decodeMap);
        if (msg != null) {
            this.logger.warn("参数校验不通过：" + msg);
            try {
                actionItem.response.sendRedirect(getUrl(msg));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return false;
        }
        Long nowTime = Long.valueOf(System.currentTimeMillis());
        String time = String.valueOf(decodeMap.get("TIME"));
        if (BasicStringUtil.isNullString(time)) {
            message = "time参数为空";
            this.logger.info(message);
            resultMap.put("code", "0");
            resultMap.put("message", message);
            actionItem.setAjaxReturnMap(resultMap);
            return false;
        }
        boolean testFLag = false;
        if ("true".equals(RSAtest))
            testFLag = true;
        if (!testFLag && "true".equals(timeOutFlag)) {
            Long paramTime = Long.valueOf(time);
            if (nowTime.longValue() - paramTime.longValue() > (Integer.valueOf(timeOut).intValue() * 1000)) {
                message = "调用超时";
                this.logger.info(message);
                resultMap.put("code", "0");
                resultMap.put("message", message);
                actionItem.setAjaxReturnMap(resultMap);
                return false;
            }
        }
        String callbackUrl = (String)decodeMap.get("HDDZ");
        callbackUrl = CommonUtil.transHttpChar(callbackUrl);
        System.out.println(callbackUrl);
        if ("csgjjwt".equals(this.wtSource)) {
            if ("wx".equals(decodeMap.get("BLQD"))) {
                callbackUrl = "https://wx.csgjj.com.cn/mobileApp/weixin/" + callbackUrl;
            } else if ("wt".equals(decodeMap.get("BLQD"))) {
                callbackUrl = "https://www.csgjj.com.cn/netface/" + callbackUrl;
            }
        } else if ("yygjjwt".equals(this.wtSource)) {
            callbackUrl = callbackUrl.replace("http*", "http:");
            callbackUrl = callbackUrl.replace("https*", "https:");
        } else if ("dygjjwt".equals(this.wtSource)) {
            this.tempPath = BasicFileUtil.getMakeFilePath(this.rootPath, "dzda_temp");
        }
        System.out.println("tempPath:" + this.tempPath);
        System.out.println(callbackUrl);
        decodeMap.put("CALLBACK_URL", callbackUrl);
        String rsaMarkId = databaseIDMgr.getSequence((DBExecuteTranInterface)this.dbTran, "S_RSA_MARK");
        uuid = UUID.randomUUID().toString();
        String insRSASql = "INSERT INTO RSA_MARK(ID,BUSINESS_CODE,AJ_DATE,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,RSA_MODE,FLAG,UUID,FIELD08,FIELD09,SCANMAN,CALLBACK_URL,REPEAT_FIELD01,CLBH) VALUES('" + rsaMarkId + "','{:YWLXDM}','{:YWRQ}','{:YWLSH}','{:FIELD02}','{:FIELD03}','{:ZJHM}','{:DWZH}','{:GRZH}','{:FIELD07}','{:BLQD}','0','" + uuid + "','{:JKHTBH}'，'{:FIELD09}','{:BLQD}','" + callbackUrl + "','{:REPEAT_FIELD01}','{:CLBH}')";
        System.out.println("decodeMap = " + decodeMap);
        System.out.println("insRSASql = " + BasicParamString.getParseString(insRSASql, decodeMap));
        this.dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(insRSASql, decodeMap));
        String insEncodeSql = "INSERT INTO RSA_MARK_ENCODE(UUID,FIELD01,FIELD03)VALUES('" + uuid + "','{:FIELD01}','{:FIELD03}')";
        this.dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(insEncodeSql, decodeMap));
        ClobField getColbfield = new ClobField();
        getColbfield.setClobString(encodeData);
        this.dbTran.UpdateClobField("UPDATE RSA_MARK_ENCODE SET ENCODECLOB = ?  WHERE UUID ='" + uuid + "'", getColbfield);
        String businessCode = (String)decodeMap.get("YWLXDM");
        String ajName = (String)decodeMap.get("AJTM");
        String ajDate = (String)decodeMap.get("YWRQ");
        String field01 = (String)decodeMap.get("YWLSH");
        String field02 = (String)decodeMap.get("FIELD02");
        String field03 = (String)decodeMap.get("FIELD03");
        this.wtUser = (String)decodeMap.get("BLQD");
        String mode = (String)decodeMap.get("JKLX");
        String repeatField01 = (String)decodeMap.get("REPEAT_FIELD01");
        this.logger.info("repeatField01----->" + repeatField01);
        if (BasicStringUtil.isNullString(mode))
            mode = "scan";
        String ajType = this.dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
        String existSQL = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE = '" + ajType + "'";
        resultMap.put("code", "0");
        resultMap.put("message", "创建失败！");
        if ("scan".equals(mode)) {
            if (BasicStringUtil.isNotNullString(ajType)) {
                if (BasicStringUtil.isNullString(ajName)) {
                    ajName = "提取档案";
                    decodeMap.put("AJ_NAME", ajName);
                }
                if (BasicStringUtil.isNotNullString(field01, ajName, ajDate)) {
                    Map<Object, Object> dataMap = new HashMap<>();
                    dataMap.put("AJ_BRANCH", BasicStringUtil.isNullString((String)decodeMap.get("YWBLJGDM")) ? "000000" : decodeMap.get("YWBLJGDM"));
                    dataMap.put("AJ_SCANBRANCH", BasicStringUtil.isNullString((String)decodeMap.get("YWCSJGDM")) ? "000000" : decodeMap.get("YWCSJGDM"));
                    dataMap.put("AJ_SCANMAN", decodeMap.get("BLQD"));
                    dataMap.put("user", decodeMap.get("BLQD"));
                    dataMap.put("MODE", decodeMap.get("JKLX"));
                    dataMap.put("FLOW_CODE", decodeMap.get("YWLSH"));
                    dataMap.put("AJ_NAME", decodeMap.get("AJTM"));
                    if ("hhzgjjwt".equals(this.wtSource))
                        if (BasicStringUtil.isNullString((String)decodeMap.get("FIELD07"))) {
                            dataMap.put("AJ_NAME", decodeMap.get("AJTM"));
                        } else {
                            dataMap.put("AJ_NAME", decodeMap.get("FIELD07"));
                        }
                    dataMap.put("AJ_DATE", decodeMap.get("YWRQ"));
                    dataMap.put("FIELD01", decodeMap.get("YWLSH"));
                    dataMap.put("FIELD02", decodeMap.get("FIELD02"));
                    if ("dygjjwt".equals(this.wtSource)) {
                        dataMap.put("FIELD03", decodeMap.get("FIELD04"));
                        dataMap.put("FIELD04", decodeMap.get("ZJHM"));
                        dataMap.put("FIELD05", decodeMap.get("AJTM"));
                    } else {
                        dataMap.put("FIELD03", decodeMap.get("FIELD03"));
                        dataMap.put("FIELD04", decodeMap.get("ZJHM"));
                        dataMap.put("FIELD05", decodeMap.get("DWZH"));
                    }
                    dataMap.put("FIELD06", decodeMap.get("GRZH"));
                    dataMap.put("FIELD07", decodeMap.get("FIELD07"));
                    dataMap.put("FIELD08", decodeMap.get("JKHTBH"));
                    dataMap.put("FIELD09", decodeMap.get("FIELD09"));
                    dataMap.put("FIELD10", decodeMap.get("FIELD10"));
                    dataMap.put("FIELD11", decodeMap.get("FIELD11"));
                    dataMap.put("FIELD12", decodeMap.get("FIELD12"));
                    dataMap.put("FIELD13", decodeMap.get("FIELD13"));
                    dataMap.put("FIELD29", decodeMap.get("FIELD29"));
                    dataMap.put("FIELD30", decodeMap.get("FIELD30"));
                    //20241023新增复用
                    dataMap.put("CLBH", decodeMap.get("CLBH"));

                    if ("yygjjwt".equals(this.wtSource))
                        dataMap.put("MATE_FLAG", decodeMap.get("MATE_FLAG"));
                    dataMap.put("BUSINESS_CODE", decodeMap.get("YWLXDM"));
                    System.out.println("businessCode:" + businessCode);
                    System.out.println("dataMap:" + dataMap);
                    String ajNo = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface)this.dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", BasicDateUtil.getCurrentYearString() + "-" + decodeMap.get("YWBLJGDM") + "-" + ajType);
                    ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
                    String ywbljgdm = (String)decodeMap.get("YWBLJGDM");
                    String newAjCode = wtAjcodePrefix + BasicDateUtil.getCurrentYearString() + ywbljgdm.substring(ywbljgdm.length() - 3, ywbljgdm.length()) + ajType + ajNo;
                    dataMap.put("AJ_CODE", newAjCode);
                    System.out.println("=========================================================");
                    System.out.println("=================businessCode========================================" + businessCode);
                    System.out.println("=================dataMap========================================" + dataMap);
                    if (ajxxJnxx.createDocument(businessCode, dataMap, (RSMemoryMgr)null)) {
                        String ajCode = ajxxJnxx.getAjCode();
                        message = "创建档案成功";

                        //20241023新增复用
                        this.logger.info(message+",开始复用。。。");
                        dangAnFuYong fuyong= new dangAnFuYong();
                        fuyong.execute(ajCode,businessCode,"wt");

                        dataMap.put("AJ_CODE", ajCode);
                        decodeMap.put("AJ_CODE", dataMap.get("AJ_CODE"));
                        decodeMap.put("UUID", uuid);
                        insertQRData(this.dbTran, decodeMap);
                        String lxdm = (String)decodeMap.get("YWLXDM");
                        if (BasicStringUtil.isNotNullString(lxdm)) {
                            this.logger.info("--------执行目录变更操作---------");
                            delByLCDM(ajCode, businessCode, lxdm);
                        } else {
                            this.logger.info("--------不执行目录变更操作--------");
                        }
                        this.logger.info(message);
                        System.out.println("==============创建目录= ===========" + lxdm);
                        System.out.println("==============创建目录= ===========" + descMap.size());
                        System.out.println("==============创建目录= ===========" + BasicStringUtil.isNotNullString((String)descMap.get("YWLXDM")));
                        if (descMap.size() > 1 && BasicStringUtil.isNotNullString((String)descMap.get("YWLXDM")))
                            if ("DSJ".equals(descMap.get("YWLXDM"))) {
                                System.out.println("==============DSJ = ===========" + lxdm);
                                appendOtherAjCodeFile(this.dbTran, descMap, dataMap);
                            } else {
                                System.out.println("=============== ===========" + lxdm);
                                appendOCRAjCodeFile(this.dbTran, descMap, dataMap);
                            }
                        this.logger.info("ajxxJnxx.getFindRowCount()---->" + ajxxJnxx.getFindRowCount());
                        if (BasicStringUtil.isNotNullString(repeatField01) && ajxxJnxx.getFindRowCount() == 0) {
                            if ("dygjjwt".equals(this.wtSource)) {
                                String str = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=CheckUpDataAction&JsFrame=miniui&vailduserlogin=false&field01=" + repeatField01 + "&business_code=" + (String)decodeMap.get("YWLXDM");
                                JSONObject reqJson = CommonUtil.postJson(str, (JSONObject)null);
                                System.out.println("复用结果：" + reqJson);
                            }
                            String ajFlag = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = '" + repeatField01 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))";
                            System.out.println(ajFlag);
                            String selSql = this.dbTran.getFirstSQLFieldValue(ajFlag);
                            if (BasicStringUtil.isNotNullString(selSql)) {
                                CommonUtil.copyDocumentWithJnxxNo(selSql, ajxxJnxx.getAjCode());
                            } else {
                                System.out.println("待复用的档案为空");
                            }
                        } else {
                            this.logger.info("执行这里");
                        }
                        if ("testocr".equals(businessCode)) {
                            HashMap<Object, Object> ocrMap = new HashMap<>();
                            ocrMap.put("UUID", uuid);
                            ocrMap.put("FIELD01", "OCR" + field01);
                            ocrMap.put("BUSINESS_CODE", "OCR");
                            if (createOCRAjxx(decodeMap))
                                if (insertOCRDataResult(decodeMap)) {
                                    System.out.println("OCR数据初始化成功");
                                } else {
                                    System.out.println("OCR数据初始化失败");
                                }
                        }
                        resultMap.put("code", "1");
                        resultMap.put("message", message);
                        if (this.dbTran.isExistsData("SELECT UUID FROM RSA_MARK WHERE UUID = '" + uuid + "' AND AJ_CODE IS NULL")) {
                            String ajFlag = (String)decodeMap.get("isbz");
                            if (BasicStringUtil.isNotNullString(ajFlag)) {
                                this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE RSA_MARK SET AJ_CODE = '" + ajxxJnxx.getAjCode() + "',ISBZ='" + ajFlag + "' WHERE UUID = '" + uuid + "'");
                            } else {
                                this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE RSA_MARK SET AJ_CODE = '" + ajxxJnxx.getAjCode() + "' WHERE UUID = '" + uuid + "'");
                            }
                        }
                        System.out.println("checkBackFlag:" + checkBackFlag);
                        if ("true".equals(checkBackFlag)) {
                            System.out.println("需要检查档案回退情况");
                            String ajFlag = this.dbTran.getFirstSQLFieldValue("SELECT FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajxxJnxx.getAjCode() + "'");
                            if ("9".equals(ajFlag)) {
                                System.out.println("falg=9,需要检查档案回退情况");
                                JSONObject reqJson = new JSONObject();
                                reqJson.put("AJ_CODE", ajxxJnxx.getAjCode());
                                JSONObject resultJson = CommonUtil.postJson(this.checkUpBackUrlStr, reqJson);
                                System.out.println(resultJson);
                                if ("1".equals(resultJson.get("code"))) {
                                    JSONObject dataJson = (JSONObject)resultJson.get("data");
                                    if ("19".equals(dataJson.get("flag")))
                                        this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG = '0' WHERE AJ_CODE = '" + ajxxJnxx.getAjCode() + "'");
                                }
                            }
                        }
                        if ("true".equals(ocrBln)) {
                            HashMap<Object, Object> ocrMap = new HashMap<>();
                            ocrMap.put("UUID", uuid);
                            ocrMap.put("FIELD01", field01);
                            ocrMap.put("BUSINESS_CODE", businessCode);
                            if (createOCRAjxx(decodeMap))
                                if (insertOCRDataResult(decodeMap)) {
                                    System.out.println("OCR数据初始化成功");
                                } else {
                                    System.out.println("OCR数据初始化失败");
                                }
                        }
                        if ("true".equalsIgnoreCase(docServerConfig.getConfigString("autoSaveShare")) && ajxxJnxx.getFindRowCount() < 1) {
                            ShareAjxxManager shareObj = new ShareAjxxManager((DBExecuteTranMgr)null, ajCode);
                            shareObj.mangerShareAjxx();
                        }
                        if ("true".equals(ocrBln)) {
                            String selSql = "SELECT * FROM LOAN_MAIN_AJXXNAME WHERE IS_SHARE=1 AND AJ_TYPE = '" + ajxxJnxx.getAjxxDocId() + "'";
                            Map ajxxNameMap = this.dbTran.ExecuteSelectAllSQL(selSql);
                            for (int i = 1; i < ajxxNameMap.size(); i++) {
                                Map localMap = (Map)ajxxNameMap.get(String.valueOf(i));
                                System.out.println(localMap);
                                String jnxxNo = (String)localMap.get("ID");
                                String ocrCode = this.dbTran.getFirstSQLFieldValue("SELECT OCR_CODE FROM WT_OCR_BUS_CONFIG WHERE JNXX_NO = '" + jnxxNo + "'");
                                String shareId = (String)localMap.get("SHARE_ID");
                                String shareField = (String)localMap.get("SHARE_FIELD");
                                String keyWord = (String)dataMap.get(shareField);
                                System.out.println("shareField:" + shareField);
                                System.out.println("keyWord:" + keyWord);
                                System.out.println("shareId:" + shareId);
                                Map shareMap = this.dbTran.getSelectSQLFieldMap("SELECT SHARE_AJ_CODE,SHARE_JNXX_NO,SHARE_FILE_NUM FROM LOAN_MAIN_SHARE WHERE SHARE_KEYWORD='" + keyWord + "' and SHARE_ID=" + shareId);
                                System.out.println("shareMap:" + shareMap);
                                String shareAjCode = (String)shareMap.get("SHARE_AJ_CODE");
                                System.out.println("shareAjCode:" + shareAjCode);
                                if (BasicStringUtil.isNotNullString(shareAjCode)) {
                                    Map shareAjxxMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + shareAjCode + "'");
                                    Map shareOcrMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM WT_OCR_RESULT WHERE  FIELD01='" + shareAjxxMap.get("FIELD01") + "'  AND BUSINESS_CODE = '" + shareAjxxMap.get("FIELD03") + "' AND OCR_CODE = '" + ocrCode + "' ");
                                    System.out.println("selSq:SELECT * FROM WT_OCR_RESULT WHERE  FIELD01='" + shareAjxxMap.get("FIELD01") + "'  AND BUSINESS_CODE = '" + shareAjxxMap.get("FIELD03") + "' AND OCR_CODE = '" + ocrCode + "' ");
                                    System.out.println("shareOcrMap:" + shareOcrMap);
                                    DbFieldSqlUtil dbField = new DbFieldSqlUtil("WT_OCR_RESULT");
                                    for (int j = 1; j < 100; j++) {
                                        String ocrTmp = "OCR_" + BasicStringUtil.fillLeftString(String.valueOf(j), 2, "0");
                                        String ocrData = (String)shareOcrMap.get(ocrTmp);
                                        if (BasicStringUtil.isNotNullString(ocrData))
                                            dbField.addUpdateField(new DbField(ocrTmp, ocrData));
                                    }
                                    dbField.addUpdateField(new DbField("UPDATE_TIME", "SYSDATE"));
                                    dbField.addWhereField(new DbField("FIELD01", "{:FIELD01}"));
                                    dbField.addWhereField(new DbField("BUSINESS_CODE", "{:BUSINESS_CODE}"));
                                    dbField.addWhereField(new DbField("OCR_CODE", "{:OCR_CODE}"));
                                    System.out.println(dbField.getUpdateSql());
                                    System.out.println(BasicParamString.getParseString(dbField.getUpdateSql().replace("'SYSDATE'", "SYSDATE"), dataMap, shareOcrMap));
                                    this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(dbField.getUpdateSql().replace("'SYSDATE'", "SYSDATE"), dataMap, shareOcrMap));
                                }
                            }
                        }
                        if ("hnszgjjwt".equals(this.wtSource) && BasicStringUtil.isNullString(encodeData)) {
                            resultMap.put("aj_type", ajType);
                            resultMap.put("aj_code", ajxxJnxx.getAjCode());
                        } else {
                            turnToJsp(this.dbTran, newAjCode, serverStr, mode, field01, field02, businessCode, uuid, actionItem, request, encodeData, decodeMap);
                        }
                    } else {
                        WriteErrorLogUtil.writeErrLog("GetCreateDataAction", "etlRun", "案卷创建失败！：encodeData:" + encodeData, "wt", "创建档案异常日志.txt");
                        message = "案卷创建失败";
                        this.logger.info(message + "：" + ajxxJnxx.getMessage());
                        resultMap.put("code", "0");
                        resultMap.put("message", message);
                    }
                } else {
                    message = "流水号(field01)或案卷题名(aj_name)或业务日期(aj_date)为空！";
                    this.logger.info(message);
                    resultMap.put("code", "0");
                    resultMap.put("message", message);
                }
            } else {
                message = "档案类型(YWLXDM)" + businessCode + "未定义！";
                this.logger.info(message);
                resultMap.put("code", "0");
                resultMap.put("message", message);
            }
        } else if ("query".equals(mode)) {
            System.out.println("existSQL = " + existSQL);
            String ajCode = this.dbTran.getFirstSQLFieldValue(existSQL);
            message = "查询档案 " + ajCode;
            this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE RSA_MARK SET AJ_CODE = '" + ajCode + "' WHERE UUID = '" + uuid + "'");
            this.logger.info(message);
            resultMap.put("message", message);
            resultMap.put("code", "1");
            turnToJsp(this.dbTran, ajCode, serverStr, mode, field01, field02, businessCode, uuid, actionItem, request, encodeData, decodeMap);
        } else if ("update".equals(mode)) {
            String ajCode = this.dbTran.getFirstSQLFieldValue(existSQL);
            message = "补录档案";
            this.logger.info(message);
            if (BasicStringUtil.isNullString(ajCode)) {
                existSQL = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD20='" + field01 + "'  AND FIELD03='" + field03 + "'";
                ajCode = this.dbTran.getFirstSQLFieldValue(existSQL);
            }
            if (this.dbTran.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "' AND FIELD20 IS NOT NULL"))
                this.dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG = '0',FIELD21=FIELD01 WHERE AJ_CODE = '" + ajCode + "'");
            resultMap.put("message", message);
            resultMap.put("code", "1");
            turnToJsp(this.dbTran, ajCode, serverStr, mode, field01, field02, businessCode, uuid, actionItem, request, encodeData, decodeMap);
        }
        return true;
    }

    private String cheackParams(AjaxJsonActionItem actionItem, Map localObject1) {
        String errMsg = "";
        if (localObject1.get("JKLX") == null || "null".equals(localObject1.get("JKLX"))) {
            errMsg = "必传数据未传（非界面录入）：扫描或者采集！";
            return errMsg;
        }
        if (BasicStringUtil.isNullString((String)localObject1.get("JKLX")) && "query".equals(localObject1.get("JKLX")) && (
                localObject1.get("SPQD") == null || "null".equals(localObject1.get("SPQD")))) {
            errMsg = "必传数据未传（非界面录入）：审批渠道！";
            return errMsg;
        }
        if (localObject1.get("YWLXDM") == null || "null".equals(localObject1.get("YWLXDM"))) {
            errMsg = "必传数据未传（非界面录入）：业务类型代码！";
            return errMsg;
        }
        if (localObject1.get("YWBLJGDM") == null || "null".equals(localObject1.get("YWBLJGDM"))) {
            errMsg = "必传数据未传（非界面录入）：业务办理机构！";
            return errMsg;
        }
        if (localObject1.get("YWCSJGDM") == null || "null".equals(localObject1.get("YWCSJGDM"))) {
            errMsg = "必传数据未传（非界面录入）：业务从属机构！";
            return errMsg;
        }
        if (localObject1.get("BLQD") == null || "null".equals(localObject1.get("BLQD"))) {
            errMsg = "必传数据未传（非界面录入）：办理渠道！";
            return errMsg;
        }
        if (localObject1.get("YWLCDM") == null || "null".equals(localObject1.get("YWLCDM"))) {
            errMsg = "必传数据未传（非界面录入）：业务流程代码！";
            return errMsg;
        }
        if (localObject1.get("AJTM") == null || "null".equals(localObject1.get("AJTM"))) {
            errMsg = "必传数据未传：案卷题名！";
            return errMsg;
        }
        if (localObject1.get("YWRQ") == null || "null".equals(localObject1.get("YWRQ"))) {
            errMsg = "必传数据未传（非界面录入）：当前日期！";
            return errMsg;
        }
        if (localObject1.get("TIME") == null || "null".equals(localObject1.get("TIME"))) {
            errMsg = "必传数据未传（非界面录入）：时间戳！";
            return errMsg;
        }
        if (localObject1.get("YWLSH") == null || "null".equals(localObject1.get("YWLSH"))) {
            errMsg = "必传数据未传（非界面录入）：业务流水号！";
            return errMsg;
        }
        return null;
    }

    public String getUrl(String msg) {
        String hostAddr = systemConfigMgr.getConfigString("hostAddr");
        try {
            String url = hostAddr + "/scandoc/message.html?message=" + URLEncoder.encode(msg, "utf-8");
            return url;
        } catch (UnsupportedEncodingException e) {
            return hostAddr;
        }
    }

    private String getShareField(String jnxxNo) {
        String str = "SELECT SHARE_FIELD FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE IS_SHARE=1 AND ID=" + jnxxNo;
        return this.dbTran.getFirstSQLFieldValue(str);
    }

    private void appendOCRAjCodeFile(DBExecuteTranMgr dbTranMgr, Map descMap, Map dataMap) {
        System.out.println("进入appendOCRAjCodeFile");
        String relateBusinessCode = (String)descMap.get("YWLXDM");
        String relatefield = (String)descMap.get("RELATE_FIELD");
        String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + relateBusinessCode + "')");
        String selSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = '" + ajType + "'  AND FIELD01 = '" + relateBusinessCode + (String)dataMap.get(relatefield) + "'  AND AJ_DATE = '" + (String)dataMap.get("YWRQ") + "'";
        Map oAjxxMap = dbTranMgr.getSelectSQLFieldMap(selSql);
        Map oJnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_JNXX WHERE AJ_CODE = '" + (String)oAjxxMap.get("AJ_CODE") + "'");
        if (oAjxxMap.size() > 1 && oJnxxMap.size() > 1) {
            docClient client = new docClient();
            String ip = docServerConfig.getConfigString("svrAddr");
            int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
            boolean connectServer = client.connectServer(ip, port, "libo", "888888");
            if (connectServer) {
                Map oJnxxMapCell = null;
                boolean transBln = true;
                for (int i = 1; i < oJnxxMap.size(); i++) {
                    oJnxxMapCell = (Map)oJnxxMap.get(String.valueOf(i));
                    new HashMap<>();
                    if (!CommonUtil.createJnxx((String)dataMap.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), (String)oJnxxMapCell.get("JNXX_TITLE"))) {
                        System.out.println("目录创建失败");
                        transBln = false;
                        break;
                    }
                    if (!CommonUtil.copyDocumentWithJnxxNoCleanByFileDesc(dbTranMgr, client, (String)oJnxxMapCell.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), (String)dataMap.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), this.tempPath, true, relateBusinessCode)) {
                        transBln = false;
                        break;
                    }
                    System.out.println("文件同步成功");
                }
            }
            client.disConnectServer();
        }
    }

    private void appendOtherAjCodeFile(DBExecuteTranMgr dbTranMgr, Map descMap, Map dataMap) {
        System.out.println("进入appendOtherAjCodeFile");
        String relateBusinessCode = (String)dataMap.get("YWLXDM");
        String relatefield = (String)descMap.get("RELATE_FIELD");
        String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + relateBusinessCode + "')");
        String selSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = '" + ajType + "'  AND FIELD01 = '" + (String)dataMap.get(relatefield) + "'  AND AJ_DATE = '" + (String)dataMap.get("YWRQ") + "'";
        Map oAjxxMap = dbTranMgr.getSelectSQLFieldMap(selSql);
        Map oJnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT T1.AJ_CODE,T1.JNXX_NO,T1.JNXX_TITLE FROM LOAN_MAIN_JNXX T1 JOIN PDF_CUSTOM_JNXX T2 ON T1.JNXX_NO = T2.JNXX_NO AND T2.SIGN_FLAG = 1 WHERE T1.AJ_CODE = '" + (String)oAjxxMap.get("AJ_CODE") + "'");
        if (oAjxxMap.size() > 1 && oJnxxMap.size() > 1) {
            docClient client = new docClient();
            String ip = docServerConfig.getConfigString("svrAddr");
            int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
            boolean connectServer = client.connectServer(ip, port, "libo", "888888");
            if (connectServer) {
                Map oJnxxMapCell = null;
                boolean transBln = true;
                for (int i = 1; i < oJnxxMap.size(); i++) {
                    oJnxxMapCell = (Map)oJnxxMap.get(String.valueOf(i));
                    new HashMap<>();
                    if (!CommonUtil.createJnxx((String)dataMap.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), (String)oJnxxMapCell.get("JNXX_TITLE"))) {
                        System.out.println("目录创建失败");
                        transBln = false;
                        break;
                    }
                    if (!CommonUtil.copyDocumentWithJnxxNoCleanByFileDesc(dbTranMgr, client, (String)oJnxxMapCell.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), (String)dataMap.get("AJ_CODE"), (String)oJnxxMapCell.get("JNXX_NO"), this.tempPath, true, relateBusinessCode)) {
                        transBln = false;
                        break;
                    }
                    System.out.println("文件同步成功");
                }
            }
            client.disConnectServer();
        }
    }

    private boolean insertQRData(DBExecuteTranMgr dbMgr, Map decodeMap) {
        String delSql = "DELETE QRCODE WHERE AJ_CODE = '{:AJ_CODE}'";
        dbMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(delSql, decodeMap));
        String inSql = "INSERT INTO QRCODE(AJ_CODE,UUID,FIELD01,BUSINESS_CODE,CALLBACK_URL,USERNAME)VALUES('{:AJ_CODE}','{:UUID}','{:YWLSH}','{:YWLXDM}','{:CALLBACK_URL}','{:BLQD}')";
        System.out.println(BasicParamString.getParseString(inSql, decodeMap));
        return dbMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, decodeMap));
    }

    private void turnToJsp(DBExecuteTranMgr dbMgr, String ajCode, String serverStr, String mode, String field01, String field02, String businessCode, String uuid, AjaxJsonActionItem actionItem, HttpServletRequest request, String encodeData, Map decodeMap) {
        String urlServerStr = serverStr;
        if ("hhzgjjwt".equals(this.wtSource) && "vtm".equals(this.wtUser))
            urlServerStr = systemConfigMgr.getConfigString("hostAddr1");
        if ("hhzgjjwt".equals(this.wtSource) && "wt".equals(this.wtUser))
            urlServerStr = systemConfigMgr.getConfigString("hostAddr");
        String url = "";
        String qrUrl = "";
        if (BasicStringUtil.isNullString(encodeData)) {
            url = urlServerStr + "/scanH5/scanBef.jsp?field01=" + field01 + "&businessCode=" + businessCode + "&mode=" + mode + "&field02=" + field02 + "&uuid=" + uuid;
            qrUrl = serverStr + "/scanH5/scan.jsp?field01=" + field01 + "&businessCode=" + businessCode + "&mode=" + mode + "&field02=" + field02 + "&uuid=" + uuid;
        } else {
            url = urlServerStr + "/scanH5/scanBef.jsp?uuid=" + uuid + "&JKLX=" + decodeMap.get("JKLX") + "&SPQD=" + decodeMap.get("SPQD");
            qrUrl = serverStr + "/scanH5/scanQR.jsp?uuid=" + uuid + "&JKLX=" + decodeMap.get("JKLX") + "&SPQD=" + decodeMap.get("SPQD");
        }
        CommonUtil.createQRImg(uuid, qrUrl, this.tempPath);
        actionItem.response.setContentType("text/html;charset=UTF-8");
        try {
            System.out.println("url = " + url);
            actionItem.response.sendRedirect(url);
        } catch (IOException var16) {
            var16.printStackTrace();
        }
    }

    private void updateCustomJnxx(DBExecuteTranMgr dbTranMgr, String ajCode, String customString) {
        String[] customArr = customString.split(",");
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < customArr.length; i++) {
            if (dbTranMgr.isExistsData("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "' AND " + customArr[i] + " IS NULL")) {
                sb.append("T1." + customArr[i] + " IS NULL AND ");
            } else {
                sb.append("T1." + customArr[i] + " = T2." + customArr[i] + " AND ");
            }
        }
        String selSql = "SELECT A2.JNXX_NO FROM ( SELECT T2.AJ_CODE,T1.JNXX_NO FROM CNF_AJXXNAME_GYWTGJJ T1,loan_main_AJXX T2 WHERE " + sb + "  T1.AJ_TYPE = T2.AJ_TYPE AND T2.AJ_CODE = '" + ajCode + "') A1 RIGHT JOIN(SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE = '" + ajCode + "') A2 ON A1.JNXX_NO = A2.JNXX_NO GROUP BY A1.JNXX_NO,A2.JNXX_NO HAVING A1.JNXX_NO IS NULL";
        System.out.println(selSql);
        Map customMap = dbTranMgr.ExecuteSelectAllSQL(selSql);
        System.out.println(customMap);
        Map customMapCell = null;
        for (int j = 1; j < customMap.size(); j++) {
            customMapCell = (Map)customMap.get(String.valueOf(j));
            dbTranMgr.ExecuteUpdateOnlyoneSQL("DELETE FROM LOAN_MAIN_JNXX WHERE FILE_NUM =0 AND AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + (String)customMapCell.get("JNXX_NO") + "'");
        }
    }

    public static Map<String, Object> getCarInfo(String CardCode) {
        String sex;
        int age;
        Map<String, Object> map = new HashMap<>();
        String year = CardCode.substring(6).substring(0, 4);
        String yue = CardCode.substring(10).substring(0, 2);
        if (Integer.parseInt(CardCode.substring(16).substring(0, 1)) % 2 == 0) {
            sex = "女";
        } else {
            sex = "男";
        }
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String fyear = format.format(date).substring(0, 4);
        String fyue = format.format(date).substring(5, 7);
        if (Integer.parseInt(yue) <= Integer.parseInt(fyue)) {
            age = Integer.parseInt(fyear) - Integer.parseInt(year) + 1;
        } else {
            age = Integer.parseInt(fyear) - Integer.parseInt(year);
        }
        map.put("sex", sex);
        map.put("age", Integer.valueOf(age));
        return map;
    }

    private boolean insertOCRDataResult(Map decodeMap) {
        String businessCode = (String)decodeMap.get("YWLXDM");
        String ocrConfigSql = "select t1.Business_Code,T2.OCR_CODE,T2.OCR_NAME from WT_OCR_BUS_CONFIG t1 join WT_OCR_CONFIG t2 on t1.ocr_Code = t2.ocr_code WHERE T1.BUSINESS_CODE = '" + businessCode + "'";
        if (!this.dbTran.isExistsData(ocrConfigSql))
            return false;
        if (this.dbTran.isNotExistsData(BasicParamString.getParseString("SELECT ID FROM WT_OCR_RESULT WHERE FIELD01 = '{:FIELD01}' AND BUSINESS_CODE = '{:BUSINESS_CODE}'", decodeMap))) {
            Map ocrConfigMap = this.dbTran.ExecuteSelectAllSQL(ocrConfigSql);
            new HashMap<>();
            for (int i = 1; i < ocrConfigMap.size(); i++) {
                Map ocrConfigMapCell = (Map)ocrConfigMap.get(String.valueOf(i));
                String ocrCode = (String)ocrConfigMapCell.get("OCR_CODE");
                String id = databaseIDMgr.getSequence((DBExecuteTranInterface)this.dbTran, "S_WT_OCR_RESULT");
                String inSql = "INSERT INTO WT_OCR_RESULT(ID,AJ_CODE,OCR_CODE,FIELD01,BUSINESS_CODE)VALUES('" + id + "','{:AJ_CODE}','" + ocrCode + "','{:FIELD01}','{:BUSINESS_CODE}')";
                if (!this.dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, decodeMap)))
                    return false;
            }
        }
        return true;
    }

    private boolean createOCRAjxx(Map<String, String> decodeMap) {
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil((DBExecuteTranMgr)null);
        Map<Object, Object> dataMap = new HashMap<>();
        dataMap.put("AJ_BRANCH", "100");
        dataMap.put("AJ_SCANBRANCH", "100");
        dataMap.put("AJ_SCANMAN", "system");
        dataMap.put("user", "system");
        dataMap.put("FLOW_CODE", "0");
        dataMap.put("AJ_NAME", "OCR档案");
        dataMap.put("AJ_DATE", BasicDateUtil.getCurrentDateString());
        dataMap.put("FIELD01", "OCR" + decodeMap.get("YWLSH"));
        dataMap.put("FIELD02", BasicDateUtil.getCurrentDateString());
        dataMap.put("FIELD03", "OCR");
        if (ajxxJnxx.createDocument("OCR", dataMap, (RSMemoryMgr)null)) {
            decodeMap.put("AJ_CODE", ajxxJnxx.getAjCode());
            return true;
        }
        return false;
    }

    public boolean delByLCDM(String ajCode, String businessCode, String LXDM) {
        boolean existsData = this.dbTranMgr.isExistsData("  SELECT * FROM BASIC_DOC_BUSINESS_PROCESS where business_id in (SELECT business_id FROM BASIC_DOC_BUSINESS  where business_code = '" + businessCode + "') and PROCESS_CODE = '" + LXDM + "'");
        if (existsData) {
            String ajType = this.dbTranMgr.getFirstSQLFieldValue("SELECT doc_id FROM BASIC_DOC_BUSINESS where business_code = '" + businessCode + "'");
            String PROCESS_ID = this.dbTranMgr.getFirstSQLFieldValue("SELECT PROCESS_ID FROM BASIC_DOC_BUSINESS_PROCESS where business_id in (SELECT business_id FROM BASIC_DOC_BUSINESS where business_code = '" + businessCode + "') and PROCESS_CODE = '" + LXDM + "'");
            Map AddJnxx = this.dbTranMgr.ExecuteSelectAllSQL("select * from loan_main_ajxxname where aj_type = '" + ajType + "' and id in (SELECT AJXXNAME_ID FROM BASIC_DOC_PROCESS_AJXXNAME where PROCESS_ID = '" + PROCESS_ID + "')");
            for (int i = 1; i < AddJnxx.size(); i++) {
                Map AddJnxxToOne = (Map)AddJnxx.get(String.valueOf(i));
                String id = (String)AddJnxxToOne.get("ID");
                id = (String)AddJnxxToOne.get("NAME");
                String itemOrder = (String)AddJnxxToOne.get("ITEM_ORDER");
                createJnxx(ajCode, id, id, itemOrder);
            }
            Map MinusJnxx = this.dbTranMgr.ExecuteSelectAllSQL("select id from loan_main_ajxxname where aj_type = '" + ajType + "' and id not in (SELECT AJXXNAME_ID FROM BASIC_DOC_PROCESS_AJXXNAME where PROCESS_ID = '" + PROCESS_ID + "')");
            for (int j = 1; j < MinusJnxx.size(); j++) {
                Map MinusJnxxToOne = (Map)MinusJnxx.get(String.valueOf(j));
                String id = (String)MinusJnxxToOne.get("ID");
                if (this.dbTranMgr.isExistsData("select * from loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no ='" + id + "'"))
                    deleteDocument(ajCode, id);
            }
        }
        return false;
    }

    public static boolean deleteDocument(String ajCode, String jnxxNo) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.deleteDocument(ajCode, jnxxNo);
            client.closeDocument();
        } else {
            System.out.println("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, String item_order) {
        boolean retFlag = false;
        String existJnxx = this.dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map<String, String> tmpMap = this.dbTranMgr.getSelectSQLFieldMap("select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='" + ajCode + "'");
            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);
            String insertSql = "INSERT INTO LOAN_MAIN_JNXX (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (this.dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
                this.logger.info("插入" + jnxxTitle + "目录数据成功");
                retFlag = true;
            } else {
                System.out.println("插入" + jnxxTitle + "目录数据成功");
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }
}
