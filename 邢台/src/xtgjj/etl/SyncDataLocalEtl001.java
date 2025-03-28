package xtgjj.etl;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 华信数据进行迁移（数据+图片）
 */
public class SyncDataLocalEtl001 implements EtlCustomRunInterface {
    // 记录日志
    private final Logger logger = Logger.getLogger(getClass());

    // 设置全局变量，连接文档服务器
    // docClient zhengshiClient = null;
    // 设置全局变量

    // etl运行类的方法
    @Override
    public int etlRun(EtlField arg0) {
        logger.info("进入-------etl----------start...");
        // 获取备注信息
        Map descMap = BasicStringUtil.getParseMapString(arg0.etlRunDesc);

        System.out.println("~~~~~~~~~~~~~~~~~~~传参为:" + descMap);
        String doYearMonth = (String) descMap.get("doDate");
        String destPath = (String) descMap.get("destPath");
        if (BasicStringUtil.isNullString(destPath)) {
            destPath = "/appedoc/edocfiles/edocfile";
        }

        if (BasicStringUtil.isNotNullString(doYearMonth)) {
//			if (doYearMonth.startsWith("20") && (doYearMonth.length() == 4 || doYearMonth.length() == 6 || doYearMonth.length() == 8 ))
//			{
//				System.out.println("--进入程序--");
//			} else
//			{
//				logger.info("请输入年或年月，比如：doDate=2020 或 doDate=202009 或 doDate=20200901 ");
//				return 0;
//			}
        } else {
            logger.info("请输入年或年月或年月日，比如：doDate=YYYY 或 doDate=YYYYMM  或 doDate=YYYYMMDD");
            return 0;
        }

        // 连接我们自己的数据库
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        // 连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("tangshan");
        if (!dbTran.isExistsData("select * from YW_QIANYI_YEARMONTH where year_month ='" + doYearMonth + "'")) {
            String id = dbTran.getSequence("S_YW_QIANYI_YEARMONTH");
            dbTran.ExecuteUpdateOnlyoneSQL("insert into YW_QIANYI_YEARMONTH (ID,YEAR_MONTH,FLAG) VALUES ('" + id + "','" + doYearMonth + "','0')");
        }

        // 判断迁移是否完成
        if (syncAllAjxxData(dbTran, cnfTran, doYearMonth, destPath)) {
            logger.info("迁移程序完成  。。。。。" + SyncDataLocalEtl001.class.getName());
            if (dbTran.ExecuteUpdateOnlyoneSQL("update YW_QIANYI_YEARMONTH set flag ='1' where YEAR_MONTH='" + doYearMonth + "'")) {
                logger.info("迁移程序完成  。。。。。标记完成" + SyncDataLocalEtl001.class.getName());
            } else {
                logger.error("跑批完成后，打迁移标记失败了！");
            }
            return 1;
        } else {
            logger.info("终止  break。。。。。");
        }

        logger.info("结束  end。。。。。");

        return 0;
    }

