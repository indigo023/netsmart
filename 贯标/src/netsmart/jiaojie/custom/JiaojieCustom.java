package netsmart.jiaojie.custom;

import database.DBExecuteTranInterface;
import httpvardefine.SessionDefine;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import javax.servlet.http.HttpSession;

public class JiaojieCustom implements customBasicSqlRunInterface
{
	@Override
	public int sqlExecute(RSMemoryMgr rsMgr, String arg1)
	{
		DBExecuteTranInterface dbTranMgr = rsMgr.dbExecTran;

		String id = rsMgr.getRowChangeSqlParseValue("row", "ID");

		HttpSession session = rsMgr.rsHttpServletRequest.getSession();
		String userCode = (String)session.getAttribute(SessionDefine.UserCode);
		String userBranchCode = (String)session.getAttribute(SessionDefine.UserBranchCode);

		String ajCount  = dbTranMgr.getFirstSQLFieldValue("select count(1) from loan_main_ajxx where handtake_wkbl = '"+id+"'");
		
		int num2 = dbTranMgr.ExecuteUpdateSQL("UPDATE NEW_DOC_HANDTAKE_WKBL SET OPER_FLAG=20, RECV_COUNT="+ajCount+", RECV_CHILD_ID="+ajCount+", TAKE_DATE=SYSDATE, TAKE_MAN='" + userCode + "',TAKE_BRANCHCODE='" + userBranchCode + "' WHERE OPER_FLAG=10 AND ID='" + id + "' ");

		
		int num = dbTranMgr.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET FLAG=20 WHERE HANDTAKE_WKBL='" + id + "'");
		
		//20210805修改，档案全生命周期记录
		dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into loan_main_mark_log (AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME) "
				+ " select aj_code,'"+userCode+"',aj_name,'40',sysdate from loan_main_ajxx where handtake_wkbl = '" +id+ "'");
		
		if (num2 > 0 && num > 0)
		{
			return 1;
		}

		return 0;
	}
}