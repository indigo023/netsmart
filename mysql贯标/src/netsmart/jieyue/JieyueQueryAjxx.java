package netsmart.jieyue;


import basic.BasicStringUtil;
import database.DBExecuteTranMgr;

public class JieyueQueryAjxx
{
	public boolean queryManagerInfo(String ajCode,String userCode)
	{
		boolean flag = false;
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		//判断该笔档案是否在电子借阅单中，并且已经审批通过。那么我们就直接查询放心。
		String selSql = "select id from doc_borrow_wkbl where BORROW_MAN='"+userCode+"' and id =(select ID from doc_borrow_ajxx where aj_code = '"+ajCode+"' and id in (select id from doc_borrow_wkbl where flag =20 and oper_flag = 30 and (str_to_date(back_date,'%Y%m%d') - now())>0 )) and flag =20  and oper_flag = 30  and (str_to_date(back_date,'%Y%m%d') - now())>0 ";
		String jieyuedanId = dbTran.getFirstSQLFieldValue(selSql);
		
		if(BasicStringUtil.isNotNullString(jieyuedanId))
		{
			System.out.println("该笔档案存在于已审批通过并在借阅期限内的电子借阅单中，可正常查看！");
			flag = true;
		}
		else
		{
			System.out.println("该笔档案不在已审批通过并在借阅期限内的电子借阅单中，无权查看！");
		}
		return flag;
	}
}
