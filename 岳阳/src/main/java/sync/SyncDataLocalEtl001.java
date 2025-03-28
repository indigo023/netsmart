package sync;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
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
    private static final Logger logger = Logger.getLogger(SyncDataLocalEtl001.class.getName());
    String anJuanBiao;
    String muLuBiao;
    String wenJianBiao;
    String guiTaiUrl;
    String wangTingUrl;
    String ywlsh;


    // 设置全局变量，连接文档服务器
    // docClient zhengshiClient = null;
    // 设置全局变量

    // etl运行类的方法
    @Override
    public int etlRun(EtlField arg0) {
        logger.info("进入-------etl----------start...");
        // 获取备注信息
        Map descMap = BasicStringUtil.getParseMapString(arg0.etlRunDesc);
        logger.info("~~~~~~~~~~~~~~~~~~~传参为:" + descMap);
        String doYearMonth = (String) descMap.get("doDate");
        ywlsh = (String) descMap.get("ywlsh");
        anJuanBiao = (String) descMap.get("ajxx");
        muLuBiao = (String) descMap.get("jnxx");
        wenJianBiao = (String) descMap.get("file");
        guiTaiUrl = (String) descMap.get("gturl");
        wangTingUrl = (String) descMap.get("wturl");


        logger.info("迁移日期:" + doYearMonth);
        logger.info("案卷表名:" + anJuanBiao);
        logger.info("目录表名:" + muLuBiao);
        logger.info("文件表名:" + wenJianBiao);
        logger.info("柜台文件保存URL:" + guiTaiUrl);
        logger.info("网厅文件保存URL:" + wangTingUrl);



        /*String destPath = (String) descMap.get("destPath");
        if (BasicStringUtil.isNullString(destPath)) {
            destPath = "/appedoc/edocfiles/edocfile";
        }*/

        if (BasicStringUtil.isNotNullString(doYearMonth, anJuanBiao, wenJianBiao, guiTaiUrl, wangTingUrl)) {
//			if (doYearMonth.startsWith("20") && (doYearMonth.length() == 4 || doYearMonth.length() == 6 || doYearMonth.length() == 8 ))
//			{
//				logger.info("--进入程序--");
//			} else
//			{
//				logger.info("请输入年或年月，比如：doDate=2020 或 doDate=202009 或 doDate=20200901 ");
//				return 0;
//			}
        } else {
            logger.info("请输入年或年月或年月日，比如：doDate=YYYY 或 doDate=YYYYMM  或 doDate=YYYYMMDD,以及迁移表名,及柜台网厅文件下载URL");
            return 0;
        }

        // 连接我们自己的数据库
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        // 连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("yueyanggjj_xt");
        if (!dbTran.isExistsData("select * from QIANYI_YEARMONTH where year_month ='" + doYearMonth + "'")) {
            String id = dbTran.getSequence("S_QIANYI_YEARMONTH");
            dbTran.ExecuteUpdateSQL("insert into QIANYI_YEARMONTH (ID,YEAR_MONTH,FLAG) VALUES ('" + id + "','" + doYearMonth + "','0')");
        }


        // 判断迁移是否完成
        if (syncAllAjxxData(dbTran, cnfTran, doYearMonth)) {
            logger.info("迁移程序完成  。。。。。" + SyncDataLocalEtl001.class.getName());
            if (dbTran.ExecuteUpdateSQL("update QIANYI_YEARMONTH set flag ='1' where YEAR_MONTH='" + doYearMonth + "'") > 0) {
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
    private boolean syncAllAjxxData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTran, String doYearMonth) {
        boolean syncFlag = false;
        // 获取业务系统档案信息
        String cnfSelSql = "";

        String[] strings = new String[]{"HNYYGJJ.LSDA_GJ_AJXX", "HNYYGJJ.LSDA_TQ_AJXX", "HNYYGJJ.LSDA_DK_AJXX", "HNYYGJJ.LSDA_KFS_AJXX"};

        for (String string : strings
        ) {
            anJuanBiao = string;
            if ("HNYYGJJ.LSDA_GJ_AJXX".equals(anJuanBiao)) {//归集
                logger.info("开始迁移归集类档案");

                cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD11,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                        "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                        "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD02 like '" + doYearMonth + "%' AND (DZDA_FLAG !='1'" +
                        "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                if (BasicStringUtil.isNotNullString(ywlsh)) {
                    cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD11,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                            "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                            "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD01 = '" + ywlsh + "' AND (DZDA_FLAG !='1'" +
                            "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                }
            }

            if ("HNYYGJJ.LSDA_TQ_AJXX".equals(anJuanBiao)) {//提取
                logger.info("开始迁移提取类档案");

                cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD11,FIELD12,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                        "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                        "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD02 like '" + doYearMonth + "%' AND (DZDA_FLAG !='1'" +
                        "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                if (BasicStringUtil.isNotNullString(ywlsh)) {
                    cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD11,FIELD12,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                            "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                            "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD01 = '" + ywlsh + "' AND (DZDA_FLAG !='1'" +
                            "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                }
            }
            if ("HNYYGJJ.LSDA_DK_AJXX".equals(anJuanBiao)) {//贷款
                logger.info("开始迁移贷款类档案");

                cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD17,FIELD15,FIELD14,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                        "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                        "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD02 like '" + doYearMonth + "%' AND (DZDA_FLAG !='1'" +
                        "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                if (BasicStringUtil.isNotNullString(ywlsh)) {
                    cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD17,FIELD15,FIELD14,FIELD02 AJ_DATE,FIELD05 AJ_NAME," +
                            "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                            "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD01 = '" + ywlsh + "' AND (DZDA_FLAG !='1'" +
                            "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                }
            }
            if ("HNYYGJJ.LSDA_KFS_AJXX".equals(anJuanBiao)) {//开发商
                logger.info("开始迁移开发商类档案");

                cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD25,FIELD24,FIELD23,FIELD22,FIELD21,FIELD20,FIELD25 AJ_DATE,FIELD25 AJ_NAME," +
                        "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                        "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD02 like '" + doYearMonth + "%' AND (DZDA_FLAG !='1'" +
                        "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                if (BasicStringUtil.isNotNullString(ywlsh)) {
                    cnfSelSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD25,FIELD24,FIELD23,FIELD22,FIELD21,FIELD20,FIELD25 AJ_DATE,FIELD25 AJ_NAME," +
                            "substr(FIELD02,1,4) AJ_YEAR,AJ_SCANMEN AJ_SCANMAN,AJ_BRANCH,AJ_BRANCH AJ_SCANBRANCH,FIELD03 BUSINESS_CODE," +
                            "'业务系统历史数据导入' FIELD30  FROM " + anJuanBiao + " where FIELD01 = '" + ywlsh + "' AND (DZDA_FLAG !='1'" +
                            "OR DZDA_FLAG IS NULL) order by FIELD02,FIELD01 ";
                }
            }


//		String cnfSelSql = "select  field01 field01,field03DM field03,KHMC AJ_NAME,replace(YWRQ,'-','') FIELD02,replace(YWRQ,'-','') AJ_DATE,substr(YWRQ,0,4) AJ_YEAR,DJJGDM AJ_BRANCH,DJJGDM AJ_SCANBRANCH,KHXM FIELD07,SFZH FIELD04,DWZH FIELD05,DWMC FIELD08,HTH FIELD09,JQRQ FIELD22,GLBH FIELD23,DKDAH FIELD24,field03DM business_code,OPERATOR AJ_SCANMAN ,'华信历史数据导入' FIELD30 "
//				+ " from bsprun.guimiandangan where YWRQ like '"+doYearMonth+"%' AND dzda_flag is null  and field03dm in ('043101')  order by ywrq,field01,field03DM " ;

            logger.info("cnfSelSql:" + cnfSelSql);
            Map<String, String> ywTempMap = null;
            // 连接数据库工具类
            BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfTran, SyncDataLocalEtl001.class.getName());
            // 对获取的数据进行分页查询
            if (dbFileUtil.loadDbData(cnfSelSql, 1000)) {

                while (dbFileUtil.hasNext()) {
                    ywTempMap = dbFileUtil.next();

                    if (BasicStringUtil.isNullString((String) ywTempMap.get("AJ_SCANMAN"), (String) ywTempMap.get("AJ_DATE"), (String) ywTempMap.get("AJ_BRANCH"))
                            || (BasicStringUtil.isNullAllString((String) ywTempMap.get("FIELD01"), (String) ywTempMap.get("FIELD02"),
                            (String) ywTempMap.get("FIELD03")))) {
                        logger.error("传递的业务日期、用户、机构参数出现空值，或业务数据全部为空，field01:" + ywTempMap.get("FIELD01"));
                        if (!markErrorYwdata((String) ywTempMap.get("FIELD01"), ywTempMap, cnfTran, "5")) {
                            logger.info("业务数据为空，回写失败了！field01:" + ywTempMap.get("FIELD01"));
                            return false;
                        }
                    } else {
                        if (BasicStringUtil.isNullString((String) ywTempMap.get("AJ_NAME"))) {
                            ywTempMap.put("AJ_NAME", ywTempMap.get("FIELD08"));
                        }
                        if (BasicStringUtil.isNullString((String) ywTempMap.get("AJ_NAME"))) {
                            logger.error("无可取档案名称，field01:" + ywTempMap.get("FIELD01"));
                            if (!markErrorYwdata((String) ywTempMap.get("FIELD01"), ywTempMap, cnfTran, "5")) {
                                logger.info("业务数据为空，回写失败了！field01:" + ywTempMap.get("FIELD01"));
                                return false;
                            }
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
                                        logger.error("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",迁移状态记录失败！");
                                        syncFlag = false;
                                        break;
                                    }
                                } else {
                                    logger.error("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",图片迁移失败！");
                                    syncFlag = false;
                                }
                            } else {
                                logger.error("流水号为：" + ywTempMap.get("FIELD01") + ",业务代码：" + ywTempMap.get("FIELD03") + ",业务数据同步失败，档案处理失败！");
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

        }


        return syncFlag;
    }

    private boolean markErrorFile(String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String message) {
        boolean retFlag = false;
        // 并且回写状态。
        String updateSql = "update " + anJuanBiao + " set dzda_flag ='" + message + "' where field01 ='" + field01 + "' and field03 ='" + ajDataMap.get("BUSINESS_CODE") + "'";
        if (cnfTranMgr.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markErrorYwdata(String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String message) {
        boolean retFlag = false;
        // 并且回写状态。

        String updateSql = "update " + anJuanBiao + " set dzda_flag ='" + message + "' where field01 ='" + field01 + "' and field03 ='" + ajDataMap.get("BUSINESS_CODE") + "' ";
        if (cnfTranMgr.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }

    private boolean markYw(cnfDBExecuteTranMgr cnfTran, Map ywTempMap) {
        if (cnfTran.ExecuteUpdateSQL("update " + anJuanBiao + " set dzda_flag='2' where field03 ='" + ywTempMap.get("BUSINESS_CODE") + "' and field01 ='"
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

        String updatsql = "update " + anJuanBiao + " set dzda_flag ='1' where field01='{:FIELD01}' and field03 = '{:BUSINESS_CODE}'";

        return tranMgr.ExecuteUpdateSQL(BasicParamString.getParseString(updatsql, ywMap)) > 0;
    }


    // 对目录里面得图片进行下载然后上传到档案系统
    private boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ajDataMap) {
        boolean uploadFlag = true;
        String field01 = (String) ajDataMap.get("FIELD01");
        String ajCode = (String) ajDataMap.get("AJ_CODE");

        //xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
        String selectSql = " SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05 from " + muLuBiao + " where FIELD01 ='" + field01 + "' AND " +
                " (DZDA_FLAG !='1' OR DZDA_FLAG IS NULL) order by FIELD05  ";  //加上 order by 目录序号,文件序号 。

        // 查询上面的语句，结果以一条数据为一个map值得形式返回
        Map fileJnxxMap = cnfTranMgr.ExecuteSelectAllSQL(selectSql);
        // id+mxid 是目录ID的唯一
        Map fileTempMap = null;
        if (fileJnxxMap.size() > 1) {
            for (int i = 1; i < fileJnxxMap.size(); i++) {
                // 获取每条目录的信息 1.所属案卷 2.目录名称 name 3.图片名称 4.图片路径
                fileTempMap = (Map) fileJnxxMap.get(String.valueOf(i));
                String jnxxTitle = String.valueOf(fileTempMap.get("FIELD03"));// 目录名称
                String itemOder = String.valueOf(fileTempMap.get("FIELD05"));// 目录顺序号

                String ajxx_name_JNXX_NO;// 目录编号
                String PAGE_NO = String.valueOf(fileTempMap.get("PAGE_NO"));// 图片序号
                String ajType = (String) ajDataMap.get("AJ_TYPE");

                ajxx_name_JNXX_NO = tranMgr.getFirstSQLFieldValue("select id from loan_main_ajxxname where aj_type ='" + ajType + "' and name ='" + jnxxTitle + "'");

                if (BasicStringUtil.isNullString(itemOder)) {
                    itemOder = tranMgr.getFirstSQLFieldValue("select ITEM_ORDER from loan_main_ajxxname where aj_type ='" + ajType + "' and name ='" + jnxxTitle + "'");
                }

                //String filePath = BasicFileUtil.getMakeFilePath(destPath, (String) fileTempMap.get("FILE_PATH")); // 文件路径
                String filePath = String.valueOf(fileTempMap.get("FIELD02")); // 文件路径

                fileTempMap.put("pathPathName", filePath);

                uploadFlag = docServerAppendData(ajxx_name_JNXX_NO, tranMgr, cnfTranMgr, fileTempMap, jnxxTitle, ajCode, field01, ajDataMap, cnfTranMgr, itemOder);

            }

        } else {
            logger.info("该笔档案没有数据");
        }

        return uploadFlag;
    }


    // 根据路径去下载图片然后上传图片到档案系统
    private boolean docServerAppendData(String ajxx_name_JNXX_NO, DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTran, Map fileTempMap, String jnxxTitle, String ajCode,
                                        String field01, Map ajDataMap, cnfDBExecuteTranMgr cnfTranMgr, String itemOder) {
        boolean appendFlag = false;
        String jnxxNo = null;
        String ajType = (String) ajDataMap.get("AJ_TYPE");
        if (BasicStringUtil.isNullString(ajxx_name_JNXX_NO)) {
            jnxxNo = tranMgr.getFirstSQLFieldValue("select jnxx_no from  where aj_code ='" + ajCode + "' and jnxx_title ='" + jnxxTitle + "'");
            if (BasicStringUtil.isNullString(jnxxNo)) {
                jnxxNo = tranMgr.getFirstSQLFieldValue("select (NVL(MAX(jnxx_no),0)+1) from  where aj_code ='" + ajCode + "' ");
                // 如果为空，我们就创建一个目录。
                if (createJnxx(ajCode, jnxxNo, jnxxTitle, tranMgr, itemOder)) {
                    logger.info("目录创建成功");
                } else {
                    logger.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
                    return false;
                }

            } else {
                logger.info("目录已存在，继续。。。");
            }
        } else {
            jnxxNo = ajxx_name_JNXX_NO;
            if (!tranMgr.isExistsData("select jnxx_no from  where aj_code ='" + ajCode + "' and jnxx_no ='" + jnxxNo + "'")) {
                // 如果为空，我们就创建一个目录。
                if (createJnxx(ajCode, jnxxNo, jnxxTitle, tranMgr, itemOder)) {
                    logger.info("目录创建成功");
                } else {
                    logger.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
                    return false;
                }
            } else {
                logger.info("目录已存在，继续。。。");
            }
        }


        String selectFileSql = " SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05 from " + wenJianBiao + " where FIELD01 ='" + fileTempMap.get("FIELD04") + "' AND " +
                " (DZDA_FLAG !='1' OR DZDA_FLAG IS NULL) order by FIELD05  ";  //加上 order by 目录序号,文件序号 。

        logger.info("selectFileSql:" + selectFileSql);
        Map fileMap = cnfTranMgr.ExecuteSelectAllSQL(selectFileSql);
        Map TempMap = null;
        if (fileMap.size() > 1) {
            for (int i = 1; i < fileMap.size(); i++) {
                TempMap = (Map) fileMap.get(String.valueOf(i));

                // 开始获取文件名称。
                // fileName = getFileName(filePath, fileName);
                String filePathName = (String) TempMap.get("FIELD02");
                if (filePathName.contains(guiTaiUrl)) {
                    filePathName = filePathName.replace(guiTaiUrl, "/yygjj");
                } else {
                    filePathName = filePathName.replace(wangTingUrl, "/yygjj");
                }
                logger.info("文件完整路径：" + filePathName);
                if (BasicFileUtil.getFileSize(filePathName) > 0) {
                    String newfilePathName;
                    if (filePathName.contains(".")) {
                        newfilePathName = filePathName;
                    } else {
                        newfilePathName = filePathName + "." + TempMap.get("FIELD04");
                    }
                    BasicFileUtil.CopyFile(filePathName, newfilePathName);
                    logger.info("实际文件完整路径：" + newfilePathName);

                    if (BasicFileUtil.getFileSize(newfilePathName) > 0) {
                        docClient client = new docClient();
                        String ip = docServerConfig.getConfigString("svrAddr");
                        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
                        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
                        if (connectServer) {

                            if (client.openDocument(ajCode, jnxxNo, 1)) {

                                logger.info("aj_code:" + ajCode + "---jnxx_no:" + jnxxNo);

                                appendFlag = client.appendFile(newfilePathName);
                                if (appendFlag) {
                                    logger.info("上传一个文件成功！");

                                    // 记录已经迁移得数据信息
                                    String updatsql = "update " + wenJianBiao + " set dzda_flag ='1' where field01='" + TempMap.get("FIELD01") + "' AND FIELD02='" + TempMap.get("FIELD02") + "' ";
                                    if (cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql)) {
                                        logger.info("上传一个文件操作成功！field01:" + field01);
                                    } else {
                                        logger.error("上传后，记录失败了updatsql:" + updatsql);
                                    }


                                } else {

                                    logger.info("文档服务器上传文件失败。。。。" + client.getMessage());
                                    break;

                                }

                            } else {
                                logger.info("打开案卷失败:" + client.getMessage());
                                break;

                            }
                            // } else {
                            //    logger.info("清空目录失败:aj_code:" + ajCode + ",jnxx_no:" + jnxxNo + client.getMessage());
                            //}
                            client.closeDocument();
                        } else {
                            logger.info("文档服务器连接失败！");
                            break;

                        }
                        client.disConnectServer();
                    } else {
                        logger.error("实际文件完整路径：" + newfilePathName + "文件格式有误！");

                    }


                } else {
                    logger.info("文件格式有误，大小为0，操作失败。。。。");
                    markErrorFile(field01, ajDataMap, cnfTran, "4");
                    String updatsql = "update " + wenJianBiao + " set dzda_flag ='4' where field01='" + field01 + "' and field02='" + TempMap.get("FIELD02") + "'";
                    cnfTranMgr.ExecuteUpdateOnlyoneSQL(updatsql);
                    // appendFlag = false;
                }

            }
        } else {

        }


        return appendFlag;
    }

    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran, String itemOrder) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();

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
    private boolean syncAjxxData(DBExecuteTranMgr tranMgr, Map Map, String ajType) {

        boolean syncFlag = false;

        Map<String, String> dataMap = Map;

        String businessCode = (String) dataMap.get("BUSINESS_CODE");
        String field01 = (String) dataMap.get("FIELD01");

        String ajCode = tranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'");
        if (BasicStringUtil.isNotNullString(ajCode)) {
            logger.info("流水号(field01)为" + field01 + "的档案已经存在！检查该笔档案是否为空档案，如果为空则删除重新进行迁移！");

            if (tranMgr.isExistsData("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "'")) {
                Map filesMap = tranMgr.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "'");
                for (int i = 1; i < filesMap.size(); i++) {
                    Map tempMap = (java.util.Map) filesMap.get(String.valueOf(i));
                    String filePathName = getAjxxJnxxPath(tranMgr, ajCode, tempMap.get("JNXX_NO"), tempMap.get("FILE_NAME"));
                    if (BasicStringUtil.isNullString(filePathName) || (!BasicFileUtil.isExistFile(filePathName))) {

                        logger.info(filePathName + "---文件在存储路径中不存在---请确认");
                        logger.info(ajCode + "---" + tempMap.get("JNXX_NO") + "---" + tempMap.get("FILE_NAME") + "---" + tempMap.get("PAGE_NO"));
                        String delSql = "delete from loan_main_file where aj_code='" + ajCode + "' and jnxx_no ='" + tempMap.get("JNXX_NO") + "' and FILE_NAME='" + tempMap.get("FILE_NAME") + "'";
                        if (tranMgr.ExecuteUpdateOnlyoneSQL(delSql)) {
                            logger.info("清理文件表废数据成功。");
                        } else {
                            logger.error("清理文件表数据失败：sql" + delSql);
                        }
                    } else {
                        logger.info(filePathName + "文件在存储路径中存在");
                    }
                }
                logger.info("流水号(field01)为" + field01 + "不是空档案，开始从业务系统中间表更新字段信息！");
                DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");
                Map ajMap = tranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                for (String key : dataMap.keySet()) {
                    if (ajMap.containsKey(key)) {
                        String value = dataMap.get(key);
                        dbField.addUpdateField(new DbField(key, value));
                    }
                }
                dbField.addWhereField(new DbField("AJ_CODE", ajCode));

                if (tranMgr.ExecuteUpdateOnlyoneSQL(dbField.getUpdateSql())) {
                    logger.info("从业务系统中间表更新字段信息成功！sql：" + dbField.getUpdateSql());
                    dataMap.put("AJ_CODE", ajCode);
                    return true;
                } else {
                    logger.error("从业务系统中间表更新字段信息失败！sql：" + dbField.getUpdateSql());
                }

            } else {
                logger.info("流水号(field01)为" + field01 + "是空档案，删除！");
                docClient client = new docClient();
                String ip = docServerConfig.getConfigString("svrAddr");
                int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
                boolean connectServer = client.connectServer(ip, port, "libo", "888888");
                if (connectServer) {
                    deleteAjxx(client, ajCode);
                }
                client.disConnectServer();
            }
        }
        tranMgr.beginTran(String.valueOf(tranMgr));
        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
        syncFlag = createUtil.createDocument(businessCode, dataMap, null);

        if (syncFlag) {
            logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
            dataMap.put("AJ_CODE", createUtil.getAjCode());
            tranMgr.commitTran();
        } else {
            tranMgr.rollbackTran();
            logger.info("流水号(field01)为" + field01 + "的档案创建失败了------！message:" + createUtil.getMessage());
        }


        return syncFlag;
    }

    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, Object jnxxNo, Object fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, (String) jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, (String) fileName);
        return fileNamePath;
    }

    /**
     * 删除指定案卷下案卷目录文件数据及存储文件
     *
     * @param client
     * @param ajCode
     */
    public static void deleteAjxx(docClient client, String ajCode) {
        boolean deleteMultDocument = client.deleteMultDocument(ajCode);
        logger.info("删除空档案:" + deleteMultDocument);
    }

}