    // 迁移案卷信息
    private boolean syncAllAjxxData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTran, String doYearMonth, String destPath) {
        boolean syncFlag = false;
        // 获取业务系统档案信息


        String cnfSelSql = "select  FIELD01 ,FIELD02 , AJ_NAME,replace(AJ_DATE,'-','') AJ_DATE,substring(AJ_DATE,1,4) AJ_YEAR, AJ_SCANMAN,AJ_BRANCH," +
                "AJ_BRANCH AJ_SCANBRANCH,FIELD03, FIELD04, FIELD05,FIELD06,FIELD07, FIELD08, FIELD09,GLBH,FIELD03 business_code ,'华信历史数据导入' FIELD30 "
                + " from JR_WZ_AJXX where AJ_DATE like '" + doYearMonth + "%' AND DZDA_FLAG !='1'   order by AJ_DATE,FIELD01,FIELD02 ";

//		String cnfSelSql = "select  YWLSH field01,YWLXDM field03,KHMC AJ_NAME,replace(YWRQ,'-','') FIELD02,replace(YWRQ,'-','') AJ_DATE,substr(YWRQ,0,4) AJ_YEAR,DJJGDM AJ_BRANCH,DJJGDM AJ_SCANBRANCH,KHXM FIELD07,SFZH FIELD04,DWZH FIELD05,DWMC FIELD08,HTH FIELD09,JQRQ FIELD22,GLBH FIELD23,DKDAH FIELD24,YWLXDM business_code,OPERATOR AJ_SCANMAN ,'华信历史数据导入' FIELD30 "
//				+ " from bsprun.guimiandangan where YWRQ like '"+doYearMonth+"%' AND dzda_flag is null  and ywlxdm in ('043101')  order by ywrq,ywlsh,YWLXDM " ;

        logger.info("cnfSelSql:" + cnfSelSql);
        Map ywTempMap = null;
        // 连接数据库工具类
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfTran, SyncDataLocalEtl001.class.getName());
        // 对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelSql, 1000)) {

            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();

                if (BasicStringUtil.isNullString((String) ywTempMap.get("FIELD02"), (String) ywTempMap.get("AJ_SCANMAN"), (String) ywTempMap.get("AJ_NAME"),
                        (String) ywTempMap.get("AJ_DATE"), (String) ywTempMap.get("AJ_BRANCH"))
                        || (BasicStringUtil
                        .isNullAllString((String) ywTempMap.get("FIELD03"), (String) ywTempMap.get("FIELD04"), (String) ywTempMap.get("FIELD05"),
                                (String) ywTempMap.get("FIELD06")) && BasicStringUtil.isNullAllString((String) ywTempMap.get("FIELD07"),
                        (String) ywTempMap.get("FIELD08")))) {
                    logger.error("传递的业务日期、用户、机构参数出现空值，或业务数据全部为空，field01:" + ywTempMap.get("FIELD01"));
                    if (!markErrorYwdata((String) ywTempMap.get("FIELD01"), ywTempMap, cnfTran, "5")) {
                        logger.info("业务数据为空，回写失败了！field01:" + ywTempMap.get("FIELD01"));
                        return false;
                    }
                } else {

                    String ajBranch = (String) ywTempMap.get("AJ_BRANCH");
                    if (BasicStringUtil.isNotNullString(ajBranch) && ajBranch.contains(",")) {
                        ajBranch = ajBranch.substring(0, ajBranch.lastIndexOf(","));
                        ywTempMap.put("AJ_BRANCH", ajBranch);
                    }


                    String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"
                            + ywTempMap.get("BUSINESS_CODE") + "')");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        // 获取数据进行创建案卷
                        if (syncAjxxData(dbTran, ywTempMap, ajType)) {
                            logger.info("同步业务案卷数据成功,准备开始处理图片。。。。FIELD01:" + ywTempMap.get("FIELD01"));
                            // 判断案卷是否已经创建成功或者已经存在
                            // 下载上传图片
                            if (uploadAjxxFiles(dbTran, cnfTran, ywTempMap, destPath)) {
                                if (recordYw(cnfTran, ywTempMap)) {
                                    logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",迁移成功！");
                                    syncFlag = true;
                                } else {
                                    logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",迁移状态记录失败！");
                                    syncFlag = false;
                                    break;
                                }
                            } else {
                                logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",图片迁移失败！");
                                syncFlag = false;
                            }
                        } else {
                            logger.info("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",业务数据同步失败，档案处理失败！");
                            syncFlag = false;
                            break;
                        }

                    } else {
                        markYw(cnfTran, ywTempMap);
                        logger.error("流水号(field01)为" + ywTempMap.get("FIELD01") + "的，类型代码没有配置，businessCode：" + ywTempMap.get("BUSINESS_CODE"));
                    }

                }

            }
        }

        return syncFlag;
    }

    private boolean markErrorFile(String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String message) {
        boolean retFlag = false;
        // 并且回写状态。
        String updateSql = "update JR_WZ_AJXX set dzda_flag ='" + message + "' where FIELD01 ='" + field01 + "' and FIELD03 ='" + ajDataMap.get("BUSINESS_CODE") + "'";
        if (cnfTranMgr.ExecuteUpdateOnlyoneSQL(updateSql)) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markErrorYwdata(String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String message) {
        boolean retFlag = false;
        // 并且回写状态。

        String updateSql = "update JR_WZ_AJXX set dzda_flag ='" + message + "' where FIELD01 ='" + field01 + "' and FIELD03 ='" + ajDataMap.get("BUSINESS_CODE") + "' ";
        if (cnfTranMgr.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markYw(cnfDBExecuteTranMgr cnfTran, Map ywTempMap) {
        if (cnfTran.ExecuteUpdateSQL("update JR_WZ_AJXX set dzda_flag='2' where FIELD03 ='" + ywTempMap.get("BUSINESS_CODE") + "' and FIELD01 ='"
                + ywTempMap.get("FIELD01") + "'") > 0) {
            logger.error("流水号(field01)为" + ywTempMap.get("FIELD01") + "的，档案系统业务类型代码没有配置，businessCode：" + ywTempMap.get("BUSINESS_CODE") + ";标记成功");
            return true;
        } else {
            logger.error("流水号(field01)为" + ywTempMap.get("FIELD01") + "的，档案系统业务代码没有配置，businessCode：" + ywTempMap.get("BUSINESS_CODE") + ";标记失败");
            return false;
        }
    }


    // 记录已经迁移得数据信息
    private boolean recordYw(cnfDBExecuteTranMgr tranMgr, Map ywMap) {

        String updatsql = "update JR_WZ_AJXX set dzda_flag ='1' where FIELD01='{:FIELD01}' and FIELD03 = '{:BUSINESS_CODE}'";

        return tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updatsql, ywMap));
    }


    // 对目录里面得图片进行下载然后上传到档案系统
    private boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ajDataMap, String destPath) {
        boolean uploadFlag = true;
        String field01 = (String) ajDataMap.get("FIELD01");
        String ajCode = (String) ajDataMap.get("AJ_CODE");
        //xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
        String selectSql = " select FIELD01,FIELD02,FIELD03,JNXX_NO,PAGE_NO,SJ_DATE,FILE_PATH,FILE_NAME  from  JR_WZ_FILE where FIELD01 ='" + field01 + "' AND " +
                " DZDA_FLAG !='1' order by JNXX_NO,PAGE_NO  ";  //加上 order by 目录序号,文件序号 。

        // 查询上面的语句，结果以一条数据为一个map值得形式返回
        Map fileJnxxMap = cnfTranMgr.ExecuteSelectAllSQL(selectSql);
        // id+mxid 是目录ID的唯一
        Map fileTempMap = null;
        if (fileJnxxMap.size() > 1) {
            for (int i = 1; i < fileJnxxMap.size(); i++) {
                // 获取每条目录的信息 1.所属案卷 2.目录名称 name 3.图片名称 4.图片路径
                fileTempMap = (Map) fileJnxxMap.get(String.valueOf(i));
                String jnxxTitle = String.valueOf(fileTempMap.get("FIELD03"));// 目录名称
                String JNXX_NO = String.valueOf(fileTempMap.get("JNXX_NO"));// 目录编号
                String PAGE_NO = String.valueOf(fileTempMap.get("PAGE_NO"));// 图片序号


                String filePath = BasicFileUtil.getMakeFilePath(destPath, (String) fileTempMap.get("FILE_PATH")); // 文件路径

                fileTempMap.put("pathPathName", filePath);

                if (BasicFileUtil.isExistFile(filePath)) {
                    // logger.info("进入上传程序:...........:");
//                    uploadFlag = docServerAppendData(JNXX_NO, tranMgr, cnfTranMgr, fileTempMap, jnxxTitle, ajCode, field01, ajDataMap, cnfTranMgr);
                    boolean Flag = docServerAppendData(JNXX_NO, tranMgr, cnfTranMgr, fileTempMap, jnxxTitle, ajCode, field01, ajDataMap, cnfTranMgr);

//                    if (uploadFlag) {
                    if (Flag) {

                        // 记录已经迁移得数据信息
                        String updatsql = "update JR_WZ_FILE set dzda_flag ='1' where FIELD01='" + field01 + "' and file_name ='" + fileTempMap.get("FILE_NAME") + "' ";
                        if (cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql)) {
                            logger.info("上传一个文件操作成功！field01:" + field01);
                        } else {
                            logger.error("上传后，记录失败了updatsql:" + updatsql);
                            uploadFlag = false;
                        }


                    } else {
                        logger.info("上传失败。。field01:" + field01 + ",ajCode:" + ajCode + ",jnxxTitle:" + jnxxTitle + "。。。fileName：" + fileTempMap.get("FILE_NAME"));
                        uploadFlag = false;
                    }

                } else {
                    logger.info("文件路径不存在:" + filePath + ";流水号field01：" + field01);
                    markErrorFile(field01, ajDataMap, cnfTranMgr, "3");
                    String updatsql = "update JR_WZ_FILE set dzda_flag ='3' where FIELD01='" + field01 + "' and file_name ='" + fileTempMap.get("FILE_NAME") + "' ";
                    cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql);
                }

            }

        } else {
            logger.info("该笔档案没有数据");
        }

        return uploadFlag;
    }


    // 根据路径去下载图片然后上传图片到档案系统
    private boolean docServerAppendData(String JNXX_NO, DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTran, Map fileTempMap, String jnxxTitle, String ajCode,
                                        String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean appendFlag = false;
        String jnxxNo = null;
        String ajType = (String) ajDataMap.get("AJ_TYPE");

        jnxxNo = tranMgr.getFirstSQLFieldValue("select jnxx_no from loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_title ='" + jnxxTitle + "'");
        if (BasicStringUtil.isNullString(jnxxNo)) {
            jnxxNo = JNXX_NO;
            // 如果为空，我们就创建一个目录。
            if (createJnxx(ajCode, jnxxNo, jnxxTitle, tranMgr)) {
                System.out.println("目录创建成功");
            } else {
                logger.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
                return false;
            }
        }


        // 开始获取文件名称。
        // fileName = getFileName(filePath, fileName);
        String filePathName = (String) fileTempMap.get("pathPathName");

        if (BasicFileUtil.getFileSize(filePathName) > 0) {
            docClient client = new docClient();
            String ip = docServerConfig.getConfigString("svrAddr");
            int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
            boolean connectServer = client.connectServer(ip, port, "libo", "888888");
            if (connectServer) {

                // if (client.cleanDocument(ajCode, jnxxNo)) {
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    System.out.println(ajCode + "---" + jnxxNo);

                    appendFlag = client.appendFile(filePathName);
                    if (appendFlag) {
                        logger.info("上传一个文件成功！");
                        /*if (BasicFileUtil.deleteFile(filePathName)) {
                            logger.info("上传成功后，删除源文件成功！");
                        } else {
                            logger.error("上传成功后，删除源文件失败了，filePathName：" + filePathName);
                            appendFlag = false;
                        }*/
                    } else {

                        logger.info("文档服务器上传文件失败。。。。" + client.getMessage());
                    }

                } else {
                    logger.info("打开案卷失败:" + client.getMessage());
                }
//                } else {
//                    logger.info("清空目录失败:aj_code:" + ajCode + ",jnxx_no:" + jnxxNo + client.getMessage());
//                }
                client.closeDocument();

            } else {
                logger.info("文档服务器连接失败！");
            }
            client.disConnectServer();

        } else {
            logger.info("文件格式有误，操作失败。。。。");
            markErrorFile(field01, ajDataMap, cnfTran, "4");
            String updatsql = "update JR_WZ_FILE set dzda_flag ='4' where FIELD01='" + field01 + "' and file_name ='" + fileTempMap.get("FILE_NAME") + "' ";
            cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql);
            // appendFlag = false;
        }
        return appendFlag;
    }


    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'");

            jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            jnxxMap.put("ITEM_ORDER", itemOrder);

            String insertSql = "insert into loan_main_jnxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}'," +
                    "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                logger.info("创建存放报文签名文件的目录失败了，insertSql :" + insertSql);
            }
        } else {
            logger.info("案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }

        return retFlag;
    }

    // 获取数据进行创建案卷
    private boolean syncAjxxData(DBExecuteTranMgr tranMgr, Map dataMap, String ajType) {
        boolean syncFlag = false;


        String businessCode = (String) dataMap.get("BUSINESS_CODE");
        String field01 = (String) dataMap.get("FIELD01");

        String ajCode = tranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'");
        if (BasicStringUtil.isNullString(ajCode)) {
            docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
            syncFlag = createUtil.createDocument(businessCode, dataMap, null);
            if (syncFlag) {
                logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                dataMap.put("AJ_CODE", createUtil.getAjCode());
            } else {
                logger.info("流水号(field01)为" + field01 + "的档案创建失败了------！message:" + createUtil.getMessage());
            }
        } else {
            logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
            // isUploadFlag = true;
            syncFlag = true;
            dataMap.put("AJ_CODE", ajCode);
        }

        return syncFlag;
    }


}
