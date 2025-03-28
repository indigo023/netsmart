package storeMgr.docindex;

import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.apache.log4j.Logger;

import basic.BasicDbUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import basic.BasicUtil;
import database.DBExecuteMgr;
import rsmemory.RSField;
import storeMgr.LoanMainAjxxName;

public class docGetDefineRSMemoryUtil
{
	static final Logger _$1 = Logger.getLogger("storeMgr.docindex.docGetDefineRSMemoryUtil");

	private String _$2 = "文档定义检查操作成功!";
	private String _$3 = null;

	private String _$1(String paramString)
	{
		return DBExecuteMgr.getSelectSQLFieldValue("SELECT NAME FROM BASIC_DOC_INFO WHERE ID=" + paramString, "NAME");
	}

	private boolean _$1(String paramString1, String paramString2)
	{
		return DBExecuteMgr.ExecuteUpdateSQL("UPDATE BASIC_DOC_INDEX_CNF SET ITEM_DB_CODE='" + paramString2 + "' WHERE ID=" + paramString1) == 1;
	}

	private boolean _$2(String paramString)
	{
		List localList = DBExecuteMgr.ExecuteSelectAllSQL2List("SELECT AJ_TYPE,ITEM_ORDER,ID FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "' order BY ITEM_ORDER,ID ");

		for (int i = 0; i < localList.size(); i++)
		{
			Map localMap = (Map) localList.get(i);
			DBExecuteMgr.ExecuteUpdateOnlyoneSQL("update " + LoanMainAjxxName.getLoanMainAjxxName() + " set ITEM_ORDER=" + (i + 1) + " where ID=" + localMap.get("ID"));
		}

		return true;
	}

	public boolean checkDefineDocInfo(String paramString)
	{
		String str1 = null;
		Map localMap1 = null;
		int i = 1;

		RSField localRSField = null;
		String str3 = "";
		String str4 = null;
		String str5 = null;
		String[] arrayOfString = null;

		_$2(paramString);

		if (checkIdentifyAjxxName(paramString))
		{
			this._$2 = ("本文档[常用目录标题]有重复的序号为:[" + this._$3 + "]！");
			_$1.error(this._$2);

			return false;
		}

		if (!checkOrderAjxxName(paramString))
		{
			this._$2 = ("本文档[常用目录标题]序号不连续,缺少序号[" + this._$3 + "]！");
			_$1.error(this._$2);

			return false;
		}

		arrayOfString = (DBExecuteMgr.getSelectSQLFieldValue(str1 = "SELECT PARENT_ID,DOC_LOADPATH,OWNSTRING FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'", "OWNSTRING")).split("-");

		for (int j = 0; j < arrayOfString.length; j++)
		{
			if (!BasicUtil.isNullString(str3 = arrayOfString[j]))
			{
				str1 = "SELECT ID,ITEM_ORDER,ITEM_SHOW_NAME,ITEM_DB_CODE,ITEM_DB_TYPE,ITEM_EDIT_TYPE,ITEM_EDIT_LEN,ITEM_EDIT_NEED,ITEM_EDIT_DEFAULT,ITEM_LOG_DESC,ITEM_ISSHOW,ITEM_MEMORY,ITEM_PARCONF,ITEM_ISQUERY,ITEM_ISSEQNUM FROM BASIC_DOC_INDEX_CNF ";
				str1 = str1 + " WHERE DOC_ID=" + str3 + " ";

				Map localMap2 = DBExecuteMgr.ExecuteSelectSQL(str1 = str1 + " ORDER BY DOC_ID,ITEM_ORDER,ID", 0, -1);

				for (int k = 1; k < localMap2.size(); k++)
				{
					if ((localMap1 = (Map) localMap2.get(String.valueOf(k))) != null)
					{
						String str6 = (String) localMap1.get("ID");
						str4 = (String) localMap1.get("ITEM_SHOW_NAME");
						str5 = (String) localMap1.get("ITEM_ORDER");

						localRSField = docMakeRSMemoryUtil.getRSField(localMap1);

						if (i <= 99)
						{
							if (localRSField != null)
							{
								if (BasicNumberUtil.getNumber(str5) == i)
								{
									i++;
								}
								else
								{
									if (!DBExecuteMgr.ExecuteUpdateOnlyoneSQL("update BASIC_DOC_INDEX_CNF set ITEM_ORDER=" + String.valueOf(i) + " where ID=" + str6))
									{
										this._$2 = ("档案类型名称[" + _$1(str3) + "]->[" + str4 + "],检查档案字段配置【顺序号】错误,应该为【" + i + "】!");
										_$1.error(this._$2);

										return false;
									}

									i++;
								}
							}
							else
							{
								this._$2 = (_$1(str3) + "->" + str4 + ",检查档案字段配置错误!");
								_$1.error(this._$2);

								return false;
							}
						}
						else
						{
							this._$2 = "文档查询项定义太多!";
							_$1.error(this._$2);

							return false;
						}
					}
					else
					{
						this._$2 = (_$1(str3) + ",检查档案字段配置错误!");
						_$1.error(this._$2);

						return false;
					}
				}
			}
		}

		return true;
	}

	public boolean checkIdentifyAjxxName(String paramString)
	{
		boolean bool = false;
		String str;
		if ((bool = DBExecuteMgr.isExistsData(str = "SELECT AJ_TYPE,ITEM_ORDER,COUNT(*) FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "' GROUP BY AJ_TYPE,ITEM_ORDER HAVING COUNT(*)>1")))
		{
			this._$3 = DBExecuteMgr.getSelectSQLFieldValue(str, "ITEM_ORDER");
		}

		return bool;
	}

	public boolean checkOrderAjxxName(String paramString)
	{
		String str2 = DBExecuteMgr.getFirstSQLFieldValue("SELECT COUNT(*) AJ_COUNT FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "'");

		String str3 = null;

		if (BasicDbUtil.rsDataBaseType == 90)
		{
			str3 = DBExecuteMgr.getFirstSQLFieldValue("SELECT NVL(MAX(ITEM_ORDER),0) AJ_COUNT FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "'");
		}
		else if (BasicDbUtil.rsDataBaseType == 10)
		{
			str3 = DBExecuteMgr.getFirstSQLFieldValue("SELECT ISNULL(MAX(ITEM_ORDER),0) AJ_COUNT FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "'");
		}
		else
		{
			Map localMap1;
			if (((localMap1 = DBExecuteMgr.ExecuteSelectAllSQL("SELECT * FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " where AJ_TYPE='" + paramString + "'  and IS_AJXX_NAME=1 AND DEL_FLAG=0  ORDER BY IS_AJXX_NAME,ITEM_ORDER,ID")) != null) && (localMap1.size() > 1))
			{
				Map localMap2 = null;
				for (int k = 1; k < localMap1.size(); k++)
				{
					localMap2 = (Map) localMap1.get(String.valueOf(k));

					if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL("UPDATE " + LoanMainAjxxName.getLoanMainAjxxName() + " SET ITEM_ORDER=" + k + " WHERE ID=" + (String) localMap2.get("ID")))
					{
						str3 = str2;
					}
					else
					{
						str3 = "0";
						break;
					}
				}
			}
		}

		if ((str2 != null) && (str2.equalsIgnoreCase(str3)))
		{
			return true;
		}
		int i;
		if ((i = BasicNumberUtil.getNumber(str2)) > 0)
		{
			for (int j = 1; j <= i; j++)
			{
				if (!DBExecuteMgr.isExistsData("SELECT ITEM_ORDER FROM " + LoanMainAjxxName.getLoanMainAjxxName() + " WHERE DEL_FLAG=0 and ITEM_ORDER=" + j + " and IS_AJXX_NAME=1 and AJ_TYPE='" + paramString + "'"))
				{
					this._$3 = String.valueOf(j);
					break;
				}
			}
		}

		return false;
	}

	public String getLastError()
	{
		return this._$2;
	}

	public boolean saveDefineDocIndexInfo(String paramString)
	{
		String str1 = null;
		String str2 = null;

		Map localMap1 = null;
		int i = 1;

		RSField localRSField = null;
		String str3 = "";
		String str4 = null;
		String str5 = null;
		String str6 = null;
		String str7 = null;
		String str8 = null;

		String[] arrayOfString = null;

		int j = 0;

		Vector localVector1 = new Vector();
		Vector localVector2 = new Vector();

		str2 = DBExecuteMgr.getSelectSQLFieldValue(str1 = "SELECT PARENT_ID,DOC_LOADPATH,OWNSTRING FROM BASIC_DOC_INFO WHERE CODE='" + paramString + "'", "OWNSTRING");

		str1 = "SELECT AJ_TYPE from LOAN_MAIN_AJXX where AJ_TYPE='" + paramString + "'";

		j = 1;

		arrayOfString = str2.split("-");

		for (int k = 0; k < arrayOfString.length; k++)
		{
			if (BasicStringUtil.isNotNullString(str3 = arrayOfString[k]))
			{
				str1 = "SELECT ID,ITEM_ORDER,ITEM_SHOW_NAME,ITEM_DB_CODE,ITEM_DB_TYPE,ITEM_EDIT_TYPE,ITEM_EDIT_LEN,ITEM_EDIT_NEED,ITEM_EDIT_DEFAULT,ITEM_LOG_DESC,ITEM_ISSHOW,ITEM_MEMORY,ITEM_PARCONF,ITEM_ISQUERY,ITEM_ISSEQNUM FROM BASIC_DOC_INDEX_CNF ";
				str1 = str1 + " WHERE DOC_ID=" + str3 + " ";

				Map localMap2 = DBExecuteMgr.ExecuteSelectSQL(str1 = str1 + " ORDER BY DOC_ID,ITEM_ORDER,ID", 0, -1);

				for (int m = 1; m < localMap2.size(); m++)
				{
					if ((localMap1 = (Map) localMap2.get(String.valueOf(m))) != null)
					{
						str7 = (String) localMap1.get("ID");
						str6 = (String) localMap1.get("ITEM_ORDER");
						str4 = (String) localMap1.get("ITEM_SHOW_NAME");
						str5 = (String) localMap1.get("ITEM_DB_CODE");
						str8 = (String) localMap1.get("ITEM_DB_TYPE");

						if (BasicStringUtil.isNotNullString(str5))
						{
							localRSField = docMakeRSMemoryUtil.getRSField(localMap1);

							if (i <= 99)
							{
								if (localRSField != null)
								{
									if (BasicNumberUtil.getNumber(str6) == i + localVector1.size())
									{
										if (("STRING".equalsIgnoreCase(localRSField.fieldType)) && (BasicStringUtil.isEqualIgnoreCaseInString(str8, "STRING", "NUMBER")))
										{
											localRSField.fieldDbName = ("FIELD" + BasicStringUtil.fillLeftStringNotruncate(String.valueOf(i), 2, "0"));

											if (j == 0)
											{
												if (localVector2.contains(localRSField.fieldDbName))
												{
													this._$2 = (_$1(str3) + "->" + str4 + ",自定义数字数据库字段重复!");
													_$1.error(this._$2);

													return false;
												}

												if (!_$1(str7, localRSField.fieldDbName))
												{
													this._$2 = (_$1(str3) + "->" + str4 + ",保存档案字段配置写数据库字段代码失败!");
													_$1.error(this._$2);

													return false;
												}

												localVector2.add(localRSField.fieldDbName);
											}
											else
											{
												if ((BasicStringUtil.isNotNullString(str5)) && (localVector2.contains(str5)))
												{
													this._$2 = (_$1(str3) + "->" + str4 + ",自定义数字数据库字段重复!");
													_$1.error(this._$2);

													return false;
												}

												if (BasicStringUtil.isNullString(str5))
												{
													if (!_$1(str7, localRSField.fieldDbName))
													{
														this._$2 = (_$1(str3) + "->" + str4 + ",本案卷类型已经存在数据但是字段代码为空!");
														_$1.error(this._$2);

														return false;
													}

													localVector2.add(localRSField.fieldDbName);
												}
												else
												{
													localVector2.add(str5);
												}

											}

											i++;
										}
										else if ("DELETE".equalsIgnoreCase(localRSField.fieldType))
										{
											i++;
										}
										else
										{
											if (localVector1.contains(localRSField.fieldDbName))
											{
												this._$2 = (_$1(str3) + "->" + str4 + ",自定义数字数据库字段重复!");
												_$1.error(this._$2);

												return false;
											}

											localVector1.add(localRSField.fieldDbName);

											if (localRSField.fieldDbName.startsWith("FIELD"))
											{
												String str9;
												if ((BasicNumberUtil.isNumberString(str9 = localRSField.fieldDbName.substring("FIELD".length()))) && (BasicNumberUtil.getNumber(str9) <= 30))
												{
													this._$2 = (_$1(str3) + "->" + str4 + ",自定义数字需要在数据库定义字段，并且大于FIELD30!");
													_$1.error(this._$2);

													return false;
												}
											}
										}
									}
									else
									{
										this._$2 = (_$1(str3) + "->" + str4 + ",保存档案字段配置【顺序号】错误,应该为【" + i + "】!");
										_$1.error(this._$2);

										return false;
									}
								}
								else
								{
									this._$2 = (_$1(str3) + "->" + str4 + ",保存档案字段配置错误!");
									_$1.error(this._$2);

									return false;
								}
							}
							else
							{
								this._$2 = "保存文档查询项定义太多!";
								_$1.error(this._$2);

								return false;
							}
						}
						else
						{
							this._$2 = (_$1(str3) + "->" + str4 + ",字段代码为空!");
							_$1.error(this._$2);

							return false;
						}
					}
					else
					{
						this._$2 = (_$1(str3) + ",保存档案字段配置错误!");
						_$1.error(this._$2);

						return false;
					}
				}
			}
		}

		return true;
	}
}