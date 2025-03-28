package storeMgr.total;

import basic.BasicStringUtil;
import basic.BasicUtil;
import database.TempTableMgr;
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

public class doctypeTotalAction extends Action
{
    static final Logger _$1 = Logger.getLogger("storeMgr.total.doctypeTotalAction");

    private boolean _$1(String paramString1, String paramString2, String paramString3, RSMemoryMgr paramRSMemoryMgr)
    {
        boolean i = true;
        String str1 = "SELECT C.CODE2 as AJ_TYPE,COUNT(DISTINCT(A.BOX_WKBL)) as BOXCOUNT,COUNT(A.AJ_CODE) as TOTALCOUNT,SUM(A.AJ_JNXXPAGE) as JNXXPAGE,SUM(A.AJ_FILE) as FILECOUNT,CAST('" + paramString1 + "' AS VARCHAR(10) ) AS BEGIN_DATE ,  CAST('" + paramString2 + "' AS VARCHAR(10)) AS END_DATE FROM AJXX_BB C ,LOAN_MAIN_AJXX A WHERE AJ_TYPE =CODE2  ";

        String str2 = "TMP_DOCTYPE_TOL_" + paramString3;

        if (!BasicStringUtil.isNull2String(paramString1, paramString2))
        {
            paramRSMemoryMgr.setRsmemoryOtherValue("addtitlehead", "【" + paramString1 + "-" + paramString2 + "】");
            str1 = str1 + " AND A.AJ_DATE >='" + paramString1 + "' and A.AJ_DATE <='" + paramString2 + "'";
        }
        else if (!BasicStringUtil.isNullString(paramString1))
        {
            paramRSMemoryMgr.setRsmemoryOtherValue("addtitlehead", "【" + paramString1 + "-至今】");
            str1 = str1 + " AND A.AJ_DATE >='" + paramString1 + "'";
        }
        else if (!BasicStringUtil.isNullString(paramString2))
        {
            paramRSMemoryMgr.setRsmemoryOtherValue("addtitlehead", "【开始-" + paramString2 + "】");
            str1 = str1 + " AND A.AJ_DATE <='" + paramString2 + "'";
        }
        else
        {
            paramRSMemoryMgr.setRsmemoryOtherValue("addtitlehead", "【全部数据】");
        }

        str1 = str1 + " GROUP BY CODE2";

        TempTableMgr.createTempTable("TMP_DOCTYPE_TOL", paramString3, str1);

        paramRSMemoryMgr.setRsquerySQLString("SELECT AJ_TYPE,BOXCOUNT,TOTALCOUNT,JNXXPAGE,FILECOUNT,BEGIN_DATE,END_DATE FROM " + str2);
        paramRSMemoryMgr.setFindString("");
        paramRSMemoryMgr.excuteSql(null);

        return i;
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse)
            throws Exception
    {
        HttpSession localHttpSession = paramHttpServletRequest.getSession();
        paramHttpServletRequest.setCharacterEncoding("GBK");

        if (!RSMemoryMgr.isVaildUserLogin(localHttpSession)) {
            return paramActionMapping.findForward("CheckLoginAction");
        }
        String str1 = (String)localHttpSession.getAttribute("SessionUserCode");
        String str2 = paramHttpServletRequest.getParameter("rsmemoryname");
        String str3 = paramHttpServletRequest.getParameter("AJ_DATE");
        String str4 = paramHttpServletRequest.getParameter("AJ_DATE_END");

        RSMemoryMgr localRSMemoryMgr = null;

        if ((localRSMemoryMgr =
                RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, str2)) == null)
        {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
            return paramActionMapping.findForward("failure");
        }

        if (BasicUtil.isNullString(str1))
        {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "登录用户代码为空!");
            return paramActionMapping.findForward("success");
        }

        if (_$1(str3, str4, str1, localRSMemoryMgr))
        {
            localRSMemoryMgr.showMessageInfo = "部门档案信息统计成功！";
            RequestDefine.setRequestShowMsg(paramHttpServletRequest, "部门档案信息统计成功！");

            return paramActionMapping.findForward("success");
        }

        localRSMemoryMgr.showMessageInfo = "部门档案信息统计失败！";

        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "部门档案信息统计失败");
        return paramActionMapping.findForward("failure");
    }
}