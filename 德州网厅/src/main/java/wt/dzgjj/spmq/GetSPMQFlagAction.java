package wt.dzgjj.spmq;

import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class GetSPMQFlagAction implements AjaxJsonInterface {

    Logger logger = Logger.getLogger(GetSPMQFlagAction.class.getName());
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
            String uuid = arg1.getParameter("uuid");
            String selSql = "SELECT SIGN_FLAG FROM TRANS_PDF_DATA WHERE UUID = '" + uuid + "'";
            String signFlag = dbTran.getFirstSQLFieldValue(selSql);
            if ("1".equals(signFlag) || "10".equals(signFlag) || "100".equals(signFlag)) {
                code = "1";
                message = "success";
                resultMap.put("flag", signFlag);
            }
            System.out.println();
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

