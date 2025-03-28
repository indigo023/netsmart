package netsmart.bookPacking.service;

import basic.BasicDateUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class BookPackingService
{
	private static Logger logger = Logger.getLogger(BookPackingService.class.getName());

	public static Map packing(String bookIds, String boxId)
	{
		Boolean flag = true;
		String[] books = bookIds.split(",");
		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		HashMap res = new HashMap();

		if (!dbTran.beginTran())
		{
			res.put("flag", false);
			res.put("message", "开启数据库事物失败，册装盒操作失败！");
			return res;
		}

		
		Map boxDataMap = dbTran.getSelectSQLFieldMap("SELECT DOC_TYPE,BOX_ID,ARCHIVE_TEMP_CODE,ARCHIVE_MIN_CODE,ARCHIVE_MAX_CODE FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'");
		String boxType = (String) boxDataMap.get("DOC_TYPE");
		
		String minLjid = "XXXXXXXXXXXXXXXXXXXXXXXXXXYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYY";
		String maxLjid = "";
		
		
		//这里在判断，当前装盒的数据，与已经在盒子内的数据，是否是同一批次（同一种档号）的数据，如果年度或者、类型、或者机构、保管期限 等不一致，就不能随便往这个盒子里面装。
		String beginData = "";
		//首先判断档案盒中，取出最小/大的卷号。
		beginData = (String) boxDataMap.get("ARCHIVE_MIN_CODE");
		
		if(BasicStringUtil.isNotNullString(beginData)&& beginData.contains("-"))
		{
			//如果盒子中装了 卷数据，那么直接拿盒子上的数据。
			beginData = beginData.substring(0, beginData.lastIndexOf("-"));
			if(BasicStringUtil.isNotNullString(beginData))
			{
				//正常获取到档号后，即刻退出循环。
			}
			else
			{
				res.put("flag", false);
				res.put("message", "1案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
				logger.info("1案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
				return res;
			}
		}
		else
		{
			//如果盒子内没有装入其他卷，那么就从勾选的数据中获取。
			for (int i = 0, l = books.length; i < l; i++)
			{
				String bookId = books[i];
				// 判断册所在的卷数据，是否已封卷。
				String ljId = dbTran.getFirstSQLFieldValue(" select LJ_ID from LOAN_LJ_INFO where LJ_ID = (select juan_id from loan_book_info where BOOK_ID ='" + bookId + "') and LJ_FLAG = '10'  ");
				if (BasicStringUtil.isNotNullString(ljId)  && ljId.contains("-"))
				{
					beginData = ljId.substring(0, ljId.lastIndexOf("-"));
					if(BasicStringUtil.isNotNullString(beginData))
					{
						//正常获取到档号后，即刻退出循环。
						break;
					}
					else
					{
						res.put("flag", false);
						res.put("message", "2案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
						logger.info("2案卷的立卷的档号不合规，不能进行后续操作，请联系管理员！");
						return res;
					}
				}
			}
		}
		
		
		
		
		for (int i = 0, l = books.length; i < l; i++)
		{
			String bookId = books[i];
			// 判断册所在的卷数据，是否已封卷。
			String ljId = dbTran.getFirstSQLFieldValue(" select LJ_ID from LOAN_LJ_INFO where LJ_ID = (select juan_id from loan_book_info where BOOK_ID ='" + bookId + "') and LJ_FLAG = '10'  ");
			if (BasicStringUtil.isNotNullString(ljId) && ljId.contains("-"))
			{
				//判断该卷ID，是否是统一一种格式的档号。
//				if(ljId.contains(beginData))
				if(beginData.equals(ljId.substring(0, ljId.lastIndexOf("-"))))
				{
					String bookType = dbTran.getSelectSQLFieldValue("SELECT BOOK_TYPE FROM LOAN_BOOK_INFO WHERE BOOK_ID='" + bookId + "'", "BOOK_TYPE");
					if (boxType.equals(bookType))
					{
						String updateCeSql = "UPDATE LOAN_BOOK_INFO SET FLAG=10,BOX_WKBL='"+boxId+"' WHERE BOOK_ID = '"+bookId+"'";
						if (dbTran.ExecuteUpdateOnlyoneSQL(updateCeSql))
						{
							String updateAjSql = "UPDATE LOAN_MAIN_AJXX SET FLAG = '30' ,BOX_WKBL = '"+boxId+"' WHERE DANG_HAO  =(SELECT JUAN_ID FROM LOAN_BOOK_INFO WHERE BOOK_ID ='" + bookId + "')   ";
							if(dbTran.ExecuteUpdateSQL(updateAjSql)>0)
							{
								logger.info("装盒成功！book_id:"+bookId);
							}
							else
							{
								flag = false;
								logger.info("案卷装盒操作失败:updateAjSql:"+updateAjSql);
								res.put("message", "案卷装盒操作失败");
								break;
							}
						}
						else
						{
							flag = false;
							logger.info("册装盒操作失败:updateCeSql:"+updateCeSql);
							res.put("message", "册装盒操作失败");
							break;
						}
					}
					else
					{
						flag = false;
						res.put("message", "册与盒类型不一致");
						logger.info("册与盒类型不一致");
						break;
					}
					
					//获取一系列卷中最大卷号和最小卷号。
					if(ljId.compareTo(minLjid)<0)
					{
						minLjid = ljId;
					}
					
					if(ljId.compareTo(maxLjid)>0)
					{
						maxLjid = ljId;
					}
				}
				else
				{
					flag = false;
					logger.info("该卷卷号与勾选/盒内的其他卷规格不一样，不能够装入到同一个档案盒中！");
					res.put("message", "该卷卷号与勾选/盒内的其他卷规格不一样，不能够装入到同一个档案盒中！");
					break;
				}
				
				
			} else
			{
				flag = false;
				logger.info("该册所在的卷还未封卷或已装盒！");
				res.put("message", "该册所在的卷还未封卷或已装盒！");
				break;
			}
		}
		
		
		
		
		
		if(flag)
		{
			//获取档案盒的最大档号和最小档号。
			String archiveminCode = (String) boxDataMap.get("ARCHIVE_MIN_CODE");
			String archiveMaxCode = (String) boxDataMap.get("ARCHIVE_MAX_CODE");
			
			if(BasicStringUtil.isNotNullString(archiveminCode, archiveMaxCode))
			{
				//这里在判断数据的最大值和最小值。
//				archiveminCode = archiveminCode.substring(archiveminCode.lastIndexOf("-"), archiveminCode.length());
//				archiveMaxCode = archiveMaxCode.substring(archiveMaxCode.lastIndexOf("-"), archiveMaxCode.length());
				if(minLjid.compareTo(archiveminCode)>0)
				{
					minLjid = archiveminCode;
				}
				
				if(maxLjid.compareTo(archiveMaxCode)<0)
				{
					maxLjid = archiveMaxCode;
				}
			}
			
			
			
			String updateBoxArchiveSql = "update doc_box_wkbl  set ARCHIVE_MIN_CODE ='"+minLjid+"' , archive_max_code ='"+maxLjid+"' where box_id = '"+boxId+"'";
			if(dbTran.ExecuteUpdateOnlyoneSQL(updateBoxArchiveSql))
			{
//				int ajCount = Integer.parseInt(dbTran.getSelectSQLFieldValue("SELECT DOC_COUNT FROM DOC_BOX_WKBL WHERE BOX_ID='" + boxId + "'", "DOC_COUNT"));
				boolean updateCountFlag = dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "),BOX_FLAG=1 WHERE BOX_ID= '"+boxId+"' " );
				
				if (!flag || !updateCountFlag)
				{
					flag = false;
					logger.info("更新数量失败,sql:"+"UPDATE DOC_BOX_WKBL SET DOC_COUNT=(DOC_COUNT+" + books.length + "), BOX_FLAG=1 WHERE BOX_ID= '"+boxId+"'  " );
					res.put("message", "更新数量失败！");
				}
			}
			else
			{
				logger.info("更新档号区间失败了！sql:"+updateBoxArchiveSql);
				res.put("message", "更新档号区间失败了！");
				flag = false;
			}
			
		}
		
		

		
		if (flag)
		{
			res.put("message", "册装盒操作成功");
			dbTran.commitTran();
		} else
		{
			dbTran.rollbackTran();
		}
		res.put("flag", flag);
		return res;
	}

	public static Boolean addBook(String bookCode, String ljId, String user)
	{
		Boolean flag = false;

		System.out.println("-"+ljId+"-");
		System.out.println("-"+bookCode+"-");

		DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
		if (dbTran.beginTran())
		{
			String bookCount = dbTran.getFirstSQLFieldValue("SELECT COUNT(1) BOOKS FROM LOAN_BOOK_INFO WHERE JUAN_ID='" + ljId + "'");
			int count = Integer.parseInt(bookCount);
			count=count+1;
			System.out.println("count-"+count);

			String date = BasicDateUtil.getCurrentDateString();
			String year = BasicDateUtil.getCurrentYearString();

			String daml = dbTran.getFirstSQLFieldValue("SELECT DAML FROM LOAN_LJ_INFO WHERE LJ_ID='" + ljId + "'");

			StringBuffer sb = new StringBuffer();
			sb.append("INSERT INTO LOAN_BOOK_INFO(BOOK_ID, BOOK_CODE, JUAN_ID, BOOK_SCANMAN, BOOK_TYPE,CREATE_TIME,YEAR) VALUES('");
			sb.append(ljId + "-" + count);
			sb.append("','");
			sb.append(bookCode);
			sb.append("','");
			sb.append(ljId);
			sb.append("','");
			sb.append(user);
			sb.append("','");
			sb.append(daml);
			sb.append("','");
			sb.append(date);
			sb.append("','");
			sb.append(year);
			sb.append("')");

			System.out.println("sb-"+sb);
			String updHasBook = "UPDATE LOAN_LJ_INFO SET HAS_BOOK=1 WHERE LJ_ID='" + ljId + "'";
			System.out.println("updHasBook-"+updHasBook);

			if (dbTran.ExecuteUpdateOnlyoneSQL(sb.toString()) && dbTran.ExecuteUpdateOnlyoneSQL(updHasBook))
			{
				flag = true;
			}
		}

		if (flag)
		{
			dbTran.commitTran();
		} else
		{
			dbTran.rollbackTran();
		}

		return flag;
	}
}
