package netsmart.etl;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.util.Map;

public class DataMonitorGetDataEtl implements EtlCustomRunInterface
{
	private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr();

	@Override
	public int etlRun(EtlField etlField)
	{
		System.out.println("---DataMonitorGetDataEtl start---");

		Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
		String docParentId = (String) descMap.get("docParentId");

		DataMonitorUtil.GetStoreData(this.dbTranMgr);

		DataMonitorUtil.GetTotalDocData(this.dbTranMgr, docParentId);
		System.out.println("---DataMonitorGetDataEtl end---");

		return 1;
	}
}