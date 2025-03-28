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
    static final Logger logger = Logger.getLogger("storeMgr.LoginAction");

    private boolean _$1(String paramString) {
        return DBExecuteMgr.isExistsData("SELECT NAME FROM USERS WHERE NAME='" + paramString + "'");
    }

    public ActionForward execute(ActionMapping actionMapping, ActionForm actionForm, HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession localHttpSession;
        logger.info("---进入登录");
        String str1 = (String)(localHttpSession = request.getSession(true)).getAttribute("SIMPLE_CAPCHA_SESSION_KEY");
        String str3 = request.getParameter("j_username");
        String str4 = request.getParameter("j_password");
        String str5 = request.getParameter("j_validcode");
        logger.info("---str3"+str3);
        logger.info("---str4"+str4);
        logger.info("---str5"+str5);

        str3 = AesUtil.aesDecrypt(str3);
        str4 = AesUtil.aesDecrypt(str4);
        str3 = BasicUtil.ISO2GBK(str3);

        logger.info("---str3---"+str3);
        logger.info("---str4---"+str4);
        logger.info("---str5----"+str5);

        String str6 = null;
        try {
            str6 = request.getParameter("sso");
            String str7 = request.getParameter("syscode");
            if (BasicUtil.isNullString(str6))
                if (BasicStringUtil.isNotNullString(str6 = (String)request.getAttribute("sso")))
                    str3 = (String)request.getAttribute("j_username");
            String str8 = request.getRemoteHost();
            boolean bool = false;
            if ("true".equalsIgnoreCase(str6))
                bool = true;
            Object localObject6 = null;
            String str9 = (String)localHttpSession.getAttribute("SessionUserCode");
            if (!RequestDefine.isOnlyFormSubmit(request)) {
                if (BasicUtil.isNullString(str9)) {
                    request.setAttribute("RequestErrorMessage", "本用户登陆页面已经过期,系统将自动刷新！");
                    return actionMapping.findForward("failure");
                }
                request.setAttribute("RequestErrorMessage", "表单数据被重复提交，本用户已经登陆！");
                return actionMapping.findForward("failure");
            }
            if ("true".equalsIgnoreCase(systemConfigMgr.getConfigString("haveValidCode")))
                if (BasicUtil.isNull2String(str1, str5) || !str5.equalsIgnoreCase(str1)) {
                    RequestDefine.setRequestErrMsg(request, "用户验证码输入不正确！");
                    return actionMapping.findForward("failure");
                }
            if (BasicUtil.isNullString(str3)) {
                RequestDefine.setRequestErrMsg(request, "用户代码不能为空！");
                return actionMapping.findForward("failure");
            }
            String timeout = systemConfigMgr.getConfigString("timeout");
            if (DBExecuteMgr.isExistsData("SELECT ID FROM USERS WHERE IS_LOCK=1 AND NAME='" + str3 + "'")) {
                if (BasicStringUtil.isNullString(timeout))
                    timeout = "10";
                if (DBExecuteMgr.isExistsData("SELECT ID FROM USERS WHERE IS_LOCK=1 AND TO_CHAR(SYSDATE - " + timeout + "/24/60,'yyyy-MM-dd HH24:MI:SS') >= TO_CHAR(LOCK_TIME,'yyyy-MM-dd HH24:MI:SS') AND NAME='" + str3 + "'"))
                    DBExecuteMgr.ExecuteUpdateOnlyoneSQL("UPDATE USERS SET IS_LOCK=0,RETRY_TIME=0,LOCK_TIME=null WHERE NAME='" + str3 + "'");
            }
            int i = 0;
            if (!bool)
                i = OracleUserMgrProcedure.LoginProcedure(str3, str4, str8);
            if (bool || i == 0) {
                if (bool && !_$1(str3)) {
                    localObject6 = null;
                    localObject6 = "电子档案管理系统中并不存在该[" + str3 + "]用户!";
                    RequestDefine.setRequestErrMsg(request, (String)localObject6);
                    eventLogMgr.errorLog("用户登录", "用户代码为:" + str3 + ",在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String)localObject6 + ")!");
                    return actionMapping.findForward("ssofailure");
                }
                (new LoginUtil()).AutoLogin(request, str3, bool);
                if ("gdda".equalsIgnoreCase(str7))
                    return actionMapping.findForward("gdda");
                if ("zqda".equalsIgnoreCase(str7))
                    return actionMapping.findForward("zqda");
                if ("gjda".equalsIgnoreCase(str7))
                    return actionMapping.findForward("gjda");
                if ("cwda".equalsIgnoreCase(str7))
                    return actionMapping.findForward("cwda");
                bool = false;
                CheckPasswordUtil util = new CheckPasswordUtil();
                if (util.checkPwd(str4))
                    bool = true;
                if (bool)
                    return actionMapping.findForward("success");
                String configString = systemConfigMgr.getConfigString("complexpassword");
                request.setAttribute("errmsg", "密码强度等级过低，请您修改密码。(密码格式：" + configString + "位以上大小写字符+数字+特殊字符)");
                RequestDefine.setRequestErrMsg(request, "密码强度等级过低，请您修改密码。(密码格式：" + configString + "位以上大小写字符+数字+特殊字符，例：HBYTGJJ@110hbytgjj)");
                return actionMapping.findForward("resetpwd");
            }
            if (i == 1) {
                localObject6 = "该用户并不存在!";
            } else if (i == 2) {
                localObject6 = "该用户已经锁定，" + timeout + "分钟后自动解锁！";
            } else if (i == 3) {
                localObject6 = "该用户已过期!";
            } else if (i == 4) {
                localObject6 = "该用户密码输入不正确!";
            } else if (i == 5) {
                localObject6 = "该用户已注销!";
            } else {
                localObject6 = "用户名和密码输入不正确!";
            }
            RequestDefine.setRequestErrMsg(request, (String)localObject6);
            eventLogMgr.errorLog("用户登录", "用户代码为:[" + str3 + "],在机器地址为:" + request.getRemoteAddr() + ",登录失败(" + (String)localObject6 + ")!");
        } catch (Exception e) {
            logger.error("异常！");
            e.printStackTrace();
        }
        if ("true".equalsIgnoreCase(str6))
            return actionMapping.findForward("ssofailure");
        return actionMapping.findForward("failure");
    }
}
