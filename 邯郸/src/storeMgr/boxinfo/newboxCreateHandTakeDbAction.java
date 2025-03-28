package storeMgr.boxinfo;

import UserMgr.UserLoginSessionParam;
import basic.BasicDateUtil;
import basic.BasicRequestEncoding;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.RSMemoryMgr;
import rsmemory.RSMemoryMgrOperatorFunction;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.TreeMap;

public class newboxCreateHandTakeDbAction extends Action {
	static final Logger _$1 = Logger.getLogger("storeMgr.boxinfo.newboxCreateHandTakeDbAction");
	RSMemoryMgr _$2;

	public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm,
			HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
		String str1 = "GBK";
		Map localMap;
		if (BasicStringUtil.isNotNullString(
				(String) (localMap = BasicStringUtil.getParseMapString(paramHttpServletRequest.getQueryString(), "&"))
						.get("charset"))) {
			str1 = (String) localMap.get("charset");
		}

		paramHttpServletRequest.setCharacterEncoding(str1);

		HttpSession localHttpSession = paramHttpServletRequest.getSession();
		String str2 = paramHttpServletRequest.getParameter("DOC_TYPE");
		String str3 = paramHttpServletRequest.getParameter("BOX_DESC");
		String str4 = paramHttpServletRequest.getParameter("BOX_ONEEVENT");
		String str5 = paramHttpServletRequest.getParameter("rsmemoryname");

		String str6 = paramHttpServletRequest.getParameter("BOX_COUNT");

		String str7 = paramHttpServletRequest.getParameter("BOX_TYPE_RENZHENG");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(newboxCreateHandTakeDbAction.class.getName());
		stackBoxDbTranUtil localstackBoxUtil = new stackBoxDbTranUtil(dbTran);
		if (BasicStringUtil.isNotNullString(str3)) {
			str3 = BasicRequestEncoding.ISO2GBK(str3);
		}

		if (!RSMemoryMgrOperatorFunction.isVaildUserLogin(localHttpSession)) {
			return paramActionMapping.findForward("CheckLoginAction");
		}

		String str8 = null;
		String str9 = null;
		String str10 = null;
		RSMemoryMgr localRSMemoryMgr = null;

		if ((localRSMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, str5)) == null) {
			RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
			return paramActionMapping.findForward("failure");
		}

		str8 = localRSMemoryMgr.getRsmemoryOtherValue("user");
		str9 = localRSMemoryMgr.getRsmemoryOtherValue("docmanagerbranchcode");
		str10 = UserLoginSessionParam.getUserLoginSessionParamString(localHttpSession, "iduser");

		if (BasicUtil.isNullString(str2)) {
			RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档盒装文档类型为空!");
			return paramActionMapping.findForward("failure");
		}

		if (BasicUtil.isNull3String(str8, str9, str10)) {
			RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户登录并没有归档机构！");
			return paramActionMapping.findForward("failure");
		}

		if ("1".equalsIgnoreCase(str4)) {
			Object localObject = null;

			if ((localObject = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, "BRANCH_NOBOX_DOC")) == null) {
				RequestDefine.setRequestErrMsg(paramHttpServletRequest, "");
				return paramActionMapping.findForward("failure");
			}
		}
		Object localObject = BasicDateUtil.getCurrentYearString();

		for (int i = 0; i < BasicUtil.getNumber(str6); i++) {

			roomStackField localroomStackField;
			System.out.println("str6:" + str6 + "==str2" + str2);
			if ((localroomStackField = localstackBoxUtil.getBoxStackInfo(str9, str2)) != null) {
				TreeMap localTreeMap;
				(localTreeMap = new TreeMap()).put("DOC_TYPE", str2);

				localTreeMap.putAll(RequestDefine.getRequestParamMap(paramHttpServletRequest));
				localTreeMap.put("YEAR", localObject);

				localTreeMap.put("BOX_DATE", BasicUtil.getCurrentDateString());
				localTreeMap.put("BRANCH_CODE", str9);
				localTreeMap.put("DOC_COUNT", "0");

				localTreeMap.put("BOX_FLAG", "0");
				localTreeMap.put("CREATEMAN", str8);
				localTreeMap.put("ROOM_ID", localroomStackField.getRoomId());
				localTreeMap.put("STACK_ID", localroomStackField.getStackId());

				localTreeMap.put("STACK_BACK", localroomStackField.getStackBack());
				localTreeMap.put("STACK_ROW", localroomStackField.getStackRow());
				localTreeMap.put("STACK_COL", localroomStackField.getStackCol());

				if (!BasicUtil.isNullString(str3)) {
					localTreeMap.put("BOX_DESC", str3);
				}

				localTreeMap.put("BOX_FLAG", "0");

				if (!localRSMemoryMgr.addRow(localTreeMap)) {
					RequestDefine.setRequestErrMsg(paramHttpServletRequest,
							"文档盒创建失败!<br>[" + localRSMemoryMgr.getMessage() + "]");
					return paramActionMapping.findForward("failure");
				}

				localHttpSession.setAttribute("sessionboxtype", str2);

				localHttpSession.setAttribute("sessionBOX_TYPE_RENZHENG", str7);
				String str11;
				if (BasicUtil.isNullString(str11 = localRSMemoryMgr.getRsmemoryOtherValue("queryincludefile")))
					continue;
				paramHttpServletRequest.setAttribute("RequestQueryIncludeFile", str11);
			} else {
				RequestDefine.setRequestErrMsg(paramHttpServletRequest,
						"文档盒创建失败!获取档案架位置失败！");
				return paramActionMapping.findForward("failure");
			}
		}
		RequestDefine.setRequestShowMsg(paramHttpServletRequest, "成功创建文档盒!");
		return (ActionForward) paramActionMapping.findForward("success");
	}
}