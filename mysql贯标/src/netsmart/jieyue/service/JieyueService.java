package netsmart.jieyue.service;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class JieyueService
{
	private final Logger logger = Logger.getLogger(JieyueService.class.getName());

	public boolean addJieyueData(String ajCodeData, String userCode, int borrowFlag)
	{
		boolean flag = false;
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		String ajCodeIn = "";
		if (BasicStringUtil.isNotNullString(ajCodeData))
		{
			ajCodeIn = ajCodeData.replace(",", "','");
			ajCodeIn = "'" + ajCodeIn + "'";
			String updSql = "UPDATE LOAN_MAIN_AJXX SET JIEYUE_DO_MAN='" + userCode + "',BORROW_FLAG='"+borrowFlag+"' WHERE AJ_CODE in (" + ajCodeIn + ")";
			if (dbTran.ExecuteUpdateSQL(updSql) > 0)
			{
				flag = true;
				this.logger.info("将档案加入到借阅池中成功！");
			}
			else
			{
				this.logger.error("将档案加入到借阅池中失败了！sql:" + updSql);
			}
		}
		else
		{
			this.logger.error("添加借阅时，传递的案卷编号为空！ajCodeData：" + ajCodeData);
		}

		return flag;
	}

	public String addJieyueAndAjxxData(String userCode, String backDate, String borrowBran, String borrowDate, String borrowMan, String borrowType, String docBranchCode, String operFlag, String operMan, String userType, int borrowFlag, String processKey)
	{
		boolean flag = false;
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		String fieldNextValue = databaseIDMgr.getFieldNextValue(dbTran, "DOC_BORROW_WKBL", "ID", "day", borrowDate + "-" + docBranchCode);
		String id = "300" + borrowDate + "-" + docBranchCode + "-" + BasicStringUtil.fillLeftString(fieldNextValue, 4, "0");

		if (dbTran.beginTran())
		{

			String borrowCount = dbTran.getFirstSQLFieldValue("select count(1) from loan_main_ajxx where BORROW_FLAG='"+borrowFlag+"' AND FLAG=30 and jieyue_do_man = '" + userCode + "' ");
			String insertSql = "insert into  DOC_BORROW_WKBL (PROCESS_KEY,ID,BACK_DATE,BORROW_BRAN,BORROW_COUNT,BORROW_DATE,BORROW_MAN,BORROW_TYPE,DOC_BRANCH_CODE,OPER_MAN,USER_TYPE,FLAG,OPER_FLAG) values  ('" +
					processKey + "','" + id + "','" + backDate + "','" + borrowBran + "'," + borrowCount + ",'" + borrowDate + "','" + borrowMan + "'," + borrowType + ",'" + docBranchCode + "','" + operMan + "','" + userType + "'," + borrowFlag + ",10)";
			if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
			{
				String insertJieyueMxSql = "insert into doc_borrow_ajxx (BORRWO_WKBL,ID, AJ_CODE, WKBL_DATE, BORROW_MAN,DOC_TYPE) select '" + id + "',s_doc_borrow_ajxx.nextval, AJ_CODE, '" + borrowDate + "', '" + borrowMan + "',AJ_TYPE from loan_main_ajxx where BORROW_FLAG='"+borrowFlag+"' AND FLAG=30 and jieyue_do_man = '" + userCode + "' ";
			    System.out.println(insertJieyueMxSql);
				if ( dbTran.ExecuteUpdateSQL(insertJieyueMxSql)> 0)
				{
					String sql="select * from loan_main_ajxx where BORROW_FLAG='"+borrowFlag+"' AND FLAG=30 and jieyue_do_man = '" + userCode + "'";
					Map fileMap = dbTran.ExecuteSelectAllSQL(sql);
					String ajCode="";
					if(fileMap!=null&&fileMap.size()>1){
						for (int j = 1; j < fileMap.size(); j++) {
							Map tempMap = new HashMap();
							tempMap = (Map) fileMap.get(String.valueOf(j));
							ajCode =  (String) tempMap.get("AJ_CODE");
							if(dbTran.ExecuteUpdateOnlyoneSQL("update LOAN_MAIN_AJXX set FLAG=35 WHERE  AJ_CODE='"+ajCode+"'")){
								flag = true;
							}else{
								this.logger.error("修改借阅案卷状态失败了！" + ajCode);
								flag = false;
								break;
							}
						}}

				}
				else
				{
					this.logger.error("添加借阅单明细数据失败了！" + insertJieyueMxSql);
				}
			}
			else
			{
				this.logger.error("添加借阅单数据失败了！" + insertSql);
			}

			if (flag)
			{
				dbTran.commitTran();
			}
			else
			{
				dbTran.roolbackTran();
			}
		}
		else
		{
			this.logger.error("开启数据库事物失败了");
		}

		if (flag)
		{
			return id;
		}

		return null;
	}

	public static void main(String[] args)
	{
		String abc = "123,1,23,456,";
		abc = "123";
		abc = abc.replace(",", "','");
		abc = "'" + abc + "'";

		System.out.println("abc:" + abc);
	}
}