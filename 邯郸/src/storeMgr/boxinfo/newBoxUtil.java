package storeMgr.boxinfo;

import basic.BasicClass;
import basic.BasicDateUtil;
import basic.BasicParamString;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import storeMgr.util.GetBusiUtil;

import java.util.Map;

public class newBoxUtil extends BasicClass
{
	static final Logger logger = Logger.getLogger("saleMgr.purchase.PurchaseUtil");

	@Override
	public String getClassName()
	{
		return "storeMgr.boxinfo.newBoxUtil";
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public boolean getBatchArchive(RSMemoryMgr rsMgr, Map allTmpMap, String getBranch, String ajType)
	{
		boolean bRet = false;

		String insSql = "INSERT INTO DOC_BOX_WKBL(BOX_ID,DOC_TYPE,BRANCH_CODE,BOX_DATE,BOX_FLAG,ARCHIVE_NO,CREATEMAN) VALUES('{:BOX_ID}','{:DOC_TYPE}','{:BRANCH_CODE}','{:BOX_DATE}',0,'{:ARCHIVE_CODE}','{:log.user}')";
		String selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE ARCHIVE_CODE='{:ARCHIVE_CODE}' AND FLAG IN (700,900) ORDER BY DOC_DOCCODE";
		String updSql1 = "UPDATE LOAN_MAIN_AJXX SET BOX_WKBL='{:BOX_ID}',FLAG=700,BOX_DOC_POS={:BOX_DOC_POS} WHERE AJ_CODE='{:AJ_CODE}'";
		String updSql2 = "UPDATE DOC_BOX_WKBL SET DOC_COUNT={:AJXX_COUNT},MAX_COUNT={:AJXX_COUNT},BOX_FLAG=2 WHERE BOX_ID='{:BOX_ID}' ";
		String updSql3 = "UPDATE ARCHIVE_WKBL SET WKBL_FLAG=700 WHERE ARCHIVE_CODE='{:ARCHIVE_CODE}' AND WKBL_FLAG IN (700,900) ";
		System.out.println("getBatchArchive");
		
		if (GetBusiUtil.getBoxId(rsMgr, allTmpMap, getBranch)) 
		{
			System.out.println("getBranch:" + getBranch);
			allTmpMap.put("BOX_DATE", BasicDateUtil.getCurrentDateString());
			allTmpMap.put("DOC_TYPE", rsMgr.dbExecTran.getFirstSQLFieldValue("SELECT BOXTYPE_CODE FROM BASIC_BOX_TYPE_DOC WHERE DOCTYPE_CODE='" + ajType + "'"));
			allTmpMap.put("BRANCH_CODE", getBranch);

			System.out.println("insSql::" + rsMgr.rowChangeSqlParse(BasicParamString.getParseString(insSql, allTmpMap)));

			if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(rsMgr.rowChangeSqlParse(BasicParamString.getParseString(insSql, allTmpMap))))
			{
				Map allSQL = rsMgr.dbExecTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selSql, allTmpMap));
				Map tmpMap = null;
				
				for (int i = 1; i < allSQL.size(); i++)
				{
					tmpMap = (Map)allSQL.get(String.valueOf(i));
					tmpMap.put("BOX_DOC_POS", String.valueOf(i));
					if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql1, tmpMap, allTmpMap)))
					{
						
						System.out.println("修改案卷信息成功！");
						bRet = true;
					}
					else
					{
						System.out.println("修改案卷信息失败！");
						bRet = false;
						break;
					}
				}

				if (bRet)
				{
					int ajxxCount = allSQL.size() - 1;
					allTmpMap.put("AJXX_COUNT", String.valueOf(ajxxCount));
					
					System.out.println(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}下的案件信息成功!", allTmpMap));
					
					if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql2, allTmpMap))) 
					{
						System.out.println(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}中的案件数量成功!", allTmpMap));
						
						if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updSql3, allTmpMap))) 
						{
							System.out.println(BasicParamString.getParseString("更新归档号{:ARCHIVE_CODE}中的单据状态成功!", allTmpMap));
							bRet = true;
						}
						else
						{
							System.out.println(BasicParamString.getParseString("更新归档号{:ARCHIVE_CODE}中的单据状态失败!", allTmpMap));
							bRet = false;
							actionMessage(BasicParamString.getParseString("更新归档号{:ARCHIVE_CODE}中的单据状态失败!", allTmpMap));
						}
					}
					else
					{
						System.out.println(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}中的案件数量失败!", allTmpMap));
						bRet = false;
						actionMessage(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}中的案件数量失败!", allTmpMap));
					}
				}
				else
				{
					System.out.println(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}下的案件信息失败!", allTmpMap));
					bRet = false;
					actionMessage(BasicParamString.getParseString("更新档案盒{:ARCHIVE_CODE}下的案件信息失败!", allTmpMap));
				}
			}
			else
			{
				System.out.println(BasicParamString.getParseString("档号{:ARCHIVE_CODE}产生档案盒失败!", allTmpMap));
				bRet = false;
				actionMessage(BasicParamString.getParseString("档号{:ARCHIVE_CODE}产生档案盒失败!", allTmpMap));
			}
		}
		else
		{
			System.out.println(BasicParamString.getParseString("档号{:ARCHIVE_CODE}产生档案盒号失败!", allTmpMap));
			bRet = false;
			actionMessage(BasicParamString.getParseString("档号{:ARCHIVE_CODE}产生档案盒号失败!", allTmpMap));
		}

		return bRet;
	}
}