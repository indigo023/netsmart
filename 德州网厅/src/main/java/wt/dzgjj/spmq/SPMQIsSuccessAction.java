package wt.dzgjj.spmq;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class SPMQIsSuccessAction implements AjaxJsonInterface {

    Logger logger = Logger.getLogger(SPMQIsSuccessAction.class.getName());
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private String rootPath = "";
    private String tempPath = "";
    private final String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        // TODO Auto-generated method stub
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();
        try {
            String field01 = arg1.getParameter("FIELD01");
            String businessCode = arg1.getParameter("BUSINESS_CODE");
            if (BasicStringUtil.isNullString(field01, businessCode)) {
                field01 = arg1.getParameter("field01");
                businessCode = arg1.getParameter("business_code");
            }
            if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                String selSql = "SELECT SIGN_FLAG FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "' AND BUSINESS_CODE = '" + businessCode + "'";
                String signFlag = dbTran.getFirstSQLFieldValue(selSql);
                if ("1".equals(signFlag)) {
                    code = "1";
                    message = "签字已结束";
                } else {
                    message = "签字未结束";
                }
                resultMap.put("flag", signFlag);
            } else {
                message = "部分参数为空";
            }

        } catch (Exception e) {
            logger.error("程序未知异常，异常信息为：", e);
            message = "9999-程序未知异常";
        }
        logger.info("resultMap---" + resultMap);
        resultMap.put("code", code);
        resultMap.put("message", message);

        arg0.setAjaxReturnMap(resultMap);

        return false;
    }
}
