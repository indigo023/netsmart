package ajax;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import com.itextpdf.text.DocumentException;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import wt.dzgjj.util.IdCardUtil;
import wt.dzgjj.util.PDFFileWatermark;
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GetTransParamsAction implements AjaxJsonInterface {
    static final Logger logger = Logger.getLogger("ajax.GetTransParamsAction");
    private boolean debug = false;

    public static void main(String[] args) throws UnsupportedEncodingException {
        String str = "'111’";
        str = str.replaceAll("'", "").replaceAll("‘", "").replaceAll("’", "");
        System.out.println(str);
    }

    public static String toEighteen(String idCode) {
        idCode = idCode.substring(0, 6) + "19" + idCode.substring(6);
        char[] Ai = idCode.toCharArray();
        int[] Wi = {
                7, 9, 10, 5, 8, 4, 2, 1, 6, 3,
                7, 9, 10, 5, 8, 4, 2};
        char[] verifyCode = {
                '1', '0', 'X', '9', '8', '7', '6', '5', '4', '3',
                '2'};
        int S = 0;
        for (int i = 0; i < Wi.length; i++)
            S += (Ai[i] - 48) * Wi[i];
        int Y = S % 11;
        idCode = idCode + verifyCode[Y];
        return idCode;
    }

    public static boolean createJnxx(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue(
                "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map<String, String> tmpMap = dbTran.getSelectSQLFieldMap(
                    "select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='" +
                            ajCode + "'");
            String item_order = dbTran
                    .getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");
            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);
            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
                System.out.println("插入目录数据成功");
                retFlag = true;
            } else {
                System.out.println("插入目录数据成功");
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    public static String getRootPath() {
        String classpath = GetTransParamsAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static String generateOneSimpleCheck(String rawString, int modulus, int radix) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < rawString.length()) {
            char c1 = rawString.charAt(i);
            if (Character.isLetterOrDigit(c1))
                sb.append(c1);
            i++;
        }
        rawString = sb.toString();
        int n = rawString.length();
        int a = 0;
        int P = modulus;
        int S = 0;
        int j = 0;
        while (j++ < n) {
            a = getIntegerFromString(rawString.toUpperCase(), j - 1);
            S = P + a;
            int ss = S;
            S %= modulus;
            if (S == 0)
                S = modulus;
            P = S * radix;
            P %= modulus + 1;
            if (P == 0)
                P = modulus;
        }
        int result = modulus + 1 - P;
        if (P == 1) {
            if (modulus == 10)
                return "X";
            if (modulus == 36)
                return "0";
        }
        if (result < 10)
            return (new StringBuilder(String.valueOf(result))).toString();
        char c = (char) (result - 10 + 65);
        return (new StringBuilder(String.valueOf(c))).toString();
    }

    private static int getIntegerFromString(String rawString, int index) {
        char a = rawString.charAt(index);
        if (a >= '0' && a <= '9')
            return Integer.valueOf((new StringBuilder(String.valueOf(a))).toString()).intValue();
        if (a >= 'A' && a <= 'Z')
            return a - 65 + 10;
        return -1;
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr("ajax.GetTransParamsAction");
        boolean bRet = false;
        String message = "处理失败";
        Map<Object, Object> resultMap = new HashMap<>();
        String businessCode = "TRANS_BUS";
        String pdfData = arg1.getParameter("PDF_DATA");
        String pdfType = arg1.getParameter("PDF_TYPE");
        String ajDate = arg1.getParameter("AJ_DATE");
        String extend = arg1.getParameter("EXTEND");
        logger.info("EXTEND:" + extend + "--PDF_TYPE:" + pdfType);
        if (BasicStringUtil.isNotNullString(extend))
            try {
                extend = URLDecoder.decode(extend, "utf-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        logger.info("EXTEND:" + extend);
        if (ajDate.length() < 8)
            ajDate = BasicDateUtil.getCurrentDateString();
        String ajSfz = arg1.getParameter("AJ_SFZ");
        String sdsyyh = arg1.getParameter("SD_SYYH");
        String fphm = arg1.getParameter("FP_FPHM");
        String orgCode = arg1.getParameter("ORGCODE");
        String debugParam = arg1.getParameter("debug");
        WriteErrorLogUtil.writeErrLog("GetTransParamsAction", "ajaxExecute", pdfData,
                "dzgjjOrgParam", "dzgjjOrgParam.txt");
        if ("true".equals(debugParam))
            this.debug = true;
        if (BasicStringUtil.isNotNullString(pdfData, pdfType, ajDate, ajSfz, orgCode)) {
            if ("999".equals(orgCode))
                orgCode = "100";
            try {
                if ("SD01".equals(pdfType)) {
                    String jsonStr = pdfData;
                    if (this.debug) {
                        jsonStr = readFile(BasicFileUtil.getMakeFilePath(getRootPath(), "dzgjj", pdfType + ".json"));
                    } else {
                        jsonStr = URLDecoder.decode(jsonStr, "utf-8");
                    }
                    orgCode = sdsyyh;
                    if (BasicStringUtil.isNullString(orgCode)) {
                        bRet = false;
                        message = "商业银行为空";
                    } else if (operTransData(dbTran, pdfData, pdfType, ajDate, ajSfz, orgCode, extend, fphm)) {
                        bRet = true;
                        message = "处理成功";
                    }
                }
                if ("FP01".equals(pdfType)) {
                    String jsonStr = pdfData;
                    if (this.debug) {
                        jsonStr = readFile(BasicFileUtil.getMakeFilePath(getRootPath(), "dzgjj", pdfType + ".json"));
                    } else {
                        jsonStr = URLDecoder.decode(jsonStr, "utf-8");
                    }
                    orgCode = fphm;
                    if (BasicStringUtil.isNullString(orgCode)) {
                        bRet = false;
                        message = "发票查询数据为空";
                    } else {
                        String checkResult = IdCardUtil.IdentityCardVerification(ajSfz);
                        if ("correct".equals(checkResult)) {
                            if (operTransData(dbTran, pdfData, pdfType, ajDate, ajSfz, orgCode, extend, fphm)) {
                                bRet = true;
                                message = "处理成功";
                            }
                        } else {
                            bRet = false;
                            message = checkResult;
                        }
                    }
                } else if ("MZ01".equals(pdfType) || "MZ00".equals(pdfType)) {
                    String jsonStr = pdfData;
                    if (this.debug) {
                        jsonStr = readFile(BasicFileUtil.getMakeFilePath(getRootPath(), "dzgjj", pdfType + ".json"));
                    } else {
                        jsonStr = URLDecoder.decode(jsonStr, "utf-8");
                    }
                    JSONObject reqJson = JSONObject.fromObject(jsonStr);
                    String certMan = (String) reqJson.get("CERT_NUM_MAN");
                    String certWoman = (String) reqJson.get("CERT_NUM_WOMAN");
                    if (certMan.length() == 15)
                        certMan = toEighteen(certMan);
                    if (certWoman.length() == 15)
                        certWoman = toEighteen(certWoman);
                    if (operTransData(dbTran, pdfData, pdfType, ajDate, certMan, orgCode, extend, fphm))
                        if (operTransData(dbTran, pdfData, pdfType, ajDate, certWoman, orgCode, extend, fphm)) {
                            bRet = true;
                            message = "处理成功";
                        }
                } else if (operTransData(dbTran, pdfData, pdfType, ajDate, ajSfz, orgCode, extend, fphm)) {
                    bRet = true;
                    message = "处理成功";
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        } else {
            message = "参数为空";
        }
        System.out.println(message);
        if (bRet) {
            System.out.println("处理成功");
            resultMap.put("code", "1");
            resultMap.put("message", message);
        } else {
            resultMap.put("code", "0");
            resultMap.put("message", message);
        }
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }

    private boolean operTransData(DBExecuteTranMgr dbTran, String pdfData, String pdfType, String ajDate, String ajSfz, String orgCode, String extend, String fphm) throws UnsupportedEncodingException {
        boolean bRet = false;
        String message = "";
        String businessCode = "TRANS_BUS";
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (insertTrans(dbTran, pdfData, pdfType, ajDate, ajSfz, orgCode, extend)) {
            System.out.println("数据表处理成功");
            if (!dbTran.isExistsData("SELECT AJ_FLAG FROM TRANS_" + pdfType + " WHERE AJ_DATE = '" + ajDate +
                    "' AND AJ_SFZ = '" + ajSfz + "' AND AJ_FLAG = '0'")) {
                System.out.println("该个人资料库都已经落地");
                bRet = true;
                message = "该文件已经落地";
            } else {
                Map reqMap = new HashMap<>();
                reqMap.put("FLOW_CODE", "0");
                reqMap.put("BUSINESS_CODE", businessCode);
                reqMap.put("AJ_DATE", ajDate);
                reqMap.put("AJ_SFZ", ajSfz);
                reqMap.put("AJ_NAME", "个人资料库档案");
                reqMap.put("AJ_SCANMAN", "system");
                reqMap.put("AJ_BRANCH", "999");
                reqMap.put("AJ_SCANBRANCH", "999");
                reqMap.put("FIELD01", ajSfz);
                reqMap.put("FIELD02", ajDate);
                reqMap.put("FIELD03", businessCode);
                reqMap.put("FIELD04", ajSfz);
                if (ajxxJnxx.createDocument(businessCode, reqMap, null)) {
                    System.out.println("个人资料库档案创建成功");
                    reqMap.put("AJ_CODE", ajxxJnxx.getAjCode());
                    Map transMap = dbTran
                            .ExecuteSelectAllSQL("SELECT * FROM TRANS_" + pdfType + " WHERE AJ_DATE = '" +
                                    ajDate + "' AND AJ_SFZ = '" + ajSfz + "' AND AJ_FLAG = '0'");
                    String jnxxTitle = getJnxxTitle(dbTran, pdfType);
                    String jnxxNo = getJnxxNo(dbTran, pdfType);
                    String orgName = dbTran.getFirstSQLFieldValue(
                            "SELECT NAME FROM TRANS_ORG WHERE CODE = '" + orgCode + "'");
                    if (BasicStringUtil.isNullString(orgName)) {
                        if ("FP01".equals(pdfType) || "SD01".equals(pdfType))
                            orgName = orgCode;
                        if ("FP02".equals(pdfType) || "FP01".equals(pdfType)) {
                            orgName = fphm;
                        } else {
                            orgName = "市中心管理部";
                        }
                    }
                    if (dbTran.isExistsData("SELECT JNXX_NO FROM  WHERE AJ_CODE = '" +
                            ajxxJnxx.getAjCode() + "' AND JNXX_NO = '" + jnxxNo + "'"))
                        deleteExistFile(dbTran, ajxxJnxx.getAjCode(), jnxxNo, orgName);
                    for (int i = 1; i < transMap.size(); i++) {
                        Map transMapCell = (Map) transMap.get(String.valueOf(i));
                        reqMap.put("ID", transMapCell.get("ID"));
                        if (makPdf(pdfType, reqMap)) {
                            System.out.println("个人资料库文件落地成功");
                            if (createJnxx(ajxxJnxx.getAjCode(), jnxxNo, dbTran, jnxxTitle)) {
                                if (appendFile(ajxxJnxx.getAjCode(), jnxxNo, (
                                                new StringBuilder()).append(reqMap.get("FIELD01")).append("_").append(pdfType).append(".pdf").toString(),
                                        BasicFileUtil.getMakeFilePath(getRootPath(), "temp"), orgName)) {
                                    if (dbTran.ExecuteUpdateOnlyoneSQL(
                                            "UPDATE TRANS_" + pdfType + " SET AJ_FLAG = 1 WHERE AJ_DATE = '" +
                                                    ajDate + "' AND AJ_SFZ = '" + ajSfz + "' AND ID = '" +
                                                    transMapCell.get("ID") + "'")) {
                                        BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(
                                                BasicFileUtil.getMakeFilePath(getRootPath(), "temp"), (
                                                        new StringBuilder()).append(reqMap.get("FIELD01")).append("_").append(pdfType).append("_temp.pdf").toString()));
                                        BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(
                                                BasicFileUtil.getMakeFilePath(getRootPath(), "temp"), (
                                                        new StringBuilder()).append(reqMap.get("FIELD01")).append("_").append(pdfType).append("_sign.pdf").toString()));
                                        bRet = true;
                                        message = "该文件处理成功";
                                    } else {
                                        message = "更新状态失败";
                                        bRet = false;
                                        break;
                                    }
                                } else {
                                    message = "添加文件失败";
                                    bRet = false;
                                    break;
                                }
                            } else {
                                message = "创建卷内目录失败";
                                bRet = false;
                                break;
                            }
                        } else {
                            message = "落地文件失败";
                            bRet = false;
                            break;
                        }
                    }
                } else {
                    message = "创建案卷失败";
                }
            }
        }
        System.out.println(message);
        return bRet;
    }

    private void deleteExistFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String orgName) {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(BasicFileUtil.getMakeFilePath(getRootPath(), "temp"));
            boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
            if (openDocument) {
                int pageCount = dbTran.getRowCount("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode +
                        "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_DESC = '" + orgName + "'");
                for (int i = 0; i < pageCount; i++) {
                    String pageNo = dbTran.getFirstSQLFieldValue("SELECT PAGE_NO FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" +
                            ajCode + "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_DESC = '" + orgName + "'");
                    if (BasicStringUtil.isNotNullString(pageNo))
                        client.deleteFile(Integer.valueOf(pageNo).intValue());
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
    }

    private boolean appendFile(String ajCode, String jnxxNo, String fileName, String pdfTempDirPath, String orgName) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            boolean openDocument = client.openDocument(ajCode, jnxxNo, 1);
            if (openDocument) {
                client.setFileDescUTF(orgName);
                if (client.appendFile(fileName)) {
                    BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath, fileName));
                    appendFlag = true;
                } else {
                    logger.info("文件上传失败:" + client.getMessage());
                }
            } else {
                logger.info("打开案卷失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    private boolean makPdf(String pdfType, Map<String, String> reqMap) {
        boolean bRet = false;
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(pdfType);
        String pdfTempFileName = reqMap.get("FIELD01") + "_" + pdfType + "_temp.pdf";
        String pdfSignFileName = reqMap.get("FIELD01") + "_" + pdfType + "_sign.pdf";
        String pdfNewFileName = reqMap.get("FIELD01") + "_" + pdfType + ".pdf";
        bRet = tmpField.writePdfTemplateFile(
                new File(BasicFileUtil.getMakeFilePath(getRootPath(), "temp", pdfTempFileName)), reqMap);
        String certId = generateOneSimpleCheck(
                "GJJ08" + reqMap.get("FIELD01") + reqMap.get("AJ_DATE"), 36, 2);
        pdfSignFileName = pdfTempFileName;
        try {
            BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(
                    new File(BasicFileUtil.getMakeFilePath(getRootPath(), "temp", pdfNewFileName))));
            PDFFileWatermark.setWatermark(bos, BasicFileUtil.getMakeFilePath(getRootPath(), "temp", pdfSignFileName),
                    "德州市住房公积金管理中心");
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        reqMap.put("PDF_TMP_FILENAME", pdfTempFileName);
        reqMap.put("PDF_SIGN_FILENAME", pdfSignFileName);
        reqMap.put("PDF_FILENAME", pdfNewFileName);
        return bRet;
    }

    private boolean insertTrans(DBExecuteTranMgr dbTran, String jsonStr, String pdfType, String ajDate, String ajSfz, String orgCode, String extend) throws UnsupportedEncodingException {
        boolean bRet = false;
        if (this.debug) {
            jsonStr = readFile(BasicFileUtil.getMakeFilePath(getRootPath(), "dzgjj", pdfType + ".json"));
        } else {
            jsonStr = URLDecoder.decode(jsonStr, "utf-8");
        }
        String isExistSql = "SELECT ID FROM TRANS_" + pdfType + " WHERE AJ_DATE = '" + ajDate + "' AND AJ_SFZ = '" +
                ajSfz + "' AND ORG_CODE = '" + orgCode + "'";
        if (dbTran.isExistsData(isExistSql)) {
            System.out.println("该个人资料库数据已存在");
            dbTran.ExecuteUpdateOnlyoneSQL(
                    "UPDATE TRANS_" + pdfType + " SET BAK_FLAG = 1,AJ_SFZ = AJ_SFZ || '_bak'  WHERE AJ_DATE = '" +
                            ajDate + "' AND AJ_SFZ = '" + ajSfz + "' AND ORG_CODE = '" + orgCode + "'");
        }
        if (jsonStr.startsWith("[")) {
            JSONArray jsonArr = JSONArray.fromObject(jsonStr);
            List jsonList = JSONArray.toList(jsonArr);
            for (int i = 0; i < jsonList.size(); i++) {
                JSONObject reqJsonCell = JSONObject.fromObject(jsonList.get(i));
                initJson(dbTran, reqJsonCell, pdfType);
                reqJsonCell.put("AJ_ID", databaseIDMgr.getSequence(dbTran, "S_TRANS_" + pdfType));
                reqJsonCell.put("AJ_FLAG", "0");
                reqJsonCell.put("AJ_DATE", ajDate);
                reqJsonCell.put("AJ_SFZ", ajSfz);
                reqJsonCell.put("SYYH", orgCode);
                reqJsonCell.put("EXTEND", extend);
                if ("SD01".equals(pdfType))
                    reqJsonCell.put("GFDZ", reqJsonCell.get("GFDZ"));
                if ("FP01".equals(pdfType)) {
                    reqJsonCell.put("ORG_CODE", reqJsonCell.get("FPHM"));
                } else {
                    reqJsonCell.put("ORG_CODE", orgCode);
                }
                WriteErrorLogUtil.writeErrLog("GetTransParamsAction", "insertTrans", jsonStr,
                        "dzgjjTransLog", "dzgjjTransLog.txt");
                if ("BDC03".equals(pdfType)) {
                    //try {
                    String qlrxxlist = reqJsonCell.getString("QLRXXLIST");
                    String qlrmc = "";
                    if (BasicStringUtil.isNotNullString(qlrxxlist)) {
                        System.out.println(qlrxxlist);
                        if (qlrxxlist.startsWith("{")) {
                            String shitStr = qlrxxlist.replaceAll(" ", "").replace("{", "{\"").replace("}", "\"}")
                                    .replace("=", "\"=\"").replace(",", "\",\"").replace("}\",\"{", "},{")
                                    .replace("=", ":");
                            JSONObject qlrxxReqJsonCell = JSONObject.fromObject(shitStr);
                            System.out.println(qlrxxReqJsonCell);
                            qlrmc = (String) qlrxxReqJsonCell.get("QLRMC");
                            reqJsonCell.put("QLRMC", qlrmc);
                        } else if (qlrxxlist.startsWith("[")) {
                            String shitStr = qlrxxlist.replaceAll(" ", "").replace("{", "{\"").replace("}", "\"}")
                                    .replace("=", "\"=\"").replace(",", "\",\"").replace("}\",\"{", "},{")
                                    .replace("=", ":");
                            System.out.println(shitStr);
                            JSONArray qlrxxJsonArr = JSONArray.fromObject(shitStr);
                            List qlrxxJsonList = JSONArray.toList(qlrxxJsonArr);
                            StringBuffer qlrmxSb = new StringBuffer();
                            for (int j = 0; j < qlrxxJsonList.size(); j++) {
                                JSONObject qlrxxReqJsonCell = JSONObject.fromObject(qlrxxJsonList.get(j));
                                System.out.println("qlrxxReqJsonCell---" + qlrxxReqJsonCell);
                                qlrmxSb = qlrmxSb.append(qlrxxReqJsonCell.get("QLRMC"));
                                if (j < qlrxxJsonList.size() - 1)
                                    qlrmxSb = qlrmxSb.append("/");
                            }
                            qlrmc = qlrmxSb.toString();
                            reqJsonCell.put("QLRMC", qlrmc);
                        } else if (qlrxxlist.trim().startsWith("QLRMC")) {
                            qlrmc = qlrxxlist.replace("QLRMC=", "");
                            qlrmc = qlrmc.replaceAll(" ", "");
                            reqJsonCell.put("QLRMC", qlrmc);
                        }
                    }


                    String qlqtzd = reqJsonCell.getString("QTLIST");
                    if (BasicStringUtil.isNullString(qlqtzd)) {
                        reqJsonCell.put("QLQTDJ", reqJsonCell.getString("QTLIST"));
                    } else {

                        //String shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf("YWR="));
                        String shitQTStr = "";
                        try {
                            logger.info("开始截取字段信息。");
                            shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf(",", qlqtzd.indexOf("QLQTDJ=") + 7) + 2);
                        } catch (Exception e) {
                            e.printStackTrace();
                            logger.error("按，截取失败。");

                        }

                        if (BasicStringUtil.isNullString(shitQTStr)) {
                            try {
                                shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf("}", qlqtzd.indexOf("QLQTDJ=") + 7));
                            } catch (Exception e) {
                                e.printStackTrace();
                                logger.error("按}截取失败。");

                            }

                        }

                        reqJsonCell.put("QLQTDJ", shitQTStr.replace("*rn*", "\n").replace("*ca*", "\n")
                                .replace("？", "平方米").replace("?", "平方米"));
                    }
                }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        reqJsonCell.put("QLRMC", reqJsonCell.getString("QLRXXLIST"));
//                        reqJsonCell.put("QLQTDJ", reqJsonCell.getString("QTLIST"));
//                    }
                if (dbTran.ExecuteUpdateOnlyoneSQL(
                        BasicParamString.getParseString(getInsSql(dbTran, pdfType), reqJsonCell))) {
                    System.out.println("插入数据表成功");
                    bRet = true;
                }
            }
        } else {
            JSONObject reqJson = JSONObject.fromObject(jsonStr);
            initJson(dbTran, reqJson, pdfType);
            if ("FP01".equals(pdfType)) {
                reqJson.put("ORG_CODE", reqJson.get("FPHM"));
            } else {
                reqJson.put("ORG_CODE", orgCode);
            }
            reqJson.put("AJ_ID", databaseIDMgr.getSequence(dbTran, "S_TRANS_" + pdfType));
            reqJson.put("AJ_FLAG", "0");
            reqJson.put("AJ_DATE", ajDate);
            reqJson.put("AJ_SFZ", ajSfz);
            reqJson.put("SYYH", orgCode);
            reqJson.put("EXTEND", extend);
            if ("SD01".equals(pdfType))
                reqJson.put("GFDZ", reqJson.get("GFDZ"));
            WriteErrorLogUtil.writeErrLog("GetTransParamsAction", "insertTrans", jsonStr, "dzgjjTransLog",
                    "dzgjjTransLog.txt");
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(getInsSql(dbTran, pdfType), reqJson))) {
                System.out.println("插入数据表成功");
                bRet = true;
            }
        }
        return bRet;
    }

    private void initJson(DBExecuteTranMgr dbTran, JSONObject reqJson, String pdfType) {
        Map transMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM TRANS_" + pdfType + " WHERE 1=2");
        Map transMapCell = (Map) transMap.get("0");
        List transList = (List) transMapCell.get("FieldNameVector");
        for (int i = 0; i < transList.size(); i++) {
            if (!reqJson.containsKey(transList.get(i))) {
                if (!"ID".equals(transList.get(i)) && !"AJ_SFZ".equals(transList.get(i)) &&
                        !"AJ_DATE".equals(transList.get(i)) && !"LISTARR".equals(transList.get(i)) &&
                        !"ORG_CODE".equals(transList.get(i)))
                    reqJson.put(transList.get(i), "");
            } else {
                String value = (String) reqJson.get(transList.get(i));
                value = value.replaceAll("'", "").replaceAll("‘", "").replaceAll("’", "").replaceAll("`", "");
                reqJson.put(transList.get(i), value);
            }
        }
    }

    private String readFile(String jsonFilePath) {
        String resultStr = "";
        try {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(jsonFilePath), StandardCharsets.UTF_8);
            BufferedReader br = new BufferedReader(isr);
            int count = 0;
            String line;
            while ((line = br.readLine()) != null)
                resultStr = line;
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (BasicStringUtil.isNullString(resultStr))
            return null;
        return resultStr;
    }

    private String getJnxxNo(DBExecuteTranMgr dbTran, String pdfType) {
        return dbTran.getFirstSQLFieldValue("SELECT JNXX_NO FROM TRANS_CONFIG WHERE PDF_TYPE = '" + pdfType + "'");
    }

    private String getJnxxTitle(DBExecuteTranMgr dbTran, String pdfType) {
        return dbTran.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM TRANS_CONFIG WHERE PDF_TYPE = '" + pdfType + "'");
    }

    private String getInsSql(DBExecuteTranMgr dbTran, String pdfType) {
        return dbTran.getFirstSQLFieldValue("SELECT INSERT_SQL FROM TRANS_CONFIG WHERE PDF_TYPE = '" + pdfType + "'");
    }
}
