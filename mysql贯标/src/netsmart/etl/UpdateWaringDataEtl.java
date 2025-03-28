package netsmart.etl;

import basic.BasicStringUtil;
import database.BasicDbResultUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Map;

/*
 * 预警功能，
 * 
	1:未登记 :   flag=0.
	2:未接收： flag=10.
	3:未立卷： flag=20  dang_hao=0.
	4:未装盒： flag=20  dang_hao=1.
	5. 库房人员能够看到的：
	统计 档案创建时间+保管期限的年月>当前时间 的档案。
	即为：
	5: 保管到期预警。

 */

public class UpdateWaringDataEtl implements EtlCustomRunInterface
{
	
	DBExecuteTranMgr dbTran = new DBExecuteTranMgr(UpdateWaringDataEtl.class.getName());
	public static final Logger log = Logger.getLogger(UpdateWaringDataEtl.class.getName());
	
	@Override
	public int etlRun(EtlField arg0)
	{
		// TODO Auto-generated method stub
		int retFlag = 0;
		log.info("-----更新人员预警信息功能开始运行-----");
		
		//先判断表是否存在，存在则删除
		String selsql = "select count(*) from user_objects where object_name = 'BASIC_YUJING_DATA_INFO'";
		String inf = dbTran.getFirstSQLFieldValue(selsql);
		if("1".equals(inf))
		{
			//删除表
			String delsql = "delete from BASIC_YUJING_DATA_INFO";
			dbTran.ExecuteUpdateSQL(delsql);
//			if(dbTran.ExecuteUpdateSQL(delsql)>0)
//			{
//				log.info("清空表数据成功！");
//			}
//			else
//			{
//				log.error("清空表数据失败！sql:delete from BASIC_YUJING_DATA_INFO");
//				return 0 ;
//			}
		}
		//循环users表，分用户进行数据插入
		dbTran.beginTran();
		
		Map sqlMap = dbTran.ExecuteSelectAllSQL("select ID,name from users");
		Map userMap = null;
		for (int i=1;i<sqlMap.size();i++)
		{
			userMap = (Map) sqlMap.get(String.valueOf(i));
			String userID = (String) userMap.get("ID");
			String userCode = (String) userMap.get("NAME");
			
			String getFlagCount = "select flag,DANG_HAO_FLAG,count(*) data_count from loan_main_ajxx where "
					+ "aj_branch in (SELECT CODE FROM  USERS_BRANCHS,BASIC_BRANCH_INFO  WHERE USER_ID='" + userID + "' AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID) "
					+ "group by flag,DANG_HAO_FLAG";
			
//			System.out.println("执行sql   " + getFlagCount);
			Map map = dbTran.ExecuteSelectAllSQL(getFlagCount);
			BasicDbResultUtil result = new BasicDbResultUtil(map);
			ArrayList arrayList = new ArrayList();
			arrayList.add("0");
			arrayList.add("10");
			arrayList.add("20");
			
			while (result.hasNext()) {
				Map nextMap = result.next();
				String data_count = (String)nextMap.get("DATA_COUNT");
				String flag = (String)nextMap.get("FLAG");
				String dangFlag = (String)nextMap.get("DANG_HAO_FLAG");
				
				if ((BasicStringUtil.isNotNullString(flag)) && (Integer.parseInt(data_count) != 0))
				{
					if (arrayList.contains(flag)) {
						String insertFlagCount = null;
						if (flag.equals("0"))
							insertFlagCount = "insert into BASIC_YUJING_DATA_INFO(ID,USER_CODE,WORK_FLAG,DATA_COUNT,DANG_HAO_FLAG,FLAG) values ((SELECT MAX(ID)+1 FROM BASIC_YUJING_DATA_INFO A),'" + userCode + "'," + 1 + "," + data_count + ",'" + dangFlag + "','" + flag + "')";
						else if (flag.equals("10"))
							insertFlagCount = "insert into BASIC_YUJING_DATA_INFO(ID,USER_CODE,WORK_FLAG,DATA_COUNT,DANG_HAO_FLAG,FLAG) values ((SELECT MAX(ID)+1 FROM BASIC_YUJING_DATA_INFO A),'" + userCode + "'," + 2 + "," + data_count + ",'" + dangFlag + "','" + flag + "')";
						else if ((flag.equals("20")) && (dangFlag.equals("0")))
							insertFlagCount = "insert into BASIC_YUJING_DATA_INFO(ID,USER_CODE,WORK_FLAG,DATA_COUNT,DANG_HAO_FLAG,FLAG) values ((SELECT MAX(ID)+1 FROM BASIC_YUJING_DATA_INFO A),'" + userCode + "'," + 3 + "," + data_count + ",'" + dangFlag + "','" + flag + "')";
						else if ((flag.equals("20")) && (dangFlag.equals("1"))) {
							insertFlagCount = "insert into BASIC_YUJING_DATA_INFO(ID,USER_CODE,WORK_FLAG,DATA_COUNT,DANG_HAO_FLAG,FLAG) values ((SELECT MAX(ID)+1 FROM BASIC_YUJING_DATA_INFO A),'" + userCode + "'," + 4 + "," + data_count + ",'" + dangFlag + "','" + flag + "')";
						}
//						System.out.println("执行sql  " + insertFlagCount);
						retFlag = 1;
						
						if(BasicStringUtil.isNotNullString(insertFlagCount))
						{
							if (!dbTran.ExecuteUpdateOnlyoneSQL(insertFlagCount)) {
								dbTran.roolbackTran();
								System.out.println("插入数据失败insertFlagCount:"+insertFlagCount);
								return 0;
							}
						}
					}
					
				}
				
			}
			
			
			
//			//查询数据插入到表中
//			String inssql = "insert into BASIC_YUJING_DATA_INFO_1 (FLAG,DANG_HAO_FLAG,DATA_COUNT,user_code) "
//					+ "select flag,DANG_HAO_FLAG,count(*) data_count,aj_scanman from loan_main_ajxx "
//					+ "where aj_scanman = '"+userCode+"' and flag in (0,10,20) and "
//					+ "aj_branch in (SELECT CODE FROM  USERS_BRANCHS,BASIC_BRANCH_INFO  WHERE USER_ID={:iduser} AND USERS_BRANCHS.BRANCH_ID=BASIC_BRANCH_INFO.ID) group by flag,DANG_HAO_FLAG,aj_scanman";
//			
//			int dataCount = dbTran.ExecuteUpdateSQL(inssql);
//			if(dataCount>0)
//			{
//				retFlag = 1;
//				log.info("成功插入"+dataCount+"条数据！");
//			}
//			else
//			{
//				log.error("数据插入失败！sql:"+inssql);
//			}
//			
			
		}
		System.out.println("全部的数据插入成功");
	    dbTran.commitTran();
		
		
		return retFlag;
			
	}
		

}
