package storeMgr.util;

import basic.BasicInterfaceUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;

import java.util.Map;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class MakeArchiveCodeUtil
{
	public String actionMessage;

	/**
	 * 
	 * @param dbTran
	 * @param reqMap
	 * @return
	 */
	public boolean getArchiveOtherDesc(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getReguSql = "SELECT ITEM_ORDER,REGU_DESC,REGU_CLASS,CLASS_DESC FROM ARCHIVE_REGULATION WHERE AJ_TYPE='{:AJ_TYPE}' AND REGU_TYPE=0 ORDER BY ITEM_ORDER ASC ";
		
		if (GetBusiUtil.getDocCodeByBusiness(dbTran, reqMap)) 
		{
			reqMap.put("BUSINESS_CODE", reqMap.get("DOC_CODE"));
		}
		else 
		{
			this.actionMessage = "获取不到归档代码标识!";
			return false;
		}

		Map reguMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(getReguSql, reqMap));

		Map tmpMap = null;

		String reguDesc = null;
		String reguClass = null;
		String classDesc = null;

		reqMap.put("ARCHIVE_OTHER_DESC", "");

		System.out.println("reqMap:=="+reqMap);
		for (int iNum = 1; iNum < reguMap.size(); iNum++)
		{
			tmpMap = (Map)reguMap.get(String.valueOf(iNum));

			reguDesc = (String)tmpMap.get("REGU_DESC");
			reguClass = (String)tmpMap.get("REGU_CLASS");
			classDesc = (String)tmpMap.get("CLASS_DESC");

			if (makeResult(reqMap, reguClass, reguDesc, classDesc))
			{
				bRet = true;
			}
			else
			{
				bRet = false;
			}
		}

		return bRet;
	}

	public boolean getArchiveFieldId(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getReguSql = "SELECT ITEM_ORDER,REGU_DESC,REGU_CLASS,CLASS_DESC FROM ARCHIVE_REGULATION WHERE AJ_TYPE='{:AJ_TYPE}' AND REGU_CLASS='fieldId' ";
		getReguSql = getReguSql + " ORDER BY ITEM_ORDER ASC ";

		Map reguMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getReguSql, reqMap));

		String reguDesc = (String)reguMap.get("REGU_DESC");
		String classDesc = (String)reguMap.get("CLASS_DESC");

		String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);

		if (BasicStringUtil.isNotNullString(resultDesc))
		{
			if (resultDesc.length() <= BasicNumberUtil.getNumber(classDesc))
			{
				resultDesc = BasicStringUtil.fillLeftString(resultDesc, BasicNumberUtil.getNumber(classDesc), "0");
			}
			
			resultDesc = (String)reqMap.get("ARCHIVE_OTHER_DESC") + "-" + resultDesc;

			if (BasicStringUtil.isNotNullString(resultDesc))
			{
				reqMap.put("ARCHIVE_CODE", resultDesc);
				bRet = true;
			}
		}

		return bRet;
	}

	public boolean makeResult(Map reqMap, String className, String reguDesc, String classDesc)
	{
		boolean bRet = false;

		if (BasicStringUtil.isNotNullString(className))
		{
			Object[] methodArgs = { reqMap, reguDesc, classDesc };
			//反射
			bRet = BasicInterfaceUtil.RunMethodReturnBoolean(className, "makeResult", methodArgs);
		}
		else
		{
			//对map进行解析
			String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
			resultDesc = (String)reqMap.get("ARCHIVE_OTHER_DESC") + resultDesc;

			if (BasicStringUtil.isNotNullString(resultDesc))
			{
				reqMap.put("ARCHIVE_OTHER_DESC", resultDesc);
				bRet = true;
			}
		}

		return bRet;
	}
}