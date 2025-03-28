package getBankEtl;

import basic.*;
import com.itextpdf.text.pdf.codec.Base64;
import database.*;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import getBankEtl.util.AESUtils;
import getBankEtl.util.JianHangAesUtil;
import getBankEtl.util.getBankDataUtil;
import getBankEtl.util.zipUtil;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.jaxws.endpoint.dynamic.JaxWsDynamicClientFactory;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class getBankPicEtl_LPS011 implements EtlCustomRunInterface
{
	public int etlRun(EtlField arg0)
	{
		System.out.println("开始进入回单获取接口etl------------------------start----------------");
		System.out.println("开始进入回单获取接口etl------------如果想单独跑某一个银行某一天的回单，备注填写： bank05=日期;bank_code=901,902,903,909 【其中Field14为日期，bank_code为银行代码。】---------------");
		
		System.out.println("开始进入回单获取接口etl------------如果想单独跑某一笔回单，备注填写： bank_01=银行结算流水号;bank05=日期;bank_code=901,902,903,909 【其中bank05为日期，bank_code为银行代码，bank_01为银行结算流水号。】---------------");
		
		String desc = arg0.getEtlRunDesc();
		Map descMap = BasicStringUtil.getParseMapString(desc);
		
		String bank05Desc = (String) descMap.get("bank05");
		String bankCodeDesc = (String) descMap.get("bank_code");
		String bank01Desc = (String) descMap.get("bank_01");
		
		try
		{
			boolean retFlag = false;
			DBExecuteTranMgr dbTran = new DBExecuteTranMgr("etl.getBankPicEtl");

//			cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("ywxt");1
			//业务系统总是换库，经常换。。。
//			String zjbyhm = systemConfigMgr.getConfigString("dzda_hd.zjb_name");
			
//			cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("dzda_test");
			
			String nowDate = BasicDateUtil.getCurrentDateString();

			
			//贵阳生产：
//			String getYwxtDataSql = "select * from hfmis_test.arc_dzda_info where  Field14 < '" + nowDate
//					+ "' and  (  dzda_flag is null or dzda_flag='0') and  bank_code in (select bank_code from  dangan.basic_bank_url_info where IS_USE_FLAG ='1' and bank_url is not null )  and FIELD13 != '52050151360000000137'";

			//六盘水测试：
//			String getYwxtDataSql = "select * from hfmis_test.arc_dzda_info where  Field14 < '" + nowDate
//					+ "' and  (  dzda_flag is null or dzda_flag='0') and  bank_code in (select bank_code from  dangan.basic_bank_url_info where IS_USE_FLAG ='1' and bank_url is not null )  and FIELD13 != '52050151360000000137'";

			
			
			String selBankCodeSql = "select bank_code from  basic_bank_url_info where IS_USE_FLAG ='1' and bank_url is not null ";
			Map bankAllMap = dbTran.ExecuteSelectAllSQL(selBankCodeSql);
			if(bankAllMap.size()>1)
			{
				Map tempBankMap = new HashMap();
				String bankCodeData = "";
				for(int ii = 1; ii<bankAllMap.size(); ii++)
				{
					tempBankMap = (Map) bankAllMap.get(String.valueOf(ii));
					
					if(BasicStringUtil.isNotNullString(bankCodeData))
					{
						bankCodeData = bankCodeData +",'"+ tempBankMap.get("BANK_CODE")+"'";
					}
					else
					{
						bankCodeData = "'"+(String) tempBankMap.get("BANK_CODE") +"'";
					}
				}
				
				System.out.println("从档案表basic_bank_url_info中获取到的银行编号为---------------："+bankCodeData);
				
//				String getYwxtDataSql = "select * from hfmis.arc_dzda_info where  "
//						+ "  (  dzda_flag='9' ) and  bank_code in ("+bankCodeData+") "; 
//				String getYwxtDataSql = "select BANK01,BANK01 BANK01,FIELD12,FIELD12 BANK03,FIELD13 Bank04,FIELD13,Field14 BANK05,FIELD14,BANK_CODE, BANK_CODE bank_code,AJ_DATE,FIELD01,AJ_NAME,AJ_BRANCH,AJ_SCANBRANCH,BUSINESS_CODE,USERID aj_scanman,field02,field03,field04,field05,field06,USERID   from arc_dzda_info where  "
//						+ "    BANK_CODE in ("+bankCodeData+") and (  dzda_flag is null or dzda_flag='0')  and Field14 >'20210629' and Field14 < '"+nowDate+"' ";
				
				
				String getYwxtDataSql = "select t.*,'999' as aj_branch,'999' as aj_scanbranch,t.bank05 as aj_date,t.bank01 as field01 from DZDA_BANK_INFO t where  t.bank_code in ("+bankCodeData+") and (  t.dzda_flag is null or t.dzda_flag='0')  and t.bank05>'20210629' and t.bank05 < '"+nowDate+"' ";
				if(BasicStringUtil.isNotNullString(bank05Desc,bankCodeDesc))
				{
//					getYwxtDataSql = "select BANK01,BANK01 BANK01,FIELD12,FIELD12 BANK03,FIELD13 Bank04,FIELD13,Field14 BANK05,FIELD14,BANK_CODE, BANK_CODE bank_code,AJ_DATE,FIELD01,AJ_NAME,AJ_BRANCH,AJ_SCANBRANCH,BUSINESS_CODE,USERID aj_scanman,field02,field03,field04,field05,field06,USERID from arc_dzda_info where   BANK_CODE in ("+bankCodeDesc+")  and Field14 = '"+Field14Desc+"'  and (  dzda_flag is null or dzda_flag='0') ";
					getYwxtDataSql = "select t.*,'999' as aj_branch,'999' as aj_scanbranch,t.bank05 as aj_date,t.bank01 as field01  from DZDA_BANK_INFO t where  t.bank_code in ("+bankCodeData+") and (  t.dzda_flag is null or t.dzda_flag='0')  and t.bank05 = '"+bank05Desc+"'  ";
					
				}
				
				if(BasicStringUtil.isNotNullString(bank05Desc,bankCodeDesc,bank01Desc))
				{
//					getYwxtDataSql = "select BANK01,BANK01 BANK01,FIELD12,FIELD12 BANK03,FIELD13 Bank04,FIELD13,Field14 BANK05,FIELD14,BANK_CODE, BANK_CODE bank_code,AJ_DATE,FIELD01,AJ_NAME,AJ_BRANCH,AJ_SCANBRANCH,BUSINESS_CODE,USERID aj_scanman,field02,field03,field04,field05,field06,USERID from arc_dzda_info where  BANK01 = '"+bank01Desc+"'  AND  BANK_CODE in ("+bankCodeDesc+")  and Field14 = '"+Field14Desc+"'  and (  dzda_flag is null or dzda_flag='0') ";
					getYwxtDataSql = "select t.*,'999' as aj_branch,'999' as aj_scanbranch,t.bank05 as aj_date,t.bank01 as field01 from DZDA_BANK_INFO t where t.bank01 = '"+bank01Desc+"'  and  t.bank_code in ("+bankCodeData+") and (  t.dzda_flag is null or t.dzda_flag='0')  and t.bank05 = '"+bank05Desc+"'  ";
					
				}
				
				
				System.out.println("chaxun 待处理回单的sql为--------------："+getYwxtDataSql);
				
				Map allYwMap = dbTran.ExecuteSelectAllSQL(getYwxtDataSql);
				Map tmpMap = new HashMap();
				String updateSql = "";
//				String businessCode = "CAIWU_HD";
				
				String businessCode = "CAIWU_GH";
				String ajType = dbTran.getFirstSQLFieldValue("select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='" + businessCode + "')");
				for (int i = 1; i < allYwMap.size(); i++)
				{
					tmpMap = (Map) allYwMap.get(String.valueOf(i));
					tmpMap.put("BUSINESS_CODE", businessCode);
					tmpMap.put("AJ_TYPE", ajType);
					if (createAjxx(dbTran, tmpMap))
					{
						String existFileSql = "select aj_code from loan_main_file where aj_code ='" + tmpMap.get("AJ_CODE") + "' and jnxx_no=1234 ";
						if (BasicStringUtil.isNullString(dbTran.getFirstSQLFieldValue(existFileSql)))
						{
							if (getBankPicData(dbTran, tmpMap))
							{
								
								
//								updateSql = "update hfmis_test.arc_dzda_info set dzda_flag ='1' where field01='{:FIELD01}' and BANK01 ='{:BANK01}' and bank_code ='{:BANK_CODE}' and id ='{:ID}'";
//								updateSql = "update arc_dzda_info set dzda_flag ='1',FIELD15 = '"+tmpMap.get("AJ_CODE")+"',FIELD16 = '"+tmpMap.get("HUIDAN_PATH")+"' where  BANK01 ='{:BANK01}' and BANK_CODE ='{:BANK_CODE}'  AND  FIELD12 ='{:FIELD12}' AND FIELD13 ='{:FIELD13}' AND FIELD14 ='{:FIELD14}' ";
								updateSql = "update DZDA_BANK_INFO set dzda_flag = '1' , FIELD16 = '"+tmpMap.get("HUIDAN_PATH")+"' where   JZPZH='{:JZPZH}' AND  BANK01 ='{:BANK01}' and BANK03 ='{:BANK03}'  AND  BANK04 ='{:BANK04}' AND BANK05 ='{:BANK05}' AND BANK_CODE ='{:BANK_CODE}'  ";
								updateSql = BasicParamString.getParseString(updateSql, tmpMap);
								if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
								{
									
									System.out.println("处理成功一条，并回写成功了");
									retFlag = true;
								} else
								{
									System.out.println("处理成功一条，但回写时失败了，updateSql:" + updateSql);
									retFlag = false;
									break;
								}
							} else
							{
//								updateSql = "update hfmis_test.arc_dzda_info set dzda_flag ='0' where field01='{:FIELD01}' and BANK01 ='{:BANK01}' and BANK_CODE ='{:BANK_CODE}' and id ='{:ID}'";
//								updateSql = "update arc_dzda_info set dzda_flag ='0' ,FIELD15 = '"+tmpMap.get("AJ_CODE")+"' where  BANK01 ='{:BANK01}' and BANK_CODE ='{:BANK_CODE}'  AND  FIELD12 ='{:FIELD12}' AND FIELD13 ='{:FIELD13}' AND FIELD14 ='{:FIELD14}'  ";
								updateSql = "update DZDA_BANK_INFO set dzda_flag = '0'  where   JZPZH='{:JZPZH}' AND  BANK01 ='{:BANK01}' and BANK03 ='{:BANK03}'  AND  BANK04 ='{:BANK04}' AND BANK05 ='{:BANK05}' AND BANK_CODE ='{:BANK_CODE}'  ";
								
								updateSql = BasicParamString.getParseString(updateSql, tmpMap);
								if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
								{
									System.out.println("处理失败了，并做了标记");
									retFlag = true;
								} else
								{
									System.out.println("处理失败了，标记时也失败了，updateSql:" + updateSql);
									retFlag = false;
									break;
								}
							}
						} else
						{
//							updateSql = "update hfmis_test.arc_dzda_info set dzda_flag ='2' where field01='{:FIELD01}' and BANK01 ='{:BANK01}' and BANK_CODE ='{:BANK_CODE}' and id ='{:ID}'";
//							updateSql = "update arc_dzda_info set dzda_flag ='2', FIELD15 = '"+tmpMap.get("AJ_CODE")+"' where  BANK01 ='{:BANK01}' and BANK_CODE ='{:BANK_CODE}'  AND  FIELD12 ='{:FIELD12}' AND FIELD13 ='{:FIELD13}' AND FIELD14 ='{:FIELD14}' ";
							updateSql = "update DZDA_BANK_INFO set dzda_flag = '2'  where   JZPZH='{:JZPZH}' AND  BANK01 ='{:BANK01}' and BANK03 ='{:BANK03}'  AND  BANK04 ='{:BANK04}' AND BANK05 ='{:BANK05}' AND BANK_CODE ='{:BANK_CODE}'  ";
							
							updateSql = BasicParamString.getParseString(updateSql, tmpMap);
							if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql))
							{
								System.out.println("已有纸质拍照，无需处理，标记成功");
								retFlag = true;
							} else
							{
								System.out.println("已有纸质拍照，无需处理，标记失败了，updateSql:" + updateSql);
								retFlag = false;
								break;
							}
						}
					} else
					{
						System.out.println("创建档案失败了！tmpMap:" + tmpMap);
						retFlag = false;
						break;
					}
				}
				if (retFlag)
				{
					System.out.println("etl 处理成功, 结束了-----------------------");
					return 1;
				}
			}
			else
			{
				System.out.println("档案系统并未在档案数据库中basic_bank_url_info 表中配置IS_USE_FLAG=1 的链接数据。 ");
			}
			
			
			System.out.println("etl 处理, 结束了----------------------");
			return 0;
		} catch (Exception e)
		{
			e.printStackTrace();

			System.out.println("etl 结束了---------------------");
		}
		
		System.out.println("开始进入回单获取接口etl------------------------over----------------");
		
		return 0;
	}

	private boolean createAjxx(DBExecuteTranMgr dbTran, Map tmpMap)
	{
		boolean retFlag = false;
		if ((BasicStringUtil.isNotNullString((String) tmpMap.get("AJ_DATE"), (String) tmpMap.get("AJ_BRANCH"), (String) tmpMap.get("AJ_SCANBRANCH"), (String) tmpMap.get("BUSINESS_CODE")))
				&& (BasicStringUtil.isNotNullString((String) tmpMap.get("FIELD01"), (String) tmpMap.get("BANK01"), (String) tmpMap.get("BANK_CODE"))))
		{
//			String existSql = "select aj_code from loan_main_ajxx where field01 ='{:FIELD01}' and aj_type =(select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='{:BUSINESS_CODE}')) ";
			String existSql = "select aj_code from loan_main_ajxx where field01 ='"+((String)tmpMap.get("BUSINESS_CODE") + (String)tmpMap.get("FIELD01"))+"' and aj_type =(select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='{:BUSINESS_CODE}')) ";
		
			tmpMap.put("FIELD01",(String)tmpMap.get("BUSINESS_CODE") + (String)tmpMap.get("FIELD01"));
			String ajCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(existSql, tmpMap));
			if (BasicStringUtil.isNullString(ajCode))
			{
				String ajType = (String) tmpMap.get("AJ_TYPE");
				
				String ajSaveTime = dbTran.getFirstSQLFieldValue("select doc_time from basic_doc_info where code ='" + ajType + "'");
				if (BasicStringUtil.isNotNullString(ajSaveTime))
				{
					ajSaveTime = "4";
				}
				String ajBranch = dbTran.getFirstSQLFieldValue("select doc_code from doc_to_doc where doc_gs_code ='" + (String) tmpMap.get("AJ_BRANCH") + "'");
				if (BasicStringUtil.isNullString(ajBranch))
				{
					ajBranch = dbTran.getFirstSQLFieldValue("select code from basic_branch_info where branch_code ='" + (String) tmpMap.get("AJ_BRANCH") + "'");
					if (BasicStringUtil.isNullString(ajBranch))
					{
						ajBranch = (String) tmpMap.get("AJ_BRANCH");
					}
				}
				String ajScanBranch = (String) tmpMap.get("BANK_CODE");

				ajScanBranch = dbTran.getFirstSQLFieldValue("select doc_code from doc_to_doc where doc_gs_code ='" + (String) tmpMap.get("BANK_CODE") + "'");
				if (BasicStringUtil.isNullString(ajScanBranch))
				{
					ajScanBranch = (String) tmpMap.get("BANK_CODE");
				}
				String userCode = "xtzd";

				String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "alaways", (String) tmpMap.get("AJ_DATE") + "-" + ajBranch + "-" + ajType);
				ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
				ajCode = "3" + (String) tmpMap.get("AJ_DATE") + ajBranch + ajType + ajNo;

//				String ajName = (String) tmpMap.get("FIELD02");
//				if(BasicStringUtil.isNullString(ajName ))
//				{
//					ajName =  (String) tmpMap.get("PZID");
//				}
				
				String ajName = (String) tmpMap.get("AJ_DATE")+"记账凭证"+tmpMap.get("JZPZH")+"号";
				
				tmpMap.put("AJ_CODE", ajCode);
				tmpMap.put("AJ_NAME", ajName);
				tmpMap.put("AJ_YEAR", BasicStringUtil.left((String) tmpMap.get("AJ_DATE"), 4));
				tmpMap.put("AJ_NO", ajNo);
				tmpMap.put("AJ_TYPE", ajType);
				tmpMap.put("AJ_BRANCH", ajBranch);
				tmpMap.put("AJ_SCANBRANCH", ajScanBranch);
				tmpMap.put("AJ_SCANMAN", userCode);
				tmpMap.put("AJ_SAVETIME", ajSaveTime);
				tmpMap.put("AJ_SCANDATE", BasicDateUtil.getCurrentDateString());
				
//				String insertAjxxSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NAME,AJ_YEAR,AJ_TYPE,AJ_NO,AJ_DATE,AJ_BRANCH,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SAVETIME,AJ_SCANDATE,FIELD01,FIELD02,FIELD03,FIELD04,BANK01,FIELD12,FIELD13,Field14) VALUES ('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_NO}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SAVETIME}','{:AJ_SCANDATE}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:BANK01}','{:FIELD12}','{:FIELD13}','{:FIELD14}')";
				String insertAjxxSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NAME,AJ_YEAR,AJ_TYPE,AJ_NO,AJ_DATE,AJ_BRANCH,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SAVETIME,AJ_SCANDATE,FIELD01,FIELD02,FIELD03,FIELD04,BANK01,BANK03,BANK04,BANK05) VALUES ('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_NO}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SAVETIME}','{:AJ_SCANDATE}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:BANK01}','{:BANK03}','{:BANK04}','{:BANK05}')";
				
				if (dbTran.beginTran())
				{
					if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertAjxxSql, tmpMap)))
					{
						if (insertJnxxUtil(dbTran, tmpMap))
						{
							dbTran.commitTran();
							retFlag = true;
						} else
						{
							dbTran.roolbackTran();
							System.out.println("创建档案时，添加目录失败了");
							retFlag = false;
						}
					} else
					{
						System.out.println("创建档案失败了");
						retFlag = false;
					}
				} else
				{
					System.out.println("创建档案，开启事物失败了");
					retFlag = false;
				}
			} else
			{
//				String existSql = "select aj_code from loan_main_ajxx where field01 ='"+((String)tmpMap.get("BUSINESS_CODE") + (String)tmpMap.get("FIELD01"))+"' and aj_type =(select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='{:BUSINESS_CODE}')) ";
				
//				String ajCode = dbTran.getFirstSQLFieldValue(
//						"select aj_code from loan_main_ajxx where field01 = '" + ((String) tmpMap.get("BUSINESS_CODE")+(String) tmpMap.get("FIELD01")) + "' and aj_type = (select code from basic_doc_info where id =(select doc_id from basic_doc_business where business_code ='" + (String) tmpMap.get("BUSINESS_CODE") + "') )");
				tmpMap.put("AJ_CODE", ajCode);
				retFlag = true;
			}
		} else
		{
			System.out.println("业务系统中间表，当前业务数据存在空值，tmpMap: " + tmpMap);
			retFlag = false;
		}
		return retFlag;
	}

	private boolean insertJnxxUtil(DBExecuteTranMgr dbTran, Map tmpMap)
	{
		boolean retFlag = false;

		Map allJnxxMap = dbTran.ExecuteSelectAllSQL("select id JNXX_NO,name from loan_main_ajxxname where aj_type ='" + (String) tmpMap.get("AJ_TYPE") + "'");
		Map tmpJnxxMap = new HashMap();
		String insertJnxxSql = "";
		if (allJnxxMap.size() > 1)
		{
			for (int i = 1; i < allJnxxMap.size(); i++)
			{
				tmpJnxxMap = (Map) allJnxxMap.get(String.valueOf(i));
				insertJnxxSql = "INSERT INTO  (AJ_CODE,JNXX_NO,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,JNXX_TITLE,ITEM_ORDER) VALUES ('{:AJ_CODE}','{:JNXX_NO}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:AJ_DATE}','{:NAME}'," + i + ")";
				insertJnxxSql = BasicParamString.getParseString(insertJnxxSql, tmpJnxxMap, tmpMap);
				if (dbTran.ExecuteUpdateOnlyoneSQL(insertJnxxSql))
				{
					retFlag = true;
				} else
				{
					System.out.println("创建档案时，添加目录失败了，sql:" + insertJnxxSql);
					retFlag = false;
					break;
				}
			}
		} else
		{
			retFlag = true;
		}
		return retFlag;
	}

	private boolean getBankPicData(DBExecuteTranMgr dbTran, Map tmpMap)
	{
		AESUtils aes = new AESUtils();
		boolean retFlag = false;
		getBankDataUtil getBankUtil = new getBankDataUtil();
		
		System.out.println("从业务中间表中获取的相关数据为------："+tmpMap);
		
		Map urlDataMap = getBankUtil.getBankUrlData(dbTran, tmpMap);
		if (urlDataMap != null)
		{
			String url = (String) urlDataMap.get("BANK_URL");
			String data = (String) urlDataMap.get("DATA");
			String bankCode = (String) urlDataMap.get("BANK_CODE");
			String passWord = (String) urlDataMap.get("PASSWORD");
			
			System.out.println("-----接口传参为~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~：----："+data);
			
			if (BasicStringUtil.isNotNullString(url, data))
			{
				String resultData = "";
				if ((url.contains("?wsdl")) || (url.contains("?WSDL")))
				{
					System.out.println("----处理webservice接口--------");
					if ("901xxxxxxxxxxxxxxxxx".equals(bankCode))
					{
						JaxWsDynamicClientFactory clientFactory = JaxWsDynamicClientFactory.newInstance();
						Client client = clientFactory.createClient(url);
						try
						{
							Object[] result = client.invoke("getBankFileExe", new Object[] { data });
							for (int i = 0; i < result.length; i++)
							{
								resultData = resultData + result[i];
							}
							System.out.println("cxf接口调用结束啦");
						} catch (Exception e)
						{
							e.printStackTrace();
//							System.out.println("调用cxfWebService接口异常，失败了！", e);
						}
					}
				} 
				else if ("902xxxxxxxxxxxxxxxxxxx".equals(bankCode))
				{
					resultData = jsonInterfaceUtil(url, data);
				}
//				else if("631".equals(bankCode))
//				else if(bankCode.startsWith("63"))
//				{
//					System.out.println("--工商银行请求--");
//					resultData = interfaceUtil(url, data);
////					System.out.println("--------------------接口回参为："+resultData);
//				} 
//				else if("601".equals(bankCode))
				else if(bankCode.startsWith("105000"))
				{
					System.out.println("--建设银行请求--");
					resultData = interfaceUtil(url, data);
//					System.out.println("--------------------接口回参为："+resultData);
					
					byte[] decode = JianHangAesUtil.parseHexStr2Byte(resultData);
					byte[] decryptResult = JianHangAesUtil.decrypt(decode, passWord);
					try
					{
						resultData =  new String(decryptResult, "UTF-8");
						
//						System.out.println("-----------回参解密后："+resultData);
					} catch (UnsupportedEncodingException e)
					{
						// TODO Auto-generated catch block
						e.printStackTrace();
//						System.out.println("解密回参失败了！",e);
					}
				}
//				else if(bankCode.startsWith("69"))
//				{
//					System.out.println("--请求中国银行--");
//					resultData = interfaceUtil(url, data);
//					System.out.println("---请求中国银行结束---");
//				}
				else
				{
					System.out.println("非加密，标准接口银行调用--");
					resultData = interfaceUtil(url, data);
				}
				
				if (BasicStringUtil.isNotNullString(resultData))
				{
					if (getFileFromZipBase64(resultData, getBankUtil, urlDataMap, dbTran, tmpMap))
					{
						retFlag = true;
					} else
					{
						System.out.println("接收处理银行数据包出错了。");
						retFlag = false;
					}
				} else
				{
					System.out.println("调用接口失败了，获取参数为空");
					retFlag = false;
				}
			} else
			{
				System.out.println("根据业务系统的参数，获取银行接口的url失败了,urlDataMap:" + urlDataMap);
				retFlag = false;
			}
		} else
		{
			System.out.println("根据业务系统的参数，获取银行接口的url等数据失败了");
			retFlag = false;
		}
		return retFlag;
	}

	private boolean getFileFromZipBase64(String resultData, getBankDataUtil getBankUtil, Map urlDataMap, DBExecuteTranMgr dbTran, Map tmpMap)
	{
		boolean retFlag = false;

		resultData = getBankUtil.getBankDataAse(resultData, urlDataMap);

//		System.out.println("resultData-------------:"+resultData);
		
		Map resultDataMap = new HashMap();
		resultDataMap = getBankUtil.getMapFromStr(resultData);
		if (resultDataMap != null)
		{
			if ("1".equals(resultDataMap.get("code")))
			{
				String base64Zip = (String) resultDataMap.get("fileBase");
				if (BasicStringUtil.isNullString(base64Zip))
				{
					base64Zip = (String) resultDataMap.get("filebase");
				}
				Map zipDataXmlMap = new HashMap();
				System.out.println("已经开始处理压缩包啦-----------");
				zipDataXmlMap = getZipSource(base64Zip, tmpMap, dbTran, zipDataXmlMap);
				if (zipDataXmlMap != null)
				{
					docClient docClient = getDocClient();
					if (docClient != null)
					{
						if (appendFile(tmpMap, docClient, zipDataXmlMap, dbTran))
						{
							System.out.println("成功处理一笔，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
							return true;
						}
						System.out.println("上传文件一系列操作失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
						retFlag = false;
					} else
					{
						System.out.println("连接文档服务器失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
						retFlag = false;
					}
				} else
				{
					System.out.println("2处理压缩包文件，失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
					retFlag = false;
				}
			} else
			{
				System.out.println("接口调用失败了，业务接口回参为：" + resultDataMap);
				System.out.println("调用银行接口后，银行接口处理失败了,失败原因：" + resultDataMap.get("message"));
				System.out.println("调用银行接口后，银行接口处理失败了。失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
				retFlag = false;
			}
		} else
		{
			System.out.println("解析回参失败了，银行接口处理失败了。失败了，档案编号：" + tmpMap.get("AJ_CODE") + ",业务流水号：" + tmpMap.get("FIELD01") + ",银行结算流水号：" + tmpMap.get("BANK01"));
			retFlag = false;
		}
		return retFlag;
	}

	private Map getZipSource(String base64Zip, Map tmpMap, DBExecuteTranMgr dbTran, Map zipDataXmlMap)
	{
		byte[] fileSource = Base64.decode(base64Zip);
		String zipPath = getZipFile(fileSource, tmpMap);
		if (zipPath != null)
		{
			String destDir = BasicStringUtil.cutRightString(zipPath, ".zip".length());
			BasicFileUtil.makeDirectory(destDir);

			System.out.println("获取到的压缩包路径为zipPath:" + zipPath + " ，待解压的文件夹路径为destDir:" + destDir);
			if (BasicFileUtil.isExistFile(zipPath))
			{
				zipUtil zip = new zipUtil();
				String uniCode = "GBK";
				if (zip.unZip(zipPath, destDir, uniCode))
				{
					System.out.println(zipPath + "解压成功");

					zipDataXmlMap = getDataFromXml(dbTran, destDir, tmpMap);
					if ((zipDataXmlMap != null) && (zipDataXmlMap.size() > 0))
					{
						zipDataXmlMap.put("destDir", destDir);

						return zipDataXmlMap;
					}
					System.out.println("1解析xml文件失败了，未获取到数据");
				} else
				{
					System.out.println("1解压压缩包失败了");
				}
			} else
			{
				System.out.println("2接收压缩包失败了002");
			}
		} else
		{
			System.out.println("1接收压缩包失败了001");
		}
		return null;
	}

	private String getZipFile(byte[] fileSource, Map tmpMap)
	{
		String zipPath = docServerConfig.getConfigString("debug.filepath");
		zipPath = BasicFileUtil.getMakeFilePath(zipPath, "DZDA_BANK");

		String addPathStr = BasicDateUtil.getCurrentDateString();
		String addFilePath = BasicFileUtil.getMakeFilePath(zipPath, addPathStr);
		if (BasicFileUtil.makeDirectory(addFilePath))
		{
			zipPath = addFilePath;
		}
		FileOutputStream fos = null;
		BufferedOutputStream bos = null;
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		String timeStamp = sdf.format(new Date()).trim();
		timeStamp = timeStamp + "-" + tmpMap.get("FIELD01") + "-" + BasicStringUtil.getRandomString(4);

		String destZipFilePath = BasicFileUtil.getMakeFilePath(zipPath, timeStamp + ".zip");
		System.out.println("压缩文件临时路径:" + destZipFilePath);
		try
		{
			new File(destZipFilePath);
			fos = new FileOutputStream(destZipFilePath);
			bos = new BufferedOutputStream(fos);
			bos.write(fileSource);
			bos.flush();
		} catch (IOException e)
		{
			e.printStackTrace();
			System.out.println("接收压缩包路径错误");
			return null;
		} finally
		{
			try
			{
				if (bos != null)
				{
					bos.close();
					bos = null;
				}
				if (fos != null)
				{
					fos.close();
					fos = null;
				}
			} catch (IOException e)
			{
				e.printStackTrace();
				System.out.println("文件流关闭异常,上传文件失败!");
				return null;
			}
		}
		return destZipFilePath;
	}

	private Map getDataFromXml(DBExecuteTranMgr dbTran, String destDir, Map tmpMap)
	{
		HashMap zipDataMap = new HashMap();
		try
		{
			String xmlFilePathName = BasicFileUtil.getMakeFilePath(destDir, "FLZLGD.XML");
			if (!BasicFileUtil.isExistFile(xmlFilePathName))
			{
				xmlFilePathName = BasicFileUtil.getMakeFilePath(destDir, "FLZLGD.xml");
			}
			SAXReader reader = new SAXReader();
			File file = new File(xmlFilePathName);
			Document document = reader.read(file);
			if (document != null)
			{
				String BANK01 = document.selectSingleNode("/flzlGD/bank01").getText().trim();
				zipDataMap.put("BANK01", BANK01);
				String flzlno = "";
				String filecount = "";
				String flzlmc = "";
				List flzlList = document.selectNodes("/flzlGD/flzl");
				List fileList = null;
				Element flzlElement = null;
				Element fileElement = null;
				zipDataMap.put("flzlSize", String.valueOf(flzlList.size()));
				for (int i = 0; i < flzlList.size(); i++)
				{
					flzlElement = (Element) flzlList.get(i);
					flzlno = flzlElement.elementTextTrim("flzlno");
					flzlmc = flzlElement.elementTextTrim("flzlmc");
					filecount = flzlElement.elementTextTrim("filecount");
					zipDataMap.put("flzlno-" + i, flzlno);
					zipDataMap.put("flzlmc-" + i, flzlmc);
					zipDataMap.put("filecount-" + i, filecount);

					fileList = flzlElement.selectNodes("file");
					zipDataMap.put(flzlno + ".fileSize", String.valueOf(fileList.size()));
					for (int j = 0; j < fileList.size(); j++)
					{
						fileElement = (Element) fileList.get(j);
						zipDataMap.put(flzlno + ".fileno-" + j, fileElement.elementTextTrim("fileno"));
						zipDataMap.put(flzlno + ".filemc-" + j, fileElement.elementTextTrim("filemc"));
					}
				}
			}
		} catch (DocumentException e1)
		{
			e1.printStackTrace();
			System.out.println("获取xml数据异常");
			zipDataMap = null;
		}
		System.out.println("解析后的xml数据zipDataMap为:" + zipDataMap);
		return zipDataMap;
	}

	public boolean appendFile(Map tmpMap, docClient docClient, Map xmlDataMap, DBExecuteTranMgr dbTran)
	{
		String ajCode = (String) tmpMap.get("AJ_CODE");
		String dirPath = (String) xmlDataMap.get("destDir");

		boolean bRet = false;

		int flzlSize = Integer.valueOf((String) xmlDataMap.get("flzlSize")).intValue();
		String jnxxNo = null;
		String jnxxName = null;
		String fileName = null;
		for (int i = 0; i < flzlSize; i++)
		{
			jnxxNo = (String) xmlDataMap.get("flzlno-" + i);
			jnxxName = (String) xmlDataMap.get("flzlmc-" + i);

			docClient.setLocalDirectory(BasicFileUtil.getMakeFilePath(dirPath, jnxxNo));
			if (BasicStringUtil.isNotNullString(jnxxNo))
			{
				if (!dbTran.isExistsData("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo))
				{
					if (!addJnxxRecord(ajCode, tmpMap, jnxxNo, jnxxName, dbTran))
					{
						bRet = false;
						System.out.println("创建目录失败：" + docClient.getMessage() + ";jnxxNo：" + jnxxNo + ";field01:" + (String) tmpMap.get("FIELD01"));
						return bRet;
					}
				}
				if (docClient.openDocument(ajCode, jnxxNo, 1))
				{
					int fileSize = Integer.valueOf((String) xmlDataMap.get(jnxxNo + ".fileSize")).intValue();
					for (int j = 0; j < fileSize; j++)
					{
						fileName = (String) xmlDataMap.get(jnxxNo + ".filemc-" + j);

						docClient.setFileDesc(fileName);
						if (docClient.appendFile(fileName))
						{
							bRet = true;
						} else
						{
							bRet = false;
							System.out.println("append文件失败:" + docClient.getMessage() + ";field01:" + (String) tmpMap.get("FIELD01") + ";fileName:" + fileName);
							docClient.closeDocument();
							return bRet;
						}
					}
					
					String huidanName = dbTran.getFirstSQLFieldValue("select file_name from loan_main_file where aj_code = '"+ajCode+"' and jnxx_no = "+jnxxNo+" and page_no = 1");
					String huidanPath = getAjxxJnxxFilePath( dbTran, ajCode, jnxxNo, huidanName);
					tmpMap.put("HUIDAN_PATH", huidanPath);
					docClient.closeDocument();
				} else
				{
					bRet = false;
					System.out.println("打开目录失败。" + docClient.getMessage() + ";field01:" + (String) tmpMap.get("FIELD01"));
					return bRet;
				}
			} else
			{
				bRet = false;
				System.out.println("目录编号为空【flzlno】;field01:" + (String) tmpMap.get("FIELD01"));
				return bRet;
			}
		}
		return bRet;
	}

	
	public String getAjxxJnxxFilePath(DBExecuteTranMgr dbTran,String ajCode,String jnxxNo,String fileName)
	{
		docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
		//这个可以获取到目录所在的位置。
		String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
		//这个再拼上文件名，就是完整路径。
		String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath,fileName);
		return fileNamePath;
	}
	
	private boolean addJnxxRecord(String ajCode, Map tmpMap, String jnxxNo, String jnxx_title, DBExecuteTranMgr dbTran)
	{
		DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE");
		dbField.addInsertField(new DbField("AJ_CODE", ajCode));
		dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));
		dbField.addInsertField(new DbField("AJ_TYPE", (String) tmpMap.get("AJ_TYPE")));
		dbField.addInsertField(new DbField("AJ_BRANCH", (String) tmpMap.get("AJ_BRANCH")));
		dbField.addInsertField(new DbField("AJ_ONEEVENT", "0"));
		dbField.addInsertField(new DbField("JNXX_DATE", (String) tmpMap.get("AJ_DATE")));
		dbField.addInsertField(new DbField("JNXX_NO", jnxxNo));
		dbField.addInsertField(new DbField("JNXX_TITLE", "银行--" + jnxx_title));
		return DBExecuteMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
	}

	public static docClient getDocClient()
	{
		docClient client = new docClient();

		String ip = docServerConfig.getConfigString("svrAddr");
		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

		return client.connectServer(ip, port, "libo", "888888") ? client : null;
	}

	private String interfaceUtil(String path, String data)
	{
		PrintWriter out = null;
		InputStream is = null;
		try
		{
			System.out.println("-----------接口传参data为：" + data);

			URL url = new URL(path);

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			

			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");
			conn.setRequestProperty("Content-Type","application/json");
			
			conn.setDoOutput(true);
			conn.setDoInput(true);

			conn.setRequestMethod("POST");
			
			
			out = new PrintWriter(conn.getOutputStream());
			out.print(data);
			out.flush();

			is = conn.getInputStream();

			BufferedReader br = new BufferedReader(new InputStreamReader(is));
			String str = "";
			String retStr = "";
			while ((str = br.readLine()) != null)
			{
				str = new String(str.getBytes(), "UTF-8");

				retStr = retStr + str;
			}
			is.close();
			out.close();
			conn.disconnect();

			System.out.println("获取数据--完整结束");
			return retStr;
		} catch (Exception e)
		{
			e.printStackTrace();
			System.out.println("程序未知异常");
		}
		finally
		{
			try
			{
				if (is != null)
				{
					is.close();
					is = null;
				}
				if (out != null)
				{
					out.close();
					out = null;
				}
			} catch (IOException e)
			{
				e.printStackTrace();
//				System.out.println("文件流关闭异常,上传文件失败!",e);
				return null;
			}
		}
		return null;
	}

	private String jsonInterfaceUtil(String path, String data)
	{
		PrintWriter out = null;
		InputStream is = null;
		
		try
		{
			System.out.println("-----------接口传参data为：" + data);

			URL url = new URL(path);

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			
			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

			conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
			conn.setDoOutput(true);
			conn.setDoInput(true);

			conn.setRequestMethod("POST");

			out = new PrintWriter(conn.getOutputStream());
			out.print(data);
			out.flush();

			is = conn.getInputStream();

			BufferedReader br = new BufferedReader(new InputStreamReader(is));
			String str = "";
			String retStr = "";
			while ((str = br.readLine()) != null)
			{
				str = new String(str.getBytes(), "UTF-8");

				retStr = retStr + str;
			}
			is.close();
			out.close();
			conn.disconnect();

			System.out.println("获取数据--完整结束");
			return retStr;
		} catch (Exception e)
		{
			e.printStackTrace();
			System.out.println("程序未知异常");
		}
		finally
		{
			try
			{
				if (is != null)
				{
					is.close();
					is = null;
				}
				if (out != null)
				{
					out.close();
					out = null;
				}
			} catch (IOException e)
			{
				e.printStackTrace();
//				System.out.println("文件流关闭异常,上传文件失败!",e);
				return null;
			}
		}
		return null;
	}
}
