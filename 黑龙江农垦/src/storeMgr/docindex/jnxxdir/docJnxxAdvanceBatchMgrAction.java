package storeMgr.docindex.jnxxdir;

import basic.BasicDateUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.RSMemoryMgr;
import storeMgr.LoanMainAjxxName;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class docJnxxAdvanceBatchMgrAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.docindex.jnxxdir.docJnxxAdvanceBatchMgrAction");

    private String _$1(String paramString1, String paramString2) {
        String str1, str2 = DBExecuteMgr.getFirstSQLFieldValue(str1 = "SELECT BUSINESS_ID FROM BASIC_DOC_BUSINESS T WHERE T.BUSINESS_CODE='" + paramString1 + "'");
        return DBExecuteMgr.getFirstSQLFieldValue(str1 = "SELECT T.PROCESS_ID FROM BASIC_DOC_BUSINESS_PROCESS T WHERE T.BUSINESS_ID=" + str2 + " AND PROCESS_CODE='" + paramString2 + "'");
    }

    private String _$1(String paramString1, String paramString2, String paramString3) {
        String str = null;
        str = "UPDATE DOC_" + paramString2 + "_DOC SET DOC_FLAG=1,BOX_ID='" + paramString1 + "' ";
        return str = String.valueOf(str) + " WHERE DOC_ID = '" + paramString3 + "'";
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession = paramHttpServletRequest.getSession();
        paramHttpServletRequest.setCharacterEncoding("GBK");
        if (!RSMemoryMgr.isVaildUserLogin(localHttpSession))
            return paramActionMapping.findForward("CheckLoginAction");
        Object localObject1 = null;
        String str1 = paramHttpServletRequest.getParameter("DOC_CODE");
        String str2 = null;
        String str3 = paramHttpServletRequest.getParameter("BUSINESS_CODE");
        String str4 = paramHttpServletRequest.getParameter("FLOW_CODE");
        String str5 = paramHttpServletRequest.getParameter("backrsmemoryname");
        String str6 = null;
        String str7 = null;
        String str8 = null;
        String str9 = null;
        if (BasicUtil.isNull2String(str1, str5)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "你提交的文档类型代码为空！");
            return paramActionMapping.findForward("success");
        }
        String aj_branch_new = null;
        Map localMap1;
        if ((localMap1 =
                DBExecuteMgr.getSelectSQLFieldMap(str9 = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + str1 + "'")) != null) {
            str6 = (String)localMap1.get("AJ_TYPE");
            str8 = (String)localMap1.get("AJ_NAME");
            str2 = (String)localMap1.get("VER_STRING");
            aj_branch_new = (String)localMap1.get("AJ_BRANCH");
            str7 = DBExecuteMgr.getFirstSQLFieldValue("select NAME from BASIC_DOC_INFO WHERE CODE='" + str6 + "'");
        }
        RSMemoryMgr localRSMemoryMgr1 = null;
        if ((localRSMemoryMgr1 =
                RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, String.valueOf(LoanMainAjxxName.getLoanMainAjxxNameTrim()) + "_BATCH")) == null) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
            return paramActionMapping.findForward("failure");
        }
        RSMemoryMgr localRSMemoryMgr2 = null;
        if ((localRSMemoryMgr2 =
                RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, str5)) == null) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
            return paramActionMapping.findForward("failure");
        }
        if (BasicStringUtil.isNullString(str6, str8)) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "本档案案卷类型或案卷名称为空!");
            return paramActionMapping.findForward("failure");
        }
        Object localObject2 = null;
        if (BasicStringUtil.isNotNullString(str3, str4)) {
            localObject2 = _$1(str3, str4);
            localRSMemoryMgr1.setFindString(" ID in (SELECT T.AJXXNAME_ID FROM BASIC_DOC_PROCESS_AJXXNAME T WHERE T.READONLY_FLAG=0 and T.PROCESS_ID = " + (String)localObject2 + ") and IS_AJXX_NAME=1 and DEL_FLAG=0  ");
        } else {
            localRSMemoryMgr1.setFindString("AJ_TYPE = '" + str6 + "' and IS_AJXX_NAME=1 and DEL_FLAG=0");
        }
        localRSMemoryMgr1.setOrderField("ITEM_ORDER,ID");
        localRSMemoryMgr1.getRefreshPage();
        Map localMap2 = null;
        TreeMap<Object, Object> localTreeMap = null;
        Map localMap3 = localRSMemoryMgr2.getBatchQueryResultMap();
        Map localMap4 = localRSMemoryMgr1.getBatchQueryResultMap();
        int maxItemOrder = 0;
        for (int i = 1; i < localMap4.size(); i++) {
            int maxItem = Integer.valueOf((String)((Map)localMap4.get(String.valueOf(i))).get("ITEM_ORDER")).intValue();
            maxItemOrder = (maxItemOrder < maxItem) ? maxItem : maxItemOrder;
        }
        System.out.println("最大的Item_order：" + maxItemOrder);
        Set<Integer> set = localMap4.keySet();
        Object[] obj = set.toArray();
        int maxKey = Integer.parseInt((String)obj[0]);
        int j = 0;
        byte b;
        int k;
        Object[] arrayOfObject1;
        for (k = (arrayOfObject1 = obj).length, b = 0; b < k; ) {
            Object object = arrayOfObject1[b];
            j = Integer.parseInt((String)object);
            maxKey = (maxKey > j) ? maxKey : j;
            b++;
        }
        System.out.println("localMap4最大的key值为：" + maxKey);
        String room_aj_code = paramHttpServletRequest.getParameter("ROOM_AJ_CODE");
        System.out.println("********************************************:" + room_aj_code);
        String room_sql = "SELECT 1 AS IS_AJXX_NAME,JNXX_TITLE AS NAME,'房屋基本信息' AS AJ_DESC,AJ_TYPE,JNXX_NO AS ID,0 AS IS_NEED,0 AS DEL_FLAG,1 AS ITEM_ORDER,0 AS IS_SHARE,0 AS DEFAULT_NUMBER,JNXX_PAGES,JNXX_NO,AJ_YEAR,JNXX_DATE,JNXX_TITLE,JNXX_PAPER,JNXX_PAGES,JNXX_PAGESNO,FILE_NUM,DOC_SIZE FROM  WHERE AJ_CODE ='" + room_aj_code + "'";
        Map roomJnxxMap = DBExecuteMgr.ExecuteSelectAllSQL(room_sql);
        System.out.println("-------------------------------------------:" + roomJnxxMap);
        Map insertMap = null;
        for (int m = 1; m < roomJnxxMap.size(); m++) {
            ((Map<String, String>)roomJnxxMap.get(String.valueOf(m))).put("ITEM_ORDER", String.valueOf(maxItemOrder + m));
            localMap4.put(String.valueOf(maxKey + m), roomJnxxMap.get(String.valueOf(m)));
        }
        System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&:" + localMap4);
        String str10 = null;
        if (localMap4 != null) {
            for (int n = 1; n < localMap4.size(); n++) {
                str10 = null;
                localObject2 = localMap4.get(String.valueOf(n));
                localTreeMap = new TreeMap<Object, Object>();
                if ("0".equals(str2)) {
                    localTreeMap.put("JNXX_NO", ((Map)localObject2).get("ITEM_ORDER"));
                } else {
                    localTreeMap.put("JNXX_NO", ((Map)localObject2).get("ID"));
                }
                System.out.println("33333333333333333333333:localTreeMap:::" + localTreeMap);
                localMap2 = localRSMemoryMgr2.getFindWithName(localTreeMap);
                if (localMap2 != null) {
                    System.out.println("4444444444444444444444444:localMap2:::" + localMap2);
                    str10 = (String)localMap2.get("JNXX_PAGES");
                } else if (localRSMemoryMgr2.getTotalCount() < 1) {
                    if (!"0".equalsIgnoreCase((String)((Map)localObject2).get("IS_NEED")))
                        str10 = (String)((Map)localObject2).get("DEFAULT_NUMBER");
                }
                if (BasicNumberUtil.isNumberString(str10)) {
                    ((Map<String, String>)localObject2).put("JNXX_PAGES", str10);
                } else {
                    ((Map<String, String>)localObject2).put("JNXX_PAGES", "0");
                }
            }
        } else {
            String str11 = paramHttpServletRequest.getParameter("rsmemoryname");
            RSMemoryMgr localRSMemoryMgr3;
            if ((localRSMemoryMgr3 =
                    RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, str11))
                    .getTotalCount() > 0)
                if ("0".equals(str2)) {
                    ActionForward localActionForward;
                    if ((localActionForward =
                            paramActionMapping.findForward("old-custom")) != null) {
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_CODE", str1);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_DATE", BasicDateUtil.getCurrentDateString());
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_ONEEVENT", "0");
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_NAME", str8);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPE", str6);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPENAME", str7);
                        RSMemoryMgr.selectRSMemoryMgrCurrentRowFocus(paramHttpServletRequest);
                        return localActionForward;
                    }
                } else {
                    ActionForward localActionForward;
                    if ((localActionForward =
                            paramActionMapping.findForward("custom")) != null) {
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_CODE", str1);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_DATE", BasicDateUtil.getCurrentDateString());
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_ONEEVENT", "0");
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_NAME", str8);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPE", str6);
                        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPENAME", str7);
                        RSMemoryMgr.selectRSMemoryMgrCurrentRowFocus(paramHttpServletRequest);
                        return localActionForward;
                    }
                }
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "本档案没有定义目录信息!");
            return paramActionMapping.findForward("failure");
        }
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_CODE", str1);
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_DATE", BasicDateUtil.getCurrentDateString());
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_ONEEVENT", "0");
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_NAME", str8);
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPE", str6);
        localRSMemoryMgr1.setRsmemoryOtherValue("UP_AJ_TYPENAME", str7);
        RSMemoryMgr.selectRSMemoryMgrCurrentRowFocus(paramHttpServletRequest);
        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档盒封装失败！");
        if ("0".equals(str2))
            return paramActionMapping.findForward("old");
        return paramActionMapping.findForward("success");
    }
}
