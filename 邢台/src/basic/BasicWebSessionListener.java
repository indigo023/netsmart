package basic;

import UserMgr.OracleUserMgrProcedure;
import UserMgr.UserLoginSessionGroupRight;
import UserMgr.UserLoginSessionParam;
import UserMgr.UserLoginSessionRight;
import database.DBExecuteMgr;
import httpvardefine.ApplicationDefine;
import httpvardefine.SessionDefine;
import netsmart.controller.WebSocket;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgrOperatorFunction;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

public class BasicWebSessionListener implements HttpSessionListener {
    static final Logger _$1 = Logger.getLogger("basic.BasicWebSessionListener");

    public void sessionCreated(HttpSessionEvent paramHttpSessionEvent) {
        HttpSession httpSession = paramHttpSessionEvent.getSession();
        _$1.info("sessionCreated!");
    }

    public void sessionDestroyed(HttpSessionEvent paramHttpSessionEvent) {
        HttpSession httpSession = paramHttpSessionEvent.getSession();
        String str = String.valueOf(httpSession.getAttribute("SessionUserCode"));
        System.out.println("str:" + str);
        String userId = DBExecuteMgr.getFirstSQLFieldValue("select id from users where name='" + str + "'");
        System.out.println("userId:" + userId);
        WebSocket webSocket = WebSocket.clients.get(str);
        System.out.println("webSocket:" + webSocket);

        webSocket.session.getAsyncRemote().sendText("id为" + userId + ",用户名:" + str + "已退出登录");
        //webSocket.onMessage("id为"+userId+",用户名:"+str+"已退出登录");

        if ((httpSession = paramHttpSessionEvent.getSession()) != null)
            logout(httpSession);
        _$1.info("sessionDestroyed!");
    }

    public void logout(HttpSession paramHttpSession) {
        String str = null;
        Object object = null;
        int i = 0;
        try {
            if (BasicStringUtil.isNotNullString(str = (String) paramHttpSession.getAttribute("SessionUserCode")))
                i = OracleUserMgrProcedure.LogoutProcedure(str);
            if (i != 0)
                _$1.error(String.valueOf(str) + " Logout error!");
            synchronized (ApplicationDefine.ApplicationSessionInfoMap) {
                ApplicationDefine.ApplicationSessionInfoMap.remove(paramHttpSession.getId());
            }
            paramHttpSession.removeAttribute("SessionUserCode");
            RSMemoryMgrOperatorFunction.removeRSMemoryMgrfromSession(paramHttpSession);
            UserLoginSessionRight.removeUserRight(paramHttpSession);
            UserLoginSessionGroupRight.removeUserGroupRight(paramHttpSession);
            UserLoginSessionParam.removeUserLoginSessionParamMap(paramHttpSession);
            SessionDefine.ClearSessionAttr(paramHttpSession);
            _$1.info("sessionDestroyed DestoryedTime:" + BasicDateUtil.getCurrentDateTimeString() + ",UserCode:" + str + "超时,被系统强行退出!");
            return;
        } catch (Throwable throwable) {
            return;
        }
    }
}
