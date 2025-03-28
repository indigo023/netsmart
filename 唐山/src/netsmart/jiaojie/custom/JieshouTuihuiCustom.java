package netsmart.jiaojie.custom;

import database.DBExecuteTranInterface;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import javax.servlet.http.HttpSession;

public class JieshouTuihuiCustom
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

        if("0".equals(dbTranMgr.getFirstSQLFieldValue("SELECT DANG_HAO_FLAG  FROM  LOAN_MAIN_AJXX WHERE HANDTAKE_WKBL =  '"+id+"'"))){
            int num2 = dbTranMgr.ExecuteUpdateSQL("UPDATE NEW_DOC_HANDTAKE_WKBL SET OPER_FLAG=10, RECV_COUNT=0, RECV_CHILD_ID=0, TAKE_DATE=NULL, TAKE_MAN=NULL,TAKE_BRANCHCODE=NULL WHERE OPER_FLAG=20 AND ID='" + id + "' ");

            int num = dbTranMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=10 WHERE HANDTAKE_WKBL='" + id + "'");

            dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME)  select aj_code,'" +
                    userCode + "',aj_name,'30',sysdate from loan_main_ajxx where handtake_wkbl = '" + id + "'");
            if ((num2 > 0) && (num > 0))
            {
                return 1;

            }
        }else {
            System.out.println("交接单"+id+"中档案已立卷,请先解卷取出!");
        }


        return 0;
    }
}