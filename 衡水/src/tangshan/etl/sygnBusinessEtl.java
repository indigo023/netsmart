package tangshan.etl;

import basic.BasicParamString;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class sygnBusinessEtl implements EtlCustomRunInterface
{

	private final Logger logger = Logger.getLogger(sygnBusinessEtl.class.getName());

	@Override
	public int etlRun(EtlField arg0)
	{
		logger.info("etl -------------------beigin-----------------");

		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("tangshan");


		if(dbTran.beginTran())
		{
			boolean getDataFlag = getBusiDzdaData(dbTran,cnfTran);
			if(getDataFlag)
			{
				dbTran.commitTran();
				System.out.println("---------------数据提交了------------");
			}
			else
			{
				dbTran.roolbackTran();
				System.out.println("---------------数据回滚了------------");
			}

		}
		logger.info("etl -------------------end-----------------");

		return 0;
	}




	private boolean getBusiDzdaData(DBExecuteTranMgr dbTran,cnfDBExecuteTranMgr cnfTran)
	{
		boolean retFlag = false;
		String str = "%-";
		for(int i=1;i<11;i++)
		{
			System.out.println("-----循环层级："+i);
			str = str + "%-";
//			String selSql = "select id,parent_id,ownstring,excel_id,excel_parent_id,business_code,business_name from basic_doc_info where ownstring like '2700-%'  and ownstring like '"+str+"' " ;
			String selSql = "select id,parent_id,ownstring,excel_id,excel_parent_id,business_code,business_name from basic_doc_info where ownstring like '9999-0-%'  and ownstring like '"+str+"' " ;

			Map allDataMap = dbTran.ExecuteSelectAllSQL(selSql);
			if(allDataMap.size()>1)
			{
				Map tempMap = new HashMap();
//				String id = "";
//				String parentId = "";
				String ownstr = "";
				String excelId = "";
//				String excelParentId = "";
//				String businessCode = "";
//				String businessName = "";
				for(int k=1;k<allDataMap.size();k++)
				{
					tempMap = (Map) allDataMap.get(String.valueOf(k));
					excelId = (String) tempMap.get("EXCEL_ID");
					ownstr = (String) tempMap.get("OWNSTRING");
					String newParentId =(String) tempMap.get("ID");

					//此时，需要将所有excelId为  上面查出来的excelid的 华信数据，插入到档案表中。
					Map allHuaXinMap = cnfTran.ExecuteSelectAllSQL("SELECT ID EXCEL_ID,PARENT_ID EXCEL_PARENT_ID,YWLXDM BUSINESS_CODE,YWLXMC BUSINESS_NAME FROM bspdev.view_ywlxdm WHERE  PARENT_ID='"+excelId+"'");

					Map tempHuaxinMap = new HashMap();
					String insertSql = "";
					for(int j=1;j<allHuaXinMap.size();j++)
					{
						tempHuaxinMap = (Map) allHuaXinMap.get(String.valueOf(j));

						//先判断一下，该数据EXCEL_ID是否已经存在于 档案系统中。存在的话，就跳过他。
						if(dbTran.isExistsData("select id from basic_doc_info where excel_id ='"+tempHuaxinMap.get("EXCEL_ID")+"' ") || dbTran.isExistsData("select id from basic_doc_info where BUSINESS_CODE ='"+tempHuaxinMap.get("BUSINESS_CODE")+"' ") )
						{
							// 这里面的内容，主要处理 已经同步的数据，如果已经同步则跳过  并仔细记录。
							String getSql = BasicParamString.getParseString("select id from basic_doc_info where EXCEL_ID ={:EXCEL_ID} AND EXCEL_PARENT_ID ={:EXCEL_PARENT_ID} AND  BUSINESS_CODE ='{:BUSINESS_CODE}' ", tempHuaxinMap);
							if(dbTran.isExistsData(getSql))
							{
								logger.info("该笔业务完全存在，不需要变动！");
								retFlag = true;
							}
							else
							{

								logger.info("判断是否存在业务类--getSql:"+getSql);

								String updateSygnSql = " update BASIC_DOC_INFO set sygn_flag =10,sygn_desc ='该类型的excel_id、excel_parent_id、business_code数据，与业务同步表中的数据不统一'  where business_code ='"+tempHuaxinMap.get("BUSINESS_CODE")+"' ";
								if(dbTran.ExecuteUpdateSQL(updateSygnSql)>0)
								{
									logger.info("---记录一笔异常到basic_doc_info 的sygn_desc 中成功！");
								}
								else
								{
									logger.error("更新语句时，失败了！updateSygnSql:"+updateSygnSql);
									return false;
								}
							}
						}
						else
						{
							//未同步的，则同步一下。
							String newId = dbTran.getFirstSQLFieldValue("select nextval for  \"dzdadb\".S_BASIC_DOC_INFO from sysibm.sysdummy1");

							String newOwnStr = ownstr + newId + "-";

							insertSql = " INSERT INTO \"dzdadb\".BASIC_DOC_INFO (EXCEL_ID,EXCEL_PARENT_ID,BUSINESS_CODE,BUSINESS_NAME,ID,PARENT_ID,OWNSTRING,CODE,NAME,  LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES "
									+ "('{:EXCEL_ID}','{:EXCEL_PARENT_ID}','{:BUSINESS_CODE}','{:BUSINESS_NAME}' , '" + newId + "','" + newParentId
									+ "','" + newOwnStr + "','"+newId+"','{:BUSINESS_NAME}',  '"+(i+2)+"',  'YW','02',2,0) ";

							insertSql = BasicParamString.getParseString(insertSql, tempHuaxinMap);
							System.out.println("insertSql----"+insertSql);
							if(dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
							{
								//业务类basic_doc_info 插入成功以后，我们可以开始处理  对应的业务类型代码等表。
								if(sygnBusinessCodeData(dbTran, newId, tempHuaxinMap))
								{
									System.out.println("成功插入一条数据！");

									//开始往loan_main_ajxx表中插入目录数据。
//									String ajType = dbTran.getFirstSQLFieldValue("select code from basic_doc_info where business_code ='"+tempHuaxinMap.get("BUSINESS_CODE")+"'");
//									String getSelAjxxnameSql = "select * from ";
									retFlag = true;

								}
								else
								{
									logger.error("同步业务类型代码相关数据失败了！");
									return false;
								}
							}
							else
							{
								logger.error("插入数据失败了！sql:"+insertSql);
								return false;
							}
						}
					}

					//看看当前业务类，下面总共有多少子集。然后好更新leverl  和 has_child
					String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='"+newParentId+"'");
					String updateHasChildSql = "update basic_doc_info set has_child ='"+hasChild+"' where id = '"+newParentId+"'";
					if(dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql))
					{
						logger.info("该层级excelId"+excelId+"处理完成---------------------------!");
						retFlag = true;
					}
					else
					{
						logger.error("更新业务类的层级数失败了！"+updateHasChildSql);
						return false;
					}
				}
			}

		}


		return retFlag;

	}


	//sygnBusinessCodeData()
	private boolean sygnBusinessCodeData(DBExecuteTranMgr dbTran, String docId, Map huaXinDataMap)
	{
		boolean retFlag = false;
		String existSql = "select business_code from basic_doc_business where business_code ='"+huaXinDataMap.get("BUSINESS_CODE")+"'";
		if(!dbTran.isExistsData(existSql))
		{
			String businessId = dbTran.getSequence("S_BASIC_DOC_BUSINESS");
			String insertBusinessSql = "insert into basic_doc_business (DOC_ID,BUSINESS_ID,BUSINESS_CODE,BUSINESS_NAME) values ("+docId+","+businessId+",'"+ (String)huaXinDataMap.get("BUSINESS_CODE")+"','"+ (String)huaXinDataMap.get("BUSINESS_NAME")+"'  ) ";
			if(dbTran.ExecuteUpdateOnlyoneSQL(insertBusinessSql))
			{
				String processCreateId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
				String insertCreateSql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values ("+docId+","+businessId+","+processCreateId+",'create','创建') ";
				if(dbTran.ExecuteUpdateOnlyoneSQL(insertCreateSql))
				{
					String paramCreateId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
					String createParamDesc = "OVER_DATE,BAR_CODE,SOURCE_TYPE,IS_HAVEPAPER,AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,MULTI_JNXX_FLAG,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30";
					String insertCreateCenterSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )"
							+ " values ("+paramCreateId+","+docId+","+businessId+","+processCreateId+", 0 , 'AJXX_SQL_FIELD' ,'"+createParamDesc+"',null,0, 'PROCESS' ) ";
					if(dbTran.ExecuteUpdateOnlyoneSQL(insertCreateCenterSql))
					{
						String processQueryId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
						String insertQuerySql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values ("+docId+","+businessId+","+processQueryId+",'query','查看') ";
						if(dbTran.ExecuteUpdateOnlyoneSQL(insertQuerySql))
						{
							//
							String paramQueryId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
							String insertQueryBeforeSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )"
									+ " values ("+paramQueryId+","+docId+","+businessId+","+processQueryId+", 0 , 'AJXX_SQL_FIELD' ,'FIELD01',null,0, 'PROCESS' ) ";
							if(dbTran.ExecuteUpdateOnlyoneSQL(insertQueryBeforeSql))
							{
								logger.info("插入business_code相关数据成功！");
								retFlag = true;
							}
							else
							{
								logger.error("插入create数据失败了！insertQueryBeforeSql： "+insertQueryBeforeSql);
							}
						}
						else
						{
							logger.error("插入query数据失败了insertQuerySql："+insertQuerySql);
						}

					}
					else
					{
						logger.error("插入create执行中的数据失败了："+insertCreateCenterSql);
						return false;
					}
				}
				else
				{
					logger.error("插入craete数据失败了insertCreateSql："+insertCreateSql);
				}
			}
			else
			{
				logger.error("插入business数据失败了！ssql:"+insertBusinessSql);
			}

		}
		else
		{
			logger.error("档案类型代码，在档案系统中已经存在了sql："+existSql);
		}


		return retFlag;
	}
























}
