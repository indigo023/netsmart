package ziliao;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.Map;

/**
 * 六盘水公积金协通提取数据进行迁移（数据+图片）
 * @author panhaopeng
 * @createDate 2020年7月30号
 */
public class SyncXieTongTiquAjxxJnxxFileDataLocalEtl implements EtlCustomRunInterface
{
	//记录日志
	private Logger logger = Logger.getLogger(getClass());
	//设置全局变量，连接文档服务器
//	docClient zhengshiClient = null;
	//设置全局变量
	boolean isUploadFlag = false;
	private String doDate=null;
	private String table=null;
	
	//etl运行类的方法
	@Override
	public int etlRun(EtlField arg0) {
		logger.info("进入SyncXieTongAjxxJnxxFileDataLocalEtl  start。。。。。");
	    //获取备注信息
	    Map descMap = BasicStringUtil.getParseMapString(arg0.etlRunDesc);
	    doDate = (String)descMap.get("doDate");
	    table = (String)descMap.get("table");

		//连接我们自己的数据库
		DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
		//连接业务系统的数据库
		cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr("ywxt");
		//判断连接文档服务器是否成功
		if (syncAllAjxxData(tranMgr, cnfTranMgr)) 
		{
			return 1;
		}
		else 
		{
			logger.info("终止SyncXieTongAjxxJnxxFileDataLocalEtl  break。。。。。");
		}
		
		logger.info("结束SyncXieTongAjxxJnxxFileDataLocalEtl  end。。。。。");
		
		return 0;
	}
	
