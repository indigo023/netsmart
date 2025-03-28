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
import storeMgr.util.AESUtils;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Iterator;
import java.util.Map;

public class docAjxxJnxxCreateAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.doccreate.docAjxxJnxxCreateAction");
    static final String AesMiwen = "[\"1234123412ABCDEF\",\"ABCDEF1234123412\"]";

    private String _$1(Map paramMap, String paramString) {
        String str = null;
        if ((paramMap != null) && (BasicStringUtil.isNotNullString(paramString)) && (BasicStringUtil.isNullString(str = (String) paramMap.get(paramString)))) {
            str = (String) paramMap.get(paramString.toLowerCase());
        }

        return str;
    }

    @Override
    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession localHttpSession = paramHttpServletRequest.getSession();

        int i = 0;
        boolean bool = BasicUtil.getBoolean(systemConfigMgr.getConfigString("docAjxxJnxxCreateActionDebug"));

        String str1 = paramHttpServletRequest.getQueryString();
        if ((BasicStringUtil.isNotNullString(str1)) && (str1.toUpperCase().indexOf("CHARSET=UTF-8") >= 0)) {
            i = 1;
            paramHttpServletRequest.setCharacterEncoding("UTF-8");
        }

        if (i == 0) {
            paramHttpServletRequest.setCharacterEncoding("GBK");
        }
        Object localObject1 = null;
        String str2 = paramHttpServletRequest.getParameter("X");
        if (BasicStringUtil.isNotNullString(str2)) {
            if ((str2 = (str2 = BasicEndecrypt.getURLDecoderdecode(str2 = BasicEndecrypt.getFromStringBASE64(str2), "utf-8")).replaceAll(" ", "+")).indexOf(";") >= 0) {
                localObject1 = BasicStringUtil.getParseMapString(str2, ";");
            } else if (str2.indexOf("&") >= 0) {
                localObject1 = BasicStringUtil.getParseMapString(str2, "&");
            }
            if (localObject1 != null) {
                ((Map) localObject1).putAll(RequestDefine.getRequestParamMap(paramHttpServletRequest));
            }
        } else {
            localObject1 = RequestDefine.getRequestParamMap(paramHttpServletRequest);
        }

        if (BasicStringUtil.isNotNullString(str1)) {
            String str3 = str1.toUpperCase();
            if ((localObject1 != null) && (str3.indexOf("CHARSET=URLENCODE") >= 0)) {
                Object localObject2 = ((Map) localObject1).keySet().iterator();
                while (((Iterator) localObject2).hasNext()) {
                    Object localObject3;
                    Object localObject4;
                    if (((localObject3 = ((Iterator) localObject2).next()) != null) && ((localObject4 = ((Map) localObject1).get(localObject3)) != null) && ((localObject3 instanceof String)) && ((localObject4 instanceof String))) {
                        ((Map) localObject1).put(localObject3, BasicEndecrypt.getURLDecoderdecode((String) localObject4, "gbk"));
                    }
                }
            }
        }

        if (localObject1 != null) {
            if (((Map) localObject1).containsKey("queryString")) {
                ((Map) localObject1).put("queryString-queryString", str1);
            } else {
                ((Map) localObject1).put("queryString", str1);
            }
        }
        _$1.info("getQueryString123:" + str1);
        _$1.info("RequestParamMap123:" + localObject1.toString());
        if (localObject1 != null) {
            if (((Map) localObject1).containsKey("request")) {
                ((Map) localObject1).put("request-request", paramHttpServletRequest);
            } else {
                ((Map) localObject1).put("request", paramHttpServletRequest);
            }

            if (docAjxxAdditionUtil.docCreateAdditionExec((Map) localObject1)) {
                _$1.info("docCreateAdditionExec paramMap1:" + localObject1);

                String str3 = _$1((Map) localObject1, "user");
                String localObject2 = _$1((Map) localObject1, "mode");
                String localObject3 = _$1((Map) localObject1, "BUSINESS_CODE");

                _$1.info("str3:" + str3 + "---localObject2:" + localObject2 + "---localObject3:" + localObject3);

                if (BasicStringUtil.isNotNullString(str3, localObject2, localObject3)) {
                    if ((new LoginUtil()).AutoLogin(paramHttpServletRequest, str3, true)) {
                        String configString = systemConfigMgr.getConfigString("checkBusi");
                        if ("false".equalsIgnoreCase(configString)) {
                            String field01 = _$1((Map) localObject1, "FIELD01");

                            String ajType = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'");
                            if (BasicStringUtil.isNotNullString(ajType)) {
                                localObject3 = DBExecuteMgr.getFirstSQLFieldValue("SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE='" + ajType + "')");
                            }
                        }

                        docAjxxJnxxCreateUtil localdocAjxxJnxxCreateUtil;
                        (localdocAjxxJnxxCreateUtil = new docAjxxJnxxCreateUtil(null)).setShowMessageFlag(true);
                        localdocAjxxJnxxCreateUtil.setRequest(paramHttpServletRequest);
                        if ("scan".equalsIgnoreCase(localObject2)) {
                            if (localdocAjxxJnxxCreateUtil.createDocument(localObject3, (Map) localObject1, null)) {
                                paramHttpServletRequest.setAttribute("ajcode", localdocAjxxJnxxCreateUtil.getAjCode());
                                paramHttpServletRequest.setAttribute("ajname", localdocAjxxJnxxCreateUtil.getAjName());
                                paramHttpServletRequest.setAttribute("ajtype", localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                paramHttpServletRequest.setAttribute("ajtypeid", localdocAjxxJnxxCreateUtil.getAjxxDocId());
                                (new ShareAjxxManager(null, localdocAjxxJnxxCreateUtil.getAjCode())).mangerShareAjxx();
                                Object localObject6;
                                if ((localObject6 = localdocAjxxJnxxCreateUtil.getActionForward()) != null) {
                                    return (ActionForward) localObject6;
                                }

                                String strUrl = "/scandoc/exe-scanCtaisDocument.jsp?";
                                String strUrlAes = "ajtype=" + localdocAjxxJnxxCreateUtil.getAjxxDocType();
                                strUrlAes = strUrlAes + "&ajtypeid=" + localdocAjxxJnxxCreateUtil.getAjxxDocId();
                                strUrlAes = strUrlAes + "&ajcode=" + localdocAjxxJnxxCreateUtil.getAjCode();
                                strUrlAes = strUrlAes + "&ajname=" + localdocAjxxJnxxCreateUtil.getAjName();
                                strUrlAes = strUrlAes + "&BUSINESS_CODE=" + localObject3;

                                _$1.info("加密之前：" + strUrlAes);

                                strUrlAes = AESUtils.encrypt(strUrlAes, "[\"1234123412ABCDEF\",\"ABCDEF1234123412\"]");

                                _$1.info("加密之后：" + strUrlAes);

                                paramHttpServletResponse.sendRedirect(strUrl + strUrlAes);

                                return null;
                            }
                            if ((localdocAjxxJnxxCreateUtil.getExecuteFlag()) && (localdocAjxxJnxxCreateUtil.getFindRowCount() > 1)) {
                                Object localObject5;
                                if (((docGetDefineRSMemory) (localObject5 = new docGetDefineRSMemory(true))).createRsmemoryByDocID(localHttpSession, localdocAjxxJnxxCreateUtil.getAjxxDocId())) {
                                    RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                    Object localObject6;
                                    if ((localObject6 = ((docGetDefineRSMemory) localObject5).getRsMgr()) != null) {
                                        ((RSMemoryMgr) localObject6).findRow(localdocAjxxJnxxCreateUtil.getFindRowMap());
                                    }
                                    String str4 = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + ((docGetDefineRSMemory) localObject5).getRsMemoryName();
                                    ActionForward localActionForward1;
                                    if ((localActionForward1 = localdocAjxxJnxxCreateUtil.getActionForward()) != null) {
                                        return localActionForward1;
                                    }
                                    paramHttpServletResponse.sendRedirect(str4);

                                    return null;
                                }

                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                return paramActionMapping.findForward("failure");
                            }
                            if (!localdocAjxxJnxxCreateUtil.getExecuteFlag()) {
                                Object localObject5;
                                if ((localObject5 = localdocAjxxJnxxCreateUtil.getActionForward()) != null) {
                                    return (ActionForward) localObject5;
                                }
                            }
                        } else {
                            if ("query".equalsIgnoreCase(localObject2)) {
                                if (localdocAjxxJnxxCreateUtil.queryDocument(localObject3, (Map) localObject1, null)) {
                                    paramHttpServletRequest.setAttribute("ajcode", localdocAjxxJnxxCreateUtil.getAjCode());
                                    paramHttpServletRequest.setAttribute("ajname", localdocAjxxJnxxCreateUtil.getAjName());
                                    paramHttpServletRequest.setAttribute("ajtype", localdocAjxxJnxxCreateUtil.getAjxxDocType());
                                    paramHttpServletRequest.setAttribute("ajtypeid", localdocAjxxJnxxCreateUtil.getAjxxDocId());
                                    Object localObject5;
                                    if ((localObject5 = localdocAjxxJnxxCreateUtil.getActionForward()) != null) {
                                        return (ActionForward) localObject5;
                                    }

                                    String queryUrl = "/scandoc/exe-queryDocument.jsp?";

                                    String queryUrlAes = "ajtypeid=" + localdocAjxxJnxxCreateUtil.getAjxxDocId();
                                    queryUrlAes = queryUrlAes + "&ajcode=" + localdocAjxxJnxxCreateUtil.getAjCode();
                                    queryUrlAes = queryUrlAes + "&ajname=" + localdocAjxxJnxxCreateUtil.getAjName();
                                    queryUrlAes = queryUrlAes + "&ajtype=" + localdocAjxxJnxxCreateUtil.getAjxxDocType();

                                    _$1.info("加密之前：" + queryUrlAes);

                                    queryUrlAes = AESUtils.encrypt(queryUrlAes, "[\"1234123412ABCDEF\",\"ABCDEF1234123412\"]");

                                    _$1.info("加密之后：" + queryUrlAes);

                                    paramHttpServletResponse.sendRedirect(queryUrl + queryUrlAes);

                                    return null;
                                }
                                if ((localdocAjxxJnxxCreateUtil.getExecuteFlag()) && (localdocAjxxJnxxCreateUtil.getFindRowCount() > 1)) {
                                    Object localObject5;
                                    if (((docGetDefineRSMemory) (localObject5 = new docGetDefineRSMemory(true))).createRsmemoryByDocID(localHttpSession, localdocAjxxJnxxCreateUtil.getAjxxDocId())) {
                                        RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                        Object localObject6;
                                        if ((localObject6 = ((docGetDefineRSMemory) localObject5).getRsMgr()) != null) {
                                            ((RSMemoryMgr) localObject6).findRow(localdocAjxxJnxxCreateUtil.getFindRowMap());
                                        }
                                        String str4 = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + ((docGetDefineRSMemory) localObject5).getRsMemoryName();
                                        ActionForward localActionForward1;
                                        if ((localActionForward1 = localdocAjxxJnxxCreateUtil.getActionForward()) != null) {
                                            return localActionForward1;
                                        }
                                        paramHttpServletResponse.sendRedirect(str4);

                                        return null;
                                    }

                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                    return paramActionMapping.findForward("failure");
                                }
                                if (!localdocAjxxJnxxCreateUtil.getExecuteFlag()) {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, localdocAjxxJnxxCreateUtil.getMessage() + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                    return paramActionMapping.findForward("failure");
                                }
                                if (bool) {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
                                } else {
                                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！");
                                }
                                return paramActionMapping.findForward("failure");
                            }
                            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "JKLX=" + localObject2 + ",接口类型不正确,应该为扫描(scan)或者查询(query)!");
                            return paramActionMapping.findForward("failure");
                        }
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, localdocAjxxJnxxCreateUtil.getMessage());
                    } else {
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码自动登录失败！");
                    }
                } else if (BasicStringUtil.isNullString(str3)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码(CZGYZH)不能为空！");
                } else if (BasicStringUtil.isNullString(localObject2)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "接口模式(JKLX)不能为空！");
                } else if (BasicStringUtil.isNullString(localObject3)) {
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "业务代码(YWLXDM)不能为空！");
                }
            }
        }
        String str3;
        if (BasicStringUtil.isNotNullString(str3 = RequestDefine.getRequestErrMsg(paramHttpServletRequest))) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, str3 + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
        } else {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "docAjxxJnxxCreateAction接口处理失败，请求参数:" + localObject1);
        }
        return paramActionMapping.findForward("failure");
    }
}