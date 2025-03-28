package etl.sync;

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
public class SyncDataLocalEtl004 implements EtlCustomRunInterface {
    // 记录日志
    private final Logger logger = Logger.getLogger(getClass());
    String anJuanBiao;
    String wenJianBiao;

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
        anJuanBiao = (String) descMap.get("anJuanBiao");
        wenJianBiao = (String) descMap.get("wenJianBiao");

        System.out.println("迁移日期:" + doYearMonth);
        System.out.println("案卷表名:" + anJuanBiao);
        System.out.println("文件表名:" + wenJianBiao);



        /*String destPath = (String) descMap.get("destPath");
        if (BasicStringUtil.isNullString(destPath)) {
            destPath = "/appedoc/edocfiles/edocfile";
        }*/

        if (BasicStringUtil.isNotNullString(doYearMonth, anJuanBiao, wenJianBiao)) {
//			if (doYearMonth.startsWith("20") && (doYearMonth.length() == 4 || doYearMonth.length() == 6 || doYearMonth.length() == 8 ))
//			{
//				System.out.println("--进入程序--");
//			} else
//			{
//				logger.info("请输入年或年月，比如：doDate=2020 或 doDate=202009 或 doDate=20200901 ");
//				return 0;
//			}
        } else {
            logger.info("请输入年或年月或年月日，比如：doDate=YYYY 或 doDate=YYYYMM  或 doDate=YYYYMMDD,以及迁移表名anJuanBiao=***;wenJianBiao=***");
            return 0;
        }

        // 连接我们自己的数据库
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        // 连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("ywxt");
        if (!dbTran.isExistsData("select * from YW_QIANYI_YEARMONTH where year_month ='" + doYearMonth + "'")) {
            String id = dbTran.getSequence("S_YW_QIANYI_YEARMONTH");
            dbTran.ExecuteUpdateSQL("insert into YW_QIANYI_YEARMONTH (ID,YEAR_MONTH,FLAG) VALUES ('" + id + "','" + doYearMonth + "','0')");
        }


