package wt;

import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.CommonUtil;
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class GetFileNumAction implements AjaxJsonInterface {
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private String code = "0";

    private String message = "查询文件数量失败";

    public static void main(String[] args) throws UnsupportedEncodingException {
    }

    private static boolean decodeParamWithoutEncode(String decodeData, Map<String, String> resultMap) throws UnsupportedEncodingException {
        boolean bRet = false;
        String[] strArr = decodeData.split("&");
        BasicSplitStringUtil split = new BasicSplitStringUtil();
        for (int i = 1; i < strArr.length; i++) {
            if (split.splitString(strArr[i], "="))
                resultMap.put(split.getSplit1(), split.getSplit2());
        }
        System.out.println(resultMap);
        bRet = true;
        return bRet;
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        Map<Object, Object> resultMap = new HashMap<>();
        WriteErrorLogUtil.writeErrLog("GetFileNumAction", "ajaxExecute", arg1.getQueryString(), "wtLog", "wtLog.txt");
        String encodeData = arg1.getParameter("encodeData");
        String user = arg1.getParameter("user");
        new HashMap<>();
        String field01 = "";
        String businessCode = "";
        String pdfType = "";
        if (BasicStringUtil.isNullString(encodeData)) {
            System.out.println("encodeData为空，不进行RSA加解密");
            field01 = arg1.getParameter("field01");
            businessCode = arg1.getParameter("business_code");
            pdfType = arg1.getParameter("pdf_type");
            if (BasicStringUtil.isNullString(field01)) {
                field01 = arg1.getParameter("FIELD01");
                businessCode = arg1.getParameter("BUSINESS_CODE");
                pdfType = arg1.getParameter("PDF_TYPE");
                if (BasicStringUtil.isNullString(field01)) {
                    JSONObject reqJson = CommonUtil.getPostParameters(arg1);
                    if (reqJson == null) {
                        encodeData = arg1.getParameter("encodeData");
                    } else {
                        JSONObject jSONObject = JSONObject.fromObject(reqJson);
                        encodeData = (String) jSONObject.get("encodeData");
                    }
                    System.out.println(encodeData);
                    if (BasicStringUtil.isNotNullString(encodeData)) {
                        Map parseMapString = CommonUtil.getRSAdecodeData(encodeData);
                        System.out.println(parseMapString);
                        field01 = (String) parseMapString.get("FIELD01");
                        businessCode = (String) parseMapString.get("BUSINESS_CODE");
                        pdfType = (String) parseMapString.get("PDF_TYPE");
                    }
                }
            }
        } else {
            Map parseMapString = CommonUtil.getRSAdecodeData(encodeData);
            field01 = (String) parseMapString.get("FIELD01");
            businessCode = (String) parseMapString.get("BUSINESS_CODE");
            pdfType = (String) parseMapString.get("PDF_TYPE");
        }
        System.out.println("进入方式测试" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
        System.out.println("GetFileNumAction:" + field01 + "," + businessCode + ",pdfType:" + pdfType);
        if (BasicStringUtil.isNotNullString(field01)) {
            String ajCode = this.dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = '" + field01 + "'");
            if (BasicStringUtil.isNullString(ajCode)) {
                System.out.println("执行了ajCode方法Code" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
                this.code = "0";
                this.message = "该档案不存在，请上传档案资料";
            } else if (BasicStringUtil.isNotNullString(pdfType)) {
                Map pdfJnxxMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE ='" + pdfType + "'");
                String jnxxNo = (String) pdfJnxxMap.get("JNXX_NO");
                String isExistSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + jnxxNo + "' AND FILE_NUM > 0";
                if (this.dbTran.isExistsData(isExistSql)) {
                    System.out.println("执行了pdfType方法Code" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
                    this.code = "1";
                    this.message = "签名成功";
                    resultMap.put("data", Integer.valueOf(1));
                } else {
                    this.code = "0";
                    this.message = "还未完成签名操作";
                }
            } else if (checkDocScanNeed(ajCode)) {
                System.out.println("执行了checkDocScanNeed方式Code" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
                System.out.println(Arrays.toString(this.code.getBytes()));
                this.code = "1";
                this.message = "查询文件数成功";
                resultMap.put("data", Integer.valueOf(this.dbTran.getRowCount("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "'")));
            }
        } else {
            this.code = "0";
            this.message = "参数为空";
        }
        System.out.println("执行方式结束" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
        System.out.println(Arrays.toString(this.code.getBytes()));
        if ("0".equals(this.code)) {
            resultMap.put("code", Integer.valueOf(0));
        } else {
            resultMap.put("code", Integer.valueOf(1));
        }
        System.out.println("返回结果方法" + this.code + "message" + this.message + "time=" + System.currentTimeMillis());
        System.out.println(Arrays.toString(this.code.getBytes()));
        resultMap.put("message", this.message);
        arg0.setAjaxReturnMap(resultMap);
        System.out.println(resultMap);
        return false;
    }

    private boolean checkDocScanNeed(String ajCode) {
        boolean bRet = true;
        Map jnxxMap = this.dbTran.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE = '" + ajCode + "'");
        Map jnxxMapCell = null;
        for (int i = 1; i < jnxxMap.size(); i++) {
            jnxxMapCell = (Map) jnxxMap.get(String.valueOf(i));
            String jnxxTitle = (String) jnxxMapCell.get("JNXX_TITLE");
            String jnxxNo = (String) jnxxMapCell.get("JNXX_NO");
            int fileNum = 0;
            int defaultNumber = 0;
            String isNeed = "0";
            if (BasicStringUtil.isNotNullString((String) jnxxMapCell.get("FILE_NUM")))
                fileNum = Integer.valueOf((String) jnxxMapCell.get("FILE_NUM")).intValue();
            Map jnxxConfigMap = this.dbTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXXNAME WHERE ID = '" + jnxxNo + "'");
            if (BasicStringUtil.isNotNullString((String) jnxxConfigMap.get("DEFAULT_NUMBER"))) {
                defaultNumber = Integer.valueOf((String) jnxxConfigMap.get("DEFAULT_NUMBER")).intValue();
                isNeed = (String) jnxxConfigMap.get("IS_NEED");
            }
            if ("0".equals(isNeed)) {
                bRet = true;
            } else if ("1".equals(isNeed)) {
                if (fileNum < 1) {
                    bRet = false;
                    this.message = "[" + jnxxTitle + "]资料目录文件数量必须大于等于1";
                    break;
                }
                bRet = true;
            } else if ("2".equals(isNeed)) {
                if (fileNum > defaultNumber) {
                    bRet = false;
                    this.message = "[" + jnxxTitle + "]资料目录文件数量必须小于等于" + defaultNumber;
                    break;
                }
                bRet = true;
            } else if ("3".equals(isNeed)) {
                if (fileNum != defaultNumber) {
                    bRet = false;
                    this.message = "[" + jnxxTitle + "]资料目录文件数量必须等于" + defaultNumber;
                    break;
                }
                bRet = true;
            } else if ("4".equals(isNeed)) {
                if (fileNum < defaultNumber) {
                    bRet = false;
                    this.message = "[" + jnxxTitle + "]资料目录文件数量必须大于等于" + defaultNumber;
                    break;
                }
                bRet = true;
            }
        }
        System.out.println("执行了checkDocScanNeed中方法Code" + this.code + "message" + this.message);
        System.out.println(Arrays.toString(this.code.getBytes()));
        return bRet;
    }
}
