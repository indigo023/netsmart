package storeMgr.doccreate;

import UserMgr.LoginUtil;
import basic.BasicEndecrypt;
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
import storeMgr.docindex.docGetDefineRSMemory;
import storeMgr.docindex.jnxxdir.ShareAjxxManager;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Iterator;
import java.util.Map;

public class docAjxxJnxxCreateAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.doccreate.docAjxxJnxxCreateAction");

    private String _$1(Map paramMap, String paramString) {
        String str = null;
        if (paramMap != null && BasicStringUtil.isNotNullString(paramString) &&
                BasicStringUtil.isNullString(str = (String) paramMap.get(paramString))) {
            str = (String) paramMap.get(paramString.toUpperCase());
            if (BasicStringUtil.isNullString(str)){
                str = (String) paramMap.get(paramString.toLowerCase());
            }
        }

        return str;
    }

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession = paramHttpServletRequest.getSession();
        int i = 0;
        boolean bool = BasicUtil.getBoolean(systemConfigMgr.getConfigString("docAjxxJnxxCreateActionDebug"));
        String str1 = paramHttpServletRequest.getQueryString();
        if (BasicStringUtil.isNotNullString(str1) &&
                str1.toUpperCase().indexOf("CHARSET=UTF-8") >= 0) {
            i = 1;
            paramHttpServletRequest.setCharacterEncoding("UTF-8");
        }

        if (i == 0)
            paramHttpServletRequest.setCharacterEncoding("GBK");
        Object localObject1 = null;
        String str2 = paramHttpServletRequest.getParameter("X");
        if (BasicStringUtil.isNotNullString(str2)) {
            if ((str2 = (str2 = BasicEndecrypt.getURLDecoderdecode(str2 = BasicEndecrypt.getFromStringBASE64(str2), "utf-8")).replaceAll(" ", "+")).indexOf(";") >= 0) {
                localObject1 = BasicStringUtil.getParseMapString(str2, ";");
            } else if (str2.indexOf("&") >= 0) {
                localObject1 = BasicStringUtil.getParseMapString(str2, "&");
            }
            if (localObject1 != null)
                ((Map) localObject1).putAll(RequestDefine.getRequestParamMap(paramHttpServletRequest));
        } else {
            localObject1 = RequestDefine.getRequestParamMap(paramHttpServletRequest);
        }
        if (BasicStringUtil.isNotNullString(str1)) {
            String str = str1.toUpperCase();
            if (localObject1 != null && str.indexOf("CHARSET=URLENCODE") >= 0) {
                Object localObject2 = ((Map) localObject1).keySet().iterator();
                while (((Iterator) localObject2).hasNext()) {
                    Object localObject3;
                    if ((localObject3 = ((Iterator) localObject2).next()) != null) {
                        Object localObject4;
                        if ((localObject4 = ((Map) localObject1).get(localObject3)) != null &&
                                localObject3 instanceof String && localObject4 instanceof String)
                            ((Map<Object, String>) localObject1).put(localObject3, BasicEndecrypt.getURLDecoderdecode((String) localObject4, "gbk"));
                    }
                }
            }
        }
        if (localObject1 != null)
            if (((Map) localObject1).containsKey("queryString")) {
                ((Map<String, String>) localObject1).put("queryString-queryString", str1);
            } else {
                ((Map<String, String>) localObject1).put("queryString", str1);
            }
        _$1.info("getQueryString:" + str1);
        _$1.info("RequestParamMap:" + localObject1);
        if (localObject1 != null) {
            if (((Map) localObject1).containsKey("request")) {
                ((Map<String, HttpServletRequest>) localObject1).put("request-request", paramHttpServletRequest);
            } else {
                ((Map<String, HttpServletRequest>) localObject1).put("request", paramHttpServletRequest);
            }
            ((Map<String, String>) localObject1).put("user", _$1((Map) localObject1, "CZGYZH"));
            ((Map<String, String>) localObject1).put("AJ_NAME", _$1((Map) localObject1, "AJTM"));
            ((Map<String, String>) localObject1).put("AJ_DATE", _$1((Map) localObject1, "YWRQ"));
            ((Map<String, String>) localObject1).put("FIELD01", _$1((Map) localObject1, "YWLSH"));
            ((Map<String, String>) localObject1).put("AJ_BRANCH", _$1((Map) localObject1, "YWCSJGDM"));
            ((Map<String, String>) localObject1).put("AJ_SCANBRANCH", _$1((Map) localObject1, "YWBLJGDM"));
            ((Map<String, String>) localObject1).put("SFSC", _$1((Map) localObject1, "SFSC"));

            _$1.info("docCreateAdditionExec paramMap-----------:" + localObject1);
            if (docAjxxAdditionUtil.docCreateAdditionExec((Map) localObject1)) {
                _$1.info("docCreateAdditionExec paramMap:" + localObject1);
                String str = _$1((Map) localObject1, "CZGYZH");
                String SFSC = _$1((Map) localObject1, "SFSC");

                Object localObject2 = _$1((Map) localObject1, "JKLX");
                Object localObject3 = _$1((Map) localObject1, "YWLXDM");
                if (BasicStringUtil.isNotNullString(str, (String) localObject2, (String) localObject3)) {
                    Object localObject4;
                    if (((LoginUtil) (localObject4 = new LoginUtil())).AutoLogin(paramHttpServletRequest, str, true)) {
                        docAjxxJnxxCreateUtil localdocAjxxJnxxCreateUtil;
                        (localdocAjxxJnxxCreateUtil = new docAjxxJnxxCreateUtil(null)).setShowMessageFlag(true);
                        localdocAjxxJnxxCreateUtil.setRequest(paramHttpServletRequest);
                        if ("scan".equalsIgnoreCase((String) localObject2)) {
                            if (localdocAjxxJnxxCreateUtil.createDocument((String) localObject3, (Map) localObject1, null)) {
                                updateDangHao(localdocAjxxJnxxCreateUtil.getAjCode(), localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                updateAjxxPaperFlag(localdocAjxxJnxxCreateUtil.getAjCode(), localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                paramHttpServletRequest.setAttribute("ajcode", localdocAjxxJnxxCreateUtil.getAjCode());
                                paramHttpServletRequest.setAttribute("ajname", localdocAjxxJnxxCreateUtil.getAjName());
                                paramHttpServletRequest.setAttribute("ajtype", localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                paramHttpServletRequest.setAttribute("ajtypeid", localdocAjxxJnxxCreateUtil.getAjxxDocId());
                                paramHttpServletRequest.setAttribute("SFSC", SFSC);
                                Object localObject5;
                                ((ShareAjxxManager) (localObject5 = new ShareAjxxManager(null, localdocAjxxJnxxCreateUtil.getAjCode()))).mangerShareAjxx();
                                Object localObject6;
                                if ((localObject6 = localdocAjxxJnxxCreateUtil.getActionForward()) != null)
                                    return (ActionForward) localObject6;
                                return paramActionMapping.findForward("success");
                            }
                            if (localdocAjxxJnxxCreateUtil.getExecuteFlag() && localdocAjxxJnxxCreateUtil.getFindRowCount() > 1) {
                                Object localObject5;
                                if (((docGetDefineRSMemory) (localObject5 = new docGetDefineRSMemory(true))).createRsmemoryByDocID(localHttpSession, localdocAjxxJnxxCreateUtil.getAjxxDocId())) {
                                    RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                    Object localObject6;
                                    if ((localObject6 = ((docGetDefineRSMemory) localObject5).getRsMgr()) != null)
                                        ((RSMemoryMgr) localObject6).findRow(localdocAjxxJnxxCreateUtil.getFindRowMap());
                                    String str4 = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + ((docGetDefineRSMemory) localObject5).getRsMemoryName();
                                    ActionForward localActionForward1;
                                    if ((localActionForward1 = localdocAjxxJnxxCreateUtil.getActionForward()) != null)
                                        return localActionForward1;
                                    ActionForward localActionForward2;
                                    (localActionForward2 = new ActionForward()).setPath(str4);
                                    localActionForward2.setRedirect(true);
                                    return localActionForward2;
                                }
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                return paramActionMapping.findForward("failure");
                            }
                            if (!localdocAjxxJnxxCreateUtil.getExecuteFlag()) {
                                Object localObject5;
                                if ((localObject5 = localdocAjxxJnxxCreateUtil.getActionForward()) != null)
                                    return (ActionForward) localObject5;
                            }
                        } else {
                            if ("query".equalsIgnoreCase((String) localObject2)) {
                                if (localdocAjxxJnxxCreateUtil.queryDocument((String) localObject3, (Map) localObject1, null)) {
                                    paramHttpServletRequest.setAttribute("ajcode", localdocAjxxJnxxCreateUtil.getAjCode());
                                    paramHttpServletRequest.setAttribute("ajname", localdocAjxxJnxxCreateUtil.getAjName());
                                    paramHttpServletRequest.setAttribute("ajtype", localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                    paramHttpServletRequest.setAttribute("ajtypeid", localdocAjxxJnxxCreateUtil.getAjxxDocId());
                                    Object localObject5;
                                    if ((localObject5 = localdocAjxxJnxxCreateUtil.getActionForward()) != null)
                                        return (ActionForward) localObject5;
                                    return paramActionMapping.findForward("query");
                                }
                                if (localdocAjxxJnxxCreateUtil.getExecuteFlag() && localdocAjxxJnxxCreateUtil.getFindRowCount() > 1) {
                                    Object localObject5;
                                    if (((docGetDefineRSMemory) (localObject5 = new docGetDefineRSMemory(true))).createRsmemoryByDocID(localHttpSession, localdocAjxxJnxxCreateUtil.getAjxxDocId())) {
                                        RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                        Object localObject6;
                                        if ((localObject6 = ((docGetDefineRSMemory) localObject5).getRsMgr()) != null)
                                            ((RSMemoryMgr) localObject6).findRow(localdocAjxxJnxxCreateUtil.getFindRowMap());
                                        String str4 = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + ((docGetDefineRSMemory) localObject5).getRsMemoryName();
                                        ActionForward localActionForward1;
                                        if ((localActionForward1 = localdocAjxxJnxxCreateUtil.getActionForward()) != null)
                                            return localActionForward1;
                                        ActionForward localActionForward2;
                                        (localActionForward2 = new ActionForward()).setPath(str4);
                                        localActionForward2.setRedirect(true);
                                        return localActionForward2;
                                    }
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                    return paramActionMapping.findForward("failure");
                                }
                                if (!localdocAjxxJnxxCreateUtil.getExecuteFlag()) {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, String.valueOf(localdocAjxxJnxxCreateUtil.getMessage()) + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                    return paramActionMapping.findForward("failure");
                                }
                                if (bool) {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                } else {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！");
                                }
                                return paramActionMapping.findForward("failure");
                            }
                            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "JKLX=" + (String) localObject2 + ",接口类型不正确,应该为扫描(scan)或者查询(query)!");
                            return paramActionMapping.findForward("failure");
                        }
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, localdocAjxxJnxxCreateUtil.getMessage());
                    } else {
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码自动登录失败！");
                    }
                } else if (BasicStringUtil.isNullString(str)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码(CZGYZH)不能为空！");
                } else if (BasicStringUtil.isNullString((String) localObject2)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "接口模式(JKLX)不能为空！");
                } else if (BasicStringUtil.isNullString((String) localObject3)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "业务代码(YWLXDM)不能为空！");
                }
            }
        }
        String str3;
        if (BasicStringUtil.isNotNullString(str3 = RequestDefine.getRequestErrMsg(paramHttpServletRequest))) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, String.valueOf(str3) + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
        } else {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
        }
        return paramActionMapping.findForward("failure");
    }




    private void updateAjxxPaperFlag(String ajCode, String ajxxDocType) {
        String paperFlag = DBExecuteMgr.getFirstSQLFieldValue("select is_have_paper from basic_doc_info where code ='" + ajxxDocType + "' ");
        if (BasicStringUtil.isNotNullString(paperFlag))
            DBExecuteMgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx set paper_flag = '" + paperFlag + "' where aj_code = '" + ajCode + "'");
    }

    private void updateDangHao(String ajCode, String ajType) {
        if (DBExecuteMgr.isExistsData("SELECT AUTO_ARCHIVE_FLAG FROM BASIC_DOC_INFO WHERE CODE = '" + ajType + "' and  AUTO_ARCHIVE_FLAG =1")) {
            String dangHao = DBExecuteMgr.getFirstSQLFieldValue("select substr(field08,-4,4) from loan_main_ajxx where aj_code ='" + ajCode + "'");
            if (BasicStringUtil.isNotNullString(dangHao) &&
                    !DBExecuteMgr.ExecuteUpdateOnlyoneSQL("update loan_main_ajxx set dang_hao = '" + dangHao + "' where aj_code = '" + ajCode + "' "))
                System.out.println("自动归档类型档案创建时，截取field08的后四位作为档号水号失败了！");
        }
    }
}
