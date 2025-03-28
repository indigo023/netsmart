package etl;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicDbResultUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.Map;

/**
 * 数据同步（自动创建案卷，转移数据到本地文档服务器）
 */
public class DataArchivingEtl implements EtlCustomRunInterface {
    private String jnxxNoTemp = "";
    private final Logger logger = Logger.getLogger(DataArchivingEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {

        String desc = etlField.etlRunDesc;
        Map map = BasicStringUtil.getParseMapString(desc);
        String query = (String) map.get("query");
        System.out.println("查询条件：" + query);
        //如果dataSynchronism返回true就为1，否则就是0
        return dataSynchronism(query) ? 1 : 0;
    }


    /**
     * 获取中心数据库数据
     * 查询ARC_DZDA_INFO表中YWGDZT=01，YWXGSJ=当天日期的所有信息，进行创建档案和创建目录
     *
     * @return 返回是否执行成功
     */
    public boolean dataSynchronism(String query) {
        logger.info("进入dataSynchronism方法,进行数据迁移！");
        Map infoTbMap = null;
        boolean syncInfoTbFlag = false;

        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDBTranMgr = new cnfDBExecuteTranMgr("ywxt");
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDBTranMgr, "etl.DataArchivingEtl");

        //查询中心数据库信息，YWGDZT=01（01新增未归档） FIELD25为纸质条码号

        String selectAllSql =
                "SELECT " +
                        "FILEID, USERID, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25" +
                        " FROM " +
                        "ARC_DZDA_INFO " +
                        "WHERE YWGDZT IN(01,10) " + query + " order by FILEID";

        if (BasicStringUtil.isNullString(query)) {
            selectAllSql =
                    "SELECT " +
                            "FILEID, USERID, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25" +
                            " FROM " +
                            "ARC_DZDA_INFO " +
                            "WHERE YWGDZT IN(01,10)  order by FILEID";
        }

        if (dbFileUtil.loadDbData(selectAllSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                //重新更正本次循环的标识
                syncInfoTbFlag = false;
                logger.info("开始迁移。。。。。。。。。。");

                //将数据存入到map中
                infoTbMap = dbFileUtil.next();

                //新增的数据是需要创建案卷和目录以及上传文件，创建案卷和卷内信息
                //FLAG=01，YWGDZ=01，表示新增未归档,未修改
                if ("01".equals(infoTbMap.get("FLAG")) && "01".equals(infoTbMap.get("YWGDZT"))) {
                    //创建档案
                    if (syncAjxxData(tranMgr, cnfDBTranMgr, infoTbMap)) {
                        //新增目录文件
                        if (uploadAjxxFiles(tranMgr, cnfDBTranMgr, infoTbMap)) {
                            syncInfoTbFlag = true;
                            logger.info("归档新增文件上传成功！");
                        } else {
                            logger.info("归档新增文件上传失败！");
                        }
                    }
                }

                //YWGDZ=10表示已归档,但业务系统修改了数据
                if ("10".equals(infoTbMap.get("YWGDZT"))) {
                    //归档前的修改，需要创建案卷和目录
                    if ("01".equals(infoTbMap.get("FLAG"))) {
                        //迁移数据
                        if (syncAjxxData(tranMgr, cnfDBTranMgr, infoTbMap)) {
                            //补录目录文件
                            if (uploadAjxxFiles(tranMgr, cnfDBTranMgr, infoTbMap)) {
                                syncInfoTbFlag = true;
                                logger.info("未归档补录文件成功 ！");
                            } else {
                                logger.info("未归档补录文件失败！");
                            }
                        }
                    }

                    //归档后的修改，不需要创建案卷和目录，直接上传文件
                    if ("11".equals(infoTbMap.get("FLAG"))) {
                        //补录目录信息
                        if (uploadAjxxFiles(tranMgr, cnfDBTranMgr, infoTbMap)) {
                            syncInfoTbFlag = true;
                            logger.info("归档后补录文件成功 ！");
                        } else {
                            logger.info("归档后补录文件失败！");
                        }
                    }
                }

                if (syncInfoTbFlag) {
                    //记录本次操作到中心数据库，将本条数据修改为11已归档
                    String updateInfoTb = "UPDATE ARC_DZDA_INFO SET FLAG=11,YWGDZT=30,DAXGSJ=SYSDATE WHERE FILEID=" + infoTbMap.get("FILEID") + " AND YWGDZT IN(01,10)";
                    int updateInfoTbStu = cnfDBTranMgr.ExecuteUpdateSQL(updateInfoTb);
                    System.out.println("完成本次迁移，updateInfoTb修改了" + updateInfoTbStu + "条数据！");
                    if (updateInfoTbStu >= 1) {
                        logger.info("更新中心数据库状态成功，SQL=" + updateInfoTb + "\n本次迁移成功！");
                    }
                }
            }
        } else {
            syncInfoTbFlag = true;
            logger.info("未扫描到需要归档的数据，可能已全部同步完成！");
        }
        return syncInfoTbFlag;
    }


