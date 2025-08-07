package storeMgr;

import UserMgr.LoginUtil;
import UserMgr.OracleUserMgrProcedure;
import basic.BasicStringUtil;
import basic.BasicUtil;
import basic.basicData.BasicNameValue;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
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
import java.util.HashMap;

public class LoginAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.LoginAction");

    public static void main(String[] args) {
    }

    private boolean _$1(String paramString) {
        return DBExecuteMgr.isExistsData("SELECT NAME FROM USERS WHERE NAME='" + paramString + "'");
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest request, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession;
        String str1 = (String) (localHttpSession = request.getSession(true)).getAttribute("SIMPLE_CAPCHA_SESSION_KEY");
        systemConfigMgr.getConfigString("ssoconfig.ssohref");
        String localObject66;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String str3 = request.getParameter("j_username");
        System.out.println("j_username" + str3);
        String str4 = request.getParameter("j_password");
        String str5 = request.getParameter("j_validcode");
        str3 = AesUtil.aesDecrypt(str3);
        System.out.println("AesUtil.aesDecrypt(str3)" + str3);
        str4 = AesUtil.aesDecrypt(str4);
        str3 = BasicUtil.ISO2GBK(str3);
        System.out.println("BasicUtil.ISO2GBK(str3" + str3);
        BasicNameValue.reRefrshNameValue("BASIC_BRANCH_INFO");
        String str6 = request.getParameter("sso");
        String str7 = request.getParameter("syscode");
        _$1.info("001---进入登陆action~~~~~~~~~~~~str3:" + str3 + ";str4:" + str4 + ";str5:" + str5 + ";str6:" + str6 + ";str7:" + str7);
        if (BasicUtil.isNullString(str6) && BasicStringUtil.isNotNullString(str6 = (String) request.getAttribute("sso")))
            str3 = (String) request.getAttribute("j_username");
        String str8 = request.getRemoteHost();
        boolean bool = "true".equalsIgnoreCase(str6);
        String str9 = (String) localHttpSession.getAttribute("SessionUserCode");
        if (!RequestDefine.isOnlyFormSubmit(request)) {
            if (BasicUtil.isNullString(str9)) {
                request.setAttribute("RequestErrorMessage", "本用户登陆页面已经过期,系统将自动刷新！");
                return paramActionMapping.findForward("failure");
            }
            request.setAttribute("RequestErrorMessage", "表单数据被重复提交，本用户已经登陆！");
            return paramActionMapping.findForward("failure");
        }
        if ("true".equalsIgnoreCase(systemConfigMgr.getConfigString("haveValidCode")) && (BasicUtil.isNull2String(str1, str5) || !str5.equalsIgnoreCase(str1))) {
            RequestDefine.setRequestErrMsg(request, "用户验证码输入不正确！");
            return paramActionMapping.findForward("failure");
        }
        if (BasicUtil.isNullString(str3)) {
            RequestDefine.setRequestErrMsg(request, "用户代码不能为空！");
            return paramActionMapping.findForward("failure");
        }
        int i = 0;
        String selLastTimeSql = "select name from users where name ='" + str3 + "' and (sysdate-last_retry_time)> 0.007";
        dbTran.isExistsData(selLastTimeSql);
        if (!bool)
            i = OracleUserMgrProcedure.LoginProcedure(str3, str4, str8);
        if (dbTran.isExistsData("select is_lock from users where name ='" + str3 + "' and is_lock=1"))
            i = 2;
        System.out.println("用户名或密码不正确" + str3);
        if (!bool && i != 0) {
            if (i == 1) {
                localObject66 = "该用户并不存在!";
            } else if (i == 2) {
                localObject66 = "该用户已经锁定!请联系管理员解锁！";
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
                    localObject66 = "该用户已经锁定!请联系管理员解锁！";
                } else {
                    localObject66 = "用户名或密码不正确! ";
                }
            }
            RequestDefine.setRequestErrMsg(request, localObject66);
            eventLogMgr.errorLog("用户登录", "用户代码为:[" + str3 + "],在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + localObject66 + ")!");
            return "true".equalsIgnoreCase(str6) ? paramActionMapping.findForward("ssofailure") : paramActionMapping.findForward("failure");
        }
        if (bool && !_$1(str3)) {
            String localObject6 = "电子档案管理系统中并不存在该[" + str3 + "]用户!";
            RequestDefine.setRequestErrMsg(request, localObject6);
            eventLogMgr.errorLog("用户登录", "用户代码为:" + str3 + ",在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + localObject6 + ")!");
            return paramActionMapping.findForward("ssofailure");
        }

        // 销毁旧session并创建新session
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate(); // 销毁旧session
        }
        HttpSession newSession = request.getSession(true); // 创建新session

        // 设置session属性
        newSession.setAttribute("SessionUserCode", str3);

        (new LoginUtil()).AutoLogin(request, str3, bool);
        if ("gdda".equalsIgnoreCase(str7))
            return paramActionMapping.findForward("gdda");
        if ("zqda".equalsIgnoreCase(str7))
            return paramActionMapping.findForward("zqda");
        if ("gjda".equalsIgnoreCase(str7))
            return paramActionMapping.findForward("gjda");
        if ("cwda".equalsIgnoreCase(str7))
            return paramActionMapping.findForward("cwda");
        bool = false;
        HashMap<String, String> passwordMap = new HashMap<>();
        String errMessage = "密码强度等级过低，请您修改密码。(密码包含8~16位的大小写字母、数字、特殊字符)";
        if (CheckPasswordUtil.checkComplexPassword(str4, passwordMap))
            bool = true;
        if (bool)
            return paramActionMapping.findForward("success");
        request.setAttribute("errmsg", errMessage);
        RequestDefine.setRequestErrMsg(request, errMessage);
        return paramActionMapping.findForward("resetpwd");
    }
}