        // 判断迁移是否完成
        if (syncAllAjxxData(dbTran, cnfTran, doYearMonth)) {
            logger.info("迁移程序完成  。。。。。" + SyncDataLocalEtl004.class.getName());
            if (dbTran.ExecuteUpdateSQL("update YW_QIANYI_YEARMONTH set flag ='1' where YEAR_MONTH='" + doYearMonth + "'") > 0) {
                logger.info("迁移程序完成  。。。。。标记完成" + SyncDataLocalEtl004.class.getName());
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
    private boolean syncAllAjxxData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTran, String doYearMonth) {
        boolean syncFlag = false;
        // 获取业务系统档案信息


        String cnfSelSql = "select  distinct YWLSH FIELD01 ,YWRQ FIELD02 , XM AJ_NAME,YWRQ AJ_DATE,substr(YWRQ,1,4) AJ_YEAR,LRY AJ_SCANMAN,JG AJ_BRANCH," +
                "JG AJ_SCANBRANCH,YWLX FIELD03, SFZHM FIELD04, GRZH FIELD05,DWZH FIELD06,DWMC FIELD07, TQJE FIELD08,YWDM FIELD09,YWLX BUSINESS_CODE,'业务系统历史数据导入' FIELD30 "
                + " from " + anJuanBiao + " where YWRQ like '" + doYearMonth + "%' AND (DZDA_FLAG !='1'  OR DZDA_FLAG IS NULL) order by YWRQ,YWLSH ";

//		String cnfSelSql = "select  YWLSH field01,YWLXDM field03,KHMC AJ_NAME,replace(YWRQ,'-','') FIELD02,replace(YWRQ,'-','') AJ_DATE,substr(YWRQ,0,4) AJ_YEAR,DJJGDM AJ_BRANCH,DJJGDM AJ_SCANBRANCH,KHXM FIELD07,SFZH FIELD04,DWZH FIELD05,DWMC FIELD08,HTH FIELD09,JQRQ FIELD22,GLBH FIELD23,DKDAH FIELD24,YWLXDM business_code,OPERATOR AJ_SCANMAN ,'华信历史数据导入' FIELD30 "
//				+ " from bsprun.guimiandangan where YWRQ like '"+doYearMonth+"%' AND dzda_flag is null  and ywlxdm in ('043101')  order by ywrq,ywlsh,YWLXDM " ;

        logger.info("cnfSelSql:" + cnfSelSql);
        Map ywTempMap = null;
        // 连接数据库工具类
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfTran, SyncDataLocalEtl004.class.getName());
        // 对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelSql, 1000)) {

            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();

                if (BasicStringUtil.isNullString((String) ywTempMap.get("FIELD02"), (String) ywTempMap.get("AJ_SCANMAN"),
                        (String) ywTempMap.get("AJ_DATE"), (String) ywTempMap.get("AJ_BRANCH"))
                        || (BasicStringUtil
                        .isNullAllString((String) ywTempMap.get("FIELD03"), (String) ywTempMap.get("FIELD05"),
                                (String) ywTempMap.get("FIELD06")) && BasicStringUtil.isNullAllString((String) ywTempMap.get("FIELD07"),
                        (String) ywTempMap.get("FIELD08")))) {
                    logger.error("传递的业务日期、用户、机构参数出现空值，或业务数据全部为空，field01:" + ywTempMap.get("FIELD01"));
                    if (!markErrorYwdata((String) ywTempMap.get("FIELD01"), ywTempMap, cnfTran, "5")) {
                        logger.info("业务数据为空，回写失败了！field01:" + ywTempMap.get("FIELD01"));
                        return false;
                    }
                } else {
                    if (BasicStringUtil.isNullString((String) ywTempMap.get("AJ_NAME"))) {
                        ywTempMap.put("AJ_NAME", ywTempMap.get("FIELD07"));
                    }

                    String ajBranch = (String) ywTempMap.get("AJ_BRANCH");
                    if (BasicStringUtil.isNotNullString(ajBranch) && ajBranch.contains(",")) {
                        ajBranch = ajBranch.substring(0, ajBranch.lastIndexOf(","));
                        ywTempMap.put("AJ_BRANCH", ajBranch);
                    }


                    String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='"
                            + ywTempMap.get("BUSINESS_CODE") + "')");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        // 获取数据进行创建案卷
                        ywTempMap.put("AJ_TYPE", ajType);
                        if (syncAjxxData(dbTran, ywTempMap, ajType)) {
                            logger.info("同步业务案卷数据成功,准备开始处理图片。。。。FIELD01:" + ywTempMap.get("FIELD01"));
                            // 判断案卷是否已经创建成功或者已经存在
                            // 下载上传图片
                            if (uploadAjxxFiles(dbTran, cnfTran, ywTempMap)) {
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
        String updateSql = "update " + anJuanBiao + " set dzda_flag ='" + message + "' where YWLSH ='" + field01 + "' and YWLX ='" + ajDataMap.get("BUSINESS_CODE") + "'";
        if (cnfTranMgr.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markErrorYwdata(String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String message) {
        boolean retFlag = false;
        // 并且回写状态。

        String updateSql = "update " + anJuanBiao + " set dzda_flag ='" + message + "' where YWLSH ='" + field01 + "' and YWLX ='" + ajDataMap.get("BUSINESS_CODE") + "' ";
        if (cnfTranMgr.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markYw(cnfDBExecuteTranMgr cnfTran, Map ywTempMap) {
        if (cnfTran.ExecuteUpdateSQL("update " + anJuanBiao + " set dzda_flag='2' where YWLX ='" + ywTempMap.get("BUSINESS_CODE") + "' and YWLSH ='"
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

        String updatsql = "update " + anJuanBiao + " set dzda_flag ='1' where YWLSH='{:FIELD01}' and YWLX = '{:BUSINESS_CODE}'";

        return tranMgr.ExecuteUpdateSQL(BasicParamString.getParseString(updatsql, ywMap)) > 0;
    }


    // 对目录里面得图片进行下载然后上传到档案系统
    private boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ajDataMap) {
        boolean uploadFlag = true;
        String field01 = (String) ajDataMap.get("FIELD01");
        String ajCode = (String) ajDataMap.get("AJ_CODE");
        String ywlx = (String) ajDataMap.get("BUSINESS_CODE");

        //xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
        String selectSql = " select YWLSH FIELD01,YWLX FIELD02,TPMC FIELD03,WJXH PAGE_NO,TPCJRQ SJ_DATE,TPCFML FILE_PATH,TPCFLJ FILE_NAME  from  " + wenJianBiao + " where YWLSH ='" + field01 + "' AND " +
                " YWLX = '" + ywlx + "' AND (DZDA_FLAG !='1' OR DZDA_FLAG IS NULL) order by TPCJRQ  ";  //加上 order by 目录序号,文件序号 。

        // 查询上面的语句，结果以一条数据为一个map值得形式返回
        Map fileJnxxMap = cnfTranMgr.ExecuteSelectAllSQL(selectSql);
        // id+mxid 是目录ID的唯一
        Map fileTempMap = null;
        if (fileJnxxMap.size() > 1) {
            for (int i = 1; i < fileJnxxMap.size(); i++) {
                // 获取每条目录的信息 1.所属案卷 2.目录名称 name 3.图片名称 4.图片路径
                fileTempMap = (Map) fileJnxxMap.get(String.valueOf(i));
                String jnxxTitle = String.valueOf(fileTempMap.get("FIELD03"));// 目录名称
                String JNXX_NO;// 目录编号
                String PAGE_NO = String.valueOf(fileTempMap.get("PAGE_NO"));// 图片序号
                String ajType = (String) ajDataMap.get("AJ_TYPE");

                JNXX_NO = tranMgr.getFirstSQLFieldValue("select id from loan_main_ajxxname where aj_type ='" + ajType + "' and name ='" + jnxxTitle + "'");


                //String filePath = BasicFileUtil.getMakeFilePath(destPath, (String) fileTempMap.get("FILE_PATH")); // 文件路径
                String filePath = String.valueOf(fileTempMap.get("FILE_NAME")); // 文件路径


                fileTempMap.put("pathPathName", filePath);

                if (BasicFileUtil.isExistFile(filePath)) {
                    // logger.info("进入上传程序:...........:");
//                    uploadFlag = docServerAppendData(JNXX_NO, tranMgr, cnfTranMgr, fileTempMap, jnxxTitle, ajCode, field01, ajDataMap, cnfTranMgr);
                    boolean Flag = docServerAppendData(JNXX_NO, tranMgr, cnfTranMgr, fileTempMap, jnxxTitle, ajCode, field01, ajDataMap, cnfTranMgr);

//                    if (uploadFlag) {
                    if (Flag) {

                        // 记录已经迁移得数据信息
                        String updatsql = "update " + wenJianBiao + " set dzda_flag ='1' where YWLSH='" + field01 + "' and YWLX ='" + fileTempMap.get("FIELD02") + "' and TPCFLJ ='" + fileTempMap.get("FILE_NAME") + "' ";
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
                    uploadFlag = false;
                    markErrorFile(field01, ajDataMap, cnfTranMgr, "3");
                    String updatsql = "update " + wenJianBiao + " set dzda_flag ='3' where YWLSH='" + field01 + "' and YWLX ='" + fileTempMap.get("FIELD02") + "' and TPCFLJ ='" + fileTempMap.get("FILE_NAME") + "' ";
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
        jnxxNo = tranMgr.getFirstSQLFieldValue("select jnxx_no from  where aj_code ='" + ajCode + "' and jnxx_title ='" + jnxxTitle + "'");
        if (BasicStringUtil.isNullString(jnxxNo)) {

            jnxxNo = JNXX_NO;
            if (BasicStringUtil.isNullString(jnxxNo)) {
                jnxxNo = tranMgr.getFirstSQLFieldValue("select (NVL(MAX(jnxx_no),0)+1) from  where aj_code ='" + ajCode + "' ");

                // 如果为空，我们就创建一个目录。
                if (createJnxx(ajCode, jnxxNo, jnxxTitle, tranMgr)) {
                    System.out.println("目录创建成功");
                } else {
                    logger.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
                    return false;
                }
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
                //if (client.cleanDocument(ajCode, jnxxNo)) {

                if (client.openDocument(ajCode, jnxxNo, 1)) {

                    System.out.println("aj_code:" + ajCode + "---jnxx_no:" + jnxxNo);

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
                // } else {
                //    logger.info("清空目录失败:aj_code:" + ajCode + ",jnxx_no:" + jnxxNo + client.getMessage());
                //}
                client.closeDocument();
            } else {
                logger.info("文档服务器连接失败！");
            }
            client.disConnectServer();

        } else {
            logger.info("文件格式有误，大小为0，操作失败。。。。");
            markErrorFile(field01, ajDataMap, cnfTran, "4");
            String updatsql = "update " + wenJianBiao + " set dzda_flag ='4' where YWLSH='" + field01 + "' and YWLX ='" + fileTempMap.get("FIELD02") + "' and TPCFLJ ='" + fileTempMap.get("FILE_NAME") + "' ";
            cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql);
            // appendFlag = false;
        }
        return appendFlag;
    }

    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM  WHERE AJ_CODE='" + ajCode + "'");

            jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            jnxxMap.put("ITEM_ORDER", itemOrder);

            String insertSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}'," +
                    "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);

            if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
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
            logger.info("流水号(field01)为" + field01 + "的档案已经存在！执行删除重新创建!");
            docClient client = new docClient();
            String ip = docServerConfig.getConfigString("svrAddr");
            int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
            boolean connectServer = client.connectServer(ip, port, "libo", "888888");
            if (connectServer) {
                client.deleteMultDocument(ajCode);
                client.disConnectServer();
                docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
                syncFlag = createUtil.createDocument(businessCode, dataMap, null);
                if (syncFlag) {
                    logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                    dataMap.put("AJ_CODE", createUtil.getAjCode());
                } else {
                    logger.info("流水号(field01)为" + field01 + "的档案创建失败了------！message:" + createUtil.getMessage());
                }
            }else {
                logger.error("文档服务连接失败:"+client.getMessage());
            }
            // isUploadFlag = true;
            //dataMap.put("AJ_CODE", ajCode);
        }

        return syncFlag;
    }


}
