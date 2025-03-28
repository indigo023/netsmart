package storeMgr.util;

import basic.*;
import database.DBExecuteMgr;
import database.DBExecuteTranInterface;
import database.databaseIDMgr;
import rsmemory.RSMemoryMgr;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

@SuppressWarnings({ "rawtypes", "unchecked" })
public class GetBusiUtil
{
	public static boolean getAjTypeByBusiness(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}')";

		String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getAjTypeSql, reqMap));

		if (BasicStringUtil.isNotNullString(ajType))
		{
			reqMap.put("AJ_TYPE", ajType);
			bRet = true;
		}

		return bRet;
	}

	/**
	 * 获取业务类型代码
	 * @param dbTran
	 * @param reqMap
	 * @return
	 */
	public static boolean getDocCodeByBusiness(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getBusiSql = "SELECT BUSINESS_CODE FROM BASIC_DOC_BUSINESS WHERE DOC_ID=(SELECT ID FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}')";

		String busiCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));

		if (BasicStringUtil.isNotNullString(busiCode))
		{
			reqMap.put("DOC_CODE", busiCode);
			bRet = true;
		}

		return bRet;
	}

	public static boolean getDocCodeByDocClass(DBExecuteTranInterface dbTran, Map reqMap)
	{
		boolean bRet = false;

		String getBusiSql = "SELECT DOC_CLASS FROM BASIC_DOC_INFO WHERE CODE='{:AJ_TYPE}' ";

		String busiCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(getBusiSql, reqMap));

		if (BasicStringUtil.isNotNullString(busiCode))
		{
			reqMap.put("DOC_CODE", busiCode);
			bRet = true;
		}

		return bRet;
	}

	public static boolean getPreArchiveCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
	{
		boolean bRet = false;

		String fieldOtherDesc = "";

		//获取档号规则
		if (getPreArchiveLeftCode(dbTran, reqMap, ajBranch, ajType, ajYear))
		{
			fieldOtherDesc = (String)reqMap.get("FIELD_LEFT_DESC");

			String wkblCode = dbTran.getFirstSQLFieldValue("SELECT FIELDID FROM PREARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' ORDER BY FIELDID ASC ");

			if (BasicStringUtil.isNotNullString(wkblCode))
			{
				if (dbTran.ExecuteUpdateOnlyoneSQL("DELETE FROM PREARCHIVE_FIELD_IDINFO WHERE FIELDOTHERDESC='" + fieldOtherDesc + "' AND FIELDID=" + wkblCode))
				{
					bRet = true;
				}
			}
			else
			{
				wkblCode = getFieldNextValue(dbTran, "PREARCHIVE_WKBL", "PRE_ARCHIVE_CODE", "year", fieldOtherDesc);
				bRet = true;
			}

			wkblCode = fieldOtherDesc + "-" + BasicStringUtil.fillLeftString(wkblCode, 5, "0");

			reqMap.put("PRE_ARCHIVE_CODE", wkblCode);
		}

		return bRet;
	}
	
	/**
	 * 根据参数获取拼接档号
	 * @param dbTran
	 * @param reqMap
	 * @param ajBranch
	 * @param ajType
	 * @param ajYear
	 * @return
	 */
	public static boolean getArchiveCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
	{
		boolean bRet = false;

		String fieldOtherDesc = "";
		String wkblCode = "";
		System.out.println("reqMap:" + reqMap.toString());

		MakeArchiveCodeUtil makeUtil = new MakeArchiveCodeUtil();

		Map paraMap = new TreeMap();

		paraMap.put("AJ_TYPE", ajType);
		paraMap.put("AJ_BRANCH", ajBranch);
		paraMap.put("AJ_YEAR", ajYear);
		paraMap.put("AJ_SAVE_TIME", reqMap.get("AJ_SAVE_TIME"));
		paraMap.putAll(reqMap);

		if (makeUtil.getArchiveOtherDesc(dbTran, paraMap))
		{
			fieldOtherDesc = (String)paraMap.get("ARCHIVE_OTHER_DESC");
			bRet=true;
		}

		System.out.println("==fieldOtherDesc==:" + fieldOtherDesc);
		
		String getReguSql = "SELECT ITEM_ORDER,REGU_DESC,REGU_CLASS,CLASS_DESC FROM ARCHIVE_REGULATION WHERE AJ_TYPE='{:AJ_TYPE}' AND REGU_TYPE=1 ORDER BY ITEM_ORDER ASC ";
		
		//生成档号后面的ID
		if(dbTran.isExistsData(getReguSql)) {
			//这里面加一个表去取记录表里面的数据，不生成；删除的时候把东西记录下去
			String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "ARCHIVE_CODE", "year",ajBranch+ajType);
			String rs_field = BasicStringUtil.fillLeftString(String.valueOf(nextValue),4, "0");
			String archiveCode=fieldOtherDesc+"-"+rs_field;
			reqMap.put("ARCHIVE_CODE",archiveCode);
			System.out.println("archiveCode:=="+archiveCode);
		}else {
			String archiveCode=fieldOtherDesc;
			reqMap.put("ARCHIVE_CODE",archiveCode);
			System.out.println("archiveCode:=-="+archiveCode);
		}

		
		return bRet;
	}


	public static boolean getAJNoLeftCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
	{
		String ajTypeDesc = "";

		if (getDocCodeByDocClass(dbTran, reqMap))
			ajTypeDesc = (String)reqMap.get("DOC_CODE");
		System.out.println("getDocCode ajTypeDesc:" + ajTypeDesc);

		if (BasicStringUtil.isNullString(ajTypeDesc)) {
			return false;
		}
		String fieldLeftDesc = ajTypeDesc + "-" + ajYear + "-" + ajBranch;

		reqMap.put("FIELD_LEFT_DESC", fieldLeftDesc);

		return true;
	}

	/**
	 * 拼接档号规则
	 * @param dbTran
	 * @param reqMap
	 * @param ajBranch
	 * @param ajType
	 * @param ajYear
	 * @return
	 */
	public static boolean getPreArchiveLeftCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
	{
		String ajTypeDesc = "";

		//获取业务类型代码
		if (getDocCodeByBusiness(dbTran, reqMap))
			ajTypeDesc = (String)reqMap.get("DOC_CODE");
		System.out.println("getDocCode ajTypeDesc:" + ajTypeDesc);

		if (BasicStringUtil.isNullString(ajTypeDesc)) {
			return false;
		}
		String fieldLeftDesc = ajTypeDesc + "-" + ajYear + "-" + ajBranch;

		reqMap.put("FIELD_LEFT_DESC", fieldLeftDesc);

		return true;
	}

	public static boolean getHaveAjNoDocCode(DBExecuteTranInterface dbTran, Map reqMap, String ajBranch, String ajType, String ajYear)
	{
		boolean bRet = false;

		String fieldLeftDesc = "";

		if (getAJNoLeftCode(dbTran, reqMap, ajBranch, ajType, ajYear))
		{
			fieldLeftDesc = (String)reqMap.get("FIELD_LEFT_DESC");

			if (makeAjNoField(dbTran, reqMap, ajType, ajYear, ajBranch))
			{
				String wkblCode = getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "year", (String)reqMap.get("FIELD_OTHER_DESC"));
				System.out.println("wkblCode:" + wkblCode);
				wkblCode = BasicStringUtil.fillLeftString(wkblCode, 5, "0");

				reqMap.put("AJ_NO", wkblCode);

				reqMap.put("AJ_CODE", ajYear + ajBranch + ajType + wkblCode);

				wkblCode = fieldLeftDesc + "-" + wkblCode;

				reqMap.put("DOC_DOCCODE", wkblCode);

				bRet = true;
			}
			else
			{
				bRet = false;
			}
		}

		return bRet;
	}

	private static boolean makeAjNoField(DBExecuteTranInterface dbTran, Map reqMap, String strDocType, String ajYear, String ajBranch)
	{
		boolean bRet = false;

		String docArchive = DBExecuteMgr.getSelectSQLFieldValue("SELECT DOC_PACKAGETYPE FROM BASIC_DOC_INFO WHERE CODE='" + strDocType + "'", "DOC_PACKAGETYPE");

		if (BasicStringUtil.isNotNullString(strDocType))
		{
			String loadOtherDesc = null;

			if ("1".equalsIgnoreCase(docArchive))
			{
				loadOtherDesc = ajYear + "-" + ajBranch + "-" + strDocType;
			}
			else
			{
				loadOtherDesc = ajYear + "-000-" + strDocType;
			}

			reqMap.put("FIELD_OTHER_DESC", loadOtherDesc);

			if (reqMap.containsKey("FIELD_OTHER_DESC"))
			{
				bRet = true;
			}
		}

		return bRet;
	}

	public static boolean getPreWkblCode(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "PREARCHIVE_WKBL", "WKBL_CODE", "day", ajBranch+"-"+ BasicDateUtil.getCurrentDateString());
		wkblCode = "7" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");

		reqMap.put("WKBL_CODE", wkblCode);

		return true;
	}

	public static boolean getPreHandTakeWkblCode(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "PREARCHIVE_HANDTAKE_WKBL", "ID", "day", ajBranch+"-"+BasicDateUtil.getCurrentDateString());
		wkblCode = "8" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");

		reqMap.put("WKBL_CODE", wkblCode);

		return true;
	}

	public static boolean getArchiveWkblCode(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "ARCHIVE_WKBL", "WKBL_CODE", "day", ajBranch+"-"+BasicDateUtil.getCurrentDateString());
		wkblCode = "9" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");

		reqMap.put("ARCHIVE_WKBL_CODE", wkblCode);

		return true;
	}

	public static boolean getHandTakeWkblCode(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "DOC_HANDTAKE_WKBL", "ID", "day", ajBranch+"-"+BasicDateUtil.getCurrentDateString());
		wkblCode = "1" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");

		reqMap.put("WKBL_CODE", wkblCode);

		return true;
	}

	public static boolean getArchiveHandTakeWkblCode(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String wkblCode = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "ARCHIVE_HANDTAKE_WKBL", "ID", "day", ajBranch+"-"+BasicDateUtil.getCurrentDateString());
		wkblCode = "6" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(wkblCode, 3, "0");

		reqMap.put("WKBL_CODE", wkblCode);

		return true;
	}

	public static Map getRoomStack(String paramString)
	{
		String str = " SELECT CODE,NAME,ROOM_FLAG,STACK_BACK,STACK_ROW,STACK_COL,STACK_BOX,STACK_ORDER,BOX_COUNT,STACK_LENGTH FROM BASIC_ROOM_INFO WHERE ID=" + paramString;
		return DBExecuteMgr.getSelectSQLFieldMap(str);
	}

	public static String getRoomStackItemTitle(String paramString1, String paramString2, int paramInt1, int paramInt2)
	{
		String str1 = "没有档案架信息";

		String str2 = null;
		String str3 = null;
		Map localMap;
		if (((localMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT STACK_LENGTH,USED_LENGTH,STACK_BOX,BOX_PLACE,STACK_FLAG,STACK_DESC FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString1 + " and STACK_BACK=" + paramString2 + " and STACK_ROW=" + paramInt1 + " and STACK_COL=" + paramInt2)) != null) && (!localMap.isEmpty()))
		{
			str2 = (String)localMap.get("STACK_LENGTH");
			str3 = (String)localMap.get("USED_LENGTH");

			double doubleStr2 = BasicNumberUtil.getDouble(str2);
			double doubleStr3 = BasicNumberUtil.getDouble(str3);

			if ((doubleStr2 > 0.0D) && (doubleStr3 > 0.0D) && (str2.equals(str3)))
			{
				str1 = "装满[100%]";
			}
			else if (doubleStr3 == 0.0D)
			{
				str1 = "空格[0%]";
			}
			else
			{
				double rateDouble = BasicNumberUtil.getScaledHalfUp(doubleStr3 * 100.0D / doubleStr2, 2);
				str1 = "已装[" + rateDouble + "%]";
			}
		}

		return str1;
	}

	public static String getRoomStackItemSpan(String paramString1, String paramString2, int paramInt1, int paramInt2)
	{
		String str1 = "没有档案架信息";

		String str2 = null;
		String str3 = null;
		String str6 = getRoomStackSide(paramString1);

		if ("-1".equals(str6))
		{
			paramString2 = "1";
		}
		else if ("0".equals(str6))
		{
			paramString2 = str6;
		}
		Map localMap;
		if ((localMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT STACK_LENGTH,USED_LENGTH,STACK_BOX,BOX_PLACE,STACK_FLAG,STACK_DESC FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString1 + " and STACK_BACK=" + paramString2 + " and STACK_ROW=" + paramInt1 + " and STACK_COL=" + paramInt2)) != null)
		{
			str2 = (String)localMap.get("STACK_LENGTH");
			str3 = (String)localMap.get("USED_LENGTH");

			BasicNumberUtil.getDouble(str2);
			BasicNumberUtil.getDouble(str3);

			if ((BasicUtil.getNumber(str2) > 0) && (BasicUtil.getNumber(str3) > 0) && (str2.equals(str3)))
			{
				str1 = "<span  style='margin-right:1px;border:1px solid maroon;display:block;height:100%;width:";

				str1 = str1 + "100%;'></span>";
			}
			else
			{
				str1 = "<span  style='margin-right:1px;border:1px solid maroon;display:block;height:100%;width:";

				str1 = str1 + "100%;'></span>";
			}
		}

		return str1;
	}

	public static String getRoomStackSide(String paramString)
	{
		String str1 = "0";
		String str2;
		Map localMap;
		if ((localMap = DBExecuteMgr.ExecuteSelectAllSQL(str2 = "SELECT STACK_BACK,COUNT(*) FROM BASIC_ROOM_STACKINFO WHERE ROOM_ID=" + paramString + " group by STACK_BACK")) != null)
		{
			if (localMap.size() == 3)
			{
				str1 = "1";
			}
			else if (localMap.size() == 2)
			{
				String str3 = (String)(localMap = DBExecuteMgr.getSelectSQLFieldMap(str2)).get("STACK_BACK");

				if ("0".equalsIgnoreCase(str3))
					str1 = "0";
				else if ("1".equalsIgnoreCase(str3))
				{
					str1 = "-1";
				}
			}
		}

		return str1;
	}

	public static String getDocCodeById(String strId)
	{
		String strSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + strId;
		return DBExecuteMgr.getFirstSQLFieldValue(strSql);
	}

	public static String getDocCodeNum(String docStr)
	{
		String leftStr = "";
		String docAll = docStr;

		for (int splitNum = 1; splitNum < docAll.length(); splitNum++)
		{
			leftStr = docStr.substring(0, 1);

			if ("0".equals(leftStr))
			{
				docStr = docStr.substring(1, docStr.length());
			}

		}

		System.out.println("docStr:" + docStr);

		return docStr;
	}

	public static boolean getWenshuArchiveNum(Map paraMap, String docSaveStr)
	{
		boolean bRet = false;

		String selSql = "SELECT NAME FROM CNF_DOC_SAVETIME WHERE CODE=" + docSaveStr;

		String saveName = DBExecuteMgr.getFirstSQLFieldValue(selSql);

		if (BasicStringUtil.isNotNullString(saveName))
		{
			if (("永久".equals(saveName)) || ("永久".equals(docSaveStr)))
				paraMap.put("SAVE_TIME_CODE", "Y");
			else if (("30年".equals(saveName)) || ("30年".equals(docSaveStr)))
				paraMap.put("SAVE_TIME_CODE", "D30");
			else if (("10年".equals(saveName)) || ("10年".equals(docSaveStr)))
				paraMap.put("SAVE_TIME_CODE", "D10");
			else if (("5年".equals(saveName)) || ("5年".equals(docSaveStr))) {
				paraMap.put("SAVE_TIME_CODE", "D5");
			}
			if (paraMap.containsKey("SAVE_TIME_CODE"))
			{
				bRet = true;
			}
		}

		return bRet;
	}

	public boolean getWenshuSaveTimeMap(Map newSaveMap, String docSaveStr)
	{
		boolean bRet = false;

		String selSql = "SELECT CODE,NAME FROM AJ_TYPE_SAVETIME WHERE AJ_TYPE='" + docSaveStr + "'";
		System.out.println("selSql:" + selSql);
		Map saveTimeMap = DBExecuteMgr.ExecuteSelectAllSQL(selSql);
		System.out.println("3");
		Map tmpMap = null;
		System.out.println("4:" + saveTimeMap.size());

		String docType = null;
		String docName = null;

		for (int iNum = 1; iNum < saveTimeMap.size(); iNum++)
		{
			tmpMap = (Map)saveTimeMap.get(String.valueOf(iNum));

			docType = (String)tmpMap.get("CODE");
			docName = (String)tmpMap.get("NAME");

			newSaveMap.put(docType, docName);
		}

		return bRet;
	}

	public static String getFieldNextValue(DBExecuteTranInterface dbTran, String paramString1, String paramString2, String paramString3, String paramString4)
	{
		String str1 = null;
		String str2 = null;
		String str3 = null;

		boolean bRet = false;

		if ((dbTran != null) && (BasicStringUtil.isNotNullString(paramString1, paramString2, paramString3)))
		{
			if (BasicStringUtil.isNullString(paramString4))
			{
				paramString4 = "0";
			}
			
			str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
			str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";
			
			str3 = " TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
			str3 = str3 + " AND FIELDOTHERDESC='" + paramString4 + "'";

			if (!dbTran.isExistsData(str2))
			{
				str2 = "INSERT INTO RS_FIELD_IDINFO(TABLENAME,TABLEFIELD,FIELDID,FIELDTYPE,FIELDOTHERDESC)VALUES('" + paramString1 + "','" + paramString2 + "',1,'" + paramString3 + "','" + paramString4 + "')";
				bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
			}
			else
			{
				str2 = "UPDATE RS_FIELD_IDINFO SET FIELDID=FIELDID+1 WHERE " + str3;
				bRet = dbTran.ExecuteUpdateOnlyoneSQL(str2);
			}

			if (bRet)
			{
				str2 = "SELECT FIELDID from RS_FIELD_IDINFO Where TABLENAME='" + paramString1 + "' and TABLEFIELD='" + paramString2 + "' ";
				str2 = str2 + " AND FIELDOTHERDESC='" + paramString4 + "'";

				str1 = dbTran.getSelectSQLFieldValue(str2, "FIELDID");
			}
		}

		return str1;
	}

	public static String getDashijiTopicInfoId(DBExecuteTranInterface dbTran, String desc)
	{
		String topicId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_TOPIC_INFO.NEXTVAL FROM DUAL");
		topicId = "TO" + topicId;
		return topicId;
	}

	public static String getDashijiGroupInfoId(DBExecuteTranInterface dbTran, String desc)
	{
		String groupId = dbTran.getFirstSQLFieldValue("SELECT S_DASHIJI_GROUP_INFO.NEXTVAL FROM DUAL");

		return groupId;
	}

	public static boolean getBasicMergeInfo(RSMemoryMgr rsMgr, Map reqMap)
	{
		boolean bRet = false;

		String insSql = "INSERT INTO BASIC_MERGE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";

		String operUser = (String)reqMap.get("OPER_MAN");

		String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_MERGE_INFO", "WKBL_CODE", "alaways", operUser);

		wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");

		if (BasicStringUtil.isNotNullString(wkblCode))
		{
			Map paraMap = new HashMap();

			paraMap.put("OPER_MAN", operUser);
			paraMap.put("WKBL_CODE", wkblCode);
			paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
			paraMap.put("OPER_BRANCH", reqMap.get("OPER_BRANCH"));

			if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap)))
			{
				reqMap.put("WKBL_CODE", wkblCode);
				bRet = true;
			}

		}

		return bRet;
	}

	public static boolean getBasicGuidangInfo(RSMemoryMgr rsMgr, Map reqMap)
	{
		boolean bRet = false;

		String insSql = "INSERT INTO BASIC_ARCHIVE_INFO(WKBL_CODE,WKBL_DATE,OPER_MAN,OPER_BRANCH) VALUES('{:WKBL_CODE}','{:WKBL_DATE}','{:OPER_MAN}','{:OPER_BRANCH}')";

		String operUser = rsMgr.getRowChangeSqlParseValue("log", "user");
		String operBranch = rsMgr.getRowChangeSqlParseValue("log", "branchcode");

		String wkblCode = getFieldNextValue(rsMgr.dbExecTran, "BASIC_ARCHIVE_INFO", "WKBL_CODE", "alaways", operUser);

		wkblCode = operUser + BasicStringUtil.fillLeftString(wkblCode, 5, "0");

		if (BasicStringUtil.isNotNullString(wkblCode))
		{
			Map paraMap = new HashMap();

			paraMap.put("OPER_MAN", operUser);
			paraMap.put("WKBL_CODE", wkblCode);
			paraMap.put("WKBL_DATE", BasicDateUtil.getCurrentDateString());
			paraMap.put("OPER_BRANCH", operBranch);

			if (rsMgr.dbExecTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insSql, paraMap)))
			{
				reqMap.put("ARCHIVE_BILL_CODE", wkblCode);
				bRet = true;
			}

		}

		return bRet;
	}

	public static String getDestoryOrderWkblCode(String desc)
	{
		String id = DBExecuteMgr.getFirstSQLFieldValue("SELECT S_DESTROY_ORDER.NEXTVAL FROM DUAL");
		id = "DE" + id;
		return id;
	}

	public static String createRemark(Map selMap, String field)
	{
		StringBuffer remark = new StringBuffer();
		Map tmpMap = null;

		if (selMap.size() > 1)
		{
			String[] docCodeArr = new String[selMap.size() - 1];

			for (int i = 1; i < selMap.size(); i++)
			{
				tmpMap = (Map)selMap.get(String.valueOf(i));
				docCodeArr[(i - 1)] = ((String)tmpMap.get(field));
			}

			if (docCodeArr.length == 1)
			{
				remark.append(docCodeArr[0] + ";");
			}
			else
			{
				String docCode = "";
				String[] docCodeTmpArr = null;
				int docNum = 0;
				int docNumTmp = 0;
				boolean startBln = false;
				String remarkStart = "";
				String remarkEnd = "";
				for (int i = 0; i < docCodeArr.length; i++)
				{
					docCode = docCodeArr[i];
					docCodeTmpArr = docCodeArr[i].split("-");
					try
					{
						docNum = Integer.valueOf(docCodeTmpArr[(docCodeTmpArr.length - 1)]).intValue();
					}
					catch (NumberFormatException e)
					{
						System.out.println("数字转换出错");
						continue;
					}

					if ((i == 0) || (docNum - docNumTmp == 1))
					{
						if (!startBln)
						{
							remarkStart = docCode;
							remarkEnd = docCode;
							startBln = true;
						}

						if (i == docCodeArr.length - 1)
						{
							remarkEnd = docCode;
							remark.append(remarkStart + "至" + remarkEnd + ";");
						}
					}
					else
					{
						if (!remarkStart.equals(remarkEnd))
						{
							remark.append(remarkStart + "至" + remarkEnd + ";");
						}
						else
						{
							remark.append(remarkStart + ";");
						}
						remarkStart = docCode;
						if (i == docCodeArr.length - 1)
						{
							remark.append(remarkStart + ";");
						}
					}
					docNumTmp = docNum;
					remarkEnd = docCode;
				}
			}
		}
		else
		{
			return null;
		}

		return remark.toString();
	}

	public static boolean getBoxId(RSMemoryMgr rsMgr, Map reqMap, String ajBranch)
	{
		String boxId = databaseIDMgr.getFieldNextValue(rsMgr.dbExecTran, "DOC_BOX_WKBL", "BOX_ID", "day", ajBranch+"-"+BasicDateUtil.getCurrentDateString());
		boxId = "2" + ajBranch + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(boxId, 3, "0");

		reqMap.put("BOX_ID", boxId);

		return true;
	}

	public static boolean getAjxxSuperVisorCode(DBExecuteTranInterface dbTran, Map reqMap)
	{
		String ajBranch = (String)reqMap.get("AJ_BRANCH");
		String ajType = (String)reqMap.get("AJ_TYPE");
		String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_AJXX_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
		superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");

		reqMap.put("SUPERVISOR_CODE", superCode);

		return true;
	}

	public static boolean getAjxxManSuperVisorCode(DBExecuteTranInterface dbTran, Map reqMap)
	{
		String ajBranch = (String)reqMap.get("AJ_BRANCH");
		String ajType = (String)reqMap.get("AJ_TYPE");
		String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_MAN_AJXX_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
		superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");

		reqMap.put("SUPERVISOR_CODE", superCode);

		return true;
	}

	public static boolean getPreArchiveSuperVisorCode(DBExecuteTranInterface dbTran, Map reqMap)
	{
		String ajBranch = (String)reqMap.get("AJ_BRANCH");
		String ajType = (String)reqMap.get("AJ_TYPE");
		String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_PREARCHIVE_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
		superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");

		reqMap.put("SUPERVISOR_CODE", superCode);

		return true;
	}

	public static boolean getPreArchiveManSuperVisorCode(DBExecuteTranInterface dbTran, Map reqMap)
	{
		String ajBranch = (String)reqMap.get("AJ_BRANCH");
		String ajType = (String)reqMap.get("AJ_TYPE");
		String superCode = databaseIDMgr.getFieldNextValue(dbTran, "SUPERVISOR_MAN_PREARCHIVE_MAIN", "SUPERVISOR_CODE", "always", ajBranch + ajType);
		superCode = "S" + ajBranch + ajType + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(superCode, 3, "0");

		reqMap.put("SUPERVISOR_CODE", superCode);

		return true;
	}

	public static boolean getBorrowCode(DBExecuteTranInterface dbTran, Map reqMap, String branchCode)
	{
		String bororwCodeNo = databaseIDMgr.getFieldNextValue(dbTran, "BORROW_DOC_INFO", "BORROW_CODE", "day", branchCode+"-"+BasicDateUtil.getCurrentDateString());
		String borrowCode = "BR" + branchCode + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(bororwCodeNo, 3, "0");

		reqMap.put("BORROW_CODE", borrowCode);

		return true;
	}

	public static boolean getDestroyCode(DBExecuteTranInterface dbTran, Map reqMap, String branchCode) {
		String destroyCodeNo = databaseIDMgr.getFieldNextValue(dbTran, "DESTROY_ARCHIVE_MAIN", "DESTROY_WKBL", "day", branchCode+"-"+BasicDateUtil.getCurrentDateString());
		String destroyCode = "DE" + branchCode + BasicDateUtil.getCurrentDateString() + BasicStringUtil.fillLeftString(destroyCodeNo, 3, "0");

		reqMap.put("DESTROY_WKBL", destroyCode);

		return true;
	}
}