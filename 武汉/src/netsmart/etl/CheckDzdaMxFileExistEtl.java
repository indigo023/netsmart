package netsmart.etl;

import basic.BasicParamString;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class CheckDzdaMxFileExistEtl implements EtlCustomRunInterface
{

	private Logger logger = Logger.getLogger(CheckDzdaMxFileExistEtl.class.getName());
	
	@Override
	public int etlRun(EtlField arg0)
	{
		logger.info("------------检查每天的业务明细是否有对应的档案数据----开始---------------");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		
		String selSql = "select field01,business_code from BASIC_GUIDANG_MX_INFO where flag in ('0','2')";
		Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
		if(dataAllMap.size()>1)
		{
			Map tempMap = new HashMap();
			String selAjSql = "select aj_code from loan_main_file where aj_code =( select aj_code from loan_main_ajxx where field01 ='{:FIELD01}' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE ='{:BUSINESS_CODE}'))) ";
			String updateSql = "";
			for(int i=1;i<dataAllMap.size();i++)
			{
				tempMap = (Map) dataAllMap.get(String.valueOf(i));
				selAjSql = BasicParamString.getParseString(selAjSql, tempMap);
				if(dbTran.isExistsData(selAjSql))
				{
					updateSql = BasicParamString.getParseString("update BASIC_GUIDANG_MX_INFO set flag ='1' where field01 = '{:FIELD01}' and business_code ='{:BUSINESS_CODE}' ", tempMap);
					if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
					{
						logger.info("记录--存在--数据状态成功一次！");
					}
					else
					{
						logger.error("数据状态更新失败了！updateSql:"+updateSql);
						return 0;
					}
				}
				else
				{
					updateSql = BasicParamString.getParseString("update BASIC_GUIDANG_MX_INFO set flag ='2' where field01 = '{:FIELD01}' and business_code ='{:BUSINESS_CODE}' ", tempMap);
					if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
					{
						logger.info("记录--不存在--数据状态成功一次！");
					}
					else
					{
						logger.error("数据状态更新失败了！updateSql:"+updateSql);
						return 0;
					}
				}
				
			}
			
		}
		else
		{
			logger.info("没有需要处理的数据，sql:"+selSql);
		}
		
		
		
		
		
		
		
		
		
		logger.info("------------检查每天的业务明细是否有对应的档案数据----结束---------------");
		
		
		return 0;
	}

}
