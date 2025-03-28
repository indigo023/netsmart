package netsmart.ywjk.service;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class guidangService {

    private final Logger logger = Logger.getLogger(guidangService.class.getName());

    public Map dzdaGuiDang(Map dataMap) {
        boolean retFlag = false;
        Map<String, Object> resultMap = new HashMap();
        Map<String, Object> ajxxMap = new HashMap();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(guidangService.class.getName());

        String businessCode = (String) dataMap.get("ywlxdm");
        String ywlsh = (String) dataMap.get("ywlsh");


//		//先判断一下，该笔业务是否是财务业务，由于财务业务量巨大，单个包文件可能几百个，为了减轻档案系统实时压力，遂将财务的数据先接收，再在晚上跑批时处理。
//		String shishiGuidangFlag =dbTran.getFirstSQLFieldValue("select shishi_guidang_flag from basic_doc_info where id = (select doc_id from basic_doc_business where business_code ='"+businessCode+"') "); 
//		if("1".equals(shishiGuidangFlag))
//		{
//			
//			insertCaiwuDzdaData(dbTran,dataMap);
//			
//		}
//		else
//		{
//		}


        try {
            if (createAjxx(dbTran, dataMap, ajxxMap, resultMap)) {
                String fileData = dataMap.get("file_data").toString();
                List dataList = JSONArray.fromObject(fileData);
                if (addJnxxAndFile(dbTran, dataList, ajxxMap, resultMap)) {
                    logger.info("案卷归档成功");
                    resultMap.put("code", String.valueOf(1));
                    resultMap.put("message", "案卷归档成功");
                    retFlag = true;
                } else {
                    logger.error("创建目录或上传文件失败");
                }
            } else {
                logger.error("创建案卷失败");
            }
        } catch (Exception e) {
            logger.error("接口异常002", e);
        }

        // 归档成功/失败了，我们进行标记一下
        if (retFlag) {
            markSuccessDataUtil("1", ywlsh, businessCode, "归档成功！", dbTran);
        } else {
            markDataUtil("100", ywlsh, businessCode, resultMap.toString(), dbTran);
        }
        return resultMap;
    }

//	private boolean insertCaiwuDzdaData(DBExecuteTranMgr dbTran, Map dataMap)
//	{
//		String id = dbTran.getSequence("S_BASIC_YEWU_DATA_INFO");
//		String insertSql = "INSERT INTO BASIC_YEWUGUIDANG_DATA_INFO (ID,CREATE_TIME,FLAG) VALUES ('"+id+"',sysdate,0)";
//		if(dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
//		{
//			ClobField clobfield = new ClobField();
//			clobfield.setClobString(dataMap.toString());
//			if(DBExecuteMgr.UpdateClobField("UPDATE BASIC_YEWUGUIDANG_DATA_INFO SET GUIDANG_DATA=? WHERE ID='"+id+"'",clobfield)>0)
//			{
//				System.out.println("记录业务归档数据大包成功，id:"+id);
//				return true;
//			}
//			else
//			{
//				logger.info("记录待处理的报文，失败了，id:"+id);
//			}
//		}
//		else
//		{
//			logger.info("将失败的报文数据写库，失败了！id:"+id+";insertSql:"+insertSql);
//		}		
//	}

    private boolean markSuccessDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (dbTran.isExistsData("select field01 from basic_guidang_err_info where field01 ='" + field01 + "' and business_code ='" + businessCode + "'")) {
            String updateSql = "update basic_guidang_err_info set flag ='" + resultFlag + "'  ,last_req_time = sysdate, last_req_data = '" + lastReturnData + "' where field01 = '" + field01 + "' and business_code = '" + businessCode + "' ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                retFlag = true;
                logger.info("档案归档接收成功，更新标记操作成功了！");
            } else {
                logger.error("更新标记操作失败了！" + updateSql);
            }
        }
        return retFlag;
    }

    private boolean markDataUtil(String resultFlag, String field01, String businessCode, String lastReturnData, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (dbTran.isExistsData("select field01 from basic_guidang_err_info where field01 ='" + field01 + "' and business_code ='" + businessCode + "'")) {
            String updateSql = "update basic_guidang_err_info set flag ='" + resultFlag + "' ,req_num = req_num +1 ,last_req_time = sysdate, last_req_data = '" + lastReturnData + "' where field01 = '" + field01 + "' and business_code = '" + businessCode + "' ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                retFlag = true;
                logger.info("档案归档接收异常，更新标记操作成功了！");
            } else {
                logger.error("更新标记操作失败了！" + updateSql);
            }
        } else {
            String id = dbTran.getSequence("S_BASIC_GUIDANG_ERR_INFO");
            String insertSql = "insert into basic_guidang_err_info (ID,field01,business_code,flag,req_num,last_req_time) values (" + id + ",'" + field01 + "','" + businessCode + "','" + resultFlag + "',1,sysdate)";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                logger.info(" 档案归档接收异常，标记成功了001！ ");
            } else {
                logger.error("档案归档接收异常，标记失败了002！");
            }
        }

        return retFlag;
    }

    public boolean createAjxx(DBExecuteTranMgr dbTran, Map dataMap, Map ajxxMap, Map resultMap) {
        boolean flag = false;

        try {

			/**
			 * 创建档案基础字段信息
			 */
			String ywtm = (String) dataMap.get("ywtm");//业务条码编号(若业务流水号全域唯一，可用业务流水号)
			String field01 = (String) dataMap.get("ywlsh");//业务流水号
			String businessCode = (String) dataMap.get("ywlxdm");//业务类型编号
            String businessName = (String) dataMap.get("ywlxmc");//业务类型名称
            String ajDate = (String) dataMap.get("ywrq");//业务日期(YYYYMMDD)
			String ajScanman = (String) dataMap.get("czgyzh");//操作柜员账号
			String scanBranchCode= (String) dataMap.get("ywbljgdm");//业务办理机构代码
			String branchCode = (String) dataMap.get("ywcsjgdm");//业务从属机构代码
			String ajName = (String) dataMap.get("ajtm");//档案题名(单位业务：单位名称，个人业务：个人姓名)
			String ajOverDate = (String) dataMap.get("ywwjrq");//业务完结日期(YYYYMMDD)
			String sourceType = (String) dataMap.get("blqd");//办理渠道
			String paperOrNot = (String) dataMap.get("sflczz");//是否留存纸质,true:留存，false:不留

			String ywdldm = (String) dataMap.get("ywdldm");//业务大类代码
            String ywdlmc = (String) dataMap.get("ywdlmc");//业务大类名称

//			String ajScanman = dbTran.getFirstSQLFieldValue("select sfzh from whgjj_user_info where id = '"+(String) dataMap.get("usercode")+"'");
//			if(BasicStringUtil.isNullString(ajScanman))
//			{
//				ajScanman = (String) dataMap.get("usercode");
//			}


            ajxxMap.put("BUSINESS_CODE", businessCode);
            ajxxMap.put("AJ_DATE", ajDate);
            ajxxMap.put("AJ_NAME", ajName);
            ajxxMap.put("AJ_YEAR", BasicStringUtil.left(ajDate, 4));
            ajxxMap.put("AJ_BRANCH", branchCode);//业务从属机构代码
            ajxxMap.put("AJ_SCANBRANCH", scanBranchCode);//业务办理机构代码
            ajxxMap.put("AJ_SCANMAN", ajScanman);//操作柜员账号
			ajxxMap.put("OVER_DATE", ajOverDate);//业务完结日期
			ajxxMap.put("SOURCE_TYPE", sourceType);//办理渠道
			ajxxMap.put("BAR_CODE", ywtm);  //纸质条码号。
			ajxxMap.put("IS_HAVEPAPER",paperOrNot);//是否留存纸质
            ajxxMap.put("FIELD01", field01);
            ajxxMap.put("FIELD02", ajDate);
            ajxxMap.put("FIELD03", businessCode);
            ajxxMap.put("FIELD04", (String) dataMap.get("zjhm"));// 身份证号
            ajxxMap.put("FIELD05", (String) dataMap.get("grzh"));// 个人公积金账号
            ajxxMap.put("FIELD06", (String) dataMap.get("tqje"));// 提取金额
            ajxxMap.put("FIELD07", (String) dataMap.get("yhhbdm"));// 银行行别代码
            ajxxMap.put("FIELD08", (String) dataMap.get("grckzhhm"));// 个人存款账户号码
            ajxxMap.put("FIELD09", (String) dataMap.get("dwmc"));// 单位名称
            ajxxMap.put("FIELD10", (String) dataMap.get("dwzh"));// 单位账号
            ajxxMap.put("FIELD11", (String) dataMap.get("jcje"));//缴存金额
            ajxxMap.put("FIELD12", (String) dataMap.get("zzjgdm"));//组织机构代码
            ajxxMap.put("FIELD13", (String) dataMap.get("htbh"));//合同编号
            ajxxMap.put("FIELD14", (String) dataMap.get("dkje"));//贷款金额
            ajxxMap.put("FIELD15", (String) dataMap.get("dkffje"));//贷款发放金额
            ajxxMap.put("FIELD16", (String) dataMap.get("yhhbmc"));//银行行别名称
            ajxxMap.put("FIELD17", (String) dataMap.get("dkqx"));//贷款期限
            ajxxMap.put("FIELD18", (String) dataMap.get("blqd"));//办理渠道
            ajxxMap.put("FIELD19", (String) dataMap.get("jbrxm"));//经办人姓名
            ajxxMap.put("FIELD20", (String) dataMap.get("lpbh"));//楼盘编号
            ajxxMap.put("FIELD21", (String) dataMap.get("lpmc"));//楼盘名称
            ajxxMap.put("FIELD22", (String) dataMap.get("xmbh"));//项目编号
            ajxxMap.put("FIELD23", (String) dataMap.get("xmmc"));//项目名称
            ajxxMap.put("FIELD24", (String) dataMap.get("kfsbh"));//开发商编号
            ajxxMap.put("FIELD25", (String) dataMap.get("kfsmc"));//开发商名称
            ajxxMap.put("FIELD26", (String) dataMap.get("pzbh"));//凭证编号
            ajxxMap.put("FIELD27", (String) dataMap.get("cwnd"));//财务年度
            ajxxMap.put("FIELD28", (String) dataMap.get("cwyf"));//财务月份
            ajxxMap.put("FIELD29", (String) dataMap.get("jfhjje"));//借方合计金额
            ajxxMap.put("FIELD30", (String) dataMap.get("dfhjje"));//贷方合计金额

            if (createGenYwlxAndYwdlAndBusiness(dbTran, ywdldm, ywdlmc, businessCode, businessName)) {
                if (BasicStringUtil.isNotNullString(businessCode, field01, (String) dataMap.get("ajtm"), ajDate, (String) dataMap.get("ywbljgdm")) && BasicStringUtil.isNotNullString((String) dataMap.get("ywslgyzh"), (String) dataMap.get("ywcsjgdm"))) {
                    String ajCode = "";
                    if (getAjType(dbTran, ajxxMap)) {
                        String selectajxx = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajxxMap.get("AJ_TYPE") + "' AND FIELD01='" + field01 + "'";
                        ajCode = dbTran.getFirstSQLFieldValue(selectajxx);
                        if (BasicStringUtil.isNotNullString(ajCode)) {
//							ajxxMap.put("AJ_CODE", ajCode);
                            // 如果档案已经存在了，我们就把 原档案进行注销。
                            deleteExistAjxxFile(ajCode, dbTran);
//							flag = true;
                        }

                        docAjxxJnxxCreateUtil ajxxUtil = new docAjxxJnxxCreateUtil(dbTran);
                        if (ajxxUtil.createDocument(businessCode, ajxxMap, null)) {
                            logger.info("档案开始创建,field01/ywlsh:" + field01);
                            ajCode = ajxxUtil.getAjCode();
                            ajxxMap.put("AJ_CODE", ajCode);
                            flag = true;
                        } else {
                            flag = false;
                            logger.error("创建档案失败；" + ajxxUtil.getMessage());
                            resultMap.put("code", "0");
                            resultMap.put("message", "创建档案失败:" + ajxxUtil.getMessage());
                        }

                    } else {
                        flag = false;
                        resultMap.put("code", "0");
                        resultMap.put("message", "该业务类型未配置！businessCode:" + businessCode);
                        logger.error("1-该业务类型未配置！businessCode:" + businessCode);
                    }
                } else {
                    flag = false;
                    logger.error("业务系统传递的部分参数为空！dataMap:" + dataMap);
                    logger.error("业务系统传递的部分参数为空！" + "业务流水号:" + field01 + ";案卷题名:" + ajName + ";业务日期:" + ajDate + ";业务办理机构代码:" +scanBranchCode+ ";柜员账号:" + ajScanman + ";业务从属机构代码:" + branchCode);
                    resultMap.put("code", "0");
                    resultMap.put("message","业务系统传递的部分参数为空！" + "业务流水号:" + field01 + ";案卷题名:" + ajName + ";业务日期:" + ajDate + ";业务办理机构代码:" +scanBranchCode+ ";柜员账号:" + ajScanman + ";业务从属机构代码:" + branchCode);
                }
            } else {
                logger.error("同步业务类失败businessCode：" + businessCode);
                resultMap.put("code", "0");
                resultMap.put("message", "同步业务类失败businessCode：" + businessCode);
            }

        } catch (Exception e) {
            logger.error("接口异常003", e);
        }

        return flag;
    }

    private boolean createGenYwlxAndYwdlAndBusiness(DBExecuteTranMgr dbTran, String ywdldm, String ywdlmc, String businessCode, String businessName) {
        boolean retFlag = false;
        String insertSql = "";

        // 判断业务根业务是否创建。
        if (dbTran.isExistsData(" select code from basic_doc_info where code = '99999' ")) {
            retFlag = true;
        } else {
            // 若没有创建，就开始创建根业务。
            insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES " + "( '99999','0','99999-','99999','武汉公积金业务类',  '0',  'YW','02',2,0) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                logger.error("添加根业务目录失败了！！！" + insertSql);
                retFlag = false;
                return retFlag;
            }
        }

        // 如果根目录创建成功，再检查业务大类是否创建成功！
        if (retFlag) {
            if (!dbTran.isExistsData(" select code from basic_doc_info where ywdldm = '" + ywdldm + "' ")) {
                Map docMap = dbTran.getSelectSQLFieldMap(" select id,ownstring,LEVELS,PARENT_ID from basic_doc_info where  code = '99999' ");
                String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
                insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,LEVELS,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE,YWDLDM,YWDLMC)" + "VALUES " + "( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-','" + newId + "','" + ywdlmc
                        + "',  '2',  'YW','02',2,0,'" + ywdldm + "','" + ywdlmc + "') ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    logger.info("同步业务大类成功！");
                } else {
                    logger.info("同步业务大类失败！" + insertSql);
                    retFlag = false;
                    return retFlag;
                }
            }
        }

        if (retFlag) {
            // 判断业务小类是否存在
            if (!dbTran.isExistsData(" select business_code from basic_doc_business where business_code = '" + businessCode + "' and doc_id in (select id from basic_doc_info) ")) {
                // 如果该业务小类并不存在，那么我们就先清理掉可能存在的废数据，然后开始添加。
                dbTran.ExecuteUpdateSQL("delete from basic_doc_business where business_code = '" + businessCode + "'");

                if (makeBusinessCode(businessCode, businessName, dbTran, ywdldm)) {
                    logger.info("业务小类同步成功！");
                } else {
                    retFlag = false;
                    logger.error("同步业务类失败了！businessCode:" + businessCode + ";businessName:" + businessName + ";ywdldm:" + ywdldm + ";ywdlmc:" + ywdlmc);
                }
            }
        }

        return retFlag;
    }

    private boolean makeBusinessCode(String businessCode, String businessName, DBExecuteTranMgr dbTran, String ywdldm) {
        boolean retFlag = false;

        String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
        Map docMap = dbTran.getSelectSQLFieldMap(" select id,PARENT_ID,ownstring,LEVELS from basic_doc_info where ywdldm = '" + ywdldm + "'");
        if (docMap.size() > 0) {
            if (dbTran.beginTran()) {
                String insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,  LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES " + "( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + newId + "-'   ,'" + newId + "','" + businessName
                        + "',  '3',  'YW','02',2,0) ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                    // 业务类basic_doc_info插入成功以后，我们可以开始处理 对应的业务类型代码等表。
                    if (sygnBusinessCodeData(dbTran, newId, businessCode, businessName)) {
                        logger.info("成功插入一条业务类数据！");
                        retFlag = true;
                    } else {
                        logger.error("同步业务类型代码相关数据失败了！");
                    }
                } else {
                    logger.error("插入数据失败了！sql:" + insertSql);
                }

                if (retFlag) {
                    dbTran.commitTran();

                    // 看看当前业务类，下面总共有多少子集。然后好更新leverl 和 has_child
                    String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='" + docMap.get("ID") + "'");
                    String updateHasChildSql = "update basic_doc_info set has_child ='" + hasChild + "' where id = '" + docMap.get("ID") + "'";

                    String allChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where ownstring like ((select ownstring from basic_doc_info where code = '99999' )  || '%')");
                    String updateAllChildSql = "update basic_doc_info set has_child ='" + allChild + "' where id = '99999'";

                    if (dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql) && dbTran.ExecuteUpdateOnlyoneSQL(updateAllChildSql)) {
                        retFlag = true;
                    } else {
                        logger.error("更新业务类的层级数失败了！" + updateHasChildSql);
                        logger.error("更新业务类的层级数失败了！" + updateAllChildSql);
                        return false;
                    }
                } else {
                    dbTran.roolbackTran();
                }

            } else {
                logger.error("开启事物失败了！");
            }

        } else {

            logger.error("档案系统类型定义名称失败！");
        }

        return retFlag;
    }

