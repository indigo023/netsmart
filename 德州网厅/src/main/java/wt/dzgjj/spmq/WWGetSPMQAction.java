package wt.dzgjj.spmq;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import storeMgr.LoginUtil;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import wt.dzgjj.util.WTUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class WWGetSPMQAction implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(WWGetSPMQAction.class.getName());
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");

    private String rootPath = "";
    private String tempPath = "";
    private final String workPath = "";
    private String code = "0";
    private String message = "操作失败";


    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("进入---WWGetSPMQAction");

        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();
        Map decodeMap = new HashMap();
        String field01 = "";
        String id = "";
        String flowCode = "";
        String businessCode = "";
        try {
            JSONObject reqJson = CommonUtil.getPostParameters(arg1);
            System.out.println("reqJson:" + reqJson);
            String encodeData = "";
            if (reqJson == null) {
                encodeData = arg1.getParameter("encodeData");
            } else {
                Map reqMap = JSONObject.fromObject(reqJson);
                encodeData = (String) reqMap.get("encodeData");
            }
            System.out.println("WWGetSPMQAction encodeData:" + encodeData);

            String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");

            decodeMap = CommonUtil.getRSAdecodeData(encodeData, privateKey);
            field01 = (String) decodeMap.get("FIELD01");
            businessCode = (String) decodeMap.get("BUSINESS_CODE");
            if (BasicStringUtil.isNotNullString(field01)) {
                if (transGetDKHTBFile(encodeData)) {
                    String getAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = '" + field01 + "' AND FIELD03 = '" + businessCode + "'";
                    System.out.println(getAjCodeSql);
                    String ajCode = dbTran.getFirstSQLFieldValue(getAjCodeSql);
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        Map dataMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "' order by create_time desc");
                        if (dataMap.size() > 0) {
                            String uuid = (String) dataMap.get("UUID");
                            LoginUtil loginUtil = null;
                            if ((loginUtil = new LoginUtil()).AutoLogin(arg1, "libo", true)) {
                                try {
                                    //String qrUrl = hostAddr + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=DetectAuthAction&vailduserlogin=false&user=libo&uuid=" + uuid;
                                    String transUrl = hostAddr + "/scanH5/spmqBef.jsp?uuid=" + uuid + "&time=" + System.currentTimeMillis();
                                    code = "1";
                                    message = "重定向成功";
                                    arg0.response.sendRedirect(transUrl);
                                } catch (IOException e) {
                                    message = "重定向失败";
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            message = "1003-该固化值不存在";
                        }

                    } else {
                        message = "1002-案卷不存在";
                    }
                } else {
                    message = "1001-获取合同文件失败";
                }

            } else {
                message = "1000-流水号(field01)为空";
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


    private boolean transGetDKHTBFile(String encodeData) {
        String urlstr = systemConfigMgr.getConfigString("hostAddr")
                + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=WWGetDKHTBFileAction&JsFrame=miniui&vailduserlogin=false";
        Map transMap = new HashMap();
        transMap.put("encodeData", encodeData);
        JSONObject dataJson = JSONObject.fromObject(transMap);
        JSONObject jsonText = WTUtil.postJson(urlstr, dataJson);
        return "1".equals(jsonText.get("code").toString());
    }

}