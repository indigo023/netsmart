package netsmart.caijipage;

import database.DbField;
import database.DbFieldSqlUtil;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxCreateInterface;
import storeMgr.doccreate.docAjxxJnxxCreateField;

import java.util.Map;

public class createAjxxSygnFieldUtil implements docAjxxCreateInterface
{

	static final Logger logger = Logger.getLogger(createAjxxSygnFieldUtil.class.getName());

	public Map paramExecute(docAjxxJnxxCreateField field)
	{
		
		String paramTableNameDesc = field.paramDesc;
		
//		String ajxxFlow = field.ajxxFlow;
//		String businessId = field.businessId;
//		logger.info("--------------ajxxFlow-------------:"+ajxxFlow);
//		logger.info("--------------businessId-------------:"+businessId);
		
		//档案创建成功以后，将案卷相关参数，插入到拟定的中间表中。
		String selSql = "select * from loan_main_ajxx where aj_code = '"+field.ajxxCode+"'";
		Map ajxxMap = field.dbTran.getSelectSQLFieldMap(selSql);
		String insertSql = "";
		if("TQ".equals(paramTableNameDesc))
		{
			insertSql = getInsetTqSql(ajxxMap);
		}
		else if("GJ".equals(paramTableNameDesc))
		{
			insertSql = getInsetGjSql(ajxxMap);
		}
		else if("DK".equals(paramTableNameDesc))
		{
			insertSql = getInsetDkSql(ajxxMap);
		}
		else if("KFS".equals(paramTableNameDesc))
		{
			insertSql = getInsetKfsSql(ajxxMap);
		}
		else
		{
			logger.info("当前类型，未设定中间表，不需要记表。");
		}
		
		logger.info("即将插入中间表最终sql为："+insertSql);
		
		if(!field.dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
		{
			logger.error("将参数记表时，失败了！"+insertSql);
		}
		
		
		return field.reqMap;
	}

	private String getInsetKfsSql(Map ajxxMap)
	{
		DbFieldSqlUtil dfs = new DbFieldSqlUtil("WZ_DA_KFS");
		dfs.addInsertField(new DbField("JKLX", "scan"));
		dfs.addInsertField(new DbField("YWLSH", (String) ajxxMap.get("FIELD01")));
		dfs.addInsertField(new DbField("YWLXDM", (String) ajxxMap.get("BUSINESS_CODE")));//类型代码
		dfs.addInsertField(new DbField("YWCSJGDM", (String) ajxxMap.get("AJ_BRANCH")));
		dfs.addInsertField(new DbField("YWBLJGDM", (String) ajxxMap.get("AJ_SCANBRANCH")));
		dfs.addInsertField(new DbField("CZGYZH", (String) ajxxMap.get("AJ_SCANMAN")));
		dfs.addInsertField(new DbField("YWLCJD", (String) ajxxMap.get("FLOW_CODE")));//流程节点
		dfs.addInsertField(new DbField("AJTM", (String) ajxxMap.get("AJ_NAME")));
		dfs.addInsertField(new DbField("YWRQ", "to_date('"+(String) ajxxMap.get("AJ_DATE")+"','YYYYMMDD')","DATE"));
		
		dfs.addInsertField(new DbField("LPBH", (String) ajxxMap.get("FIELD14")));
		dfs.addInsertField(new DbField("LPMC", (String) ajxxMap.get("FIELD15")));
		dfs.addInsertField(new DbField("XMBH", (String) ajxxMap.get("FIELD16")));
		dfs.addInsertField(new DbField("XMMC", (String) ajxxMap.get("FIELD17")));
		dfs.addInsertField(new DbField("KFSBH", (String) ajxxMap.get("FIELD18")));
		dfs.addInsertField(new DbField("KFSMC", (String) ajxxMap.get("FIELD19")));
		
		dfs.addInsertField(new DbField("CJSJ", "to_date('"+(String) ajxxMap.get("CREATE_TIME")+"','YYYY-MM-DD hh24:mi:ss')","DATE"));
		dfs.addInsertField(new DbField("LPDZ", (String) ajxxMap.get("FIELD23")));
		dfs.addInsertField(new DbField("SCAN_FLAG", "0"));
		dfs.addInsertField(new DbField("FINISH_FLAG", "0"));
		dfs.addInsertField(new DbField("DELETE_FLAG", "0"));
		return dfs.getInsertSql();

	}

	private String getInsetGjSql(Map ajxxMap)
	{
		DbFieldSqlUtil dfs = new DbFieldSqlUtil("WZ_DA_GJ");
		dfs.addInsertField(new DbField("JKLX", "scan"));
		dfs.addInsertField(new DbField("YWLSH", (String) ajxxMap.get("FIELD01")));
		dfs.addInsertField(new DbField("YWLXDM", (String) ajxxMap.get("BUSINESS_CODE")));//类型代码
		dfs.addInsertField(new DbField("YWCSJGDM", (String) ajxxMap.get("AJ_BRANCH")));
		dfs.addInsertField(new DbField("YWBLJGDM", (String) ajxxMap.get("AJ_SCANBRANCH")));
		dfs.addInsertField(new DbField("CZGYZH", (String) ajxxMap.get("AJ_SCANMAN")));
		dfs.addInsertField(new DbField("YWLCJD", (String) ajxxMap.get("FLOW_CODE")));//流程节点
		dfs.addInsertField(new DbField("AJTM", (String) ajxxMap.get("AJ_NAME")));
		dfs.addInsertField(new DbField("YWRQ", "to_date('"+(String) ajxxMap.get("AJ_DATE")+"','YYYYMMDD')","DATE"));
		dfs.addInsertField(new DbField("DWZH", (String) ajxxMap.get("FIELD05")));
		dfs.addInsertField(new DbField("DWMC", (String) ajxxMap.get("FIELD11")));
		
		dfs.addInsertField(new DbField("BLQD", (String) ajxxMap.get("FIELD10")));
		dfs.addInsertField(new DbField("YHHBDM", (String) ajxxMap.get("FIELD02")));
		dfs.addInsertField(new DbField("CJSJ", "to_date('"+(String) ajxxMap.get("CREATE_TIME")+"','YYYY-MM-DD hh24:mi:ss')","DATE"));
		dfs.addInsertField(new DbField("SCAN_FLAG", "0"));
		dfs.addInsertField(new DbField("FINISH_FLAG", "0"));
		dfs.addInsertField(new DbField("DELETE_FLAG", "0"));
		return dfs.getInsertSql();
		
	}

	private String getInsetDkSql(Map ajxxMap)
	{
		DbFieldSqlUtil dfs = new DbFieldSqlUtil("WZ_DA_DK");
		dfs.addInsertField(new DbField("JKLX", "scan"));
		dfs.addInsertField(new DbField("YWLSH", (String) ajxxMap.get("FIELD01")));
		dfs.addInsertField(new DbField("YWLXDM", (String) ajxxMap.get("BUSINESS_CODE")));//类型代码
		dfs.addInsertField(new DbField("YWCSJGDM", (String) ajxxMap.get("AJ_BRANCH")));
		dfs.addInsertField(new DbField("YWBLJGDM", (String) ajxxMap.get("AJ_SCANBRANCH")));
		dfs.addInsertField(new DbField("CZGYZH", (String) ajxxMap.get("AJ_SCANMAN")));
		dfs.addInsertField(new DbField("YWLCJD", (String) ajxxMap.get("FLOW_CODE")));//流程节点
		dfs.addInsertField(new DbField("AJTM", (String) ajxxMap.get("AJ_NAME")));
		dfs.addInsertField(new DbField("YWRQ", "to_date('"+(String) ajxxMap.get("AJ_DATE")+"','YYYYMMDD')","DATE"));
		dfs.addInsertField(new DbField("ZJHM", (String) ajxxMap.get("FIELD04")));
		dfs.addInsertField(new DbField("GRZH", (String) ajxxMap.get("FIELD06")));
		dfs.addInsertField(new DbField("DKJE", (String) ajxxMap.get("FIELD20")));//贷款金额
		dfs.addInsertField(new DbField("DKFFE", (String) ajxxMap.get("FIELD21")));//贷款发放额
		dfs.addInsertField(new DbField("DKQX", (String) ajxxMap.get("FIELD22")));//贷款期限
		dfs.addInsertField(new DbField("XMMC", (String) ajxxMap.get("FIELD17")));
		dfs.addInsertField(new DbField("DKZH", (String) ajxxMap.get("FIELD09")));
		dfs.addInsertField(new DbField("JKHTBH", (String) ajxxMap.get("FIELD08")));
		dfs.addInsertField(new DbField("BLQD", (String) ajxxMap.get("FIELD10")));
		dfs.addInsertField(new DbField("YHHBDM", (String) ajxxMap.get("FIELD02")));
		dfs.addInsertField(new DbField("CJSJ", "to_date('"+(String) ajxxMap.get("CREATE_TIME")+"','YYYY-MM-DD hh24:mi:ss')","DATE"));
		dfs.addInsertField(new DbField("DWZH", (String) ajxxMap.get("FIELD05")));
		dfs.addInsertField(new DbField("DWMC", (String) ajxxMap.get("FIELD11")));
		dfs.addInsertField(new DbField("SCAN_FLAG", "0"));
		dfs.addInsertField(new DbField("FINISH_FLAG", "0"));
		dfs.addInsertField(new DbField("DELETE_FLAG", "0"));
		return dfs.getInsertSql();
	}

	private String getInsetTqSql(Map ajxxMap)
	{
		DbFieldSqlUtil dfs = new DbFieldSqlUtil("WZ_DA_TQ");
		dfs.addInsertField(new DbField("JKLX", "scan"));
		dfs.addInsertField(new DbField("YWLSH", (String) ajxxMap.get("FIELD01")));
		dfs.addInsertField(new DbField("YWLXDM", (String) ajxxMap.get("BUSINESS_CODE")));//类型代码
		dfs.addInsertField(new DbField("YWCSJGDM", (String) ajxxMap.get("AJ_BRANCH")));
		dfs.addInsertField(new DbField("YWBLJGDM", (String) ajxxMap.get("AJ_SCANBRANCH")));
		dfs.addInsertField(new DbField("CZGYZH", (String) ajxxMap.get("AJ_SCANMAN")));
		dfs.addInsertField(new DbField("YWLCJD", (String) ajxxMap.get("FLOW_CODE")));//流程节点
		dfs.addInsertField(new DbField("AJTM", (String) ajxxMap.get("AJ_NAME")));
		dfs.addInsertField(new DbField("YWRQ", "to_date('"+(String) ajxxMap.get("AJ_DATE")+"','YYYYMMDD')","DATE"));
		dfs.addInsertField(new DbField("ZJHM", (String) ajxxMap.get("FIELD04")));
		dfs.addInsertField(new DbField("GRZH", (String) ajxxMap.get("FIELD06")));
		dfs.addInsertField(new DbField("DWZH", (String) ajxxMap.get("FIELD05")));
		dfs.addInsertField(new DbField("DWMC", (String) ajxxMap.get("FIELD11")));
		dfs.addInsertField(new DbField("TQJE", (String) ajxxMap.get("FIELD13")));
		dfs.addInsertField(new DbField("BLQD", (String) ajxxMap.get("FIELD10")));
		dfs.addInsertField(new DbField("YHHBDM", (String) ajxxMap.get("FIELD02")));
		dfs.addInsertField(new DbField("CJSJ", "to_date('"+(String) ajxxMap.get("CREATE_TIME")+"','YYYY-MM-DD hh24:mi:ss')","DATE"));
		dfs.addInsertField(new DbField("SCAN_FLAG", "0"));
		dfs.addInsertField(new DbField("FINISH_FLAG", "0"));
		dfs.addInsertField(new DbField("DELETE_FLAG", "0"));
		return dfs.getInsertSql();
	}

}
