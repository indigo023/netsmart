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
    public static void main(String[] args) {
        String a = "http://127.0.0.1:8080/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=AjxxJnxxCreateAction&YWLXDM=KFS04&YWLCJD=create&BLQD=PC&HDDZ=null&ZJHM=450205197008110721&DWZH=null&DWMC=null&GRZH=null&GRXM=%E5%86%AF#%E7%8E%89%E6%9C%89&JKHTBH=null&DYRZJHM=null&DYRXM=null&YGDJZBH=null&TXQZBH=null&KFSMC=%E4%BB%8E%E6%B1%9F%E5%8E%BF%E8%85%BE%E8%BE%BE%E6%88%BF%E5%9C%B0%E4%BA%A7%E5%BC%80%E5%8F%91%E6%9C%89%E9%99%90%E8%B4%A3%E4%BB%BB%E5%85%AC%E5%8F%B8&XMBH=null&XMMC=%E8%A5%BF%E5%B1%B1%E5%95%86%E8%B4%B8%E4%B8%AD%E5%BF%83A15%23.A16%23&LPMC=null&LPDZ=2481&LXRXM=%E5%86%AF%E7%8E%89%E6%9C%89&LXDH=13765576828&XMDZ=%E4%BB%8E%E6%B1%9F%E5%8E%BF%E8%A5%BF%E5%B1%B1%E9%95%87%E4%B8%8A&KFSBH=915226330954726758&AJTM=%E8%A5%BF%E5%B1%B1%E5%95%86%E8%B4%B8%E4%B8%AD%E5%BF%83A15%23.A16%23&KHBH=null&JKLX=scan&YWLSH=202412_0000007474764&YWBLJGDM=5226012001&YWCSJGDM=522601200103&CZGYZH=52260120018&YWRQ=20241206&time=1733470232152&URIENCODE=UTF-8";
    }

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
            value = (String) requestMap.get(String.valueOf(reqField));
            value = value.replaceAll("#", "");
            allMap = DBExecuteMgr.ExecuteSelectAllSQL("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + reqField + "'");
            for (int i = 1; i < allMap.size(); i++) {
                tmpMap = (Map) allMap.get(String.valueOf(i));
                ajxxField = (String) tmpMap.get("AJXX_FIELD");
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
            request.getRequestDispatcher(url).forward((ServletRequest) request, (ServletResponse) actionItem.response);
        } catch (ServletException | java.io.IOException e) {
            e.printStackTrace();
        }
        return true;
    }
}
