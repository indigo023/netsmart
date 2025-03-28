package storeMgr.docindex;

import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;

import basic.BasicClass;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBDatabaseMetaUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranGetInterface;
import database.DBSqlParse;
import rsmemory.RSField;
import rsmemory.RSMemoryMgr;
import rsmemory.RSMemoryMgrOperatorFunction;

public class docGetDefineRSMemory extends BasicClass
{
	static final Logger _$1 = Logger.getLogger("storeMgr.docindex.docGetDefineRSMemory");
	private String _$2;
	private RSMemoryMgr _$3;

	public docGetDefineRSMemory(boolean paramBoolean)
	{
		this._$2 = null;
		this._$3 = null;
	}

	private String _$1(RSMemoryMgr paramRSMemoryMgr, String paramString)
	{
		String str = null;
		Vector localVector = new Vector();
		RSField localRSField = null;

		if ((paramRSMemoryMgr != null) && (BasicStringUtil.isNotNullString(paramString)))
		{
			localVector = paramRSMemoryMgr.getVcRSField();

			for (int i = 0; i < localVector.size(); i++)
			{
				localRSField = (RSField) localVector.get(i);

				if ((paramString.equalsIgnoreCase(localRSField.fieldShowName)) || (paramString.equalsIgnoreCase(localRSField.fieldDbName)))
				{
					str = localRSField.fieldDbName;
					break;
				}
			}
		}

		return str;
	}

