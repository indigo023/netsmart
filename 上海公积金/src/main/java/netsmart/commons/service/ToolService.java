package netsmart.commons.service;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import net.sf.json.JSONObject;
import netsmart.sys.util.Base64Util;
import rsmemory.RSMemoryMgr;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToolService {
    public Map<String, Object> editGroupInfo(String jsonData) {
        JSONObject jSONObject = JSONObject.fromObject(jsonData);
        String id = (String) jSONObject.get("ID");
        String name = (String) jSONObject.get("NAME");
        String memo = (String) jSONObject.get("MEMO");
        String boxs = (String) jSONObject.get("BOXS");
        String resources = (String) jSONObject.get("RESOURCES");
        String docs = (String) jSONObject.get("DOCS");
        String groupUsers = (String) jSONObject.get("GROUPUSERS");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr("netsmart.netsmart.commons.ToolController.AddGroupsAction");
        Map<String, Object> resultMap = new HashMap<>();
        boolean flag = true;
        String msg = "";
        Map<String, String> userMap = new HashMap<>();
        userMap.put("ID", id);
        userMap.put("NAME", name);
        userMap.put("MEMO", memo);
        String groupSql = "";
        if (BasicStringUtil.isNullString(id)) {
            String exist = "SELECT NAME FROM GROUPS WHERE NAME='" + name + "'";
            if (!dbTran.isExistsData(exist)) {
                id = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface) dbTran, "GROUPS", "ID", "always", "0");
                userMap.put("ID", id);
                groupSql = "INSERT INTO GROUPS(ID,NAME,MEMO) VALUES({:ID},'{:NAME}','{:MEMO}')";
                flag = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(groupSql, userMap));
            } else {
                flag = false;
                msg = "岗位：" + name + ",已经存在！";
            }
        } else {
            groupSql = "UPDATE GROUPS SET NAME='{:NAME}', MEMO='{:MEMO}' WHERE ID='{:ID}'";
            flag = dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(groupSql, userMap));
        }
        if (flag) {
            dbTran.ExecuteUpdateSQL("DELETE FROM BASIC_BOX_TYPE_GROUP WHERE GROUP_ID='" + id + "'");
            flag = true;
            if (BasicStringUtil.isNotNullString(boxs)) {
                String[] split = boxs.split(",");
                for (int i = 0; i < split.length; i++) {
                    if (BasicStringUtil.isNotNullString(split[i])) {
                        flag = dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO BASIC_BOX_TYPE_GROUP(GROUP_ID, BOXTYPE_CODE) VALUES(" + id + ",'" + split[i] + "')");
                        if (!flag)
                            break;
                    }
                }
            }
        }
        if (flag) {
            dbTran.ExecuteUpdateSQL("DELETE FROM RESOURCES_GROUPS WHERE GROUP_ID='" + id + "'");
            flag = true;
            if (BasicStringUtil.isNotNullString(resources)) {
                String[] split = resources.split(",");
                for (int k = 0; k < split.length; k++) {
                    if (BasicStringUtil.isNotNullString(split[k])) {
                        flag = dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO RESOURCES_GROUPS(RESOURCE_ID,GROUP_ID,GROUP_RIGHT)VALUES(" + split[k] + "," + id + ",1)");
                        if (!flag)
                            break;
                    }
                }
            }
        }
        if (flag) {
            dbTran.ExecuteUpdateSQL("DELETE FROM GROUPS_DOCUMENTS WHERE GROUP_ID='" + id + "'");
            flag = true;
            if (BasicStringUtil.isNotNullString(docs)) {
                String[] split = docs.split(",");
                for (int m = 0; m < split.length; m++) {
                    if (BasicStringUtil.isNotNullString(split[m])) {
                        flag = dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO GROUPS_DOCUMENTS(DOCUMENT_ID,GROUP_ID,GROUP_RIGHT)VALUES(" + split[m] + "," + id + ",1)");
                        if (!flag)
                            break;
                    }
                }
            }
        }
        if (flag) {
            dbTran.ExecuteUpdateSQL("DELETE FROM GROUPS_USERS WHERE GROUP_ID='" + id + "'");
            flag = true;
            if (BasicStringUtil.isNotNullString(groupUsers)) {
                String[] split = groupUsers.split(",");
                for (int m = 0; m < split.length; m++) {
                    if (BasicStringUtil.isNotNullString(split[m])) {
                        flag = dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO GROUPS_USERS(GROUP_ID,USER_ID) VALUES(" + id + "," + split[m] + ")");
                        if (!flag)
                            break;
                    }
                }
            }
        }
        if (flag) {
            msg = "岗位信息更新成功！";
            resultMap.put("userId", id);
        } else {
            msg = "岗位信息更新失败！";
        }
        resultMap.put("excuteAction", Boolean.valueOf(flag));
        resultMap.put("message", msg);

        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE GROUPS SET sign_flag = '0' WHERE id='" + id + "'")) {
            System.out.println("更新岗位信息加签成功，ID：" + id);
        }


        if (dbTran.ExecuteUpdateSQL("UPDATE USERS SET SIGN_FLAG = '0' WHERE ID IN (SELECT USER_ID FROM GROUPS_USERS WHERE GROUP_ID='" + id + "')") > 0) {
            System.out.println("更新该相关岗位用户信息加签成功，ID：" + id);
        }
        return resultMap;
    }

    public Map<String, Object> editUserInfo(String jsonData, RSMemoryMgr rsMgr) {
        JSONObject jSONObject1 = JSONObject.fromObject(jsonData);
        String userData = (String) jSONObject1.get("USER");
        String groups = (String) jSONObject1.get("GROUPIDS");
        String branchIds = (String) jSONObject1.get("BRANCHIDS");
        String userIds = (String) jSONObject1.get("USERIDS");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr("netsmart.netsmart.commons.service.ToolService.editUserInfo");
        Map<String, Object> resultMap = new HashMap<>();
        boolean flag = true;
        String msg = "";
        JSONObject jSONObject2 = JSONObject.fromObject(userData);
        String rownumber = (String) jSONObject2.get("rownumber");
        System.out.println("rownumber-------------------" + rownumber);
        String userId = (String) jSONObject2.get("ID");
        if (BasicStringUtil.isNullString(rownumber)) {
            if (dbTran.isExistsData("SELECT NAME FROM USERS WHERE NAME='" + (String) jSONObject2.get("NAME") + "'")) {
                flag = false;
                msg = "用户账号【" + (String) jSONObject2.get("NAME") + "】已存在，请更换账号名再试！";
            } else if (!rsMgr.addRow((Map) jSONObject2)) {
                flag = false;
                msg = "用户信息新增失败！";
            } else {
                userId = dbTran.getFirstSQLFieldValue("SELECT ID FROM USERS WHERE NAME = '" + (String) jSONObject2.get("NAME") + "'");
            }
        } else if (dbTran.isExistsData(BasicParamString.getParseString("SELECT * FROM USERS WHERE NAME='{:NAME}' AND ID <> {:ID}", (Map) jSONObject2))) {
            flag = false;
            msg = "用户账号【" + (String) jSONObject2.get("NAME") + "】已存在，请更换账号名再试！";
        } else if (!rsMgr.updateRow(Integer.valueOf(rownumber).intValue(), (Map) jSONObject2)) {
            flag = false;
            msg = "用户信息新增失败！";
        }
        if (BasicStringUtil.isNullString(groups)) {
            flag = false;
            msg = "请先给本用户增加岗位信息！";
        }
        if (flag) {
            dbTran.ExecuteUpdateSQL("DELETE FROM GROUPS_USERS WHERE USER_ID='" + userId + "'");
            if (groups != null) {
                String[] split = groups.split(",");
                for (int i = 0; i < split.length; i++) {
                    if (BasicStringUtil.isNotNullString(split[i]))
                        dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO GROUPS_USERS(GROUP_ID, USER_ID) VALUES(" + split[i] + "," + userId + ")");
                }
            }
            dbTran.ExecuteUpdateSQL("DELETE FROM USERS_BRANCHS WHERE USER_ID='" + userId + "'");
            if (branchIds != null) {
                String[] split = branchIds.split(",");
                for (int k = 0; k < split.length; k++) {
                    if (BasicStringUtil.isNotNullString(split[k]))
                        dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO USERS_BRANCHS(BRANCH_ID,USER_ID,USER_RIGHT)VALUES(" + split[k] + "," + userId + ",1)");
                }
            }
            dbTran.ExecuteUpdateSQL("DELETE FROM USERS_MGRUSERS WHERE MGRUSER_ID='" + userId + "'");
            if (userIds != null) {
                String[] split = userIds.split(",");
                for (int m = 0; m < split.length; m++) {
                    if (BasicStringUtil.isNotNullString(split[m]))
                        dbTran.ExecuteUpdateOnlyoneSQL("INSERT INTO USERS_MGRUSERS(MGRUSER_ID,USER_ID)VALUES(" + userId + "," + split[m] + ")");
                }
            }
            flag = true;
            msg = "用户信息更新成功！";
            resultMap.put("userId", userId);
        }
        resultMap.put("excuteAction", Boolean.valueOf(flag));
        resultMap.put("message", msg);
        if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE users SET sign_flag = '0' WHERE id='" + userId + "'")) {
            System.out.println("更新用户信息加签成功，ID：" + userId);
        }
        return resultMap;
    }

    public Map<String, Object> updateUserPhoto(String userCode, String imageB64) {
        Map<String, Object> res = new HashMap<>();
        String message = "";
        ClobField colbfield = new ClobField();
        colbfield.setClobString(imageB64);
        String sql = "UPDATE USERS SET HEAD_IMG=? WHERE NAME='" + userCode + "'";
        boolean flag = (DBExecuteMgr.UpdateClobField(sql, colbfield) == 1);
        if (!flag)
            message = "数据库操作异常！";
        res.put("excuteAction", Boolean.valueOf(flag));
        res.put("message", message);
        res.put("headImg", imageB64);
        return res;
    }

    public Map<String, Object> qyeryUserPhoto(String userCode) {
        String imgPath = DBExecuteMgr.getFirstSQLFieldValue("SELECT HEAD_IMG FROM USERS WHERE NAME = '" + userCode + "'");
        Map<String, Object> res = new HashMap<>();
        res.put("excuteAction", Boolean.valueOf(BasicStringUtil.isNotNullString(imgPath)));
        res.put("headImg", imgPath);
        return res;
    }

    public Map<String, Object> getLogo() {
        String imgPath = DBExecuteMgr.getFirstSQLFieldValue("SELECT CONTENT FROM USER_STYLE WHERE STYLE_NUMBER = 'sys_logo'");
        Map<String, Object> res = new HashMap<>();
        res.put("excuteAction", Boolean.valueOf(BasicStringUtil.isNotNullString(imgPath)));
        res.put("imgPath", imgPath);
        return res;
    }

    public Map<String, Object> updateLogo(String imageB64) {
        Map<String, Object> res = new HashMap<>();
        String saveDir = String.valueOf(ToolService.class.getClassLoader().getResource(".." + File.separator + ".." + File.separator).getFile()) + "images" + File.separator + "logo.png";
        imageB64 = imageB64.substring(imageB64.indexOf("base64,")).replaceFirst("base64,", "");
        res.put("excuteAction", Boolean.valueOf(Base64Util.base64ToFile(imageB64, saveDir)));
        return res;
    }

    public Map<String, Object> updateLoginBG(String bgIndex, String imageB64) {
        Map<String, Object> res = new HashMap<>();
        String saveDir = String.valueOf(ToolService.class.getClassLoader().getResource(".." + File.separator + ".." + File.separator).getFile()) + "images" + File.separator + "loginBG" + File.separator + "bg" + bgIndex + ".jpg";
        imageB64 = imageB64.substring(imageB64.indexOf("base64,")).replaceFirst("base64,", "");
        res.put("excuteAction", Boolean.valueOf(Base64Util.base64ToFile(imageB64, saveDir)));
        return res;
    }

    public Map<String, Object> queryMainHomeData() {
        DBExecuteTranMgr dbMgr = new DBExecuteTranMgr("netsmart.netsmart.commons.service.ToolService.queryMainHomeData");
        String select = "SELECT SUM(COUNT_AJXX) AS SUM_AJXX,AJ_YEAR,AJ_TYPE FROM V_LOAN_MAIN_AJXX_COUNT GROUP BY AJ_YEAR,AJ_TYPE ORDER BY AJ_YEAR,AJ_TYPE";
        List<Map<String, String>> sumList = dbMgr.ExecuteSelectAllSQL2List(select);
        select = "SELECT USED_SUM,ALL_SUM,ROUND(USED_SUM/ALL_SUM * 100,2) ROOM_PERCENT,(SELECT NAME FROM BASIC_ROOM_INFO WHERE ROOM_ID=ID) ROOM_NAME FROM V_BASIC_ROOM_INFO ORDER BY ROOM_ID";
        List<Map<String, String>> perList = dbMgr.ExecuteSelectAllSQL2List(select);
        select = "SELECT COUNT(*) TYPE_COUNT,(SELECT NAME FROM BASIC_DOC_INFO WHERE CODE=AJ_TYPE) TYPE_NAME FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO) GROUP BY AJ_TYPE";
        List<Map<String, String>> countList = dbMgr.ExecuteSelectAllSQL2List(select);
        select = "SELECT A.AJ_ALL_COUNT,(SELECT BOXTYPE_NAME FROM BASIC_BOX_TYPE WHERE BOXTYPE_CODE=A.BOXTYPE_CODE) AJ_TYPE,NVL(ROUND(B.AJ_COUNT/A.AJ_ALL_COUNT * 100,2),0) AJ_USED,NVL(AJ_COUNT,0) AJ_COUNT FROM V_DOC_ALL_AJXX A FULL JOIN V_DOC_BORROW_AJXX B ON A.BOXTYPE_CODE=B.DOC_TYPE ORDER BY A.BOXTYPE_CODE";
        List<Map<String, String>> usedList = dbMgr.ExecuteSelectAllSQL2List(select);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("sumList", sumList);
        resultMap.put("perList", perList);
        resultMap.put("countList", countList);
        resultMap.put("usedList", usedList);
        return resultMap;
    }

    public Map<String, Object> updateFieldDbNameWidth(String jsonData) {
        return null;
    }

    public Map<String, Object> handleUserStyle(String userCode, String styleNumber, String content) {
        Map<String, Object> res = new HashMap<>();
        res.put("excuteAction", Boolean.valueOf(false));
        res.put("message", "样式编号参数缺失");
        String sql = null;
        if (BasicStringUtil.isNotNullString(content)) {
            sql = "SELECT * FROM USER_STYLE WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "'";
            ClobField colbfield = new ClobField();
            colbfield.setClobString(content);
            if (DBExecuteMgr.isExistsData(sql)) {
                sql = "UPDATE USER_STYLE SET CONTENT = ? WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "'";
            } else {
                sql = "INSERT INTO USER_STYLE (NAME, STYLE_NUMBER, CONTENT) VALUES ('" + userCode + "', '" + styleNumber + "', ?)";
            }
            if (DBExecuteMgr.UpdateClobField(sql, colbfield) == 1) {
                res.put("excuteAction", Boolean.valueOf(true));
                res.put("message", "样式更新成功");
            } else {
                res.put("message", "样式更新失败：" + sql);
            }
        } else {
            sql = "SELECT * FROM USER_STYLE WHERE NAME='" + userCode + "' AND STYLE_NUMBER = '" + styleNumber + "' ";
            Map<String, String> data = DBExecuteMgr.getSelectSQLFieldMap(sql);
            if (data.size() == 0) {
                sql = "SELECT * FROM USER_STYLE WHERE STYLE_NUMBER = '" + styleNumber + "' ORDER BY CREATE_TIME DESC";
                data = DBExecuteMgr.getSelectSQLFieldMap(sql);
            }
            res.put("data", data);
            res.put("excuteAction", Boolean.valueOf(true));
            res.put("message", "样式获取完毕");
        }
        return res;
    }
}
