package storeMgr.jieyue;

import database.ClobField;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkOrderAction extends Action {

    public ActionForward execute(ActionMapping paramActionMapping, ActionForm paramActionForm, HttpServletRequest request, HttpServletResponse response) throws Exception {
        request.setCharacterEncoding("UTF-8");
        String user = (String) request.getSession().getAttribute("SessionUserCode");
        String borrowCode = request.getParameter("BORROW_CODE");
        String method = request.getParameter("method");
        System.out.println("method:" + method);
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(WorkOrderAction.class.getName());
        Map fieldMap = new HashMap<Object, Object>();
        if ("select".equals(method)) {
            String step = dbTranMgr.getFirstSQLFieldValue("SELECT STEP FROM JIEYUE_AUDIT_RECORD WHERE JIEYUE_ID='" + borrowCode + "' ORDER BY STEP DESC");
            String currentUser = dbTranMgr.getSelectSQLFieldManyValue("SELECT T2.USERNAME FROM JIEYUE_AUDIT_RECORD T1,USERS T2 WHERE T1.AUDITOR=T2.NAME AND JIEYUE_ID='" + borrowCode + "' AND STEP=" + step + " AND FLAG=0 ORDER BY STEP", "USERNAME");
            String[] currentSplit = currentUser.split("\r\n");
            List<String> currentList = Arrays.asList(currentSplit);
            System.out.println("currentList:" + currentList);
            Map<?, ?> borrowMap = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM BORROW_DOC_INFO WHERE BORROW_CODE='" + borrowCode + "'");
            String selectUser = "SELECT T.ID,T.STEP,T2.USERNAME,T.UPDATE_TIME,CONTENT,T4.NAME FROM JIEYUE_AUDIT_RECORD T, USERS T2, BORROW_DOC_INFO T3, AUDIT_FLOW T4 WHERE T.AUDITOR=T2.NAME AND T.JIEYUE_ID=T3.BORROW_CODE AND T3.CATEGORY_ID=T4.CATEGORY_ID AND T.FLOW_ID=T4.ID AND T.JIEYUE_ID='" +
                    borrowCode + "' AND T.FLAG IN (1,-1) ORDER BY T.UPDATE_TIME";
            List sql2List = dbTranMgr.ExecuteSelectAllSQL2List(selectUser);
            fieldMap.put("CANAUDIT", Boolean.valueOf(false));

            if (dbTranMgr.isExistsData("SELECT * FROM BORROW_DOC_INFO WHERE BORROW_CODE='" + borrowCode + "' AND BORROW_STATE =10")) {
                fieldMap.put("CANAUDIT", Boolean.valueOf(true));

            }

            System.out.println("currentList:" + currentList.size());
            if (currentList.size() > 1) {

                fieldMap.put("CANAUDIT", Boolean.valueOf(true));

            }
            fieldMap.put("CURRENT_USER", currentList);
            fieldMap.putAll(borrowMap);
            fieldMap.put("excuteAction", Boolean.valueOf(true));
            fieldMap.put("STEP", step);
            fieldMap.put("HISTORYLIST", sql2List);
        } else if ("insert".equals(method)) {
            String content = request.getParameter("CONTENT");
            String flag = request.getParameter("FLAG");
            String step = request.getParameter("STEP");
            String upSql="UPDATE JIEYUE_AUDIT_RECORD SET FLAG=" + flag + ",UPDATE_TIME=sysdate,CONTENT=? WHERE JIEYUE_ID='" + borrowCode + "' AND AUDITOR='" + user + "' AND STEP=" + step;
            System.out.println("upSql = "+upSql);
            ClobField colbfield = new ClobField();
            colbfield.setClobString(content);
            if (dbTranMgr.UpdateClobField(upSql, colbfield) > 0) {
                if ("1".equals(flag) && !dbTranMgr.isExistsData("SELECT * FROM JIEYUE_AUDIT_RECORD WHERE JIEYUE_ID='" + borrowCode + "' AND FLAG IN (0,-1)")) {
                    addLog(dbTranMgr, step, borrowCode, fieldMap);
                } else if ("-1".equals(flag)) {
                    if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE BORROW_DOC_INFO SET BORROW_STATE=100 WHERE BORROW_CODE='" + borrowCode + "'")) {
                        System.out.println("更新借阅单信息成功！");
                        fieldMap.put("excuteAction", Boolean.valueOf(true));
                        fieldMap.put("message", "审核驳回！");
                    } else {
                        System.out.println("更新借阅单信息失败！");
                        fieldMap.put("excuteAction", Boolean.valueOf(false));
                        fieldMap.put("message", "更新审批信息失败！");
                    }
                } else {
                    fieldMap.put("excuteAction", Boolean.valueOf(true));
                    fieldMap.put("message", "更新审批信息成功！");
                }
            } else {
                fieldMap.put("excuteAction", Boolean.valueOf(false));
                fieldMap.put("message", "更新审批信息失败！");
            }
        }
        response.setCharacterEncoding("UTF-8");
        PrintWriter writer = response.getWriter();
        writer.print(JSONObject.fromObject(fieldMap).toString());
        writer.flush();
        writer.close();
        return null;
    }

    public boolean addLog(DBExecuteTranMgr dbTranMgr, String step, String borrowCode, Map fieldMap) {
        boolean flag = false;
        String categoryId = dbTranMgr.getFirstSQLFieldValue("SELECT CATEGORY_ID FROM BORROW_DOC_INFO WHERE BORROW_CODE='" + borrowCode + "'");
        Map auditFlowMap = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM AUDIT_FLOW WHERE CATEGORY_ID=" + categoryId + " AND STEP>" + step + " ORDER BY STEP");
        System.out.println("auditFlowMap:" + auditFlowMap);
        String flowId = "";
        if (auditFlowMap.size() > 0) {
            flowId = (String) auditFlowMap.get("ID");
            step = (String) auditFlowMap.get("STEP");
            System.out.println("flowId:" + flowId);
            Map userMap = dbTranMgr.ExecuteSelectAllSQL("SELECT AUDITOR FROM AUDIT_USERS WHERE FLOW_ID=" + flowId);
            if (userMap.size() > 1) {
                Map tmpMap = null;
                String auditor = "";
                for (int i = 1; i < userMap.size(); i++) {
                    tmpMap = (Map) userMap.get(String.valueOf(i));
                    auditor = (String) tmpMap.get("AUDITOR");
                    if (dbTranMgr.ExecuteUpdateOnlyoneSQL("INSERT INTO JIEYUE_AUDIT_RECORD(ID,JIEYUE_ID,FLOW_ID,AUDITOR,STEP) VALUES(S_JIEYUE_AUDIT_RECORD.NEXTVAL,'" + borrowCode + "'," + flowId + ",'" + auditor + "'," + step + ")")) {
                        flag = true;
                    } else {
                        System.out.println("插入审批人信息失败！");
                        flag = false;
                        break;
                    }
                }
                if (flag) {
                    fieldMap.put("excuteAction", Boolean.valueOf(true));
                    fieldMap.put("message", "更新审批信息成功！");
                }
            } else {
                System.out.println("未配置该流程审批人");
            }
        } else {
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE BORROW_DOC_INFO SET BORROW_STATE=35 WHERE BORROW_CODE='" + borrowCode + "'")) {
                fieldMap.put("excuteAction", Boolean.valueOf(true));
                fieldMap.put("message", "审核通过！");
            } else {
                System.out.println("更新借阅单状态失败");
                fieldMap.put("excuteAction", Boolean.valueOf(true));
                fieldMap.put("message", "更新审批信息失败！");
            }
            flag = true;
        }
        return flag;
    }
}
