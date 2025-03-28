package hdgjj.custom;

import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import weblogic.entitlement.util.Logger;

import java.util.Map;

public class ajxxDangHaojilu implements customBasicSqlRunInterface{
	private  Logger logger = Logger.getLogger("hdgjj.custom.ajxxDangHaojilu");
	@Override
	public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
		
		System.out.println("进入");
		//获取档案编号DOC_ID
		String ajCode = rsMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
		System.out.println("ajCode:"+ajCode);
		String SelectSql = "SELECT FIELD29,FIELD30 FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"+ajCode+"'";
		//获取档案规则里面的所有配置信息
		Map reMap = rsMgr.dbExecTran.getSelectSQLFieldMap(SelectSql);
		String field29=(String) reMap.get("FIELD28");
		String danghao=(String) reMap.get("DANGHAO");
		String id = rsMgr.dbExecTran.getSequence("S_DOCUMENT");
		//根据档案编号找到对应的FIELD29,FIELD30的数据，然后放入记录表中DOCUMENT
		String InSelql= "INSERT INTO  DOCUMENT (ID,FIELDID,FIELDOTHERDESC) VALUES ('"+id+"','"+danghao+"','"+field29+"')";
		boolean flag_field =rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(InSelql);
		if(!flag_field) {
			System.out.println("档号记录失败");
			return 0;
		}else {
			boolean jl =rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET  DANGHAO='',FIELD28='',FIELD29='' WHERE  AJ_CODE='"+ajCode+"' ");
		}
		return 1;
	}
}