    /**
     * 数据迁移将业务数据库中的数据迁移到档案系统数据库
     *
     * @param tranMgr      档案系统数据库
     * @param cnfDBTranMgr
     * @param infoTbMap    业务数据库的数据
     * @return 返回是否成功创建档案
     */
    public boolean syncAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBTranMgr, Map infoTbMap) {
        boolean dataFlag = false;
        boolean syncDataStu = false;

        //获取AJ_TYPE
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + infoTbMap.get("BUSINESS_CODE") + "')";
        //获取AJ_TYPE
        String ajType = tranMgr.getFirstSQLFieldValue(getAjTypeSql);

        //上传到map中
        infoTbMap.put("AJ_TYPE", ajType);
        //纸质档案条码号
        infoTbMap.put("BAR_CODE", infoTbMap.get("FIELD25"));


        //查询案卷中是否存在了这样一条数据（AJ_CODE）
        String isExsitSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX " +
                "WHERE FIELD01='{:FIELD01}' " +
                "AND AJ_NAME='{:AJ_NAME}'";

        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);

        logger.info("\n*******ajType:" + ajType + "\najName:" + infoTbMap.get("AJ_NAME") + "\najDate:" + infoTbMap.get("AJ_DATE") + "*********");

        //满足以下条件
        if (BasicStringUtil.isNotNullString((String) infoTbMap.get("AJ_TYPE"))) {
            if (BasicStringUtil.isNotNullString((String) infoTbMap.get("AJ_BRANCH"))) {
                if (BasicStringUtil.isNotNullString((String) infoTbMap.get("AJ_DATE"))) {
                    if (BasicStringUtil.isNotNullString((String) infoTbMap.get("AJ_NAME"))) {
                        dataFlag = true;
                    }
                }
            }
        }
        //如果数据符合要求
        if (dataFlag) {
            if (createUtil.createDocument((String) infoTbMap.get("BUSINESS_CODE"), infoTbMap, null)) {
                System.out.println("流水号FIELD01：" + infoTbMap.get("FIELD01") + "*******创建成功!");

                infoTbMap.put("AJ_CODE", createUtil.getAjCode());
                //修改迁移数据的标识符
                String updateAjxxStatus = "UPDATE LOAN_MAIN_AJXX SET GD_FLAG=1 WHERE AJ_CODE=" + infoTbMap.get("AJ_CODE");

                boolean updateStatus = tranMgr.ExecuteUpdateOnlyoneSQL(updateAjxxStatus);

                String msg = updateStatus ? "修改档案系统的迁移数据标识GD_FLAG状态-成功!" : "错误：修改档案系统的迁移数据标识GD_FLAG状态-失败!";
                //备份错误信息到AJQYERROR表中
                if (!updateStatus) {
                    backupAjxxOpLog(tranMgr, cnfDBTranMgr, (String) infoTbMap.get("FILEID"), "迁移后的AJ_CODE：" + infoTbMap.get("AJ_CODE"), msg);
                }
                addJnxx(tranMgr, cnfDBTranMgr, infoTbMap);
                syncDataStu = true;
            } else {
                String msg = "错误：流水号FIELD01：" + infoTbMap.get("FIELD01") + "---创建案卷失败!";
                backupAjxxOpLog(tranMgr, cnfDBTranMgr, (String) infoTbMap.get("FILEID"), "报错信息：" + createUtil.getMessage(), msg);
            }


        } else {

            String msg = "请检查不能为空的数据：AJ_BRANCH=" + infoTbMap.get("AJ_BRANCH") + ",AJ_DATE=" + infoTbMap.get("AJ_DATE") + ",AJ_NAME=" + infoTbMap.get("AJ_NAME");
            String context = "检查info表数据:BUSINESS_CODE:" + infoTbMap.get("BUSINESS_CODE") + ",AJ_BRANCH=" + infoTbMap.get("AJ_BRANCH") + ",AJ_DATE=" + infoTbMap.get("AJ_DATE") + ",AJ_NAME=" + infoTbMap.get("J_NAME");
            backupAjxxOpLog(tranMgr, cnfDBTranMgr, (String) infoTbMap.get("FILEID"), context, msg);
        }
        return syncDataStu;
    }

    /**
     * 如果ARC_DZDA_INFO_FILES中的目录标题的和创建表的目录标题进行匹配，如果有不匹配的直接生成新的目录
     *
     * @param tranMgr      数据库连接
     * @param cnfDBTranMgr
     * @param infoTbMap    ARC_DZDA_INFO
     */
    public void addJnxx(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBTranMgr, Map infoTbMap) {
        logger.info("将ARC_DZDA_INFO_FILES表中存在,而NAME表中不存在的目录标题，增加到表中");

        String msg = "";
        String jnxxNo = "";
        String insertJnxxSql = "";
        String sLoanMainAjxxname = "";

        //获取创建卷内目录需要的信息
        String getAjxx = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE JNXX_DATE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}'";
        Map ajxxContentMap = tranMgr.getSelectSQLFieldMap(BasicParamString.getParseString(getAjxx, infoTbMap));

        //获取表不存在ARC_DZDA_INFO_FILES表的目录标题
        String jnxxCompare = "SELECT replace(JNXX_TITLE,' ') JNXX_TITLE FROM ARC_DZDA_INFO_FILES WHERE FILEID={:FILEID} MINUS SELECT JNXX_TITLE FROM  WHERE AJ_CODE='{:AJ_CODE}'";
        String jnxxCompareSql = BasicParamString.getParseString(jnxxCompare, infoTbMap, ajxxContentMap);
        Map addJnxxTitle = tranMgr.ExecuteSelectSQL(jnxxCompareSql, 0, -1);

        //获取目录编号
        String getJnxxNo = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND NAME='{:JNXX_TITLE}'";
        String itemOrder = tranMgr.getFirstSQLFieldValue("SELECT (COUNT(*)+1) FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajxxContentMap.get("AJ_TYPE") + "' ");

        if (!ajxxContentMap.isEmpty() & !addJnxxTitle.isEmpty()) {
            BasicDbResultUtil resultUtil = new BasicDbResultUtil(addJnxxTitle);
            while (resultUtil.hasNext()) {
                Map jnxxTitleMap = resultUtil.next();
                logger.info("需要增加的目录标题：" + jnxxTitleMap.get("JNXX_TITLE"));

                jnxxNo = tranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(getJnxxNo, ajxxContentMap, jnxxTitleMap));
                if (BasicStringUtil.isNotNullString(jnxxNo)) {
                    insertJnxxSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','" + itemOrder + "','" + jnxxTitleMap.get("JNXX_TITLE") + "','" + jnxxNo + "')";
                } else {
                    sLoanMainAjxxname = tranMgr.getSequence("s_loan_main_ajxxname");
                    insertJnxxSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','" + itemOrder + "','" + jnxxTitleMap.get("JNXX_TITLE") + "','" + sLoanMainAjxxname + "')";
                }

                if (tranMgr.ExecuteUpdateSQL(BasicParamString.getParseString(insertJnxxSql, ajxxContentMap)) > 0) {
                    System.out.println("成功增加");
                    msg = "提示:" + "成功增加:" + jnxxTitleMap.get("JNXX_TITLE") + "--到表中，但LOAN_MAIN_AJXXNAME未增加，请根据需求确定是否处理！";
                    backupAjxxOpLog(tranMgr, cnfDBTranMgr, (String) infoTbMap.get("FILEID"), "JNXX_TITLE:" + jnxxTitleMap.get("JNXX_TITLE"), msg);
                }
            }
        }
    }

    /**
     * 对目录里面得图片进行下载然后上传到档案系统
     * 1.获取业务数据库中的文件信息
     *
     * @param tranMgr    档案系统数据库连接工具
     * @param cnfTranMgr 业务系统连接工具
     * @param infoTbMap  业务系统的数据
     * @return 是否成功上传
     */
    public boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map infoTbMap) {
        boolean syncFileTbFlag = true;
        //根据FILEID查询目录信息数据属于谁，FILE_FLAG=01表示新增
        String selectSql =
                "SELECT " +
                        "FILEID, ITEM_ORDER, JNXX_TITLE, PAGE_NO, FILE_NAME, FILE_PATH, FILE_FLAG, YWXGSJ, DAGDSJ " +
                        "FROM " +
                        "ARC_DZDA_INFO_FILES " +
                        "WHERE " +
                        "FILEID={:FILEID} AND FILE_FLAG IN(01,20,30) ORDER BY ITEM_ORDER";

        String parseString = BasicParamString.getParseString(selectSql, infoTbMap);

        //查询上面的语句，结果以一条数据为一个子map值得形式返回
        Map<String, Map<String, String>> filesTbMap = cnfTranMgr.ExecuteSelectAllSQL(parseString);

        //获取业务类型
        Map<String, String> fileTbMap = null;

        if (filesTbMap.size() > 1) {
            //循环每一条
            System.out.println("files表数据-进入-循环阶段");
            for (int i = 1; i < filesTbMap.size(); i++) {
                fileTbMap = filesTbMap.get(String.valueOf(i));
                //文件上传
                if (!downloadingTheFile(tranMgr, cnfTranMgr, infoTbMap, fileTbMap)) {
                    syncFileTbFlag = false;
                }
            }
        } else {
            String msg = "警告：ARC_DZDA_INFO_FILES表中没有查询到FILEID=" + infoTbMap.get("FILEID") + "对应的文件信息，请检查业务数据库info表和File表确定数据的准确性，案卷创建成功—文件的迁移业务已跳过！";
            backupAjxxOpLog(tranMgr, cnfTranMgr, (String) infoTbMap.get("FILEID"), "FILEID:" + infoTbMap.get("FILEID"), msg);
        }
        System.out.println("files表数据-结束-循环");
        return syncFileTbFlag;
    }

    /**
     * 根据路径去下载图片然后上传图片到档案系统
     * 2.根据文件信息下载图片
     *
     * @param tranMgr   档案系统数据库连接工具
     * @param infoTbMap 业务数据库的map
     * @param fileTbMap 要上传的文件信息的map
     * @return 是否成功上传
     */
    public boolean downloadingTheFile(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map infoTbMap, Map fileTbMap) {

        int pageNo = 1;
        String jnxxNo = "";
        String ajCode = (String) infoTbMap.get("AJ_CODE");
        String ajType = (String) infoTbMap.get("AJ_TYPE");
        boolean appendFlag = false;

        if (BasicStringUtil.isNullString(ajCode)) {
            String getAjCode = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}'";
            getAjCode = BasicParamString.getParseString(getAjCode, infoTbMap);
            ajCode = tranMgr.getFirstSQLFieldValue(getAjCode);
        }

        //判断档案是否存在，通过以下方法可以确定AJ_CODE和JNXX_NO
        if (BasicStringUtil.isNotNullString(ajCode)) {
            //判断业务类型是否存在
            if (BasicStringUtil.isNullString(ajType)) {
                //获取AJ_TYPE
                String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + infoTbMap.get("BUSINESS_CODE") + "')";
                ajType = tranMgr.getFirstSQLFieldValue(getAjTypeSql);
            }

            //获取目录id  jnxxno
            String getJnxxNo = "SELECT JNXX_NO FROM  WHERE AJ_CODE='" + ajCode + "' AND AJ_TYPE='" + ajType + "' AND JNXX_TITLE='" + (String) fileTbMap.get("JNXX_TITLE") + "'";
            jnxxNo = tranMgr.getFirstSQLFieldValue(getJnxxNo);
            //判断目录编号是否存在

            if (BasicStringUtil.isNullString(jnxxNo)) {
                getJnxxNo = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND NAME='" + (String) fileTbMap.get("JNXX_TITLE") + "'";
                jnxxNo = tranMgr.getFirstSQLFieldValue(getJnxxNo);
                if (BasicStringUtil.isNullString(jnxxNo)) {
                    String msg = "错误:目录=" + fileTbMap.get("JNXX_TITLE") + ",获取JNXX_NO卷内信息编号失败，请检查案卷目录信息是否配置或是否配置正确！！";
                    backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) infoTbMap.get("FILEID"), "目录标题：" + fileTbMap.get("JNXX_TITLE"), msg);
                }
            }
        }

        System.out.println("ajCode:" + ajCode + ", " + "jnxxNo:" + jnxxNo);
        //判断案卷目录是否存在
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
            logger.info("获取JNXX_NO成功，JNXX_NO=" + jnxxNo);
            //处理pegeNo不存在info表中没有赋值，和file表中PageNo不符业务系统的问题
            if (jnxxNoTemp.equals(jnxxNo)) {
                pageNo += 1;
            } else {  //从新赋值标识变量
                jnxxNoTemp = jnxxNo;
                pageNo = 1;
            }
            //fileTbMap新建PAGE_NO_NEW存储新的pageNo
            fileTbMap.put("PAGE_NO_NEW", pageNo);
            System.out.println("案卷：" + ajCode + ",目录：" + jnxxNo + ",文件编号：" + fileTbMap.get("PAGE_NO_NEW") + ",文件路径: " + fileTbMap.get("FILE_PATH") + ",开始上传");
            appendFlag = connectionDocSystem(tranMgr, cnfDBExTranMgr, fileTbMap, ajCode, jnxxNo, (String) fileTbMap.get("FILE_FLAG"));
        }
        return appendFlag;
    }


    /**
     * 上传文件到文档服务器
     * 3.上传图片到文档服务器中
     *
     * @param tranMgr   档案系统数据库连接工具
     * @param fileTbMap 单条文件的文件信息map
     * @param ajCode    档案系统的AJ_CODE
     * @param jnxxNo    档案系统的JNXXNO
     * @param flag      处理标识（20-修改，01-新增）
     * @return 是否上传成功
     */
    public boolean connectionDocSystem(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map fileTbMap, String ajCode, String jnxxNo, String flag) {

        String message = null;
        boolean appendFlag = false;
        boolean docClientStatus = false;
        docClient client = new docClient();
        File localFile = new File((String) fileTbMap.get("FILE_PATH"));
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        //删除LOAN_MAIN_FILE中的文件信息Sql
        String delFileData = "DELETE LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND PAGE_NO=" + fileTbMap.get("PAGE_NO");
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");

        //建立连接
        if (connectServer) {
            logger.info("连接文档服务器成功！");
            logger.info("localPath:" + fileTbMap.get("FILE_PATH"));
            if (localFile.exists()) {
                if (client.setLocalDirectory((String) fileTbMap.get("FILE_PATH"))) {
                    if (localFile.length() > 0) {
                        //传入aj_code和jnxxNo这两个参数，这个方法会自动找到目录文件需要存储到文档服务器的位置
                        if (client.openDocument(ajCode, jnxxNo, 1)) {
                            logger.info("docClientStatus = true");
                            docClientStatus = true;
                        } else {
                            message = "打开案卷失败！" + client.getMessage();
                            logger.info(message);
                            backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "docClient日志：" + client.getMessage(), message);
                        }
                    } else {
                        message = "本地文件错误,请检查文件格式！！！！！";
                        logger.info(message);
                        backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "目录标题：" + fileTbMap.get("JNXX_TITLE") + ",文件路径：" + fileTbMap.get("FILE_PATH"), message);
                    }
                } else {
                    message = "目录：" + fileTbMap.get("JNXX_TITLE") + "-上传失败，设置本地目录失败！";
                    logger.info(message);
                    backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "目录标题：" + fileTbMap.get("JNXX_TITLE") + ",文件路径：" + fileTbMap.get("FILE_PATH"), message);
                }
            } else {
                message = "本地文件不存在，请检查需要上传的目录文件是否存在，或地址是否正确！！！！！";
                logger.info(message);
                backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "目录标题：" + fileTbMap.get("JNXX_TITLE") + ",文件路径：" + fileTbMap.get("FILE_PATH"), message);
            }
        } else {
            message = "文档服务器连接失败！";
            logger.info(message);
            backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "docClient日志：" + client.getMessage(), message);
        }

        //成功建立连接
        if (docClientStatus) {
            //修改文件
            if ("20".equals(flag)) {
                logger.info("FILE_FLAG=20执行修改目录信息操作！");
                if (client.deleteFile((Integer) fileTbMap.get("PAGE_NO_NEW"))) {
                    tranMgr.ExecuteUpdateOnlyoneSQL(delFileData);
                    appendFlag = client.appendFile((String) fileTbMap.get("FILE_PATH"));
                    //上传操作日志
                    fileTbMap.put("SM", "档案系统同步修改的图片文件");
                    backupLog(tranMgr, cnfDBExTranMgr, fileTbMap);
                } else {
                    message = "错误：删除文档服务器中被修改的图片文件失败，" + client.getMessage();
                    String context = "docClient日志：" + client.getMessage() + ",检查档案系统LOAN_MAIN_FILE表,文件：PAGE_NO=" + fileTbMap.get("PAGE_NO_NEW") + ",JNXX_NO=" + jnxxNo;
                    backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), context, message);
                }
            }
            //新增
            if ("01".equals(flag) || "30".equals(flag)) {
                appendFlag = client.appendFile((String) fileTbMap.get("FILE_PATH"));
                //上传日志
                String SM = "01".equals(flag) ? "档案系统同步新增的图片文件" : "档案系统同步补录的图片文件";
                fileTbMap.put("SM", SM);
                backupLog(tranMgr, cnfDBExTranMgr, fileTbMap);
            }
        }
        //回写文件表中文件在档案系统的文件路径
        if (appendFlag) {
            changeFilesTbPath(tranMgr, cnfDBExTranMgr, fileTbMap, ajCode, jnxxNo);
        }
        client.closeDocument();
        client.disConnectServer();
        return appendFlag;
    }

    /**
     * 回写文件表中文件在档案系统的文件路径
     *
     * @param tranMgr        数据连接池
     * @param cnfDBExTranMgr
     * @param fileTbMap      文件信息Map
     * @param ajCode         案卷编号
     * @param jnxxNo         目录编号
     */
    public void changeFilesTbPath(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map fileTbMap, String ajCode, String jnxxNo) {
        //回写档案系统存放文件的绝对路径到中间表
        String JnxxSql = "SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND  PAGE_NO=" + fileTbMap.get("PAGE_NO_NEW") + " AND JNXX_NO=" + jnxxNo;

        //获得上传后的路径
        String fileName = tranMgr.getFirstSQLFieldValue(JnxxSql);

        docJnxxPathOperator docjnxxpath = new docJnxxPathOperator(tranMgr);
        String ajxxFilePath = docjnxxpath.getAjxxJnxxPath(ajCode, jnxxNo);
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxFilePath, fileName);//图片路径

        //更新中间表ARC_DZDA_INFO_FILES的数据标识
        String updateFilesTb = "UPDATE ARC_DZDA_INFO_FILES SET FILE_FLAG=40, FILE_PATH_DZDA='" + fileNamePath + "',DAGDSJ=SYSDATE  " +
                " WHERE FILEID={:FILEID}" +
                " AND ITEM_ORDER={:ITEM_ORDER}" +
                " AND PAGE_NO={:PAGE_NO}" +
                " AND FILE_PATH='{:FILE_PATH}'";
        String parseString = BasicParamString.getParseString(updateFilesTb, fileTbMap);
        int updateFilesTbStu = cnfDBExTranMgr.ExecuteUpdateSQL(parseString);

        if (updateFilesTbStu >= 1) {
            logger.info("更新ARC_DZDA_INFO_FILES状态成功，SQL=" + parseString);
        } else {
            String msg = "更新ARC_DZDA_INFO_FILES状态失败-未修改;";
            backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), parseString, msg);
        }
    }

    /**
     * 备份操作日志
     *
     * @param tranMgr        档案系统数据库连接工具
     * @param cnfDBExTranMgr
     * @param operationLog   日志内容map
     */
    private void backupLog(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map operationLog) {
        String selectSql = "SELECT FILEID FROM ARC_DZDA_INFO_LOGS WHERE FILEID='" + operationLog.get("FILEID") + "'";
        String logSql = "INSERT INTO ARC_DZDA_INFO_LOGS (FILEID, PAGE_NO, FILE_NAME, SM, JLSJ) " +
                "VALUES ({:FILEID}, " + operationLog.get("PAGE_NO_NEW") + ", '{:FILE_NAME}', '{:SM}', sysdate)";

        String updateLogSql = " UPDATE ARC_DZDA_INFO_LOGS" +
                " SET FILEID = '{:FILEID}'," +
                " PAGE_NO = '" + operationLog.get("PAGE_NO_NEW") + "'," +
                " FILE_NAME = '{:FILE_NAME}'," +
                " SM = '{:SM}'," +
                " JLSJ = SYSDATE" +
                " WHERE FILEID = '{:FILEID}'" +
                " AND PAGE_NO = '" + operationLog.get("PAGE_NO_NEW") + "'";
        logSql = BasicParamString.getParseString(logSql, operationLog);
        updateLogSql = BasicParamString.getParseString(updateLogSql, operationLog);
        if (cnfDBExTranMgr.isExistsData(selectSql)) {
            if (!cnfDBExTranMgr.ExecuteUpdateOnlyoneSQL(updateLogSql)) {
                logger.info("日志更新失败！" + updateLogSql);
            }
        } else {
            if (!cnfDBExTranMgr.ExecuteUpdateOnlyoneSQL(logSql)) {
                logger.info("日志插入失败！" + logSql);
            }
        }

    }

    /**
     * 备份案卷迁移过程中出现的报错日志
     *
     * @param tranMgr      档案系统数据库连接工具
     * @param cnfDBTranMgr
     * @param fileid       目标日志
     * @param concern      涉及内容
     * @param msg          日志内容
     */
    private void backupAjxxOpLog(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBTranMgr, String fileid, String concern, String msg) {
        //获取当前日期
        String backUpErrorSql = "INSERT INTO AJQYERROR(FILEID,CONCERN,ERROR_TIME,CAUSE) VALUES('" + fileid + "','" + concern + "',sysdate,'" + msg + "')";
        String backUpdateErrorSql = "UPDATE AJQYERROR SET CONCERN ='" + concern + "',ERROR_TIME = SYSDATE,CAUSE = '" + msg + "' WHERE FILEID ='" + fileid + "'";

        String selectSql = "SELECT FILEID FROM AJQYERROR WHERE FILEID='" + fileid + "'";
        if (tranMgr.isExistsData(selectSql)) {
            if (tranMgr.ExecuteUpdateOnlyoneSQL(backUpdateErrorSql)) {
                logger.info("流水号:" + fileid + "日志存在,进行更新:" + msg + "****已更新备份本次信息");
            } else {
                logger.info(this.getClass().getName() + "日志备份失败！" + backUpdateErrorSql);
            }
        } else {
            if (tranMgr.ExecuteUpdateOnlyoneSQL(backUpErrorSql)) {
                logger.info("流水号:" + fileid + "," + msg + "****已备份本次信息至AJQYERROR");
            } else {
                logger.info(this.getClass().getName() + "日志备份失败！" + backUpErrorSql);
            }
        }

    }

}
