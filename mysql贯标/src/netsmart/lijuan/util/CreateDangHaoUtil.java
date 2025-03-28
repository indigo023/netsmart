package netsmart.lijuan.util;

import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import org.apache.log4j.Logger;

import java.util.Map;

/**
 * 
 * @author haddytian
 * 	输入：desc(可为空)
 * 
 * 	输出是否执行成功
 * 
 *	程序功能：
 *	读表archive_regulation，根据字段创建档号
 * 
 */


public class CreateDangHaoUtil 
{
	
	public static final Logger logger = Logger.getLogger(CreateDangHaoUtil.class.getName());
	
//	@Override
//	public int sqlExecute(RSMemoryMgr rsMgr, String desc)
//	{
//		String ajCode = rsMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
//		String danghao = getDangHaoData(ajCode);
//		if(BasicStringUtil.isNotNullString(danghao))
//		{
//			return 1;
//		}
//		else
//		{
//			return 0;
//		}
//	}
	
	public String getDangHaoData(String ajCode,DBExecuteTranMgr dbTran )
	{
//		DBExecuteTranMgr dbTran = new DBExecuteTranMgr(CreateDangHaoUtil.class.getName());
		String danghao = "";
		String ajType = dbTran.getFirstSQLFieldValue("select aj_type from loan_main_ajxx where aj_code = '"+ ajCode +"' ");;
		logger.info("获取到的aj_type为："+ajType);
		
		
		Map dataMap = dbTran.getSelectSQLFieldMap("select aj_branch,aj_year,aj_type,aj_savetime from loan_main_ajxx where aj_code ='" + ajCode + "'");
	    String guidangType = dbTran.getFirstSQLFieldValue("select guidang_type from basic_doc_info where code ='"+ajType+"'");
	    String ajBranch = (String)dataMap.get("AJ_BRANCH");
	    String ajYear = (String)dataMap.get("AJ_YEAR");
	    String saveTime = dbTran.getFirstSQLFieldValue(" select save_code from CNF_DOC_SAVETIME where code ='" + dataMap.get("AJ_SAVETIME") + "' ");
	    
	    dataMap.put("GUIDANGTYPE", guidangType);
	    dataMap.put("AJBRANCH", ajBranch);
	    dataMap.put("AJYEAR", ajYear);
	    dataMap.put("SAVETIME", saveTime);
		
		dataMap.put("DAML", guidangType);
		dataMap.put("AJ_BRANCH", ajBranch);
		dataMap.put("AJ_YEAR", ajYear);
		dataMap.put("AJ_SAVETIME", saveTime);
		
		Map datamsg = dbTran.ExecuteSelectAllSQL("select regu_desc,regu_class,class_desc,regu_type from archive_regulation where aj_type = '"+ guidangType +"' order by item_order");
		logger.info("获取到的datamsg为："+datamsg);
		
//		if(dbTran.beginTran())
//		{
			boolean dbFlag = false;
			Map regFieldMap = null;
			if(datamsg.size() > 1)
			{
				for (int i = 1;i < datamsg.size();i++)
				{
					regFieldMap = (Map) datamsg.get(String.valueOf(i));
					logger.info("regFieldMap:"+regFieldMap);
					String regField = (String) regFieldMap.get("REGU_DESC");
					logger.info("获取到的第"+i+"个字段为："+regField);
					//判断该字段是否最后的自增字段
					String reguType = (String) regFieldMap.get("REGU_TYPE");
					if("1".equals(reguType))
					{
						//用map替换档号中的取值
						danghao = BasicParamString.getParseString(danghao, dataMap);
						//先判断ARCHIVE_FIELD_IDINFO表中有没有跟目前档号相同前缀的剩余的号
						String selsql = "select fieldid from ARCHIVE_FIELD_IDINFO where fielddesc = '"+danghao+"' order by fieldid";
						logger.info("查询语句为："+selsql);
						String fieldid = dbTran.getFirstSQLFieldValue(selsql);
						logger.info("获取到的fielddesc为："+fieldid);
						if(BasicStringUtil.isNotNullString(fieldid))
						{
							if(dbTran.ExecuteUpdateOnlyoneSQL("delete from ARCHIVE_FIELD_IDINFO where fielddesc = '"+danghao+"' and fieldid ='"+fieldid+"' "))
							{
								logger.info("数据处理成功！");
								danghao = danghao + fieldid;
								
								logger.info("生成的档号为："+danghao);
								//用map替换档号中的取值
								String updateSql = "update loan_main_ajxx set dang_hao = '"+ danghao +"' where aj_code = '"+ ajCode +"'";
								if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
								{
									logger.info("自动生成档案成功！!");
									dbFlag = true;
								}
								else
								{
									logger.error("自动生成档案失败！sql:"+updateSql);
									dbFlag = false;
									break;
								}
							}
							else
							{
								logger.error("删除临时档号存储表的数据失败了！"+"delete from ARCHIVE_FIELD_IDINFO where fielddesc = '"+danghao+"' and fieldid ='"+fieldid+"' ");
								dbFlag = false;
								break;
							}
						}
						else
						{
							//取自增位数
							String classDesc = (String) regFieldMap.get("CLASS_DESC");
							String nextValue = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "DANG_HAO", "always", danghao);
							danghao = danghao + BasicStringUtil.fillLeftString(nextValue, Integer.valueOf(classDesc), "0");
							
							String updateSql = "update loan_main_ajxx set dang_hao = '"+ danghao +"' where aj_code = '"+ ajCode +"'";
							if(dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
							{
								logger.info("自动生成档案成功002！!");
								dbFlag = true;
							}
							else
							{
								logger.error("自动生成档案失败002！sql:"+updateSql);
								dbFlag = false;
								break;
							}
							
						}
					}
					else
					{
						danghao = danghao + regField ;
					}
				}
				
				if(dbFlag)
				{
					logger.info("档号生成结束了，数据库提交！档号为："+danghao);
//					dbTran.commitTran();
				}
				else
				{
					logger.info("档号生成失败了，数据库回滚！");
//					dbTran.roolbackTran();
					danghao = null;
				}
				
			}
			else
			{
				logger.error("查询到archive_regulation表中没有配置该业务类型，请先进行配置！");
			}
//		}
//		else
//		{
//			logger.error("开启数据库事物失败了！");
//		}

		return danghao;
		
	}

}
