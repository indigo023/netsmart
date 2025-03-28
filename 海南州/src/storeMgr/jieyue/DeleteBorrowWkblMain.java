package storeMgr.jieyue;

import basic.BasicFileUtil;
import basic.BasicParamString;
import database.DBExecuteMgr;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.util.HashMap;
import java.util.Map;

public class DeleteBorrowWkblMain implements customBasicSqlRunInterface {
    public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
        int iRet = 0;
        String borrowCode = rsMgr.getRowChangeSqlParseValue("row", "BORROW_CODE");
        DBExecuteMgr dbTran = new DBExecuteMgr();
        String delFileLinkSql = "DELETE FROM BORROW_FILE_LINK WHERE BORROW_CODE = '" + borrowCode + "'";
        String delBorrowInfoSql = "DELETE FROM BORROW_LINK_AJ WHERE BORROW_CODE = '" + borrowCode + "'";
        String delBorrwoMainSql = "DELETE FROM BORROW_DOC_INFO WHERE BORROW_CODE = '" + borrowCode + "'";
        if (DeleteFile(dbTran, borrowCode))
            if (UpdateFlag(dbTran, borrowCode)) {
                DBExecuteMgr.ExecuteUpdateSQL(delFileLinkSql);
                DBExecuteMgr.ExecuteUpdateSQL(delBorrowInfoSql);
                if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(delBorrwoMainSql))
                    iRet = 1;
            }
        return iRet;
    }

    private boolean DeleteFile(DBExecuteMgr dbTran, String borrowCode) {
        boolean bRet = false;
        String fileExistSql = "SELECT * FROM BORROW_FILE_LINK WHERE BORROW_CODE = '" + borrowCode + "'";
        if (DBExecuteMgr.isExistsData(fileExistSql)) {
            Map fileMaps = DBExecuteMgr.ExecuteSelectAllSQL(fileExistSql);
            Map<Object, Object> fileMap = new HashMap<Object, Object>();
            String serverFilePath = "";
            for (int iNum = 1; iNum < fileMaps.size(); iNum++) {
                fileMap = (Map<Object, Object>)fileMaps.get(String.valueOf(iNum));
                serverFilePath = (String)fileMap.get("SERVER_FILE_PATH");
                if (BasicFileUtil.deleteFile(serverFilePath)) {
                    bRet = true;
                } else {
                    bRet = false;
                    break;
                }
            }
        } else {
            bRet = true;
        }
        return bRet;
    }

    private boolean UpdateFlag(DBExecuteMgr dbTran, String borrowCode) {
        boolean bRet = false;
        String selInfoSql = "SELECT * FROM BORROW_LINK_AJ WHERE BORROW_CODE = '" + borrowCode + "'";
        String upAjxxSql = "UPDATE LOAN_MAIN_AJXX SET FLAG = {:FLAG} WHERE AJ_CODE = '{:AJ_CODE}'";
        Map infoMaps = DBExecuteMgr.ExecuteSelectAllSQL(selInfoSql);
        Map<Object, Object> infoMap = new HashMap<Object, Object>();
        for (int iNum = 1; iNum < infoMaps.size(); iNum++) {
            infoMap = (Map<Object, Object>)infoMaps.get(String.valueOf(iNum));
            DBExecuteMgr.ExecuteUpdateSQL(BasicParamString.getParseString(upAjxxSql, infoMap));
        }
        bRet = true;
        return bRet;
    }
}
