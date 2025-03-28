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

    private boolean _$1(String paramString) {
        return DBExecuteMgr.isExistsData("SELECT NAME FROM USERS WHERE NAME='" + paramString + "'");
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest request, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession;
        String str1 = (String) (localHttpSession = request.getSession(true)).getAttribute("SIMPLE_CAPCHA_SESSION_KEY");
        systemConfigMgr.getConfigString("ssoconfig.ssohref");
        String str3 = request.getParameter("j_username");
        String str4 = request.getParameter("j_password");
        String str5 = request.getParameter("j_validcode");
        str3 = BasicUtil.ISO2GBK(str3);
        String str6 = request.getParameter("sso");
        String str7 = request.getParameter("syscode");
        if (BasicUtil.isNullString(str6))
            if (BasicStringUtil.isNotNullString(str6 = (String) request.getAttribute("sso")))
                str3 = (String) request.getAttribute("j_username");
        String str8 = request.getRemoteHost();
        boolean bool = false;
        if ("true".equalsIgnoreCase(str6))
            bool = true;
        String str9 = (String) localHttpSession.getAttribute("SessionUserCode");
        if (!RequestDefine.isOnlyFormSubmit(request)) {
            if (BasicUtil.isNullString(str9)) {
                request.setAttribute("RequestErrorMessage", "本用户登陆页面已经过期,系统将自动刷新！");
                return paramActionMapping.findForward("failure");
            }
            request.setAttribute("RequestErrorMessage", "表单数据被重复提交，本用户已经登陆！");
            return paramActionMapping.findForward("failure");
        }
        if ("true".equalsIgnoreCase(systemConfigMgr.getConfigString("haveValidCode")))
            if (BasicUtil.isNull2String(str1, str5) || !str5.equalsIgnoreCase(str1)) {
                RequestDefine.setRequestErrMsg(request, "用户验证码输入不正确！");
                return paramActionMapping.findForward("failure");
            }
        if (BasicUtil.isNullString(str3)) {
            RequestDefine.setRequestErrMsg(request, "用户代码不能为空！");
            return paramActionMapping.findForward("failure");
        }
        int i = 0;
        System.out.println("1111111111111111111111111");
        System.out.println(bool);
        if (!bool)
            i = OracleUserMgrProcedure.LoginProcedure(str3, str4, str8);
        System.out.println(i);
        if (bool || i == 0) {
            if (bool && !_$1(str3)) {
                Object object = null;
                object = "电子档案管理系统中并不存在该[" + str3 + "]用户!";
                RequestDefine.setRequestErrMsg(request, (String) object);
                eventLogMgr.errorLog("用户登录", "用户代码为:" + str3 + ",在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String) object + ")!");
                return paramActionMapping.findForward("ssofailure");
            }
            System.out.println(str4);
            if (CheckPasswordUtil.checkPasswordLength(str4, "8", "12")) {
                if (CheckPasswordUtil.isSpecialChar(str4)) {
                    if (CheckPasswordUtil.HasDigit(str4)) {
                        bool = true;
                    } else {
                        bool = false;
                    }
                } else {
                    bool = false;
                }
            } else {
                bool = false;
            }
            if (!bool) {
                request.setAttribute("errmsg", "密码强度等级过低，请您修改密码。(密码格式：8-12位大小写字符+数字+特殊字符)");
                RequestDefine.setRequestErrMsg(request, "密码强度等级过低，请您修改密码。(密码格式：大写字符+数字+特殊字符)");
                return paramActionMapping.findForward("resetpwd");
            }
            if ("gdda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gdda");
            if ("zqda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("zqda");
            if ("gjda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gjda");
            if ("cwda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("cwda");
            (new LoginUtil()).AutoLogin(request, str3, bool);
            return paramActionMapping.findForward("success");
        }
        Object localObject6 = null;
        if (i == 1) {
            localObject6 = "该用户并不存在!";
        } else if (i == 2) {
            localObject6 = "该用户已经锁定!";
        } else if (i == 3) {
            localObject6 = "该用户已过期!";
        } else if (i == 4) {
            localObject6 = "该用户密码输入不正确!";
        } else if (i == 5) {
            localObject6 = "该用户已注销!";
        } else {
            localObject6 = "用户名和密码输入不正确!";
        }
        localObject6 = "用户名或密码不正确!";
        RequestDefine.setRequestErrMsg(request, (String) localObject6);
        eventLogMgr.errorLog("用户登录", "用户代码为:[" + str3 + "],在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String) localObject6 + ")!");
        if ("true".equalsIgnoreCase(str6))
            return paramActionMapping.findForward("ssofailure");
        return paramActionMapping.findForward("failure");
    }
}
