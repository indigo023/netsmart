package hdgjj.wt;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

public class IsMakeDzdaAction implements AjaxJsonInterface {

    private static final Logger LOGGER = Logger.getLogger(IsMakeDzdaAction.class.getName());

    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr)
    {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");

        String field02=request.getParameter("field02");
        String businessCode=request.getParameter("business_code");

        Map<String, Object> resultMap = new HashMap();
        if (BasicStringUtil.isNotNullString(field02,businessCode))
        {
            LOGGER.info("接收到的参数:" + field02);
            LOGGER.info("接收到的参数:" + businessCode);

            String seleSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";

            String ajType = DBExecuteMgr.getFirstSQLFieldValue(seleSql);
            if (BasicStringUtil.isNotNullString(ajType)){
               String ajcode = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD02='" + field02 + "'");
               if (BasicStringUtil.isNotNullString(ajcode)){
                   resultMap.put("code","0");
                   resultMap.put("message", "您已办理个人认证库业务案卷，请勿重复办理，如想修改请到柜台办理！");
               }else {
                   resultMap.put("code","1");
                   resultMap.put("message", "无案卷");
               }
            }else{
                resultMap.put("code","0");
                resultMap.put("message", "无此业务类型");
            }
        }
        else
        {
            LOGGER.info("接收到的参数为空");
            resultMap.put("code", "0");
            resultMap.put("message", "接收到的参数为空");
        }
        LOGGER.info("resultMap:" + resultMap);
        actionItem.setAjaxContentType("text/html;charset=utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }
}
