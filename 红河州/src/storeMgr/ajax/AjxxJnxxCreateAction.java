package storeMgr.ajax;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class AjxxJnxxCreateAction implements AjaxJsonInterface {
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        Map requestMap = RequestDefine.getRequestParamMap(request);
        System.out.println("requestMap:" + requestMap);
        String ajxxField = "";
        String value = "";
        String url = "/docAjxxJnxxCreateAction.do?";
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(AjxxJnxxCreateAction.class.getName());
        for (Object reqField : requestMap.keySet()) {
            value = (String)requestMap.get(String.valueOf(reqField));
            ajxxField = dbTranMgr.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + reqField + "'");
            if (BasicStringUtil.isNotNullString(ajxxField)) {
                if (url.endsWith("?")) {
                    url = url + ajxxField + "=" + value;
                    continue;
                }
                url = url + "&" + ajxxField + "=" + value;
            }
        }
        System.out.println("**********************************--------->：" + url);
        try {
            request.getRequestDispatcher(url).forward((ServletRequest)request, (ServletResponse)actionItem.response);
        } catch (ServletException|java.io.IOException e) {
            e.printStackTrace();
        }
        return true;
    }
}
