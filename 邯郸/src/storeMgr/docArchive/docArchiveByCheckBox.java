package storeMgr.docArchive;

import basic.BasicStringUtil;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import storeMgr.util.GetBusiUtil;
import storeMgr.util.StrCutUtil;

import java.util.HashMap;
import java.util.Map;

public class docArchiveByCheckBox implements customBasicSqlRunInterface{
	private String actionMessage;
	@Override
	public int sqlExecute(RSMemoryMgr rsMgr, String arg1) {
		//拿到参数去进行操作
		String createMan = rsMgr.getRowChangeSqlParseValue("log", "user");
		String ajType = rsMgr.getRowChangeSqlParseValue("row", "AJ_TYPE");
		String ajYear = rsMgr.getRowChangeSqlParseValue("row", "AJ_YEAR");
		String getBranch = rsMgr.getRowChangeSqlParseValue("row", "GET_BRANCH");
		String wkblCode = rsMgr.getRowChangeSqlParseValue("row", "WKBL_CODE");
		String preWkblCode = rsMgr.getRowChangeSqlParseValue("row", "PRE_ARCHIVE_CODE");
		String flowId = rsMgr.getRowChangeSqlParseValue("row", "FLOW_ID");
		String wkblFlag = rsMgr.getRowChangeSqlParseValue("row", "WKBL_FLAG");

		System.out.println(createMan);
		
		if (BasicStringUtil.isNotNullString(ajType, ajYear, getBranch))
		{
			Map reqMap = new HashMap();

			reqMap.put("CREATE_MAN", createMan);
			reqMap.put("WKBL_CODE", wkblCode);
			reqMap.put("PRE_ARCHIVE_CODE", preWkblCode);
			reqMap.put("AJ_TYPE", ajType);
			reqMap.put("FLOW_ID", flowId);
			reqMap.put("WKBL_FLAG", wkblFlag);

			//获取年限和密级
			if (StrCutUtil.getAjSaveTime(rsMgr.dbExecTran, reqMap))
			{
				reqMap.get("DOC_SAVE");

				//拼接档号
				if (GetBusiUtil.getArchiveCode(rsMgr.dbExecTran, reqMap, getBranch, ajType, ajYear))
				{
					rsMgr.tmpValueMap.put("TMP_ARCHIVE_BILL_CODE", reqMap.get("ARCHIVE_BILL_CODE"));

					rsMgr.actionMessage(this.actionMessage);
				}
				else
				{
					this.actionMessage = "产生归档批次信息失败!";
				}
			}
			else
			{
				this.actionMessage = "查询档案基础信息失败!";
			}
		}
		else
		{
			rsMgr.actionMessage("系统中参数为空!");
		}

		return 0;
	}

}