	//迁移案卷信息
	private boolean syncAllAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr)
	{
		boolean syncFlag = false;
		//获取业务系统档案信息
		//先进行一个业务类型测试  T1  FIELD03='T1' AND FIELD01='T1309484'  doDate
//		String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM V_TIQU WHERE FIELD02 LIKE '%2019%' OR FIELD02 LIKE '%2020%' ";(to_char(FIELD02,'yyyyMMdd') LIKE '%"+doDate+"%')
//		String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 LIKE '"+doDate+"%' ";
//		String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,SQBH,LRRQ FROM "+table+" WHERE FIELD02 LIKE '"+doDate+"%'";
//		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 LIKE '"+doDate+"%'";
//		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 between '20191201' and '" + doDate + "%' and field03 = 'JC'";
//		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 between '20191201' and '"+doDate+"%' and field03 in ('BA','GC','A1','A5','B2','ZY','C1','A3','BG')";
//		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 between '20191201' and '"+doDate+"%' and field03 in ('A4','B3')";
//		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+ "WHERE FIELD02 between '20181101' and '20191201' and field03 = '"+doDate+"'";
		String cnfSelectSql = "SELECT FIELD01,YWID,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM "+table+" WHERE FIELD02 BETWEEN '"+doDate+"%' AND '20191130'";
		System.out.println("cnfSelectSql:"+cnfSelectSql);
		Map ywTempMap =null;
		//连接数据库工具类
		BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfTranMgr, "ntgjj.xtdata.SyncXieTongTiquAjxxJnxxFileDataLocalEtl");
		//对获取的数据进行分页查询
		if (dbFileUtil.loadDbData(cnfSelectSql,1000)) 
		{
			while (dbFileUtil.hasNext()) 
			{
				ywTempMap = dbFileUtil.next();
				//历史数据迁移在档案系统里面的业务类型都加了_XT
				String qianyiYwdm = (String) ywTempMap.get("FIELD03") + "_QY";
				ywTempMap.put("QIANYIYWDM", qianyiYwdm);
				isUploadFlag = false;


				//判断改该条数据是否已经存在图片是否已经同步，如果存在则进行下一条数据获取
				if (!isExistRecordYw(tranMgr, ywTempMap))
				{	
					//获取数据进行创建案卷
					if (syncAjxxData(tranMgr, cnfTranMgr, ywTempMap)) 
					{
						logger.info("同步业务案卷数据成功。。。。FIELD01:"+(String) ywTempMap.get("FIELD01"));
						
						//判断案卷是否已经创建成功或者已经存在
						if (isUploadFlag) 
						{
							//下载上传图片
							if (uploadAjxxFiles(tranMgr, cnfTranMgr,ywTempMap)) 
							{
								if (recordYw(tranMgr, ywTempMap)) 
								{
									logger.info("流水号为："+(String) ywTempMap.get("FIELD01")+",业务代码："+(String) ywTempMap.get("FIELD03")+",迁移成功！");
								}
								else 
								{
									logger.info("流水号为："+(String) ywTempMap.get("FIELD01")+",业务代码："+qianyiYwdm+",迁移状态记录失败！");
									break;
								}
							}
							else 
							{
								logger.info("流水号为："+(String) ywTempMap.get("FIELD01")+",业务代码："+qianyiYwdm+",图片迁移失败！");
							}
						}
					}
					else 
					{
						logger.info("流水号为："+(String) ywTempMap.get("FIELD01")+",业务代码："+qianyiYwdm+",业务数据同步失败！");
					}
				}
				else 
				{
					logger.info("业务图片已经同步，流水号为："+(String) ywTempMap.get("FIELD01")+",业务代码："+(String) ywTempMap.get("FIELD03")+" ");
				}
			}
		}
		
		return syncFlag; 
	}
	
	//对目录里面得图片进行下载然后上传到档案系统
	private boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr,Map ywTempMap)
	{
		boolean uploadFlag = true;
		String[] field033 = ((String) ywTempMap.get("FIELD03")).split("_QY");
		String sjlx_yw = field033[0];
		//根据field01查询目录信息 sjlx+ywid   = field01  v_arcsj里面有所有信息
//		String selectSql = "SELECT YWID,JBWD,SJLX,ID,PID,MXID,NAME,PATHNAME,SJNAME,SJDM,SJMC FROM V_ARCSJ WHERE SJLX||YWID='" + (String)datemp.get("FIELD01") + "'";
//		String selectSql = "SELECT YWID,JBWD,SJLX,ID,PID,MXID,NAME,PATHNAME,SJNAME,SJDM,SJMC FROM V_ARCSJ WHERE SJLX = 'SQ' AND YWID='" + (String)datemp.get("SQBH") + "'";
		String selectSql = "SELECT YWID,SJLX,ID,PID,MXID,NAME,PATHNAME,SJNAME,SJDM,SJMC FROM V_ARCSJ WHERE SJLX = '"+sjlx_yw+"' AND YWID='"+ (String)ywTempMap.get("YWID")+"'";
		//查询上面的语句，结果以一条数据为一个map值得形式返回
		Map sjMap = cnfTranMgr.ExecuteSelectAllSQL(selectSql);
		//id+mxid  是目录ID的唯一
		Map sjTempMap = null;
		if (sjMap.size() > 1) 
		{
			for(int i = 1; i < sjMap.size(); i++)
			{
				if (!uploadFlag) 
				{
					break;
				}
				//获取每条目录的信息  ChickenRabbit.java.所属案卷   2.目录名称 name  3.图片名称  4.图片路径
				sjTempMap = (Map) sjMap.get(String.valueOf(i));
				String field01e = (String) ywTempMap.get("FIELD01");
				String ywid = (String) ywTempMap.get("YWID");
				String sjlx = sjlx_yw;
				sjlx=sjlx.substring(0,2);
				System.out.println("sjlx:sjlx"+sjlx+"--------field01e:"+field01e+"--------------ywid:"+ywid);
				String sjmc = (String) sjTempMap.get("SJMC");//目录名称
				String pathname =(String) sjTempMap.get("PATHNAME");//图片路径
//				String outFile ="/dzta/archive/0000/2016/12/22/5d7a74be-c7a7-425b-a67f-d1f386c5ca48.jpg";
			    int last =pathname.lastIndexOf("/");
			    int len=pathname.length();
			    String name = pathname.substring(last+1,len);//图片名称
			    String pathnamemk = pathname.substring(0,last);
			    System.out.println(pathnamemk);
//			    String name = (String) sjTempMap.get("NAME");
			    sjTempMap.put("PATHNAMEMK", pathnamemk);//文件夹路径
			    sjTempMap.put("PATHNAME", pathname);//图片路径
			    sjTempMap.put("NAME", name);//图片名称
			    sjTempMap.put("YWID", ywid);//业务ID
			    sjTempMap.put("SJLX", sjlx);//收件类型
			    sjTempMap.put("FIELD01", field01e);//业务流水号
				if (BasicStringUtil.isNotNullString(sjmc)) 
				{	
					//判断文件夹是否存在
					if (BasicFileUtil.isExistFolder(pathnamemk)) 
					{
						logger.info("进入上传程序:...........:");
						uploadFlag = docServerAppendData(tranMgr, sjTempMap);
						if (!uploadFlag) 
						{
							logger.info("上传失败。。ywId:"+sjlx+ywid+",ywDm:"+ywid+",sjmc:"+sjmc+"。。。fileName："+name+",localUploadPath:"+pathname);
							break;
						}
					}
					else 
					{
						uploadFlag = false;
						logger.info("目录不存在:"+pathnamemk);
						break;
					}
				}
			}
		}else 
		{
			logger.info("该笔档案没有数据");
		}
		
		return uploadFlag;   
	}
	
	
	//根据路径去下载图片然后上传图片到档案系统
	private boolean docServerAppendData(DBExecuteTranMgr tranMgr,Map dateppm)
	{
		boolean appendFlag = false;
		String ajCode = null;
		String jnxxNo = null;
		//sjlx+ywid   = field01   YWID  SJLX
		String selectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='"+(String)dateppm.get("FIELD01")+"' AND FIELD03='"+(String)dateppm.get("SJLX")+"_QY'";
		logger.info("selectSql："+selectSql+"");
		ajCode = tranMgr.getFirstSQLFieldValue(selectSql);
		//判断档案是否存在
		if (BasicStringUtil.isNotNullString(ajCode)) 
		{
			//获取业务类型
			String selectAjType = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+(String)dateppm.get("SJLX")+"_QY')";
			String ajType = tranMgr.getFirstSQLFieldValue(selectAjType);
			//判断业务类型是否存在
			if (BasicStringUtil.isNotNullString(ajType)) 
			{
				//获取目录id  jnno
				String selectAjxxName = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='"+ajType+"' AND NAME='"+(String)dateppm.get("SJMC")+"'";
				jnxxNo = tranMgr.getFirstSQLFieldValue(selectAjxxName);
				//判断目录编号是否存在
				if (BasicStringUtil.isNullString(jnxxNo)) 
				{
					selectAjxxName = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='"+ajType+"' AND NAME like '%其他%'";
					jnxxNo = tranMgr.getFirstSQLFieldValue(selectAjxxName);
				}
			}
		}
		logger.info("案卷："+ajCode+",目录："+jnxxNo);
		//判断案卷目录是否存在
		if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) 
		{
			logger.info("案卷："+ajCode+",目录："+jnxxNo+",filename: "+(String)dateppm.get("NAME")+",开始上传");
			docClient client = new docClient();
			String ip = docServerConfig.getConfigString("svrAddr");
			int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
			boolean connectServer = client.connectServer(ip, port, "libo", "888888");
			if (connectServer) 
			{
				logger.info("连接文档服务器成功！");
				logger.info("localPath:"+(String)dateppm.get("PATHNAME"));
				if (client.setLocalDirectory((String)dateppm.get("PATHNAMEMK"))) 
				{
//					File localFile = new File((String)dateppm.get("PATHNAME")+"/"+(String)dateppm.get("NAME"));
					File localFile = new File((String)dateppm.get("PATHNAME"));
					if (localFile.exists())
					{
						if (localFile.length() > 0) 
						{	
							if(client.openDocument(ajCode, jnxxNo,1))
							{	
								appendFlag = client.appendFile((String)dateppm.get("NAME"));
								logger.info("文件创建成功55555！！！！！！");
								if (!appendFlag) 
								{
									logger.info("文档服务器上传文件失败。。。。");
								}
							} else
							{
								logger.info("打开案卷失败:" + client.getMessage());
							}
						}
					}
					else 
					{
						logger.info("文件存在。。。。");
						appendFlag = false;
					}
				}
				else 
				{
					logger.info("设置上传文件夹localPath："+(String)dateppm.get("PATH NAME")+",失败。。。!");
				}
				client.closeDocument();
			}
			else 
			{
				logger.info("文档服务器连接失败！");
			}
			client.disConnectServer();
		}
		
		return appendFlag;
	}
	
	//获取数据进行创建案卷
	private boolean syncAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map dataMap)
	{
		boolean syncFlag = false;

		String field01 = (String) dataMap.get("FIELD01");
		String field02 = (String) dataMap.get("FIELD02");
		String field03 = (String) dataMap.get("FIELD03");//业务系统里面的业务类型
		String field04 = (String) dataMap.get("FIELD04");
		String field05 = (String) dataMap.get("FIELD05");
		String field06 = (String) dataMap.get("FIELD06");
		String field07 = (String) dataMap.get("FIELD07");
		String field08 = (String) dataMap.get("FIELD08");
		String branchCode = (String) dataMap.get("FIELD09");
		String qianyiYwdm = (String) dataMap.get("QIANYIYWDM");//档案系统里面的业务类型
		
/*		//查询FIELD01对应案卷的办理机构
		String selectSql = "SELECT JBWD FROM V_ARCSJ WHERE SJLX||YWID= '" +field01+ "' ";
		String branchCode = tranMgr.getFirstSQLFieldValue(selectSql);*/
		if (BasicStringUtil.isNullString(field02)) 
		{
			return false;
		}
		
		String user = "libo";
		if (BasicStringUtil.isNullString(branchCode)) 
		{
			branchCode = "999";
		}
		
		dataMap.put("FIELD03", qianyiYwdm);
		dataMap.put("AJ_BRANCH", branchCode);
		dataMap.put("AJ_SCANBRANCH", branchCode);
		dataMap.put("AJ_SCANMAN", user);

		String businessCode = qianyiYwdm;
		//获取迁移档案的业务类型，在正常的业务后面加上QY
		String ajType = tranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"+qianyiYwdm+"')");
		String ajName = field07;
		String ajDate = field02;
		if (BasicStringUtil.isNullString(ajName)) 
		{
			ajName = tranMgr.getFirstSQLFieldValue("SELECT NAME FROM BASIC_DOC_INFO WHERE CODE='"+ajType+"'");
		}
		dataMap.put("AJ_NAME", ajName);
		dataMap.put("AJ_DATE", ajDate);
		String existSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='"+field01+"' AND AJ_TYPE='"+ajType+"'";
		//因为，下面调用方法是封装在工具类里面，带了这个参数，所以创建，可以为空，没有意义
		RSMemoryMgr mgr = new RSMemoryMgr();
		docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);

		if(BasicStringUtil.isNotNullString(field01))
		{
			if (BasicStringUtil.isNotNullString(qianyiYwdm))
			{
				if (BasicStringUtil.isNotNullString(ajType))
				{
					if(BasicStringUtil.isNotNullString(ajDate))
					{
						if (!tranMgr.isExistsData(existSql))
						{
							syncFlag = createUtil.createDocument(businessCode, dataMap, null);
							if (syncFlag) 
							{
								logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
								isUploadFlag = true;
							}
						}
						else 
						{
							logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
							isUploadFlag = true;
							syncFlag = true;
						}
					}
				}
			}
		}
		return syncFlag;
	}
	
	//判断该条数据是否已经存在
	private boolean isExistRecordYw(DBExecuteTranMgr tranMgr,Map ywMap)
	{
		String selectSql = "SELECT FIELD02 FROM YW_QIANYI_RECORD2 WHERE FIELD01='{:FIELD01}'";
		String retStr = tranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selectSql, ywMap));
		if (BasicStringUtil.isNullString(retStr))
		{
			return false;
		} else
		{
			return true;
		}
	}
	
	//记录已经迁移得数据信息
	private boolean recordYw(DBExecuteTranMgr tranMgr,Map ywMap)
	{
		boolean recordFlag = false;
		
		String updateSql = "INSERT INTO YW_QIANYI_RECORD2 (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09) VALUES ('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}')";
		return tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, ywMap));
	}

}
