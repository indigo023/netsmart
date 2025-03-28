package storeMgr.destoryinfo;

import UserMgr.OracleUserSessionMgrProcedure;
import UserMgr.UserLoginSessionParam;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.RSMemoryMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Map;

public class destoryDeleteSubmitAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.destoryinfo.destoryDeleteSubmitAction");

    private boolean _$1(String paramString1, String paramString2, String paramString3) {
        DBExecuteTranMgr localDBExecuteTranMgr = new DBExecuteTranMgr("storeMgr.destoryinfo.destoryDeleteSubmitAction");
        int i = 1;
        boolean bool = true;
        String str1 = null;
        String str2 = null;
        try {
            destoryAjxxUtil localdestoryAjxxUtil = new destoryAjxxUtil();
            str1 = "SELECT AJ_CODE FROM DOC_DESTORY_DESC WHERE DESTORY_ID ='" + paramString1 + "'";
            Map<?, String> localMap1 = null;
            Map localMap2;
            if ((localMap2 = localDBExecuteTranMgr.ExecuteSelectSQL(str1, 0, -1)) != null) {
                System.out.println("dataMap:" + localMap2);
                for (int j = 1; j < localMap2.size(); j++) {
                    str2 = (localMap1 = (Map<?, String>)localMap2.get(String.valueOf(j))).get("AJ_CODE");
                    if (bool = localdestoryAjxxUtil.destoryAjxxCode(str2, paramString3, false)) {
                        str1 = "UPDATE DOC_DESTORY_DESC SET DESTORY_FLAG=40 WHERE DESTORY_ID ='" + paramString1 + "' and AJ_CODE='" + str2 + "'";
                        localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                    }
                    i = (i == 0 || !bool) ? 0 : 1;
                }
            } else {
                i = 0;
            }
            if (i != 0) {
                str1 = "UPDATE DOC_DESTORY_WKBL SET OPER_FLAG=40 WHERE ID ='" + paramString1 + "'";
                localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
                String str3 = databaseIDMgr.getSequence((DBExecuteTranInterface)localDBExecuteTranMgr, "S_AUDIT_DOCDESTORY_LOG");
                str1 = "INSERT INTO AUDIT_DOCDESTORY_LOG(ID,DESTORY_ID,AUDIT_DESC,AUDIT_MAN)VALUES(" + str3 + ",'" + paramString1 + "','销毁单成功完成销毁删除!','" + paramString3 + "')";
                localDBExecuteTranMgr.ExecuteUpdateSQL(str1);
            }
        } catch (Exception localException) {
            i = 0;
            localException.printStackTrace();
        }
        boolean bRet = (i > 0);
        return bRet;
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession = paramHttpServletRequest.getSession();
        paramHttpServletRequest.setCharacterEncoding("GBK");
        if (!RSMemoryMgr.isVaildUserLogin(localHttpSession))
            return paramActionMapping.findForward("CheckLoginAction");
        String str1 = (String)localHttpSession.getAttribute("SessionUserCode");
        Object localObject = null;
        String str2 = paramHttpServletRequest.getParameter("WKBL_ID");
        String str3 = paramHttpServletRequest.getParameter("rownumber");
        String str5 = paramHttpServletRequest.getParameter("OPER_FLAG");
        if (!"30".equals(str5)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "销毁单单据状态不正确!");
            return paramActionMapping.findForward("success");
        }
        if (BasicUtil.isNullString(str1)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "登录用户代码为空!");
            return paramActionMapping.findForward("success");
        }
        if (!BasicStringUtil.isNotNullString(str2, str3)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你输入的销毁单信息不能为空!");
            return paramActionMapping.findForward("failure");
        }
        if (!OracleUserSessionMgrProcedure.UserHaveRightProcedure(localHttpSession, "MENU.TAB8.GROUP2.MENU1")) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "当前用户没有销毁清除操作权限！");
            return paramActionMapping.findForward("failure");
        }
        RSMemoryMgr localRSMemoryMgr = null;
        localRSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, "DOC_DESTORY_WKBL");
        String str4;
        if (BasicUtil.isNullString(str4 = UserLoginSessionParam.getUserLoginSessionParamString(localHttpSession, "docmanagerbranchcode"))) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户登录信息中并不存在机构网点代码设置!");
            return paramActionMapping.findForward("success");
        }
        if (localRSMemoryMgr == null) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
            return paramActionMapping.findForward("failure");
        }
        if (_$1(str2, str4, str1)) {
            localRSMemoryMgr.showMessageInfo = "销毁单成功销毁删除！";
            RequestDefine.setRequestShowMsg(paramHttpServletRequest, "销毁单成功销毁删除！");
            localRSMemoryMgr.setRowField(str3, "OPER_FLAG", "40");
            return paramActionMapping.findForward("success");
        }
        localRSMemoryMgr.showMessageInfo = "提交销毁单信息销毁删除失败！";
        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "提交销毁单信息销毁删除失败！");
        return paramActionMapping.findForward("failure");
    }
}
