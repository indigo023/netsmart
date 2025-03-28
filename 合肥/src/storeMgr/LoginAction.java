package storeMgr;

import UserMgr.LoginUtil;
import UserMgr.OracleUserMgrProcedure;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteMgr;
import eventlog.eventLogMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.LoginAction");

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession httpSession;
        String str1 = (String)(httpSession = paramHttpServletRequest.getSession(true)).getAttribute("SIMPLE_CAPCHA_SESSION_KEY");
        String str2 = systemConfigMgr.getConfigString("ssoconfig.ssohref");
        String str3 = paramHttpServletRequest.getParameter("j_username");
        System.out.println(str3);
        String str4 = paramHttpServletRequest.getParameter("j_password");
        System.out.println(str4);

        String str5 = paramHttpServletRequest.getParameter("j_validcode");
        str3 = BasicUtil.ISO2GBK(str3);
        String str6 = paramHttpServletRequest.getParameter("sso");
        String str7 = paramHttpServletRequest.getParameter("syscode");
        if (BasicUtil.isNullString(str6))
            if (BasicStringUtil.isNotNullString(str6 = (String)paramHttpServletRequest.getAttribute("sso")))
                str3 = (String)paramHttpServletRequest.getAttribute("j_username");
        String str8 = paramHttpServletRequest.getRemoteHost();
        boolean bool = false;
        if ("true".equalsIgnoreCase(str6))
            bool = true;
        Object object1 = null;
        Object object2 = null;
        Object object3 = null;
        Object object4 = null;
        Object object5 = null;
        String str9 = (String)httpSession.getAttribute("SessionUserCode");
        if (!RequestDefine.isOnlyFormSubmit(paramHttpServletRequest)) {
            if (BasicUtil.isNullString(str9)) {
                paramHttpServletRequest.setAttribute("RequestErrorMessage", "本用户登陆页面已经过期,系统将自动刷新！");
                return paramActionMapping.findForward("failure");
            }
            paramHttpServletRequest.setAttribute("RequestErrorMessage", "表单数据被重复提交，本用户已经登陆！");
            return paramActionMapping.findForward("failure");
        }
        if ("true".equalsIgnoreCase(systemConfigMgr.getConfigString("haveValidCode")))
            if (BasicUtil.isNull2String(str1, str5) || !str5.equalsIgnoreCase(str1)) {
                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户验证码输入不正确！");
                return paramActionMapping.findForward("failure");
            }
        if (BasicUtil.isNullString(str3)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码不能为空！");
            return paramActionMapping.findForward("failure");
        }
        int i = 0;
        if (!bool)
            i = OracleUserMgrProcedure.LoginProcedure(str3, str4, str8);
        if (bool || i == 0) {
            if (bool && !_$1(str3)) {
                String str = null;
                str = "电子档案管理系统中并不存在该[" + str3 + "]用户!";
                RequestDefine.setRequestErrMsg(paramHttpServletRequest, str);
                eventLogMgr.errorLog("用户登录", "用户代码为:" + str3 + ",在机器地址为:" + paramHttpServletRequest.getRemoteAddr() + ",登录失败(" + str + ")!");
                return paramActionMapping.findForward("ssofailure");
            }
            LoginUtil loginUtil;
            (loginUtil = new LoginUtil()).AutoLogin(paramHttpServletRequest, str3, bool);
            if ("gdda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gdda");
            if ("zqda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("zqda");
            if ("gjda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gjda");
            if ("cwda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("cwda");
            return paramActionMapping.findForward("success");
        }
        String str10 = null;
        if (i == 1) {
            str10 = "该用户并不存在!";
        } else if (i == 2) {
            str10 = "该用户已经锁定!";
        } else if (i == 3) {
            str10 = "该用户已过期!";
        } else if (i == 4) {
            str10 = "该用户密码输入不正确!";
        } else if (i == 5) {
            str10 = "该用户已注销!";
        } else {
            str10 = "用户名和密码输入不正确!";
        }
        str10 = "用户名或密码不正确!";
        RequestDefine.setRequestErrMsg(paramHttpServletRequest, str10);
        eventLogMgr.errorLog("用户登录", "用户代码为:[" + str3 + "],在机器地址为:" + paramHttpServletRequest.getRemoteAddr() + ",登录失败(" + str10 + ")!");
        if ("true".equalsIgnoreCase(str6))
            return paramActionMapping.findForward("ssofailure");
        return paramActionMapping.findForward("failure");
    }

    private boolean _$1(String paramString) {
        String str;
        return DBExecuteMgr.isExistsData(str = "SELECT NAME FROM USERS WHERE NAME='" + paramString + "'");
    }

    private String _$2(String paramString) {
        String str;
        return DBExecuteMgr.getSelectSQLFieldValue(str = "SELECT ID FROM USERS WHERE NAME='" + paramString + "'", "ID");
    }
}
