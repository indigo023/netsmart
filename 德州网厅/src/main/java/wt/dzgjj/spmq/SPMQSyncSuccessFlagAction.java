package wt.dzgjj.spmq;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import wt.dzgjj.util.WTUtil;
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class SPMQSyncSuccessFlagAction implements AjaxJsonInterface {

    Logger logger = Logger.getLogger(SPMQSyncSuccessFlagAction.class.getName());
    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private final String urlstr = systemConfigMgr.getConfigString("nwhostAddr")
            + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=TransDataToNWAction&JsFrame=miniui&vailduserlogin=false";
    // + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=CheckUpDataAction&vailduserlogin=false";
    private String rootPath = "";
    private String tempPath = "";
    private String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {

        logger.info("进入---SPMQSyncSuccessFlagAction");

        // TODO Auto-generated method stub
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();

        try {
            String encodeData = arg1.getParameter("encodeData");
            if (BasicStringUtil.isNullString(encodeData)) {
                JSONObject reqJson = CommonUtil.getPostParameters(arg1);
                Map reqMap = CommonUtil.getMapByJson(reqJson, true);
                encodeData = (String) reqMap.get("ENCODEDATA");
            }
            Map reqMap = CommonUtil.getRSAdecodeData(encodeData, systemConfigMgr.getConfigString("RSA.js.privateKey"));
            String field01 = (String) reqMap.get("FIELD01");
            String businessCode = (String) reqMap.get("BUSINESS_CODE");
            WriteErrorLogUtil.writeErrLog("SPMQSyncSuccessFlagAction", "ajaxExecute", reqMap.toString(), "SPMQParamLog",
                    "SPMQParamLog.txt");
            if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                Map dataMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "' AND BUSINESS_CODE = '" + businessCode + "'");
                String uuid = (String) dataMap.get("UUID");
//				if(getRLSBImgFile(uuid))
//				{
                if (dbTran.isExistsData("SELECT * FROM SIGN_PERSON_INFO WHERE UUID = '" + uuid + "' AND SIGN_FLAG = '0'")) {
                    System.out.println("还有面签业务未完成，先把状态改为10");
                    //还有面签业务未完成，先把状态改为10
                    String upSql = "UPDATE TRANS_PDF_DATA SET SIGN_FLAG = '10' WHERE FIELD01 = '" + field01 + "' AND BUSINESS_CODE = '" + businessCode + "'";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(upSql)) {
                        code = "1";
                        message = "同步成功";
                    } else {
                        message = "1003-同步数据失败";
                    }
                } else {
                    //该面签业务未完成
                    System.out.println("把该合同文件下载下来，往内网做同步");
                    //把该合同文件下载下来，往内网做同步
                    String downloadPdfFilePath = downloadLastSignFile(dataMap);
                    if (BasicFileUtil.isExistFile(downloadPdfFilePath)) {
                        //向内网同步用通用接口  这个是滨州的先去掉
                        // if (transNWAppendFile(field01,businessCode, downloadPdfFilePath)) {
                        String upSql = "UPDATE TRANS_PDF_DATA SET SIGN_FLAG = '1' WHERE FIELD01 = '" + field01 + "' AND BUSINESS_CODE = '" + businessCode + "'";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(upSql)) {
                            code = "1";
                            message = "同步成功";
                        } else {
                            message = "1003-同步数据失败";
                        }
                        // } else {
                        //  message = "1002-同步合同文件失败";
                        // }
                    } else {
                        message = "1001-合同文件下载失败";
                    }
                }
//				}

            } else {
                message = "1000-参数不全";
            }
        } catch (Exception e) {
            logger.error("程序未知异常，异常信息为：", e);
            message = "9999-程序未知异常";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);

        arg0.setAjaxReturnMap(resultMap);

        return false;
    }


    private String downloadLastSignFile(Map dataMap) {
        String pdfType = (String) dataMap.get("PDF_TYPE");
        Map pdfConfigMap = dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType + "'");
        workPath = BasicFileUtil.getMakeFilePath(tempPath, (String) dataMap.get("AJ_CODE"));
        if (!BasicFileUtil.isExistFolder(workPath)) {
            BasicFileUtil.makeDirectory(workPath);
        }
        Map downloadMap = new HashMap();
        downloadMap.put("JNXX_NO", pdfConfigMap.get("JNXX_NO"));
        downloadMap.put("AJ_CODE", dataMap.get("AJ_CODE"));
        downloadMap.put("WORK_PATH", workPath);
        System.out.println("downloadMap:" + downloadMap);
        return CommonUtil.downloadFileOnly(downloadMap);
    }


    private boolean transData(Map pdfMap, Map transMap) {
        transMap.put("ACTION_NAME", "NWAppendDKDZBFileAction");
        JSONObject dataJson = JSONObject.fromObject(transMap);
        JSONObject jsonText = WTUtil.postJson(urlstr, dataJson);
        System.out.println(jsonText);
        if ("1".equals(jsonText.get("code").toString())) {
            pdfMap.putAll(jsonText);
            return true;
        } else {
            return false;
        }
    }
}
