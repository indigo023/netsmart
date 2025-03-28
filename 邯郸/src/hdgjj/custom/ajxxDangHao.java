package hdgjj.custom;

import basic.BasicParamString;
import basic.BasicStringUtil;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import weblogic.entitlement.util.Logger;

import java.util.Map;

public class ajxxDangHao implements customBasicSqlRunInterface{
	private  Logger logger = Logger.getLogger("hdgjj.custom.ajxxDangHao");
	@Override
	public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
		//获取档案编号
		String ajCode = rsMgr.getRowChangeSqlParseValue("req", "DOC_ID");
		System.out.println("ajCode:"+ajCode);
		String danflag =rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT DANGHAO FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"+ajCode+"' ");
		if(BasicStringUtil.isNotNullString(danflag)) {
			return 1;
		}
		//根据配置里面的字段去获取对应字段的值来作为档号的一部分
		Map temMap = rsMgr.dbExecTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"+ajCode+"'");
		//获取档案编码规则
//		String SelectSql = "SELECT ID,CENTER_CODE,MAJOR,CENTER_YEAR,RE_PERIOD,ORG,ODR FROM FILE_NUMBER WHERE AJ_TYPE='"+(String)temMap.get("AJ_TYPE")+"'";
		String SelectSql = "SELECT REGU_DESC FROM FILE_NUMBER WHERE AJ_TYPE='"+(String)temMap.get("AJ_TYPE")+"'";
		//获取档案规则里面的所有配置信息
		String  reguDesc = rsMgr.dbExecTran.getFirstSQLFieldValue(SelectSql);//{:QUANZHONGHAO}-DK.{:AJ_YEAR}-{:AJ_SAVETIME}-{:AJ_BRANCH}-
		String danghao="";//档号
		//获取全综号      表FILE_NUMBER中获取
		temMap.put("QUANZHONGHAO", "0216");
		//获取档案类型  AJ_TYPE  AJ_YEAR 档案门类代码.年度   表FILE_NUMBER中获取
		
		//获取保管期限的代码  SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}' 
		String reriod = rsMgr.dbExecTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT RE_PERIOD FROM CNF_DOC_SAVETIME WHERE CODE='{:AJ_SAVETIME}' ",temMap));
		if(BasicStringUtil.isNullString(reriod)) {
			reriod="D";
		}
		temMap.put("AJ_SAVETIME",reriod);
  
		//机构   SELECT SZM FROM BASIC_BRANCH_INFO
		String ajBranch = rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT SZM FROM BASIC_BRANCH_INFO  WHERE CODE='"+(String) temMap.get("AJ_BRANCH")+"'");
		temMap.put("AJ_BRANCH",ajBranch);
		//序号

		//先判断有没有档号在取出表里面，如果有先赋值拿出取出表值赋值 BasicParamString.getParseString()
		String fieldid = rsMgr.dbExecTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT FIELDID FROM DOCUMENT WHERE FIELDOTHERDESC='"+reguDesc+"' order by fieldid ",temMap));
		System.out.println("fieldid!!!!"+fieldid);
		if(BasicStringUtil.isNotNullString(fieldid)) {
			danghao=fieldid;
			System.out.println("danghao=fieldid;!!!!"+danghao);
			//删除记录的数据
			String DleSql = "DELETE FROM DOCUMENT WHERE FIELDID='"+danghao+"'";
			rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(DleSql);
		}else {
			//查询档案号后面的自增数
			String FIDESC =BasicParamString.getParseString(reguDesc,temMap);
			String number = database.databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "FILE_NUMBER", "danghao", "year", FIDESC);
			System.out.println("number:"+number);
			String rs_field = BasicStringUtil.fillLeftString(String.valueOf(number), 4, "0");
			danghao =FIDESC+rs_field;
			System.out.println("档号生成成功："+danghao);
		}
		//序号
		String xuhao = danghao.substring(danghao.length()-4,danghao.length());
		//设置档号进入ajxx表
		String updateSel = "UPDATE LOAN_MAIN_AJXX SET DANGHAO ='"+danghao+"' ,FIELD29='"+xuhao+"',FIELD28='"+BasicParamString.getParseString(reguDesc,temMap)+"'  WHERE AJ_CODE='"+ajCode+"'";
		boolean updatesql = rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(updateSel);
		if(updatesql) {
			System.out.println("档案号插入成功："+updatesql);
		}else {
			System.out.println("档案号插入失败："+updatesql);
			return 0;
		}
		
		return 1;
	}
}
