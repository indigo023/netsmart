package netsmart.etl;

import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShouYeGetDataEtl implements EtlCustomRunInterface
{

	private Logger logger = Logger.getLogger(ShouYeGetDataEtl.class.getName());

	@Override
	public int etlRun(EtlField arg0)
	{

		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

		getHomePageData(dbTran);

		return 0;
	}

	private boolean getHomePageData(DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		
		// 办理档案业务汇总(非个人)
		String bldaywhz = "bldaywhz";
		String dataType = "bing_chart";
		String userType = "1";
		if(!getBldaywhzDataUtil(bldaywhz, dataType, userType, dbTran))
		{
			return false;
		}

		// 系统存储使用情况统计
//		GetCunchuData();
		
		
		
		// 系统接口调用情况统计
		
		
		
		// 每年各渠道档案来源情况
		
		

		// 各中心档案归档情况
		String getGzxdagdqkData = getGzxdagdqkDataUtil(dbTran);
//		[{a=1;b=2;c=3},{a=1;b=2;c=3}]
		
		return retFlag;
	}
	
//	private String GetCunchuData(DBExecuteTranMgr dbTranMgr)
//  {
//    String batchPath = docServerConfig.getConfigString("destPath");
//    if (BasicFileUtil.isExistFolder(batchPath))
//    {
//      File file = new File(batchPath);
//      long totalSpace = file.getTotalSpace();
//      long freeSpace = file.getFreeSpace();
//      long usedSpace = totalSpace - freeSpace;
//      DataMonitorController.SYS_STORE_MAP.put("SPACE_TOTAL", totalSpace / 1024L / 1024L / 1024L + "G");
//      DataMonitorController.SYS_STORE_MAP.put("SPACE_FREE", freeSpace / 1024L / 1024L / 1024L + "G");
//      DataMonitorController.SYS_STORE_MAP.put("SPACE_USED", usedSpace / 1024L / 1024L / 1024L + "G");
//      DataMonitorController.SYS_STORE_MAP.put("SPACE_PATH", batchPath);
//      DataMonitorController.SYS_STORE_MAP.put("MONITOR_DATE", BasicDateUtil.getCurrentDateString());
//      String inSql = "INSERT INTO MONITOR_SPACE_INFO(ID,MONITOR_DATE,SPACE_TOTAL,SPACE_FREE,SPACE_USED,SPACE_PATH)VALUES(S_MONITOR_SPACE_INFO.NEXTVAL,'{:MONITOR_DATE}','{:SPACE_TOTAL}','{:SPACE_FREE}','{:SPACE_USED}','{:SPACE_PATH}')";
//      if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, DataMonitorController.SYS_STORE_MAP))) {
//        logger.info("1001-更新存储情况出错！" + BasicParamString.getParseString(inSql, DataMonitorController.SYS_STORE_MAP));
//      }
//    }
//    else
//    {
//      logger.info("1000-batch文件路径不存在！");
//    }
//  }
	
	
	// 各中心档案归档情况
	private String getGzxdagdqkDataUtil(DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;
		Map allDataMap = dbTran.ExecuteSelectAllSQL(" select code,name,ownstring  from basic_branch_info where code in ('test','001','0101') ");
		Map tempMap = new HashMap();
		String dengjiCount = "";
		String zhuangheCount = "";
		String dengjiSql = "";
		String zhuangheSql = "";
		List dataList = new ArrayList();
		for(int i=1 ;i<allDataMap.size();i++)
		{
			tempMap = (Map) allDataMap.get(String.valueOf(i));
			dengjiSql = " select count(1)  from loan_main_ajxx where  flag >= '10'  and date_format(create_time,'%Y') = date_format(now(),'%Y') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like '"+tempMap.get("OWNSTRING")+"%')";
			zhuangheSql = " select count(1)  from loan_main_ajxx where  flag >= '30'  and date_format(create_time,'%Y') = date_format(now(),'%Y') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like '"+tempMap.get("OWNSTRING")+"%')";
			
			Map retMap = new HashMap();
			retMap.put("dengji_count", dbTran.getFirstSQLFieldValue(dengjiSql));
			retMap.put("zhuanghe_count", dbTran.getFirstSQLFieldValue(zhuangheSql));
			retMap.put("jigou_name", tempMap.get("NAME"));
			dataList.add(retMap);
		}
		
		//完整sql为：
//		select 
//		(select count(1) bb  from loan_main_ajxx where  flag >= '10'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='01')) ) dengji_count,
//		(select count(1) bb  from loan_main_ajxx where  flag >= '30'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='01')) ) zhuanghe_count,
//		(select name from basic_branch_info where code ='01') name from dual 
//		union 
//		select 
//		(select count(1) bb  from loan_main_ajxx where  flag >= '10'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='0101')) ) dengji_count,
//		(select count(1) bb  from loan_main_ajxx where  flag >= '30'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='0101')) ) zhuanghe_count,
//		(select name from basic_branch_info where code ='0101') name from dual 
//		union 
//		select 
//		(select count(1) bb  from loan_main_ajxx where  flag >= '10'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='1649')) ) dengji_count,
//		(select count(1) bb  from loan_main_ajxx where  flag >= '30'  and date_format(create_time,'YYYY') = date_format(now(),'YYYY') and   aj_scanbranch in (select branch_code from basic_branch_info where ownstring like (select ownstring || '%' from basic_branch_info where code ='1649')) ) zhuanghe_count,
//		(select name from basic_branch_info where code ='1649') name from dual 
//		;

		
		
		JSONObject obj = JSONObject.fromObject(dataList);
		return obj.toString();
	}
	
	
	
	// 办理档案业务汇总(非个人)
	private boolean getBldaywhzDataUtil(String bldaywhz, String dataType, String userType, DBExecuteTranMgr dbTran)
	{
		boolean retFlag = false;

		// select count(1) GJYW from loan_main_ajxx where ownstring like
		// '2487-2488%' and date_format(create_time,'YYYY') >=
		// date_format(now(),'YYYY') and aj_scanman = '{:USER_CODE}'
		// select count(1) TQYW from loan_main_ajxx where ownstring like
		// '2487-2520%' and date_format(create_time,'YYYY') >=
		// date_format(now(),'YYYY') and aj_scanman = '{:USER_CODE}'
		// select count(1) DKYW from loan_main_ajxx where ownstring like
		// '2487-2553%' and date_format(create_time,'YYYY') >=
		// date_format(now(),'YYYY') and aj_scanman = '{:USER_CODE}'
		// select count(1) CWYW from loan_main_ajxx where ownstring like
		// '2487-2564%' and date_format(create_time,'YYYY') >=
		// date_format(now(),'YYYY') and aj_scanman = '{:USER_CODE}'
		// select count(1) WSYW from loan_main_ajxx where ownstring like '1-%'
		// and date_format(create_time,'YYYY') >= date_format(now(),'YYYY') and
		// aj_scanman = '{:USER_CODE}'

		String selsql = "select (select count(1) GJYW from loan_main_ajxx where  ownstring like '2487-2488%'  and date_format(create_time,'%Y') >= date_format(now(),'%Y') ) GJYW , "
				+ " (select count(1) DKYW from loan_main_ajxx where  ownstring like '2487-2553%'  and date_format(create_time,'%Y') >= date_format(now(),'%Y')) DKYW , "
				+ " (select count(1) TQYW from loan_main_ajxx where  ownstring like '2487-2520%'  and date_format(create_time,'%Y') >= date_format(now(),'%Y')) TQYW , "
				+ " (select count(1) CWYW from loan_main_ajxx where  ownstring like '2487-2564%'  and date_format(create_time,'%Y') >= date_format(now(),'%Y')) CWYW , "
				+ " (select count(1) WSYW from loan_main_ajxx where  ownstring like '1-%'  and date_format(create_time,'%Y') >= date_format(now(),'%Y')) WSYW " + " FROM DUAL ";

		Map dataMap = dbTran.getSelectSQLFieldMap(selsql);
		
		
		JSONObject obj = JSONObject.fromObject(dataMap);
		String insertSql = "INSERT INTO BASIC_TONGJI_DATA_INFO (DATE_YEAR,CREATE_TIME,SOURCE_TYPE,DATA_TYPE,USER_TYPE, SOURCE_DATA) VALUES (date_format(now(),'%Y'), now() ,'" + bldaywhz + "' ,'" + dataType + "' , '" + userType + "', '" + obj.toString() + "') ";
		if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
		{
			logger.info("办理档案业务汇总-全年-数据记录成功！");
			retFlag = true;
		} else
		{
			logger.error("办理档案业务汇总-全年-数据记录失败！:insertSql："+insertSql);
		}
		
		

		return retFlag;
	}

}
