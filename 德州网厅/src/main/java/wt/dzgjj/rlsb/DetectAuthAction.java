package wt.dzgjj.rlsb;

import basic.BasicHmacMd5;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class DetectAuthAction implements AjaxJsonInterface {
    Logger logger = Logger.getLogger(DetectAuthAction.class.getName());
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();


    private final String spmqUrl = systemConfigMgr.getConfigString("spmq.url");

//	private String publicKey = systemConfigMgr.getConfigString("RSA.js.publicKey");


    private String rootPath = "";
    private String tempPath = "";
    private final String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    public static void mai3n(String[] args) throws Exception {
        System.out.println(BasicHmacMd5.HMAC_MD5("26222", "888888"));
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("进入DetectAuthAction");
        // TODO Auto-generated method stub
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();

        try {
            String uuid = arg1.getParameter("uuid");
            String field01 = arg1.getParameter("field01");
            Map dataMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01=  '" + field01 + "'");
            uuid = (String) dataMap.get("UUID");
            logger.info("-------------field01------------" + field01);
            logger.info("-------------uuid------------" + uuid);
            String businessCode = (String) dataMap.get("BUSINESS_CODE");
            String file_type = (String) dataMap.get("PDF_TYPE");
            String relationName = arg1.getParameter("relationName");
            String debug = arg1.getParameter("debug");
            String encodeData = arg1.getParameter("encodeData");
            if (BasicStringUtil.isNotNullString(uuid)) {
                Map personMap = dbTran.getSelectSQLFieldMap("SELECT * FROM SIGN_PERSON_INFO where uuid = '" + uuid + "' AND SIGN_FLAG = '0' AND RELATION_NAME = '" + relationName + "'");
                String idCard = (String) personMap.get("ID_CARD");
                String name = (String) personMap.get("SIGN_NAME");
                if ("1".equals(debug)) {
                    idCard = "362330199001230254";
                    name = "于智琦";
                } else if ("2".equals(debug)) {
                    idCard = "32028119940302001X";
                    name = "葛昊";
                }
                logger.info(encodeData);
                //加密字符串通过url传参后会导致"+"符号变成空格
                encodeData = encodeData.replace(" ", "+");
                logger.info("-------------encodeData------------" + encodeData);
                String callbackUrl = spmqUrl + "/EClient-IMR/inPerson.html?encodeData=" + encodeData + "&face=1&time="
                        + System.currentTimeMillis();

                dbTran.ExecuteUpdateSQL("UPDATE TRANS_PDF_DATA SET SIGN_FLAG = '100' WHERE UUID = '" + uuid + "'");

                logger.info(callbackUrl);

                try {
                    code = "1";
                    message = "重定向成功";
                    arg0.response.sendRedirect(callbackUrl);
                } catch (IOException e) {
                    message = "重定向失败";
                    e.printStackTrace();
                }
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


}