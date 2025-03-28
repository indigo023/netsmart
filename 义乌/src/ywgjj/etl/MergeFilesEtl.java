package ywgjj.etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class MergeFilesEtl implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(MergeFilesEtl.class.getName());

    public static String getRootPath() {
        String classpath = MergeFilesEtl.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    /**
     * 不设置需上传文件工作路径，直接读取文件完整路径上传
     *
     * @param client 文档服务
     * @param ajCode 案卷编号
     * @param jnxxNo 目录编号
     * @param mode   读写模式
     * @return 是否上传成功
     */
    public static boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, String fileName, int mode) {
        boolean flag = false;

        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(fileName)) {
                System.out.println("文件上传成功！");
                flag = true;
            } else {
                logger.error("文件上传失败！" + client.getMessage());//client.getMessage() 获取失败原因
            }

            client.closeDocument();//关闭案卷
        } else {
            logger.error("打开案卷失败！" + client.getMessage());
        }

        return flag;
    }

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("etl -------------------beigin-----------------");
        Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);

        System.out.println("~~~~~~~~~~~~~~~~~~~传参为:" + descMap);
        String date = (String) descMap.get("date");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr yunTran = new cnfDBExecuteTranMgr("dzda_yun");
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbTran, CopyFileEtl.class.getName());

        Map map = new HashMap();
        String field01;
        String aj_type;
        String sql;

        if (BasicStringUtil.isNotNullString(date)) {
            sql = "select field01,aj_type from loan_main_ajxx where aj_date='" + date + "'";
        } else {
            sql = "select field01,aj_type from loan_main_ajxx where aj_date>=20221212";
        }
        if (dbFileUtil.loadDbData(sql, 1000)) {
            while (dbFileUtil.hasNext()) {
                map = dbFileUtil.next();
                if (map.size() > 0) {
                    field01 = (String) map.get("FIELD01");
                    aj_type = (String) map.get("AJ_TYPE");
                    if (tongbushuju(dbTran, yunTran, field01, aj_type)) {
                        System.out.println("流水号为"+field01+"档案同步成功!");
                    }
                }
            }
        }


        return 0;
    }

    private boolean createJnxx(Map ajMap, cnfDBExecuteTranMgr yunTran, String JNXX_TITLE, String JNXX_NO, String ITEM_ORDER, String NEW_AJ_CODE) {
        boolean retFlag = false;

        Map jnxxMap = new HashMap();
        jnxxMap.put("JNXX_DATE", ajMap.get("AJ_DATE"));
        jnxxMap.put("JNXX_TITLE", JNXX_TITLE);
        jnxxMap.put("JNXX_NO", JNXX_NO);
        jnxxMap.put("ITEM_ORDER", ITEM_ORDER);

        String insertSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('"+NEW_AJ_CODE+"'," +
                "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
        insertSql = BasicParamString.getParseString(insertSql, ajMap, jnxxMap);
        if (yunTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            retFlag = true;
        } else {
            logger.error("创建目录失败了，insertSql :" + insertSql);
        }


        return retFlag;
    }

    private boolean tongbushuju(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr yunTran, String field01, String aj_type) {
        if (yunTran.isNotExistsData("select aj_code from loan_main_ajxx where field01='" + field01 + "' and aj_type='" + aj_type + "'")) {

            Map ajMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where field01='" + field01 + "' and aj_type='" + aj_type + "'");
//            String insertajxxSql = "insert into loan_main_ajxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}'," +
//                    "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
//            String insertjnxxSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}'," +
//                    "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
//            insertajxxSql = BasicParamString.getParseString(insertajxxSql, ajMap);
            String AJ_YEAR = (String) ajMap.get("AJ_YEAR");
            String AJ_TYPE = (String) ajMap.get("AJ_TYPE");
            String AJ_CODE = (String) ajMap.get("AJ_CODE");
            String NEW_AJ_CODE;

            //生成云服务器数据库上新的ajcode
            synchronized (AJ_YEAR + AJ_TYPE) {
                String ajNo = databaseIDMgr.getFieldNextValue(yunTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", AJ_YEAR + "-000-" + AJ_TYPE);
                ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");
                ajMap.put("NEW_AJ_NO", ajNo);
                NEW_AJ_CODE = AJ_YEAR + "000" + AJ_TYPE + ajNo;
            }


            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
            dbField.addInsertField(new DbField("AJ_CODE", NEW_AJ_CODE));
            dbField.addInsertField(new DbField("AJ_NAME", (String) ajMap.get("AJ_NAME")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_DATE", (String) ajMap.get("AJ_DATE")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) ajMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("AJ_NO", (String) ajMap.get("NEW_AJ_NO")));
            dbField.addInsertField(new DbField("AJ_SAVETIME", (String) ajMap.get("AJ_SAVETIME")));
            dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) ajMap.get("AJ_SCANBRANCH")));
            dbField.addInsertField(new DbField("AJ_SCANMAN", (String) ajMap.get("AJ_SCANMAN")));
            dbField.addInsertField(new DbField("AJ_SCANDATE", (String) ajMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("FLAG", (String) ajMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("FIELD01", (String) ajMap.get("FIELD01")));
            dbField.addInsertField(new DbField("FIELD02", (String) ajMap.get("FIELD02")));
            dbField.addInsertField(new DbField("FIELD03", (String) ajMap.get("FIELD03")));
            dbField.addInsertField(new DbField("FIELD04", (String) ajMap.get("FIELD04")));
            dbField.addInsertField(new DbField("FIELD05", (String) ajMap.get("FIELD05")));
            dbField.addInsertField(new DbField("FIELD06", (String) ajMap.get("FIELD06")));
            dbField.addInsertField(new DbField("FIELD07", (String) ajMap.get("FIELD07")));
            dbField.addInsertField(new DbField("FIELD08", (String) ajMap.get("FIELD08")));
            dbField.addInsertField(new DbField("FIELD09", (String) ajMap.get("FIELD09")));
            dbField.addInsertField(new DbField("FIELD10", (String) ajMap.get("FIELD10")));


            if (yunTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                logger.info("添加案卷数据成功！aj_code:" + NEW_AJ_CODE);
                Map jnxxAllMap = dbTran.ExecuteSelectAllSQL("select * from  where aj_code='" + AJ_CODE + "'");
                Map jnxxOneMap = null;
                docClient client = getDocClient();
                if (jnxxAllMap.size() > 1) {
                    for (int i = 1; i < jnxxAllMap.size(); i++) {
                        jnxxOneMap = (Map) jnxxAllMap.get(String.valueOf(i));
                        String JNXX_TITLE = String.valueOf(jnxxOneMap.get("JNXX_TITLE"));// 目录名称
                        String JNXX_NO = String.valueOf(jnxxOneMap.get("JNXX_NO"));// 目录编号
                        String ITEM_ORDER = String.valueOf(jnxxOneMap.get("ITEM_ORDER"));// 目录序号

                        if (createJnxx(ajMap, yunTran, JNXX_TITLE, JNXX_NO, ITEM_ORDER,NEW_AJ_CODE)) {
                            System.out.println("目录创建成功");
                            Map fileAllMap = dbTran.ExecuteSelectAllSQL("select * from loan_main_file where aj_code='" + AJ_CODE + "' and jnxx_no='" + JNXX_NO + "'");
                            Map fileOneMap = null;
                            if (fileAllMap.size() > 1) {
                                for (int j = 1; j < fileAllMap.size(); j++) {
                                    fileOneMap = (Map) fileAllMap.get(String.valueOf(j));
                                    String filePathName = getAjxxJnxxPath(dbTran, AJ_CODE, JNXX_NO, (String) fileOneMap.get("FILE_NAME"));
                                    if (client != null) {
                                        if (appendFileNoDir(client, NEW_AJ_CODE, JNXX_NO, filePathName, 1)) {
                                            System.out.println("档案编号:" + NEW_AJ_CODE + ",目录编号:" + JNXX_NO + "第" + j + "张图片上传成功!");
                                        }
                                    } else {
                                        logger.error("文档服务连接失败！" + client.getMessage());
                                    }
                                }
                            }
                        }
                    }
                }
                client.disConnectServer();
            } else {
                logger.error("添加案卷数据失败！" + dbField.getInsertSql());
            }
        } else {
            System.out.println("该笔流水号档案在云系统已存在,开始从老系统同步至云系统......");
            Map ajMapYun = yunTran.getSelectSQLFieldMap("select * from loan_main_ajxx where field01='" + field01 + "' and aj_type='" + aj_type + "'");
            Map ajMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where field01='" + field01 + "' and aj_type='" + aj_type + "'");

            String AJ_CODEyun = (String) ajMapYun.get("AJ_CODE");
            String AJ_CODE = (String) ajMap.get("AJ_CODE");

//            Map jnxxAllMapYun = yunTran.ExecuteSelectAllSQL("select * from  where aj_code='" + AJ_CODEyun + "'");
//            Map jnxxOneMapYun = null;
            Map jnxxAllMap = dbTran.ExecuteSelectAllSQL("select * from  where aj_code='" + AJ_CODE + "'");
            Map jnxxOneMap = null;
            String JNXX_TITLE;
            String JNXX_NO;
            String ITEM_ORDER;
            docClient client = getDocClient();
            if (jnxxAllMap.size() > 1) {
                for (int i = 1; i < jnxxAllMap.size(); i++) {
                    jnxxOneMap = (Map) jnxxAllMap.get(String.valueOf(i));
                     JNXX_TITLE = String.valueOf(jnxxOneMap.get("JNXX_TITLE"));// 目录名称
                     JNXX_NO = String.valueOf(jnxxOneMap.get("JNXX_NO"));// 目录编号
                     ITEM_ORDER = String.valueOf(jnxxOneMap.get("ITEM_ORDER"));// 目录序号

                    if (yunTran.isNotExistsData("select * from  where aj_code='" + AJ_CODEyun + "' and jnxx_no='"+JNXX_NO+"'")){
                        if (createJnxx(ajMap,yunTran, JNXX_TITLE, JNXX_NO, ITEM_ORDER, AJ_CODEyun)) {
                            System.out.println("目录创建成功");
                        }
                    }
                    Map fileAllMap = dbTran.ExecuteSelectAllSQL("select * from loan_main_file where aj_code='" + AJ_CODE + "' and jnxx_no='" + JNXX_NO + "'");
                    Map fileOneMap = null;
                    if (fileAllMap.size() > 1) {
                        for (int j = 1; j < fileAllMap.size(); j++) {
                            fileOneMap = (Map) fileAllMap.get(String.valueOf(j));
                            String filePathName = getAjxxJnxxPath(dbTran, AJ_CODE, JNXX_NO, (String) fileOneMap.get("FILE_NAME"));
                            if (client != null) {
                                if (appendFileNoDir(client, AJ_CODEyun, JNXX_NO, filePathName, 1)) {
                                    System.out.println("流水号:" + field01 + ",目录编号:" + JNXX_NO + "第" + j + "张图片从老系统同步至云系统成功!");
                                }
                            } else {
                                logger.error("文档服务连接失败！" + client.getMessage());
                            }
                        }
                    }logger.error("档案:"+AJ_CODE+"下无扫描文件");
                }
            }
            client.disConnectServer();
        }


        return true;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig_yun.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig_yun.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }

    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }

}