	private String _$1(String paramString)
	{
		return DBExecuteMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + paramString);
	}

	private boolean _$2(RSMemoryMgr paramRSMemoryMgr, String paramString)
	{
		if ((new DBDatabaseMetaUtil()).isExistTable(DBExecuteTranGetInterface.getDBExecuteInterface("default"), "BASIC_DOC_INDEX_ORDER"))
		{
			Map localMap1 = DBExecuteMgr.ExecuteSelectAllSQL("SELECT * from BASIC_DOC_INDEX_ORDER where DOC_ID=" + paramString + " order by ITEM_ORDER");

			Map localMap2 = null;

			String str2 = null;
			String str3 = null;
			String str4 = null;
			String str5 = null;
			String str6 = null;

			for (int i = 1; i < localMap1.size(); i++)
			{
				str2 = (String) (localMap2 = (Map) localMap1.get(String.valueOf(i))).get("ITEM_ONE");
				str3 = (String) localMap2.get("ITEM_TWO");
				str4 = (String) localMap2.get("ITEM_TYPE");

				str5 = _$1(paramRSMemoryMgr, str2);
				str6 = _$1(paramRSMemoryMgr, str3);

				if (BasicStringUtil.isNotNullString(str5, str6))
				{
					if ("0".equals(str4))
					{
						paramRSMemoryMgr.moveRSFieldByName(str5, str6, false);
					}
					else
					{
						paramRSMemoryMgr.moveRSFieldByName(str5, str6, true);
					}
				}
			}
		}
		return true;
	}

	private String _$2(String paramString)
	{
		return DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'");
	}

	private void _$3(RSMemoryMgr paramRSMemoryMgr, String paramString)
	{
		String str = DBExecuteMgr.getSelectSQLFieldValue("SELECT DOC_PACKAGETYPE FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'", "DOC_PACKAGETYPE");

		if (!BasicStringUtil.isNullString(paramString))
		{
			RSField localRSField1 = paramRSMemoryMgr.getRSFieldByFieldDbName("AJ_CODE");
			RSField localRSField2 = paramRSMemoryMgr.getRSFieldByFieldDbName("AJ_NO");

			if ("1".equalsIgnoreCase(str))
			{
				localRSField1.fieldAddDefault = "{:AJ_YEAR}{:AJ_BRANCH}{:AJ_TYPE}{:AJ_NO}";
				localRSField2.fieldLoadOtherDesc = "{:AJ_YEAR}-{:AJ_BRANCH}-{:AJ_TYPE}";
			}
			else
			{
				localRSField1.fieldAddDefault = "{:AJ_YEAR}000{:AJ_TYPE}{:AJ_NO}";
				localRSField2.fieldLoadOtherDesc = "{:AJ_YEAR}-000-{:AJ_TYPE}";
			}
		}
		else
		{
			_$1.error(paramString + "代码的文档类型查询失败!");
		}
	}

	private void _$4(RSMemoryMgr paramRSMemoryMgr, String paramString)
	{
		Map localMap1 = DBExecuteMgr.ExecuteSelectSQL("SELECT ITEM_DB_CODE,ITEM_SHOW_NAME,ITEM_EDIT_LEN,ITEM_ISSHOW,ITEM_ISEDIT,ITEM_MEMORY,ITEM_ISQUERY,ITEM_ISDUAL,ITEM_ISWEBEDIT,ITEM_DEFAULT FROM BASIC_DOC_INDEX_PRIMARY WHERE ITEM_ISMODIFY=1 and DOC_ID=" + paramString, 0, -1);
		Map localMap2 = null;

		String str2 = null;
		String str3 = null;
		RSField localRSField = null;

		for (int i = 1; i < localMap1.size(); i++)
		{
			str2 = (String) (localMap2 = (Map) localMap1.get(String.valueOf(i))).get("ITEM_DB_CODE");

			if ((localRSField = paramRSMemoryMgr.getRSFieldByFieldDbName(str2)) != null)
			{
				localRSField.setFieldShowName((String) localMap2.get("ITEM_SHOW_NAME"));

				localRSField.setFieldDispShow(BasicUtil.getBoolean((String) localMap2.get("ITEM_ISSHOW")));
				localRSField.setFieldIsMemory(BasicUtil.getBoolean((String) localMap2.get("ITEM_MEMORY")));
				localRSField.setFieldIsDualNumber(BasicUtil.getBoolean((String) localMap2.get("ITEM_ISDUAL")));
				localRSField.setFieldIsAdvanceQuery(BasicUtil.getBoolean((String) localMap2.get("ITEM_ISQUERY")));

				localRSField.setFieldEditShow(BasicUtil.getBoolean((String) localMap2.get("ITEM_ISEDIT")));

				localRSField.setFieldEditWidth((String) localMap2.get("ITEM_EDIT_LEN"));

				localRSField.setFieldIsWebEdit(BasicUtil.getBoolean((String) localMap2.get("ITEM_ISWEBEDIT")));

				if (BasicStringUtil.isNotNullString(str3 = (String) localMap2.get("ITEM_DEFAULT")))
				{
					localRSField.setFieldAddDefault(str3);
				}
			}
		}
	}

	public boolean createRsmemoryByDocCode(HttpSession paramHttpSession, String paramString)
	{
		String str = _$2(paramString);

		return createRsmemoryByDocID(paramHttpSession, str);
	}

	public boolean createRsmemoryByDocID(HttpSession paramHttpSession, String paramString)
	{
		return createRsmemoryByDocID(paramHttpSession, "DOC_MODEL", paramString);
	}

	public boolean createRsmemoryByDocID(HttpSession paramHttpSession, String paramString1, String paramString2)
	{
		String str1 = null;
		String str2 = null;
		String str3 = null;
		String str4 = "";
		String str5 = (String) paramHttpSession.getAttribute("SessionUserCode");
		String str6 = _$1(paramString2);

		this._$3 = null;
		this._$2 = (paramString1 + "_" + str6);

		int i = 0;

		Vector localVector = new Vector();
		TreeMap localTreeMap = new TreeMap();

		RSField localRSField = null;
		RSMemoryMgr localRSMemoryMgr1 = null;
		RSMemoryMgr localRSMemoryMgr2 = null;

		if (BasicStringUtil.isNotNullString(paramString2, str6))
		{
			if (RSMemoryMgrOperatorFunction.isExistRSMemoryMgrfromSession(paramHttpSession, this._$2))
			{
				this._$3 = RSMemoryMgr.getRSMemoryMgrfromSession(paramHttpSession, this._$2);

				return true;
			}

			if ((localRSMemoryMgr1 = RSMemoryMgrOperatorFunction.getRSMemoryMgrMap(paramString1)) != null)
			{
				localRSMemoryMgr1.getRSDataRightLockString(str5);

				(localRSMemoryMgr2 = (RSMemoryMgr) localRSMemoryMgr1.cloneByUser(str5, paramHttpSession)).rsmemoryName = this._$2;

				_$4(localRSMemoryMgr2, paramString2);
				_$3(localRSMemoryMgr2, str6);

				String str8 = "";
				String str9 = "";
				String[] arrayOfString = null;
				str8 = DBExecuteMgr.getSelectSQLFieldValue(str1 = "SELECT PARENT_ID,DOC_LOADPATH,OWNSTRING FROM BASIC_DOC_INFO WHERE ID=" + paramString2, "PARENT_ID");
				str2 = DBExecuteMgr.getSelectSQLFieldValue(str1, "OWNSTRING");
				str9 = DBExecuteMgr.getSelectSQLFieldValue(str1, "DOC_LOADPATH");

				i = 0;
				arrayOfString = str2.split("-");
				Object localObject2;
				for (int j = 0; j < arrayOfString.length; j++)
				{
					if (BasicStringUtil.isNotNullString(str8 = arrayOfString[j]))
					{
						str1 = "SELECT * FROM BASIC_DOC_INDEX_CNF ";
						str1 = str1 + " WHERE DOC_ID=" + str8 + " ";

						localObject2 = DBExecuteMgr.ExecuteSelectSQL(str1 = str1 + " ORDER BY DOC_ID,ITEM_ORDER,ID", 0, -1);

						for (int k = 1; k < ((Map) localObject2).size(); k++)
						{
							localRSField = docMakeRSMemoryUtil.getRSField((Map) ((Map) localObject2).get(String.valueOf(k)));

							if (i <= 99)
							{
								if (localRSField != null)
								{
									i++;

									if (!"DELETE".equalsIgnoreCase(localRSField.fieldType))
									{
										localVector.add(localRSField);

										str4 = str4 + "," + localRSField.fieldDbName;

										str3 = localRSField.fieldDbName;

										if (BasicStringUtil.isNotNullString(localRSField.fieldDbAsName))
										{
											localTreeMap.put(localRSField.fieldDbName, localRSField.fieldDbAsName);
										}
									}
								}
							}
							else
							{
								_$1.error(str6 + "文档查询项定义错误!");
								actionMessage(str6 + "文档查询项定义错误!");
								return false;
							}
						}
					}
				}

				((DBSqlParse) (localObject2 = new DBSqlParse(localRSMemoryMgr2.getRsquerySQLString()))).setSelectString(((DBSqlParse) localObject2).getSelectString() + str4);

				localRSMemoryMgr2.setRsquerySQLString(((DBSqlParse) localObject2).sqlBuildString());
				String str10;
				if (BasicStringUtil.isNotNullString(str10 = localRSMemoryMgr2.getAddWhereString()))
				{
					if (str10.indexOf("AJ_TYPE") < 0)
					{
						localRSMemoryMgr2.setAddWhereString(str10 + " and AJ_TYPE='" + str6 + "'");
					}
				}
				else
				{
					localRSMemoryMgr2.setAddWhereString("AJ_TYPE='" + str6 + "'");
				}
				Object localObject3;
				if ((localTreeMap != null) && (localTreeMap.size() > 0))
				{
					String str11 = null;
					String str12 = null;

					String str13 = localRSMemoryMgr2.getRsquerySQLString();

					localObject3 = localTreeMap.keySet().iterator();

					while (((Iterator) localObject3).hasNext())
					{
						str11 = (String) ((Iterator) localObject3).next();
						str12 = (String) localTreeMap.get(str11);

						str13 = str13.replaceAll(str11, str12 + " " + str11);
					}

					localRSMemoryMgr2.setRsquerySQLString(str13);
				}

				for (int m = 0; m < localVector.size(); m++)
				{
					localRSMemoryMgr2.addRSField((RSField) localVector.get(m));
				}

				localRSMemoryMgr2.moveRSFieldByName("AJ_DESC", str3, true);
				localRSMemoryMgr2.moveRSFieldByName("FLAG", "AJ_DESC", true);

				_$2(localRSMemoryMgr2, paramString2);

				if (BasicStringUtil.isNotNullString(str9))
				{
					localRSMemoryMgr2.setRsmemoryOtherValue("DOCLOADPATH", str9);
				}
				localRSMemoryMgr2.dispShowByFieldMap(localRSMemoryMgr2.getUserRSMemoryShowField(), false);

				String str12 = localRSMemoryMgr2.getUserRSMemoryOrderField();
				String str13 = localRSMemoryMgr2.getUserRSMemoryFindField();

				if (BasicStringUtil.isNotNullString(str12))
				{
					localRSMemoryMgr2.setOrderField(str12);
					localRSMemoryMgr2.orderRowByFieldString(str12);
				}

				if (BasicStringUtil.isNotNullString(str13))
				{
					localObject3 = paramHttpSession.getAttribute("docGetDefineRSMemoryAction");

					if (!"EmptyPageAction".equalsIgnoreCase((String) localObject3))
					{
						localRSMemoryMgr2.setFindString(str13);
						localRSMemoryMgr2.getRefreshPage();
					}

				}

				RSMemoryMgrOperatorFunction.setRSMemoryMgrtoSession(paramHttpSession, this._$2, localRSMemoryMgr2);

				this._$3 = localRSMemoryMgr2;

				return true;
			}

			actionMessage(paramString1 + "memory并不存在!");
		}
		else
		{
			actionMessage("获取memory的id不能为空!");
		}

		return false;
	}

	@Override
	public String getClassName()
	{
		return getClass().getName();
	}

	public String getRsMemoryName()
	{
		return this._$2;
	}

	public RSMemoryMgr getRsMgr()
	{
		return this._$3;
	}
}