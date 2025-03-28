package netsmart.etl;

import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * 对变更了机构的用户，重新进行数据机构同步变动。
 * @author Administrator
 *
 */
public class SygnUserChangeBranchEtl implements EtlCustomRunInterface
{

	private final Logger logger = Logger.getLogger(SygnUserChangeBranchEtl.class.getName());
	
	@Override
	public int etlRun(EtlField arg0)
	{
		logger.info("----------开始-------------用户机构代码检查更新etl--------");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		String selSql = "select sfzh,jgbm from whgjj_user_info";
		Map dataAllMap = dbTran.ExecuteSelectAllSQL(selSql);
		
		if(dataAllMap.size()>1)
		{
			Map tempMap = new HashMap();
			for(int i=1;i<dataAllMap.size();i++)
			{
				logger.info("循环用户个数："+i);
				tempMap = (Map) dataAllMap.get(i);
				if(dbTran.isExistsData("select name from users where name = '"+tempMap.get("sfzh")+"' "))
				{
					if(!dbTran.isExistsData("select name from users where name = '"+tempMap.get("sfzh")+"' and branch_code = '"+tempMap.get("jgbm")+"' "))
					{
						String updateSql = "update users set branch_code = '"+tempMap.get("jgbm")+"' where name = '"+tempMap.get("sfzh")+"' ";
						if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
						{
							logger.info("更新一个用户机构成功，tempMap："+tempMap);
						}
						else
						{
							logger.info("同步变更用户机构失败了，updateSql:"+updateSql);
							return 0;
						}
					}
					else
					{
						logger.info("该用户正常，无需变更！tempMap:"+tempMap);
					}
				}
				else
				{
					logger.info("该用户未同步，不需变更。tempMap:"+tempMap);
				}
			}
		}
		
		logger.info("----------结束-----------用户机构代码检查更新etl--------");		
		
		return 0;
	}
	
	
	
	
}
