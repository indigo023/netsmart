package storeMgr.util;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranInterface;
import docftp.javaclient.docClient;
import systemconfig.systemConfigMgr;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class StrCutUtil
{
	public static String getArchiveNum(String allStr, String incStr)
	{
		int length = allStr.indexOf(incStr) + 1;

		int end = length + incStr.length();

		String leftStr = allStr.substring(end);

		return leftStr;
	}

	/**
	 * 获取该业务类型的密级和保存年限
	 * @param dbTran
	 * @param reqMap
	 * @return
	 */
	public static boolean getAjSaveTime(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getDocSaveSql = "SELECT DOC_SAVE,DOC_TIME FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}'  ";

		Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getDocSaveSql, reqMap));

		if (docMap.size() > 0)
		{
			reqMap.put("DOC_SAVE", docMap.get("DOC_SAVE"));

			if (reqMap.containsKey("AJ_SAVE_TIME"))
			{
				bRet = true;
			}
			else
			{
				System.out.println("DOC_TIME:" + (String)docMap.get("DOC_TIME"));

				String ajSaveTime = getSaveCode(dbTran, (String)docMap.get("DOC_TIME"));

				if (BasicStringUtil.isNotNullString(ajSaveTime))
				{
					System.out.println("ajSaveTime:" + ajSaveTime);
					bRet = true;
					reqMap.put("AJ_SAVE_TIME", ajSaveTime);
				}
			}
		}

		return bRet;
	}

	public static boolean getAjSaveTimeByArchive(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getDocSaveSql = "SELECT AJ_SAVE_TIME FROM ARCHIVE_WKBL WHERE ARCHIVE_CODE='{:ARCHIVE_CODE}'  ";

		Map docMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getDocSaveSql, reqMap));

		if (docMap.size() > 0)
		{
			bRet = true;

			reqMap.put("AJ_SAVE_TIME", docMap.get("AJ_SAVE_TIME"));
		}

		return bRet;
	}

	public static boolean juageContains(String xmlTag, String containStr)
	{
		boolean bRet = false;

		String xmlStr = systemConfigMgr.getConfigString(xmlTag);

		String[] busCodeArr = xmlStr.split(",");
		List busCodeList = Arrays.asList(busCodeArr);

		for (int iNum = 0; iNum < busCodeList.size(); iNum++)
		{
			System.out.println(xmlTag + ":" + (String)busCodeList.get(iNum));
		}

		if (busCodeList.contains(containStr)) {
			bRet = true;
		}
		return bRet;
	}

	public static String getSaveCode(DBExecuteTranInterface dbTran, String docTime)
	{
		String getAjSaveSql = "SELECT SAVE_CODE AS AJ_SAVE_TIME FROM CNF_DOC_SAVETIME WHERE CODE=" + docTime;

		String ajSaveTime = dbTran.getFirstSQLFieldValue(getAjSaveSql);

		return ajSaveTime;
	}

	public static docClient getDocClient()
	{
		docClient client = new docClient();
		String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
		int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}
}