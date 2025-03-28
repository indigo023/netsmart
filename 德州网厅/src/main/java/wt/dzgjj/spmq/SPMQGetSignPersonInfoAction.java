package wt.dzgjj.spmq;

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
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SPMQGetSignPersonInfoAction implements AjaxJsonInterface {

    Logger logger = Logger.getLogger(SPMQGetSignPersonInfoAction.class.getName());
    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");

    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private String rootPath = "";
    private String tempPath = "";
    private final String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("---获取签字人信息---");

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
            String pdfType = (String) reqMap.get("FILE_TYPE");
            logger.info("-------------------reqMap----------------" + reqMap);
            WriteErrorLogUtil.writeErrLog("SPMQGetSignFileAction", "ajaxExecute", reqMap.toString(), "SPMQParamLog",
                    "SPMQParamLog.txt");
            if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                Map pdfMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "'");
                String uuid = (String) pdfMap.get("UUID");
                if (BasicStringUtil.isNotNullString(uuid)) {
                    logger.info("uuid---" + uuid);
                    String selSql = "SELECT * FROM SIGN_PERSON_INFO WHERE UUID = '" + uuid + "' AND SIGN_FLAG = '0' ORDER BY RELATION_NAME";
                    String CALLBACK_URL = hostAddr + "/scanH5/spmqFlowBef.jsp?field01=" + field01 + "&uuid=" + uuid + "&time=" + System.currentTimeMillis();

                    //Map personMap = dbTran.ExecuteSelectAllSQL(selSql);

                    // Map personMapCell = null;
                    Map personMapCell = dbTran.getSelectSQLFieldMap(selSql);
                    List personList = new ArrayList();
                    //logger.info("personMap---"+personMap);

                    // for (int i = 1; i < personMap.size(); i++) {
                    //personMapCell = (Map) personMap.get(String.valueOf(i));
                    logger.info("personMapCell---" + personMapCell);
                    if (!(personMapCell == null) && personMapCell.size() > 0) {
                        JSONObject personJson = new JSONObject();
                        personJson.put("SIGN_NAME", personMapCell.get("SIGN_NAME"));
                        personJson.put("ID_CARD", personMapCell.get("ID_CARD"));
                        personJson.put("RELATION_NAME", personMapCell.get("RELATION_NAME"));
                        if (dbTran.getRowCount(selSql) > 1) {
                            personJson.put("CALLBACK_URL", CALLBACK_URL);
                        } else {
                            if (dbTran.getRowCount("SELECT * FROM SIGN_PERSON_INFO WHERE UUID = '" + uuid + "' ") == 1) {
                                CALLBACK_URL = (String) pdfMap.get("CALLBACK_URL");
                                if (BasicStringUtil.isNotNullString(CALLBACK_URL)) {
                                    personJson.put("CALLBACK_URL", CALLBACK_URL);
                                }
                            }
                        }
                        personList.add(personJson);
                    } else {
                        message = "1003-未查询到未签名的客户";
                        logger.info(message);
                    }
                    //}
                    if (personList.size() > 0) {
                        code = "1";
                        message = "获取成功";
                        logger.info(message);
                        logger.info("personList---" + personList);

                        resultMap.put("data", personList);
                    } else {
                        message = "1002-没有要签名的客户";
                        logger.info(message);
                    }
                } else {
                    message = "1001-档案不存在";
                    logger.info(message);

                }
            } else {
                message = "1000-参数不全";
                logger.info(message);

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
