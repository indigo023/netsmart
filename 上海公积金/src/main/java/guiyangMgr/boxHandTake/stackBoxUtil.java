package guiyangMgr.boxHandTake;

import basic.BasicUtil;
import database.DBExecuteMgr;
import storeMgr.boxinfo.roomStackField;

import java.util.Map;

public class stackBoxUtil {
    private String errMsg = "文档盒操作成功!";

    public String getLastError() {
        return this.errMsg;
    }

    private String getRoomId(String stackId) {
        String strSql = "SELECT PARENT_ID FROM BASIC_ROOM_INFO WHERE ID=" + stackId;
        return DBExecuteMgr.getSelectSQLFieldValue(strSql, "PARENT_ID");
    }

    private String getEmptyStackId(String docBranchId, String strDocType) {
        String strSql = "SELECT ID FROM BASIC_ROOM_INFO WHERE LEVELS=2 AND ROOM_FLAG=1 AND STACK_FLAG=0 AND DOC_TYPE='" + strDocType + "' AND BRANCH_CODE='" + docBranchId + "' ORDER BY ITEM_ORDER,ID";
        System.out.println("getEmptyStackId:" + strSql);
        return DBExecuteMgr.getSelectSQLFieldValue(strSql, "ID");
    }

    private String getEmptySourceStackId(String docBranchId, String sourceDocBranchId, String strDocType) {
        String strSql = "SELECT ID FROM BASIC_ROOM_INFO WHERE LEVELS=2 AND ROOM_FLAG=1 AND STACK_FLAG=0 AND DOC_TYPE='" + strDocType + "' AND SOURCE_BRANCH_CODE='" + sourceDocBranchId + "' AND BRANCH_CODE='" + docBranchId + "' ORDER BY ITEM_ORDER,ID";
        System.out.println("getEmptySourceStackId:" + strSql);
        return DBExecuteMgr.getSelectSQLFieldValue(strSql, "ID");
    }

    private String getAllDocTypeStackId(String docBranchId, String strDocType) {
        String strSql = "SELECT ID FROM BASIC_ROOM_INFO WHERE LEVELS=2 AND ROOM_FLAG=1 AND STACK_FLAG=0 AND DOC_TYPE='" + strDocType + "'  AND  BRANCH_CODE='" + docBranchId + "' ORDER BY ITEM_ORDER,ID";
        System.out.println("getAllDocTypeStackId:" + strSql);
        return DBExecuteMgr.getSelectSQLFieldValue(strSql, "ID");
    }

    private roomStackField getEmptyStackBox(String stackId) {
        String strSql = "SELECT ROOM_ID,STACK_BACK,STACK_ROW,STACK_COL,STACK_BOX,BOX_PLACE FROM BASIC_ROOM_STACKINFO WHERE STACK_FLAG=0 AND ROOM_ID=" + stackId + " ORDER BY STACK_BACK,STACK_COL,STACK_ROW";
        System.out.println("strSql:" + strSql);
        roomStackField field = null;
        Map stackMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
        if (stackMap != null && !stackMap.isEmpty()) {
            field = new roomStackField();
            field.roomId = getRoomId(stackId);
            field.stackId = (String)stackMap.get("ROOM_ID");
            field.stackBack = (String)stackMap.get("STACK_BACK");
            field.stackRow = (String)stackMap.get("STACK_ROW");
            field.stackCol = (String)stackMap.get("STACK_COL");
            field.stackBox = (String)stackMap.get("STACK_BOX");
            field.stackBoxPlace = (String)stackMap.get("BOX_PLACE");
        } else {
            this.errMsg = "获取档案架存取位置失败!";
        }
        return field;
    }

    public roomStackField getBoxStackInfo(String docBranchId, String strDocType) {
        roomStackField field = null;
        String stackId = getEmptyStackId(docBranchId, strDocType);
        if (!BasicUtil.isNullString(stackId)) {
            field = getEmptyStackBox(stackId);
        } else {
            this.errMsg = "获取档案室存取位置失败(没有找到类型空文档架)!";
        }
        return field;
    }

    public roomStackField getSourceBoxStackInfo(String docBranchId, String sourceDocBranchId, String strDocType) {
        roomStackField field = null;
        String stackId = getEmptySourceStackId(docBranchId, sourceDocBranchId, strDocType);
        System.out.println("stackId:" + stackId);
        if (!BasicUtil.isNullString(stackId)) {
            field = getEmptyStackBox(stackId);
        } else {
            this.errMsg = "获取档案室存取位置失败(没有找到类型空文档架)!";
        }
        return field;
    }

    public roomStackField getAllTypeBoxStackInfo(String docBranchId, String strDocType) {
        roomStackField field = null;
        String stackId = getAllDocTypeStackId(docBranchId, strDocType);
        System.out.println("stackId:" + stackId);
        if (!BasicUtil.isNullString(stackId)) {
            field = getEmptyStackBox(stackId);
        } else {
            this.errMsg = "获取档案室存取位置失败(没有找到空档案架)!";
        }
        return field;
    }
}
