package wt;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class ReturnData implements AjaxJsonInterface {
    private static final String isCamera = systemConfigMgr.getConfigString("wt.isCamera");
    private static final String isPhoto = systemConfigMgr.getConfigString("wt.isPhoto");
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private String code = "0";
    private String message = "";

    public static void main(String[] args) {
        System.out.println("\"");
    }

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        arg0.response.setCharacterEncoding("UTF-8");
        String queryString = arg1.getQueryString();
        Map reqMap = BasicStringUtil.getParseMapString(queryString, "&");
        String uuid = (String) reqMap.get("UUID");
        JSONObject req = new JSONObject();
        if (uuid != null) {
            String sql = "select * from QRCODE where uuid = '" + uuid + "'";
            String rsaSql = "select * from QRCODE where uuid = '" + uuid + "'";
            Map rsaMap = this.dbTran.ExecuteSelectAllSQL(rsaSql);
            Map<String, String> rsaO = (Map<String, String>) rsaMap.get(String.valueOf(1));
            Map map = this.dbTran.ExecuteSelectAllSQL(sql);
            Map<String, String> o = (Map<String, String>) map.get(String.valueOf(1));
            String ajCode = o.get("AJ_CODE");
            String businessCode = o.get("BUSINESS_CODE");
            String field01 = o.get("FIELD01");
            String username = o.get("USERNAME");
            String callBack = rsaO.get("CALLBACK_URL");
            if (callBack != null) {
                callBack = callBack.replace("\"", "'");
                callBack = callBack + "&iscallback=1";
            }
            String value = this.dbTran.getFirstSQLFieldValue("select business_name from BASIC_DOC_BUSINESS where business_code = '" + businessCode + "'");
            req.put("businessName", value);
            req.put("ajCode", ajCode);
            req.put("businessCode", businessCode);
            req.put("field01", field01);
            req.put("uuid", uuid);
            req.put("username", username);
            req.put("callBack", callBack);
            req.put("isPhoto", isPhoto);
            req.put("isCamera", isCamera);
            this.code = "1";
            this.message = "查询成功";
        } else {
            this.message = "获取参数为空";
        }
        req.put("code", this.code);
        req.put("message", this.message);
        arg0.setAjaxReturnMap(req);
        return false;
    }
}
