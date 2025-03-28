package storeMgr.businessdocinfo;

import UserMgr.LoginUtil;
import basic.BasicEndecrypt;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import rsmemory.RSMemoryMgr;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import storeMgr.docindex.docGetDefineRSMemory;
import storeMgr.docindex.jnxxdir.ShareAjxxManager;
import xmlTemplate.ReadTemplate;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

public class docSysInterfaceAction extends Action {
    static final Logger _$1 = Logger.getLogger("storeMgr.businessdocinfo.docSysInterfaceAction");

    static final String _$2 = "user";

    static final String _$3 = "mode";

    static final String _$4 = "business_code";

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse) throws Exception {
        HttpSession httpSession = paramHttpServletRequest.getSession();
        System.out.println("进入采集接口");
        boolean bool = false;
//        boolean bool1 = BasicUtil.getBoolean(systemConfigMgr.getConfigString("docAjxxJnxxCreateActionDebug"));
        boolean bool1 = false;
        String str1;
        if (BasicStringUtil.isNotNullString(str1 = paramHttpServletRequest.getQueryString())) {
            String str;
            if ((str = str1.toUpperCase()).indexOf("CHARSET=UTF-8") >= 0) {
                bool = true;
                paramHttpServletRequest.setCharacterEncoding("UTF-8");
            }
        }
        if (!bool)
            paramHttpServletRequest.setCharacterEncoding("GBK");
        Map map = null;
        String str2;
        if (BasicStringUtil.isNotNullString(str2 = paramHttpServletRequest.getParameter("X"))) {
            if ((str2 = (str2 = BasicEndecrypt.getURLDecoderdecode(str2 = BasicEndecrypt.getFromStringBASE64(str2), "utf-8")).replaceAll(" ", "+")).indexOf(";") >= 0) {
                map = BasicStringUtil.getParseMapString(str2, ";");
            } else if (str2.indexOf("&") >= 0) {
                map = BasicStringUtil.getParseMapString(str2, "&");
            }
            if (map != null)
                map.putAll(RequestDefine.getRequestParamMap(paramHttpServletRequest));
        } else {
            map = RequestDefine.getRequestParamMap(paramHttpServletRequest);
        }
        if (BasicStringUtil.isNotNullString(str1)) {
            String str = str1.toUpperCase();
            if (map != null && str.indexOf("CHARSET=URLENCODE") >= 0) {
                Iterator iterator = map.keySet().iterator();
                while (iterator.hasNext()) {
                    Object object;
                    if ((object = iterator.next()) != null) {
                        Object object1;
                        if ((object1 = map.get(object)) != null)
                            if (object instanceof String && object1 instanceof String)
                                map.put(object, BasicEndecrypt.getURLDecoderdecode((String) object1, "gbk"));
                    }
                }
            }
        }
        if (map != null)
            if (map.containsKey("queryString")) {
                map.put("queryString-queryString", str1);
            } else {
                map.put("queryString", str1);
            }
        _$1.info("getQueryString:" + str1);
        _$1.info("RequestParamMap:" + map);
        if (map != null) {
            if (map.containsKey("request")) {
                map.put("request-request", paramHttpServletRequest);
            } else {
                map.put("request", paramHttpServletRequest);
            }


            String certinum = paramHttpServletRequest.getParameter("zxbh");
            String usercode = paramHttpServletRequest.getParameter("czgyzh");
            String syscode = paramHttpServletRequest.getParameter("ywlb");
            String mode = paramHttpServletRequest.getParameter("jklx");
            String ywlxcode = paramHttpServletRequest.getParameter("ywlxdm");
            String sqbh = paramHttpServletRequest.getParameter("sqbh");
            String accnum = paramHttpServletRequest.getParameter("grzh");
            String sfzh = paramHttpServletRequest.getParameter("sfzh");
            String ROOM_FIELD01 = paramHttpServletRequest.getParameter("fylsh");
            String ROOM_BUSINESS_CODE = paramHttpServletRequest.getParameter("fyywlxdm");
            String sfsc = paramHttpServletRequest.getParameter("sfsc");
            if (BasicStringUtil.isNullString(sfsc)) {
                sfsc = paramHttpServletRequest.getParameter("SFSC");
                if (BasicStringUtil.isNullString(sfsc)) {
                    sfsc = "1";
                }
            }
            //String certinum = paramHttpServletRequest.getParameter("centerid");
            //String usercode = paramHttpServletRequest.getParameter("usercode");
            //String syscode = paramHttpServletRequest.getParameter("syscode");
            //String mode = paramHttpServletRequest.getParameter("mode");
            //String ywlxcode = paramHttpServletRequest.getParameter("ywlxcode");
            //String sqbh = paramHttpServletRequest.getParameter("sqbh");
            //String accnum = paramHttpServletRequest.getParameter("accnum");
            //String sfzh = paramHttpServletRequest.getParameter("sfzh");
            //String ROOM_FIELD01 = paramHttpServletRequest.getParameter("ROOM_FIELD01");
            //String ROOM_BUSINESS_CODE = paramHttpServletRequest.getParameter("ROOM_BUSINESS_CODE");

            String ROOM_AJ_TYPE = null;
            String ROOM_AJ_CODE = null;
            String ajType = null;
            String funSelSql = null;
            Map fieldMatchMap = null;
            if (BasicStringUtil.isNotNullString(usercode, mode, ywlxcode)) {
                System.out.println("1111111111111111111");
                basicDocAnalyUtil utilObj = new basicDocAnalyUtil();

                ReadTemplate rtObj = new ReadTemplate();
                if (rtObj.getFieldName(syscode, ywlxcode)) {
                    ajType = rtObj.ajType;
                    fieldMatchMap = rtObj.fieldMap;
                    funSelSql = rtObj.checkValue;


                    System.out.println("222222222222222222222222" + fieldMatchMap);
                    // if ("scan".equals(mode)) {
                    if (!basicDocInfoUtil.existUser(usercode)) {
                        System.out.println(usercode + "在系统中不存在,开始同步");
                        System.out.println(funSelSql);
                        if (BasicStringUtil.isNotNullString(funSelSql)) {
                            if (!utilObj.addNewUser(fieldMatchMap, funSelSql, ywlxcode, usercode, sqbh, accnum, sfzh)) {
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, utilObj.getMessage());

                                System.out.println("shibaile--------");
                                return paramActionMapping.findForward("failure");
                            }
                            System.out.println(usercode + "1111111111同步成功!");
                            updateNewUserRight(usercode);
                        } else {
                            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "解析接口xml中的查询语句失败!");
                            return paramActionMapping.findForward("failure");
                        }
                    }
                    //}
                }


                Map dataMap = utilObj.getBusinessDataMap(syscode, ywlxcode, sqbh, accnum, sfzh);


                System.out.println("业务系统中间表dataMap: " + dataMap);
                if ("scan".equals(mode)) {
                    if (dataMap.size() > 0) {

                    } else {
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "业务系统中间表数据为空！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
                        return paramActionMapping.findForward("failure");
                    }
                }


//            if (docAjxxAdditionUtil.docCreateAdditionExec(map)) {

                String ywcode = syscode + ywlxcode;
                map.putAll(dataMap);


                //将日期格式转换为我们需要的AJ_YEAR和AJ_DATE
                String AJ_DATE = (String) dataMap.get("AJ_DATE");
                String AJ_YEAR = null;
                if (BasicStringUtil.isNotNullString(AJ_DATE)) {
                    AJ_DATE = AJ_DATE.replace("-", "");
                    AJ_DATE = AJ_DATE.substring(0, 8);
                    AJ_YEAR = AJ_DATE.substring(0, 4);

                }
                map.put("AJ_DATE", AJ_DATE);
                String FIELD03 = (String) dataMap.get("FIELD03");
                String DOCGL_FLAG = null;
                if (BasicStringUtil.isEqualInString(sqbh, FIELD03)) {
                    DOCGL_FLAG = "1";
                } else {
                    DOCGL_FLAG = "0";
                }
                map.put("DOCGL_FLAG", DOCGL_FLAG);
                map.put("PLGL", FIELD03);
                map.put("AJ_DATE", AJ_DATE);
                map.put("AJ_YEAR", AJ_YEAR);
                map.put("SFSC", sfsc);


//                map.put("AJ_BRANCH", map.get("FIELD04"));
//                map.put("AJ_SCANBRANCH", map.get("FIELD04"));

                //机构问题：在这里做修改及说明：
                //1.由于业务系统与档案系统 老接口中机构对应并不是用机构表 BRANCH_CODE 进行关联，而是用YW_BRANCH_CODE字段值。
                //2.如果调用新接口，档案生成的机构就是链接上传的机构，与实际不符。所以会出问题。
                //如上规则，在此对该笔档案的机构做修改。让其符合老接口中的机构规则。

                //如果aj_branch的值在机构表 basic_branch_info 的code中，我们就不要再去update了
                String ajBranch = (String) map.get("FIELD04");
                if ((DBExecuteMgr.getFirstSQLFieldValue("select code from basic_branch_info where code ='" + ajBranch + "'")) == null) {
                    String realBranch = DBExecuteMgr.getFirstSQLFieldValue("select code from basic_branch_info where YW_BRANCH_CODE ='" + ajBranch + "'");
                    if (realBranch != null) {
                        map.put("AJ_BRANCH", realBranch);
                    } else {
                        System.out.println("根据链接上的aj_branch代码，在机构表中查业务系统机构代码YW_BRANCH_CODE 失败！");
                        map.put("AJ_BRANCH", ajBranch);
                    }
                } else {
                    map.put("AJ_BRANCH", ajBranch);
                }

                String ajScanbranch = DBExecuteMgr.getFirstSQLFieldValue("select branch_code from users where name ='" + usercode + "'");
                if (BasicStringUtil.isNotNullString(ajScanbranch)) {
                    map.put("AJ_SCANBRANCH", ajScanbranch);
                } else {
                    map.put("AJ_SCANBRANCH", ajBranch);
                }

                map.put("AJ_SCANMAN", usercode);

                _$1.info("paramMap:" + map);

                System.out.println("user+mode+ywlxcode" + usercode + mode + ywlxcode);
                System.out.println("ywcode: " + ywcode);
                if ("gdda020099".equals(ywcode)) {//历史档案用sqbh作为field01查询
                    map.put("FIELD01", sqbh);
                }
//                String business_code = _$1(map, "business_code");
                if (new LoginUtil().AutoLogin(paramHttpServletRequest, usercode, true)) {
                    docAjxxJnxxCreateUtil docAjxxJnxxCreateUtil;
                    (docAjxxJnxxCreateUtil = new docAjxxJnxxCreateUtil(null)).setShowMessageFlag(true);
                    docAjxxJnxxCreateUtil.setRequest(paramHttpServletRequest);
                    if ("scan".equalsIgnoreCase(mode)) {
                        HttpSession localHttpSession = paramHttpServletRequest.getSession();

                        RSMemoryMgr jnxxRsMemoryMgr = RSMemoryMgr.getRSMemoryMgrfromSession(localHttpSession, "DOC_MODEL_JNXX1");

                        System.out.println("开始创建档案");
                        if (docAjxxJnxxCreateUtil.createDocument(ywlxcode, map, null)) {
                            System.out.println("档案创建成功");
                            paramHttpServletRequest.setAttribute("ajcode", docAjxxJnxxCreateUtil.getAjCode());
                            paramHttpServletRequest.setAttribute("ajname", docAjxxJnxxCreateUtil.getAjName());
                            paramHttpServletRequest.setAttribute("ajtype", docAjxxJnxxCreateUtil.getAjxxDocType());
                            paramHttpServletRequest.setAttribute("ajtypeid", docAjxxJnxxCreateUtil.getAjxxDocId());

                            map.put("AJ_CODE", docAjxxJnxxCreateUtil.getAjCode());
                            map.put("AJ_NAME", docAjxxJnxxCreateUtil.getAjName());
                            map.put("AJ_TYPE", docAjxxJnxxCreateUtil.getAjxxDocType());


                            new ShareAjxxManager(null, docAjxxJnxxCreateUtil.getAjCode()).mangerShareAjxx();
                            ActionForward actionForward;
                            if ((actionForward = docAjxxJnxxCreateUtil.getActionForward()) != null)
                                return actionForward;


                            System.out.println("复用ROOM_BUSINESS_CODE: " + ROOM_BUSINESS_CODE);
                            System.out.println("复用ROOM_FIELD01: " + ROOM_FIELD01);

                            if (BasicStringUtil.isNotNullString(ROOM_FIELD01, ROOM_BUSINESS_CODE)) {

                                //ROOM_AJ_TYPE = BusinessUtil.getAjTypeByBusiness(ROOM_BUSINESS_CODE);
                                //System.out.println("复用ROOM_AJ_TYPE: " + ROOM_AJ_TYPE);

                                //ROOM_AJ_CODE = jnxxRsMemoryMgr.dbExecTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + ROOM_FIELD01 + "' AND AJ_TYPE='" + ROOM_AJ_TYPE + "'");


                                String ROOM_AJ_CODE_Sql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + ROOM_FIELD01 + "' AND AJ_TYPE =(SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + ROOM_BUSINESS_CODE + "')) ";
                                //String ROOM_AJ_CODE = null;
                                if (DBExecuteMgr.getRowCount(ROOM_AJ_CODE_Sql) < 2) {
                                    ROOM_AJ_CODE = DBExecuteMgr.getFirstSQLFieldValue(ROOM_AJ_CODE_Sql);
                                } else {
                                    ROOM_AJ_CODE = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE  FIELD03 ='" + accnum + "'  AND  FIELD01='" + ROOM_FIELD01 + "' AND AJ_TYPE =(SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + ROOM_BUSINESS_CODE + "')) ");
                                }
                                System.out.println("ROOM_AJ_CODE:**********************************----------:" + ROOM_AJ_CODE);
                            }
                            System.out.println("---map---" + map);
                            System.out.println("---复用ROOM_AJ_CODE: " + ROOM_AJ_CODE);
                            System.out.println("---sqbh: " + sqbh);


                            try {
                                jumpJnxx(map, ROOM_AJ_CODE, sqbh, paramHttpServletRequest, jnxxRsMemoryMgr);
                            } catch (Exception e) {
                                e.printStackTrace();
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "跳转卷内目录失败： docAjxxJnxxCreateAction接口处理失败，请求参数:" + map + "异常信息：" + e);
                                return paramActionMapping.findForward("failure");
                            }

                            return paramActionMapping.findForward("success");
                        } else {
                            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "创建档案失败，参数ywlxcode： " + ywlxcode + ",map: " + map);
                        }
                        if (docAjxxJnxxCreateUtil.getExecuteFlag() && docAjxxJnxxCreateUtil.getFindRowCount() > 1) {
                            docGetDefineRSMemory docGetDefineRSMemory;
                            if ((docGetDefineRSMemory = new docGetDefineRSMemory(true)).createRsmemoryByDocID(httpSession, docAjxxJnxxCreateUtil.getAjxxDocId())) {
                                RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                RSMemoryMgr rSMemoryMgr;
                                if ((rSMemoryMgr = docGetDefineRSMemory.getRsMgr()) != null)
                                    rSMemoryMgr.findRow(docAjxxJnxxCreateUtil.getFindRowMap());
                                String str = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + docGetDefineRSMemory.getRsMemoryName();
                                ActionForward actionForward1;
                                if ((actionForward1 = docAjxxJnxxCreateUtil.getActionForward()) != null)
                                    return actionForward1;
                                ActionForward actionForward2;
                                (actionForward2 = new ActionForward()).setPath(str);
                                actionForward2.setRedirect(true);
                                return actionForward2;
                            }
                            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
                            return paramActionMapping.findForward("failure");
                        }
                        if (docAjxxJnxxCreateUtil.getExecuteFlag() == false) {
                            ActionForward actionForward;
                            if ((actionForward = docAjxxJnxxCreateUtil.getActionForward()) != null)
                                return actionForward;
                        }
                    } else {
                        if ("query".equalsIgnoreCase(mode)) {
                            if (docAjxxJnxxCreateUtil.queryDocument(ywlxcode, map, null)) {
                                paramHttpServletRequest.setAttribute("ajcode", docAjxxJnxxCreateUtil.getAjCode());
                                paramHttpServletRequest.setAttribute("ajname", docAjxxJnxxCreateUtil.getAjName());
                                paramHttpServletRequest.setAttribute("ajtype", docAjxxJnxxCreateUtil.getAjxxDocType());
                                paramHttpServletRequest.setAttribute("ajtypeid", docAjxxJnxxCreateUtil.getAjxxDocId());
                                ActionForward actionForward;
                                if ((actionForward = docAjxxJnxxCreateUtil.getActionForward()) != null)
                                    return actionForward;
                                return paramActionMapping.findForward("query");
                            }
                            if (docAjxxJnxxCreateUtil.getExecuteFlag() && docAjxxJnxxCreateUtil.getFindRowCount() > 1) {
                                docGetDefineRSMemory docGetDefineRSMemory;
                                if ((docGetDefineRSMemory = new docGetDefineRSMemory(true)).createRsmemoryByDocID(httpSession, docAjxxJnxxCreateUtil.getAjxxDocId())) {
                                    RequestDefine.setRequestShowMsg(paramHttpServletRequest, "文档模型创建成功！");
                                    RSMemoryMgr rSMemoryMgr;
                                    if ((rSMemoryMgr = docGetDefineRSMemory.getRsMgr()) != null)
                                        rSMemoryMgr.findRow(docAjxxJnxxCreateUtil.getFindRowMap());
                                    String str = "/RSMemoryAction.do?action=CurrentPageAction&userAddOtherName=queryincludefile&queryincludefile=advanceform/advancersmemorydefinequery.jsp&rsmemoryname=" + docGetDefineRSMemory.getRsMemoryName();
                                    ActionForward actionForward1;
                                    if ((actionForward1 = docAjxxJnxxCreateUtil.getActionForward()) != null)
                                        return actionForward1;
                                    ActionForward actionForward2;
                                    (actionForward2 = new ActionForward()).setPath(str);
                                    actionForward2.setRedirect(true);
                                    return actionForward2;
                                }
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "文档模型创建失败！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
                                return paramActionMapping.findForward("failure");
                            }
                            if (docAjxxJnxxCreateUtil.getExecuteFlag() == false) {
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, String.valueOf(docAjxxJnxxCreateUtil.getMessage()) + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
                                return paramActionMapping.findForward("failure");
                            }
                            if (bool1) {
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！,docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
                            } else {
                                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "查询案卷并不存在！");
                            }
                            return paramActionMapping.findForward("failure");
                        }
                        RequestDefine.setRequestErrMsg(paramHttpServletRequest, "mode=" + mode + ",接口类型不正确,应该为扫描(scan)或者查询(query)!");
                        return paramActionMapping.findForward("failure");
                    }
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, docAjxxJnxxCreateUtil.getMessage());
                } else {
                    System.out.println("用户代码自动登录失败！");
                    RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码自动登录失败！");
                }
            } else if (BasicStringUtil.isNullString(usercode)) {
                System.out.println("用户代码(czgyzh)不能为空！");
                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "用户代码(czgyzh)不能为空！");
            } else if (BasicStringUtil.isNullString(mode)) {
                System.out.println("接口模式(jklx)不能为空！");
                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "接口模式(jklx)不能为空！");
            } else if (BasicStringUtil.isNullString(ywlxcode)) {
                System.out.println("业务代码(ywlxdm)不能为空！");
                RequestDefine.setRequestErrMsg(paramHttpServletRequest, "业务代码(ywlxdm)不能为空！");
            }

        }
        String str3;
        if (BasicStringUtil.isNotNullString(str3 = RequestDefine.getRequestErrMsg(paramHttpServletRequest))) {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, String.valueOf(str3) + ",docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
        } else {
            RequestDefine.setRequestErrMsg(paramHttpServletRequest, "docAjxxJnxxCreateAction接口处理失败，请求参数:" + map);
        }
        return paramActionMapping.findForward("failure");
    }

    private String _$1(Map paramMap, String paramString) {
        String str = null;
        if (paramMap != null && BasicStringUtil.isNotNullString(paramString))
            if (BasicStringUtil.isNullString(str = (String) paramMap.get(paramString)))
                str = (String) paramMap.get(paramString.toUpperCase());
        return str;
    }


    private void jumpJnxx(Map dataMap, String ROOM_AJ_CODE, String sqbh, HttpServletRequest paramHttpServletRequest, RSMemoryMgr jnxxRsMemoryMgr) {


        Map<Object, Object> docMap;
        docMap = basicDocInfoUtil.getDocInfoMapByCode((String) dataMap.get("AJ_TYPE"));
//        ajxxRSMemoryMgr.rowValueMap = ajxxRSMemoryMgr.getCurrentRowMap(1);
//        ajxxRSMemoryMgr.rowValueMap.put("rownumber", "1");
        System.out.println(dataMap.get("AJ_NAME").toString());
        jnxxRsMemoryMgr.setRsmemoryOtherValue("addtitlehead", "【" + (String) dataMap.get("AJ_NAME") + "】");
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_AJ_CODE", (String) dataMap.get("AJ_CODE"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_AJ_YEAR", (String) dataMap.get("AJ_YEAR"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("DOCADDMODIFY", "1");
        jnxxRsMemoryMgr.setRsmemoryOtherValue("DOC_TREE_QUERY", "0");
        System.out.println("AJ_CODE NOTExist:" + (String) dataMap.get("AJ_TYPE"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_AJ_TYPE", (String) dataMap.get("AJ_TYPE"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_ROWNUMBER", "1");
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_RSMEMORYNAME", jnxxRsMemoryMgr.backRSMgr);
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_DOC_IMAGE", (String) docMap.get("DOC_IMAGE"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_AJ_NAME", (String) dataMap.get("AJ_NAME"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_AJ_BRANCH", (String) dataMap.get("AJ_BRANCH"));
        jnxxRsMemoryMgr.setRsmemoryOtherValue("ROOM_AJ_CODE", ROOM_AJ_CODE);
        jnxxRsMemoryMgr.setRsmemoryOtherValue("UP_SFSC", (String) dataMap.get("SFSC"));
        Map<Object, Object> jnxxFindMap = new TreeMap<Object, Object>();
        jnxxFindMap.put("AJ_CODE", dataMap.get("AJ_CODE"));
        jnxxFindMap.put("orderString", "AJ_CODE,ITEM_ORDER,JNXX_NO");
        jnxxFindMap.put("lockfinddata", "true");
        jnxxRsMemoryMgr.findRow(jnxxFindMap);
//        ajxxRSMemoryMgr.excuteAction = true;
        jnxxRsMemoryMgr.showMessageInfo = "成功打开实例号【" + sqbh + "】案卷目录信息！";
        paramHttpServletRequest.setAttribute("DOC_CODE", dataMap.get("AJ_CODE"));
        paramHttpServletRequest.setAttribute("backrsmemoryname", "DOC_MODEL_JNXX1");
        paramHttpServletRequest.setAttribute("ROOM_AJ_CODE", ROOM_AJ_CODE);
        System.out.println("房屋基本资料案卷编号为：----------------------：" + ROOM_AJ_CODE);

    }

    private boolean updateNewUserRight(String str4) {
        String userId = DBExecuteMgr.getFirstSQLFieldValue("select id from users where name ='" + str4 + "'");
        String ywBranchCOde = DBExecuteMgr.getFirstSQLFieldValue("select yw_branch_code from users where name ='" + str4 + "'");
        String branchId = DBExecuteMgr.getFirstSQLFieldValue("select id from basic_branch_info where code =(select branch_code from users where name ='" + str4 + "') ");
        String insertBranSql = "INSERT INTO users_branchs (USER_ID,BRANCH_ID) VALUES (" + userId + "," + branchId + ")";
        String insertGroupSql = "insert into groups_users (group_id,user_id) values (1244," + userId + ")";
        if (BasicStringUtil.isNullString(DBExecuteMgr.getFirstSQLFieldValue("select user_id from users_branchs where user_id =" + userId + " and branch_id =" + branchId)))
            if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(insertBranSql)) {
                if (BasicStringUtil.isNullString(DBExecuteMgr.getFirstSQLFieldValue("select user_id from groups_users where user_id =" + userId + " and group_id =1244")))
                    if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL(insertGroupSql))
                        _$1.info("给无权用户添加权限失败了，sql可能为 insertGroupSql：" + insertGroupSql);
            } else {
                _$1.info("给无权用户添加权限失败了，sql可能为 insertBranSql：" + insertBranSql);
            }
        if (BasicStringUtil.isNullString(ywBranchCOde)) {
            ywBranchCOde = DBExecuteMgr.getFirstSQLFieldValue("select yw_branch_code from basic_branch_info where code =(select branch_code from users where name ='" + str4 + "') ");
            DBExecuteMgr.ExecuteUpdateOnlyoneSQL("update users set yw_branch_code ='" + ywBranchCOde + "' where name ='" + str4 + "'");
        }
        return true;
    }

}
