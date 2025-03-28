package storeMgr;

import UserMgr.LoginUtil;
import UserMgr.OracleUserMgrProcedure;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import eventlog.eventLogMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import systemconfig.systemConfigMgr;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class LoginAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.LoginAction");

    private boolean _$1(String paramString) {
        return DBExecuteMgr.isExistsData("SELECT NAME FROM USERS WHERE NAME='" + paramString + "'");
    }
    /**
     * 检查字符串是否只包含大小写字母和数字
     *
     * @param str 要检查的字符串
     * @return 如果字符串只包含大小写字母和数字，返回 true；否则返回 false
     */
    public static boolean userNameCheck(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        // 使用正则表达式检查字符串是否只包含大小写字母和数字
        return str.matches("[a-zA-Z0-9]+");
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession localHttpSession;
        String str1 = (String)(localHttpSession = request.getSession(true)).getAttribute("SIMPLE_CAPCHA_SESSION_KEY");
        systemConfigMgr.getConfigString("ssoconfig.ssohref");
        Object localObject66 = null;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        Map<Object, Object> retMap = new HashMap<>();
        String str3 = request.getParameter("j_username");
        if (!userNameCheck(str3)){
            RequestDefine.setRequestErrMsg(request, "用户代码不能包含特殊字符！");
            request.getRequestDispatcher("login-form.jsp?errmsg=用户代码不能包含特殊字符！").forward(request, response);
            return null;
        }
        String str4 = request.getParameter("j_password");
        String str5 = request.getParameter("j_validcode");
        str3 = BasicUtil.ISO2GBK(str3);
        String str6 = request.getParameter("sso");
        String str7 = request.getParameter("syscode");
        String forcePCheckFlag = systemConfigMgr.getConfigString("forcePasswordCheck");
        String errmsg = "";
        if (BasicUtil.isNullString(str6))
            if (BasicStringUtil.isNotNullString(str6 = (String)request.getAttribute("sso")))
                str3 = (String)request.getAttribute("j_username");
        String str8 = request.getRemoteHost();
        boolean bool = false;
        if ("true".equalsIgnoreCase(str6))
            bool = true;
        String str9 = (String)localHttpSession.getAttribute("SessionUserCode");
        if (!RequestDefine.isOnlyFormSubmit(request)) {
            if (BasicUtil.isNullString(str9)) {
                request.setAttribute("RequestErrorMessage", "本用户登陆页面已经过期,系统将自动刷新！");
                request.getRequestDispatcher("login-form.jsp?errmsg=本用户登陆页面已经过期,系统将自动刷新！").forward((ServletRequest)request, (ServletResponse)response);
                return null;
            }
            request.setAttribute("RequestErrorMessage", "表单数据被重复提交，本用户已经登陆！");
            request.getRequestDispatcher("login-form.jsp?errmsg=表单数据被重复提交，本用户已经登陆！").forward((ServletRequest)request, (ServletResponse)response);
            return null;
        }
        if ("true".equalsIgnoreCase(systemConfigMgr.getConfigString("haveValidCode")))
            if (BasicUtil.isNull2String(str1, str5) || !str5.equalsIgnoreCase(str1)) {
                RequestDefine.setRequestErrMsg(request, "用户验证码输入不正确！");
                request.getRequestDispatcher("login-form.jsp?errmsg=用户验证码输入不正确！").forward((ServletRequest)request, (ServletResponse)response);
                return null;
            }
        if (BasicUtil.isNullString(str3)) {
            RequestDefine.setRequestErrMsg(request, "用户代码不能为空！");
            request.getRequestDispatcher("login-form.jsp?errmsg=用户代码不能为空！").forward((ServletRequest)request, (ServletResponse)response);
            return null;
        }
        int i = 0;
        String selLastTimeSql = "select name from users where name ='" + str3 + "' and (sysdate-last_retry_time)> 0.007";
        if (dbTran.isExistsData(selLastTimeSql))
            if (!dbTran.ExecuteUpdateOnlyoneSQL("update users set is_lock='0',retry_time =0 where name ='" + str3 + "'"))
                _$1.info("解锁用户操作，失败了！");
        if (!bool) {
            i = OracleUserMgrProcedure.LoginProcedure(str3, str4, str8);
            System.out.println("执行结果----" + i);
        }
        if (dbTran.isExistsData("select is_lock from users where name ='" + str3 + "' and is_lock=1"))
            i = 2;
        if (bool || i == 0) {
            if (bool && !_$1(str3)) {
                Object localObject6 = null;
                localObject6 = "电子档案管理系统中并不存在该[" + str3 + "]用户!";
                RequestDefine.setRequestErrMsg(request, (String)localObject6);
                eventLogMgr.errorLog("用户登录", "用户代码为:" + str3 + ",在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String)localObject6 + ")!");
                return paramActionMapping.findForward("ssofailure");
            }
            (new LoginUtil()).AutoLogin(request, str3, bool);
            if ("gdda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gdda");
            if ("zqda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("zqda");
            if ("gjda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("gjda");
            if ("cwda".equalsIgnoreCase(str7))
                return paramActionMapping.findForward("cwda");
            if ("true".equalsIgnoreCase(forcePCheckFlag)) {
                bool = false;
                errmsg = "密码强度等级过低，请您修改密码。(密码包含8~16位的字母、数字、_等特殊字符)";
                if (CheckPasswordUtil.checkPassword(str4))
                    if (CheckPasswordUtil.checkPasswordLength(str4, "8", "16"))
                        if (CheckPasswordUtil.chekcPasswordTime(str3, str4, dbTran)) {
                            bool = true;
                        } else {
                            errmsg = "密码超期或从未修改，请您修改密码。(密码包含8~16位的字母、数字、_等特殊字符)";
                            System.out.println("---密码超期或从未修改！");
                        }
                if (bool)
                    return paramActionMapping.findForward("success");
                request.setAttribute("errmsg", errmsg);
                RequestDefine.setRequestErrMsg(request, errmsg);
                return paramActionMapping.findForward("resetpwd");
            }
            return paramActionMapping.findForward("success");
        }
        if (i == 1) {
            localObject66 = "该用户并不存在!";
        } else if (i == 2) {
            localObject66 = "该用户已经锁定!";
            CheckPasswordUtil.markLockData(str3, dbTran);
        } else if (i == 3) {
            localObject66 = "该用户已过期!";
        } else if (i == 4) {
            CheckPasswordUtil.markLockData(str3, dbTran);
            localObject66 = "该用户密码输入不正确!";
        } else if (i == 5) {
            localObject66 = "该用户已注销!";
        } else {
            CheckPasswordUtil.markLockData(str3, dbTran);
            if (dbTran.isExistsData("select is_lock from users where name ='" + str3 + "' and is_lock=1")) {
                localObject66 = "用户名或密码不正确! 该用户已被锁定！10分钟后自动解锁！";
            } else {
                localObject66 = "用户名或密码不正确! ";
            }
        }
        RequestDefine.setRequestErrMsg(request, (String)localObject66);
        eventLogMgr.errorLog("用户登录", "用户代码为:[" + str3 + "],在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String)localObject66 + ")!");
        if ("true".equalsIgnoreCase(str6))
            return paramActionMapping.findForward("ssofailure");
        request.getRequestDispatcher("login-form.jsp?errmsg=" + localObject66).forward((ServletRequest)request, (ServletResponse)response);
        return null;
    }

    private void setReturnJson(HttpServletResponse response, Map datamap) {
        try {
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");
            PrintWriter pw = response.getWriter();
            JSONObject jo = new JSONObject();
            jo.putAll(datamap);
            pw.write(jo.toString());
            pw.flush();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("未知异常001！");
        }
    }
}
