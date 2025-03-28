package storeMgr.jieyue;

import basic.BasicStringUtil;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.Map;

public class AddBorrowLogCustom implements customBasicSqlRunInterface {
    public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
        boolean flag = false;
        String borrowCode = rsMgr.getRowChangeSqlParseValue("row", "BORROW_CODE");
        String categoryId = rsMgr.getRowChangeSqlParseValue("row", "CATEGORY_ID");
        System.out.println("borrowCode:" + borrowCode + "     categoryId:" + categoryId);
        String flowId = rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT ID FROM AUDIT_FLOW WHERE CATEGORY_ID=" + categoryId + " AND STEP=1");
        System.out.println("flowId:" + flowId);
        if (BasicStringUtil.isNotNullString(flowId)) {
            Map userMap = rsMgr.dbExecTran.ExecuteSelectAllSQL("SELECT AUDITOR FROM AUDIT_USERS WHERE FLOW_ID=" + flowId);
            if (userMap.size() > 1) {
                Map tmpMap = null;
                String auditor = "";
                for (int i = 1; i < userMap.size(); i++) {
                    tmpMap = (Map)userMap.get(String.valueOf(i));
                    auditor = (String)tmpMap.get("AUDITOR");
                    if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL("INSERT INTO JIEYUE_AUDIT_RECORD(ID,JIEYUE_ID,FLOW_ID,AUDITOR) VALUES(S_JIEYUE_AUDIT_RECORD.NEXTVAL,'" + borrowCode + "'," + flowId + ",'" + auditor + "')")) {
                        flag = true;
                    } else {
                        flag = false;
                        break;
                    }
                }
                if (flag)
                    return 1;
                rsMgr.actionMessage("插入审批人信息失败！");
            } else {
                System.out.println("未配置该流程审批人");
                rsMgr.actionMessage("未配置该流程审批人！");
            }
        } else {
            System.out.println("未配置审批流程");
            rsMgr.actionMessage("未配置审批流程！");
        }
        return 0;
    }
}
