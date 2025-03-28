package netsmart.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.Map;

public class UpdateDataEtl implements EtlCustomRunInterface
{
	Logger logger = Logger.getLogger(getClass());

	@Override
	public int etlRun(EtlField field)
	{
		DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(UpdateDataEtl.class.getName());
		String selSql = "SELECT FIELD01,AJ_CODE FROM LOAN_MAIN_AJXX WHERE SZ_FIELD01 IS NULL ORDER BY FIELD01";

		if (BasicStringUtil.isNotNullString(field.etlRunDesc))
		{
			selSql = "SELECT FIELD01,AJ_CODE FROM LOAN_MAIN_AJXX WHERE SZ_FIELD01 IS NULL AND FIELD01='" + field.etlRunDesc + "' ORDER BY FIELD01";
		}

		logger.info("selSql:" + selSql);

		BasicLoadDbDynamicFileUtil fileUtil = new BasicLoadDbDynamicFileUtil(dbExecute, UpdateDataEtl.class.getName());
		if (fileUtil.loadDbData(selSql, 200))
		{
			Map fieldMap = null;
			while (fileUtil.hasNext())
			{
				fieldMap = fileUtil.next();
				if (fieldMap != null)
				{
					String fieldValue = dbExecute.getFirstSQLFieldValue("SELECT DISTINCT FIELD06 FROM MLAJXX WHERE FIELD01='" + fieldMap.get("FIELD01") + "'");

					dbExecute.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD01='" + fieldValue + "',SZ_FIELD01='" + fieldMap.get("FIELD01") + "' WHERE AJ_CODE='" + fieldMap.get("AJ_CODE") + "'");
				}
			}
		}

		return 1;
	}
}