//	private boolean makeBusinessNameAndCode(String businessCode, String businessName, String ywdldm, String ywdlmc, DBExecuteTranMgr dbTran)
//	{
//		boolean retFlag = false;
//1
//		String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
//		Map docMap = dbTran.getSelectSQLFieldMap(" select id,ownstring,LEVELS from basic_doc_info where mark_code = 'guidangService'");
//		if (docMap.size() > 0)
//		{
//			if (dbTran.beginTran())
//			{
//				String insertSql = " INSERT INTO BASIC_DOC_INFO (ID,PARENT_ID,OWNSTRING,CODE,NAME,  LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES " + "( '" + newId + "','" + docMap.get("ID") + "','" + docMap.get("OWNSTRING") + "','" + newId + "','" + businessName + "',  '"
//						+ docMap.get("LEVELS") + "',  'YW','02',2,0) ";
//				if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
//				{
//					// 业务类basic_doc_info 插入成功以后，我们可以开始处理 对应的业务类型代码等表。
//					if (sygnBusinessCodeData(dbTran, newId, businessCode, businessName))
//					{
//						logger.info("成功插入一条业务类数据！");
//						retFlag = true;
//					} else
//					{
//						logger.error("同步业务类型代码相关数据失败了！");
//					}
//				} else
//				{
//					logger.error("插入数据失败了！sql:" + insertSql);
//				}
//
//				if (retFlag)
//				{
//					dbTran.commitTran();
//
//					// 看看当前业务类，下面总共有多少子集。然后好更新leverl 和 has_child
//					String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='" + docMap.get("ID") + "'");
//					String updateHasChildSql = "update basic_doc_info set has_child ='" + hasChild + "' where id = '" + docMap.get("ID") + "'";
//					if (dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql))
//					{
//						retFlag = true;
//					} else
//					{
//						logger.error("更新业务类的层级数失败了！" + updateHasChildSql);
//						return false;
//					}
//				} else
//				{
//					dbTran.roolbackTran();
//				}
//
//			} else
//			{
//				logger.error("开启事物失败了！");
//			}
//
//		} else
//		{
//
//			logger.error("档案系统类型定义名称失败！");
//		}
//
//		return retFlag;
//	}

    // sygnBusinessCodeData()
    private boolean sygnBusinessCodeData(DBExecuteTranMgr dbTran, String docId, String businessCode, String businessName) {
        boolean retFlag = false;
        String existSql = "select business_code from basic_doc_business where business_code ='" + businessCode + "'";
        if (!dbTran.isExistsData(existSql)) {
            String businessId = dbTran.getSequence("S_BASIC_DOC_BUSINESS");
            String insertBusinessSql = "insert into basic_doc_business (DOC_ID,BUSINESS_ID,BUSINESS_CODE,BUSINESS_NAME) values (" + docId + "," + businessId + ",'" + businessCode + "','" + businessName + "'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertBusinessSql)) {
                String processCreateId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                String insertCreateSql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processCreateId + ",'create','创建') ";
                if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateSql)) {
                    String paramCreateId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                    String createParamDesc = "OVER_DATE,BAR_CODE,SOURCE_TYPE,IS_HAVEPAPER,AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,MULTI_JNXX_FLAG,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,FIELD31,FIELD32,FIELD33,FIELD34,FIELD35,FIELD36,FIELD37,FIELD38,FIELD39,FIELD40 ";
                    String insertCreateCenterSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramCreateId + "," + docId + "," + businessId + "," + processCreateId
                            + ", 0 , 'AJXX_SQL_FIELD' ,'" + createParamDesc + "',null,0, 'PROCESS' ) ";
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateCenterSql)) {
                        String processQueryId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
                        String insertQuerySql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processQueryId + ",'query','查看') ";
                        if (dbTran.ExecuteUpdateOnlyoneSQL(insertQuerySql)) {
                            String paramQueryId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                            String insertQueryBeforeSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramQueryId + "," + docId + "," + businessId + "," + processQueryId
                                    + ", 0 , 'AJXX_SQL_FIELD' ,'FIELD01',null,0, 'PROCESS' ) ";
                            if (dbTran.ExecuteUpdateOnlyoneSQL(insertQueryBeforeSql)) {
                                logger.info("插入business_code相关数据成功！");
                                retFlag = true;
                            } else {
                                logger.error("插入create数据失败了！insertQueryBeforeSql： " + insertQueryBeforeSql);
                            }
                        } else {
                            logger.error("插入query数据失败了insertQuerySql：" + insertQuerySql);
                        }

                    } else {
                        logger.error("插入create执行中的数据失败了：" + insertCreateCenterSql);
                        return false;
                    }
                } else {
                    logger.error("插入craete数据失败了insertCreateSql：" + insertCreateSql);
                }
            } else {
                logger.error("插入business数据失败了！ssql:" + insertBusinessSql);
            }

        } else {
            logger.error("档案类型代码，在档案系统中已经存在了sql：" + existSql);
        }

        return retFlag;
    }

    private boolean deleteExistAjxxFile(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        String bakSql = "update loan_main_ajxx set field01=field01 || '_bak',aj_type =aj_type || '_bak' ,aj_name = aj_name || '_重复调用归档作废',aj_branch = aj_branch || '_bak' ,aj_scanbranch = aj_scanbranch || '_bak' where aj_code ='" + ajCode + "' ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(bakSql)) {
            retFlag = true;
        } else {
            logger.error("注释原档案数据失败了！" + bakSql);
        }
        return retFlag;
    }

    private boolean addJnxxAndFile(DBExecuteTranMgr dbTran, List dataList, Map ajxxMap, Map resultMap) {
        boolean flag = false;

        try {
            docClient client = getDocClient();
            if (client == null) {
                logger.error("文档服务器连接失败");
                resultMap.put("code", "0");
                resultMap.put("message", "文档服务器连接失败");
                return false;
            }

            Map fileDataMap = new HashMap();
            for (int i = 0; i < dataList.size(); i++) {
                Object obj = dataList.get(i);
                JSONObject jso = JSONObject.fromObject(obj);
                logger.info("jso:" + jso.toString());

                fileDataMap.put("ITEM_ORDER", jso.get("zlmlid"));

                fileDataMap.put("JNXX_TITLE", jso.get("wjmc"));
//				fileDataMap.put("JNXX_NO", jso.get("doctypeno"));
                fileDataMap.put("JNXX_FIELD01", jso.get("mlid"));
                fileDataMap.put("FILE_NUM", jso.get("cjys"));
                fileDataMap.put("IS_NEED", jso.get("sfbs"));

                if (addJnxx(dbTran, ajxxMap, fileDataMap, resultMap)) {
                    logger.info("开始处理文件！");
                    JSONArray array = jso.getJSONArray("file_list");
                    for (int j = 0; j < array.size(); j++) {
                        JSONObject o = array.getJSONObject(j);
                        fileDataMap.put("gathertime", o.get("cjsj"));
                        fileDataMap.put("operusercode", o.get("cjgyzh"));
                        fileDataMap.put("FILE_PATH", o.get("wjlj"));
                        fileDataMap.put("FILE_NAME", o.get("wjmc"));
                        //fileDataMap.put("FILE_NAME_TYPE", o.get("tplx"));

                        if (insertFile(dbTran, ajxxMap, fileDataMap, resultMap, client)) {
                            flag = true;
                            logger.info("上传一个文件成功了！");
                        } else {
                            logger.error("文件上传失败");
                            flag = false;
                            break;
                        }
                    }

                    if (!flag) {
                        logger.error("文件上传操作失败了！");
                        break;
                    }

                } else {
                    flag = false;
                    logger.error("创建目录失败");
                    break;
                }
            }

            client.disConnectServer();
        } catch (Exception e) {
            logger.error("接口异常004", e);
        }

        return flag;
    }

    private boolean addJnxx(DBExecuteTranMgr dbTran, Map ajxxMap, Map fileDataMap, Map resultMap) {
        boolean bRet = false;
        try {
            String insJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,AJ_YEAR,JNXX_DATE,JNXX_TITLE,AJ_TYPE,AJ_BRANCH,IS_NEED,FIELD01) VALUES('{:AJ_CODE}',{:JNXX_NO},'{:AJ_YEAR}','{:AJ_DATE}','{:JNXX_TITLE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:IS_NEED}','{:JNXX_FIELD01}')";
            String exiJnxxSql = "SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND FIELD01='{:JNXX_FIELD01}'";
            String jnxxNo = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(exiJnxxSql, ajxxMap, fileDataMap));
            if (BasicStringUtil.isNotNullString(jnxxNo)) {
                logger.info("目录已经存在了！");
                fileDataMap.put("JNXX_NO", jnxxNo);
//				return jnxxNo;
                bRet = true;
            } else {
                logger.info(BasicParamString.getParseString(insJnxxSql, ajxxMap, fileDataMap));

                jnxxNo = dbTran.getSequence("S__ML");
                fileDataMap.put("JNXX_NO", jnxxNo);

                if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insJnxxSql, ajxxMap, fileDataMap))) {
                    logger.info("正常案卷[" + ajxxMap.get("AJ_CODE") + "]目录插入成功");
                    bRet = true;
                } else {
                    logger.error("添加目录失败！");
                    bRet = false;
                    resultMap.put("code", "0");
                    resultMap.put("message", "添加目录失败！");
                }
            }
        } catch (Exception e) {
            logger.error("接口异常005", e);
        }

        return bRet;
    }

    public static String getRootPath() {
        String classpath = guidangService.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private boolean insertFile(DBExecuteTranMgr dbTran, Map ajxxMap, Map fileDataMap, Map resultMap, docClient client) {
        boolean bRet = false;

        try {
            String saveFilePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", (String) ajxxMap.get("AJ_CODE"));
            if (BasicFileUtil.isExistFolder(saveFilePath)) {
                BasicFileUtil.makeDirectory(saveFilePath);
            }

            String fileName = (String) fileDataMap.get("FILE_NAME");
            String url = (String) fileDataMap.get("FILE_PATH");
            String fileNameType = (String) fileDataMap.get("FILE_NAME_TYPE");

            logger.info("下载文件路径为：" + url);

            String newFileName = "";
            if (BasicStringUtil.isNotNullString(fileNameType) && (!fileName.contains("."))) {
                newFileName = fileName + "." + fileNameType;
            } else {
                newFileName = fileName;
            }

            String filePath = BasicFileUtil.getMakeFilePath(saveFilePath, newFileName);
            try {
                // 对业务系统传递的url中的ip端口，进行替换。
                url = getNowUrl(url);

                logger.info("替换ip后，下载文件路径为：" + url);

                downLoadByUrl(url, newFileName, saveFilePath);

                if (BasicFileUtil.isExistFile(filePath)) {
                    logger.info("文件下载成功，路径为：" + filePath);
                    fileDataMap.put("FILE_NAME", newFileName);
                } else {
                    logger.error("文件下载失败了，路径下没有文件：" + filePath);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "文件下载失败了，路径下没有文件：" + filePath);
                    bRet = false;
                    return bRet;
                }

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                logger.error("下载文件异常了", e);
            }

            logger.info("filePath :" + filePath);
            if (client.openDocument((String) ajxxMap.get("AJ_CODE"), (String) fileDataMap.get("JNXX_NO"), 1)) {
                if (BasicFileUtil.isExistFile(filePath)) {
                    if (client.appendFile(filePath)) {
                        bRet = true;
                        logger.info("文件上传成功！");
                    } else {
                        bRet = false;
                        logger.error("文件上传失败！" + client.getMessage());
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "文件上传失败了:" + client.getMessage());
//						String updatesql1 = "UPDATE LOAN_MAIN_AJXX SET PASSFLAG = '1' WHERE AJ_CODE = '" + ajxxMap.get("AJ_CODE") + "'";
//						dbTran.ExecuteUpdateOnlyoneSQL(updatesql1);
                    }
                } else {
                    bRet = false;
                    logger.error("文件不存在！" + filePath);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", "案卷创建成功，但文件路径不存在");
//					String updatesql2 = "UPDATE LOAN_MAIN_AJXX SET PASSFLAG = '2' WHERE AJ_CODE = '" + ajxxMap.get("AJ_CODE") + "'";
//					dbTran.ExecuteUpdateOnlyoneSQL(updatesql2);
                }
                client.closeDocument();
            } else {
                logger.error("打开文档失败！" + client.getMessage());
                bRet = false;
            }
        } catch (Exception e) {
            logger.error("接口异常006", e);
        }

        return bRet;
    }

    private String getNowUrl(String url) {
        String ipPort = systemConfigMgr.getConfigString("whgjj.picipport");

        logger.info("--------------从配置文件中获取到的picipport:" + ipPort);

        URL urlUtil;
        String overUrl = "";
        try {

            if (url.startsWith("http") || url.startsWith("HTTP")) {
                urlUtil = new URL(url);
                overUrl = urlUtil.getProtocol() + "://" + ipPort + urlUtil.getPath() + "?" + urlUtil.getQuery();

                if (BasicStringUtil.isNullString(urlUtil.getQuery())) {
                    overUrl = urlUtil.getProtocol() + "://" + ipPort + urlUtil.getPath();
                }
            } else {
                overUrl = "http://" + ipPort + url;
            }

        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return overUrl;
    }

    private void downLoadByUrl(String urlStr, String fileName, String savePath) throws IOException {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setConnectTimeout(5000);

            conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");

            InputStream inputStream = conn.getInputStream();

            byte[] getData = readInputStream(inputStream);

            File saveDir = new File(savePath);
            if (!saveDir.exists()) {
                saveDir.mkdir();
            }
            File file = new File(saveDir + File.separator + fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(getData);
            if (fos != null) {
                fos.close();
            }
            if (inputStream != null) {
                inputStream.close();
            }
            System.out.println("info:" + url + " download success");
        } catch (Exception e) {
            logger.error("接口异常007", e);
        }

    }

    private byte[] readInputStream(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int len = 0;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        while ((len = inputStream.read(buffer)) != -1) {
            bos.write(buffer, 0, len);
        }
        bos.close();
        return bos.toByteArray();
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        logger.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private boolean getAjType(DBExecuteTranMgr dbTran, Map dataMap) {
        boolean flag = false;
        String ajType = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT CODE FROM BASIC_DOC_INFO WHERE ID = ( SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}' )", dataMap));
        if (BasicStringUtil.isNotNullString(ajType)) {
            dataMap.put("AJ_TYPE", ajType);
            flag = true;
        } else {
            logger.error("1-该业务类型未配置！businessCode:" + dataMap.get("BUSINESS_CODE"));
        }
        return flag;
    }
}
