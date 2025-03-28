package netsmart.notice.service;

import database.ClobField;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NoticeService {
    public static Map<String, Object> release(String userCode, String title, String content, String receiveBranch) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        List<Map<String, String>> receiveManList = tranMgr.ExecuteSelectAllSQL2List("SELECT NAME from users where BRANCH_CODE in (select CODE from BASIC_BRANCH_INFO where ID in (" + receiveBranch + "))");

        if (receiveManList.size() == 0) {

            result.put("msg", "机构无人");
            result.put("flag", false);

            return result;
        }

        Boolean flag = false;

        if (tranMgr.beginTran()) {
            for (int i = 0; i < receiveManList.size(); i++) {
                ClobField colbfield = new ClobField();
                colbfield.setClobString(content);
                String sql = "INSERT INTO USER_NOTICE (NOTICE_ID,NOTICE_TITLE,NOTICE_CONTENT,CREATE_MAN,RECEIVE_MAN) VALUES(S_USER_NOTICE.nextval,'" + title + "',?,'" + userCode + "','" + receiveManList.get(i).get("NAME") + "')";
                if (DBExecuteMgr.UpdateClobField(sql, colbfield) == 1) {
                    flag = true;
                } else {
                    flag = false;
                }
            }
        }

        if (flag) {
            tranMgr.commitTran();
            result.put("msg", "发布成功");

        } else {
            tranMgr.rollbackTran();
            result.put("msg", "发布失败");
        }

        result.put("flag", flag);

        return result;
    }
    public static Map<String, Object> getList(String userCode) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<Map<String, String>> noticeList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT NOTICE_ID,NOTICE_TITLE,NOTICE_CONTENT,CREATE_MAN,CREATE_DATE,NOTICE_FLAG,CREATE_TIME FROM USER_NOTICE WHERE NOTICE_REVOKE = '0' AND RECEIVE_MAN = '" + userCode + "' ORDER BY CREATE_TIME DESC");

        result.put("data", noticeList);
        result.put("flag", true);

        return result;
    }
    public static Map<String, Object> read(String userCode, String noticeId) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        Boolean flag = false;
        if (tranMgr.beginTran()) {
            flag = tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE USER_NOTICE SET NOTICE_FLAG = 1 WHERE NOTICE_REVOKE = '0' AND NOTICE_ID = " + noticeId);
        }
        if (flag) {
            tranMgr.commitTran();
            result.put("msg", "已读成功");
        } else {
            tranMgr.rollbackTran();
            result.put("msg", "已读失败");
        }
        result.put("flag", flag);

        return result;
    }
    public static Map<String, Object> revoke(String userCode, String noticeId) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        Boolean flag = false;
        if (tranMgr.beginTran()) {
            flag = tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE USER_NOTICE SET NOTICE_REVOKE = '1' WHERE NOTICE_ID = " + noticeId);
        }
        if (flag) {
            tranMgr.commitTran();
            result.put("msg", "撤回成功");
        } else {
            tranMgr.rollbackTran();
            result.put("msg", "撤回失败");
        }
        result.put("flag", flag);
        return result;
    }

}
