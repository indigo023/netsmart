package storeMgr.ajax;

import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbFieldSqlUtil;
import httpvardefine.RequestDefine;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.util.Iterator;
import java.util.Map;

public class AjxxJnxxCreateAction implements AjaxJsonInterface {
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        Map requestMap = RequestDefine.getRequestParamMap(request);
        System.out.println("requestMap:" + requestMap);
        String ajxxField = "";
        String value = "";
        String url = "/docAjxxJnxxCreateAction.do?";
        String ywlsh = "";
        String ywlxdm = "";
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(AjxxJnxxCreateAction.class.getName());
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("YW_DA_INFO");
        Map allMap = null;
        Map tmpMap = null;
        for (Iterator localIterator = requestMap.keySet().iterator(); localIterator.hasNext(); ) {
            Object reqField = localIterator.next();
            value = (String)requestMap.get(String.valueOf(reqField));
            allMap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + reqField + "'");
            for (int i = 1; i < allMap.size(); i++) {
                tmpMap = (Map)allMap.get(String.valueOf(i));
                ajxxField = (String)tmpMap.get("AJXX_FIELD");
                if (url.endsWith("?")) {
                    url = url + ajxxField + "=" + value;
                } else {
                    url = url + "&" + ajxxField + "=" + value;
                }
                if ("user".equalsIgnoreCase(ajxxField))
                    url = url + "&AJ_SCANMAN=" + value;
            }
        }
        try {
            request.getRequestDispatcher(url).forward((ServletRequest)request, (ServletResponse)actionItem.response);
        } catch (ServletException|java.io.IOException e) {
            e.printStackTrace();
        }
        return true;
    }
}
