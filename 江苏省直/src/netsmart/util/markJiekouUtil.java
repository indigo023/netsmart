package netsmart.util;

import basic.BasicDateUtil;
import database.DBExecuteTranMgr;

public class markJiekouUtil
{
	
	public static boolean markRequestJieKou(String jklx, String desc)
	{
		boolean flag = false;
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		String id = dbTran.getSequence("S_BASIC_JIEKOU_MARK_INFO");
		String markDate = BasicDateUtil.getCurrentDateString();
		String markSql = "insert into basic_jiekou_mark_info (id,create_time,jklx,mark_date,jkmc) values ("+id+",NOW(),'"+jklx+"','"+markDate+"','"+desc+"')";
		flag = dbTran.ExecuteUpdateOnlyoneSQL(markSql);
		if(!flag)
		{
			System.out.println("netsmart.util.markJiekouUtil  记录接口调用失败了！");
		}
		return flag;
	}
	
}
