package netsmart.jiaojie.custom;

import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import javax.servlet.http.HttpSession;

public class JiaojieTuihuiCustom
        implements customBasicSqlRunInterface
{
    public int sqlExecute(RSMemoryMgr rsMgr, String arg1)
    {
        DBExecuteTranInterface dbTranMgr = rsMgr.dbExecTran;

        String id = rsMgr.getRowChangeSqlParseValue("row", "ID");

        HttpSession session = rsMgr.rsHttpServletRequest.getSession();
        String userCode = (String)session.getAttribute("SessionUserCode");
//        String userBranchCode = (String)session.getAttribute("SessionUserBranchCode");

//        String ajCount = dbTranMgr.getFirstSQLFieldValue("select count(1) from loan_main_ajxx where handtake_wkbl = '" + id + "'");

        int num2 = dbTranMgr.ExecuteUpdateSQL("DELETE FROM NEW_DOC_HANDTAKE_WKBL WHERE OPER_FLAG=10 AND ID='" + id + "' ");

        int num = dbTranMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=0,HANDTAKE_WKBL=NULL WHERE HANDTAKE_WKBL='" + id + "'");

            dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME)  select aj_code,'" +
                userCode + "',aj_name,'20',sysdate from loan_main_ajxx where handtake_wkbl = '" + id + "'");

        if ((num2 > 0) && (num > 0))
        {
            return 1;
        }

        return 0;
    }
}