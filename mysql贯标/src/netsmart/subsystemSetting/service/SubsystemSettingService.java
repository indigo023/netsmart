package netsmart.subsystemSetting.service;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import httpvardefine.SessionDefine;
import menuMgr.menuUserMgr;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubsystemSettingService {
    public static Map<String, Object> getAllSubsystem() {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("data", DBExecuteMgr.ExecuteSelectAllSQL2List("select * from SUB_SYSTEM_INFO order by ORDER_NUM asc"));
        result.put("flag", true);
        return result;
    }

    public static Map<String, Object> getUsersMenus(String subsystemId, HttpSession session) {
        boolean debug = "true".equals((systemConfigMgr.getConfigString("debug") + "").toLowerCase()) && "libo".equals(session.getAttribute(SessionDefine.UserCode));

        Map<String, Object> result = new HashMap<String, Object>();
        List<Map<String, String>> tempData = DBExecuteMgr.ExecuteSelectAllSQL2List("select * from USERS_MENUS where SUB_SYSTEM_ID = " + subsystemId + " order by PARENT_ID,ITEM_ORDER");
        List<Map<String, String>> data = new ArrayList<Map<String, String>>();

        for (int i = 0; i < tempData.size(); i++) {
            if (debug || checkPermission(session,tempData.get(i).get("CODE"))) {
                Map<String, String> temp = tempData.get(i);
                Map<String, String> item = new HashMap<String, String>();
                item.put("id", temp.get("ID"));
                item.put("pid", temp.get("PARENT_ID"));
                item.put("text", temp.get("NAME"));
                item.put("url", temp.get("MENU_CLICK"));
                item.put("iconCls", temp.get("MENU_ICON"));
                item.put("level", temp.get("LEVELS"));
                item.put("modelUserRight", temp.get("MENU_USERRIGHT"));
                item.put("resourceCode", temp.get("CODE"));
                item.put("badge", temp.get("BADGE"));
                data.add(item);
            }
        }

        result.put("data", data);
        result.put("flag", true);
        return result;
    }

    public static Map<String, Object> updateUsersMenus(String submitData, String subsystemId) {

        Map<String, Object> result = new HashMap<String, Object>();
        DBExecuteTranMgr dbMgr = new DBExecuteTranMgr("SubsystemSettingService");
        if (dbMgr.beginTran()) {
            dbMgr.ExecuteUpdateSQL("DELETE FROM USERS_MENUS WHERE SUB_SYSTEM_ID = " + subsystemId);
            JSONArray jsonArray = JSONArray.fromObject(submitData);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
//                撸个串
                System.out.println("INSERT INTO USERS_MENUS (ID, PARENT_ID, CODE, NAME, LEVELS, HAS_CHILD, ITEM_ORDER, MENU_ICON, MENU_CLICK, MENU_USERRIGHT, SUB_SYSTEM_ID, BADGE) VALUES ('" + jsonObject.get("ID") + "', '" + jsonObject.get("PARENT_ID") + "', '" + jsonObject.get("CODE") + "','" + jsonObject.get("NAME") + "'," + jsonObject.get("LEVELS") + "," + jsonObject.get("HAS_CHILD") + "," + jsonObject.get("ITEM_ORDER") + ",'" + jsonObject.get("MENU_ICON") + "','" + jsonObject.get("MENU_CLICK") + "','" + jsonObject.get("MENU_USERRIGHT") + "', " + subsystemId + ",'" + jsonObject.get("BADGE") + "')");
                if (!dbMgr.ExecuteUpdateOnlyoneSQL("INSERT INTO USERS_MENUS (ID, PARENT_ID, CODE, NAME, LEVELS, HAS_CHILD, ITEM_ORDER, MENU_ICON, MENU_CLICK, MENU_USERRIGHT, SUB_SYSTEM_ID, BADGE) VALUES ('" + jsonObject.get("ID") + "', '" + jsonObject.get("PARENT_ID") + "', '" + jsonObject.get("CODE") + "','" + jsonObject.get("NAME") + "'," + jsonObject.get("LEVELS") + "," + jsonObject.get("HAS_CHILD") + "," + jsonObject.get("ITEM_ORDER") + ",'" + jsonObject.get("MENU_ICON") + "','" + jsonObject.get("MENU_CLICK") + "','" + jsonObject.get("MENU_USERRIGHT") + "', " + subsystemId + ",'" + jsonObject.get("BADGE") + "')")) {
                    dbMgr.rollbackTran();
                    result.put("flag", false);
                    return result;
                }
            }
            dbMgr.commitTran();
            result.put("flag", true);
            return result;
        }
        result.put("flag", false);
        return result;
    }

    /**
     * 检查当前用户是否具有指定的权限
     *
     * @param session
     * @param permissionCode 权限码(XML中写的resourcesCode)
     * @return
     */
    private static boolean checkPermission(HttpSession session, String permissionCode) {
        if (BasicStringUtil.isNotNullString(permissionCode) && !menuUserMgr.isHaveManyRight(session, permissionCode)) {
            return false;
        }

        return true;
    }

}
