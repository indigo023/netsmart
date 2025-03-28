package yueyanggjj.ajax;

import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import httpvardefine.RequestDefine;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.util.Iterator;
import java.util.Map;

public class AjxxJnxxCreateAction implements AjaxJsonInterface {
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMgr) {
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        Map requestMap = RequestDefine.getRequestParamMap(request);
        System.out.println("requestMap:" + requestMap);
        String actionMessage = checkFieldExist(requestMap);
        System.out.println("--------actionMessage："+actionMessage);
        try {
            if (BasicStringUtil.isNullString(actionMessage)) {
                String ajxxField = "";
                String value = "";
                String url = "/docAjxxJnxxCreateAction.do?";
                for (Iterator localIterator = requestMap.keySet().iterator(); localIterator.hasNext(); ) {
                    Object reqField = localIterator.next();
                    value = (String) requestMap.get(String.valueOf(reqField));
                    ajxxField = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJXX_FIELD FROM BASIC_FIELD_INFO WHERE REQ_FIELD='" + reqField + "'");
                    if (BasicStringUtil.isNotNullString(ajxxField)) {
                        if (url.endsWith("?")) {
                            url = String.valueOf(url) + ajxxField + "=" + value;
                            continue;
                        }
                        url = String.valueOf(url) + "&" + ajxxField + "=" + value;
                    }
                }
                System.out.println(url);
                request.getRequestDispatcher(url).forward((ServletRequest) request, (ServletResponse) actionItem.response);
            } else {
                request.getRequestDispatcher("/msgshow.jsp?RequestErrorMessage=" + actionMessage).forward((ServletRequest) request, (ServletResponse) actionItem.response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public String checkFieldExist(Map paramMap) {
        System.out.println("~~22222222~~~~~~~~~~paramMap:" + paramMap);
        String actionMessage = "";
        String userCode = getValueByUpperKey(paramMap, "CZGYZH");
        System.out.println("CZGYZH-----: " + userCode);
        String mode = getValueByUpperKey(paramMap, "JKLX");
        System.out.println("JKLX-----: " + mode);
        String businessCode = getValueByUpperKey(paramMap, "YWLXDM");
        System.out.println("YWLXDM-----: " + businessCode);
        String flowCode = getValueByUpperKey(paramMap, "YWLCJD");
        System.out.println("YWLCJD-----: " + flowCode);
        String ajDate = getValueByUpperKey(paramMap, "YWRQ");
        System.out.println("YWRQ-----: " + ajDate);
        String ajName = getValueByUpperKey(paramMap, "AJTM");
        System.out.println("AJTM-----: " + ajName);
        String ajBranch = getValueByUpperKey(paramMap, "YWCSJGDM");
        System.out.println("YWCSJGDM-----: " + ajBranch);
        String ajScanBranch = getValueByUpperKey(paramMap, "YWBLJGDM");
        System.out.println("YWBLJGDM-----: " + ajScanBranch);
        String field01 = getValueByUpperKey(paramMap, "YWLSH");
        System.out.println("YWLSH-----: " + field01);
        if (BasicStringUtil.isNullString(userCode))
            actionMessage = String.valueOf(actionMessage) + "CZGYZH--user为空;";
        if (BasicStringUtil.isNullString(mode))
            actionMessage = String.valueOf(actionMessage) + "JKLX--mode为空;";
        if (BasicStringUtil.isNullString(businessCode))
            actionMessage = String.valueOf(actionMessage) + "YWLXDM--business_code为空;";
        if (BasicStringUtil.isNullString(flowCode))
            actionMessage = String.valueOf(actionMessage) + "YWLCJD--flow_code为空;";
        if (BasicStringUtil.isNullString(ajDate))
            actionMessage = String.valueOf(actionMessage) + "YWRQ--aj_date为空;";
        if (BasicStringUtil.isNullString(ajName))
            actionMessage = String.valueOf(actionMessage) + "AJTM--aj_name为空;";
        if (BasicStringUtil.isNullString(ajBranch))
            actionMessage = String.valueOf(actionMessage) + "YWCSJGDM--aj_branch为空;";
        if ("scan".equals(mode) &&
                BasicStringUtil.isNullString(ajScanBranch))
            actionMessage = String.valueOf(actionMessage) + "YWBLJGDM--aj_scanbranch为空;";
        if (BasicStringUtil.isNullString(field01))
            actionMessage = String.valueOf(actionMessage) + "YWLSH-field01为空;";
        if (BasicStringUtil.isNotNullString(ajDate) &&
                ajDate.length() == 10)
            ajDate = ajDate.replaceAll("-", "");
        if (BasicStringUtil.isNotNullString(ajDate) && !BasicNumberUtil.isNumberString(ajDate))
            actionMessage = String.valueOf(actionMessage) + "YWRQ不是数字;";
        if (BasicStringUtil.isNotNullString(ajDate) && ajDate.length() != 8)
            actionMessage = String.valueOf(actionMessage) + "YWRQ不是YYYYMMDD的8位数字";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue("select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code = '" + businessCode + "')");
        if (BasicStringUtil.isNullString(ajType))
            actionMessage = String.valueOf(actionMessage) + "业务类型代码未定义;YWLXDM:" + businessCode;
        System.out.println("actionMessage:-------- " + actionMessage);
        System.out.println(BasicStringUtil.isNullString(actionMessage));
        if (BasicStringUtil.isNullString(actionMessage))
            if (BasicStringUtil.isNullString(DBExecuteMgr.getFirstSQLFieldValue("select name from users where name = '" + userCode + "'"))) {
                System.out.println("此用户在档案系统中不存在，请确认是否已通过用户机构同步etl同步。CZGYZH：" + userCode);
                cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("yueyanggjj_xt");
                System.out.println("开始查询业务系统中间库用户表GJJ_USER_INFO");
                String userNameCode = cnfTran.getFirstSQLFieldValue("select ID from GJJ_USER_INFO where ID ='" + userCode + "'");
                if (BasicStringUtil.isNullString(userNameCode)) {
                    actionMessage = "该链接上的用户，在档案系统中不存在。在业务系统中间库中也不存在，用户无法完成同步！CZGYZH：" + userCode;
                }else {
                    System.out.println("此用户在档案系统中不存在，在业务系统中间库中存在，请确认是否已通过用户机构同步etl同步。CZGYZH：" + userCode);
                }

            }
        return actionMessage;
    }

    public static void main(String[] args) {
        String actionMessage = "";
        System.out.println(BasicStringUtil.isNullString(actionMessage) );
    }
    public static String getValueByUpperKey(Map paramMap, String paramString) {
        String str = null;
        if (paramMap != null && BasicStringUtil.isNotNullString(paramString) &&
                BasicStringUtil.isNullString(str = (String) paramMap.get(paramString)))
            str = (String) paramMap.get(paramString.toUpperCase());
        return str;
    }
}
