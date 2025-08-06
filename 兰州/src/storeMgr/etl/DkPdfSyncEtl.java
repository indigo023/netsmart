package storeMgr.etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.etl.util.FtpUtil;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class DkPdfSyncEtl implements EtlCustomRunInterface {
    //    private static final String ajxxTableName = "LOAN_SIGN_RECORD";
    private static final Logger log = Logger.getLogger(DkPdfSyncEtl.class.getName());
    private static final Map<String, String> map = new HashMap<>();
    private static final int port = 21;

    //测试ftp： 地址: 192.168.100.60  用户名: lzwtcs  密码; lzwtcs  端口：21
    //生产ftp： 地址: 192.168.101.63  用户名: lzgjjhf  密码; lzgjjhf  端口：21

    //测试
//    private static final String ip = "192.168.100.60";
//    private static final String username = "lzwtcs";
//    private static final String password = "lzwtcs";

    //生产
    private static final String ip = "192.168.101.63";
    private static final String username = "lzgjjhf";
    private static final String password = "lzgjjhf";


    public static void main(String[] args) {
        docClient client = getDocClient();
        if (client != null) {
            System.out.println(client.insertDocJnxx("20231008248702000021", "111", "cscs"));
            log.info("添加案卷信息成功");

            client.disConnectServer();
        } else {
            log.error("文档服务连接失败");
        }
    }

    static {
        map.put("1", "D5");//借款合同
        map.put("2", "D4");//抵押合同
        map.put("3", "D18");//发送贷款授权委托书
        map.put("4", "D17");//发送贷款确认书
        map.put("5", "D6");//不动产权证/证明
        map.put("6", "D20");//历史贷款征信上报授权书
        map.put("7", "D21");//住房公积金个人住房贷款收款人银行开户情况证明等
        map.put("8", "D2");//申请人身份证件或有效身份证明（父母）
        map.put("9", "D22");//个人存（取）款凭条。购房人提供的向售房人支付购房首付款的银行流水单
        map.put("10", "D14");//申请人户口簿首页、本人页、变更页（父母）
        map.put("11", "D23");//个人征信查询授权书
        map.put("12", "D24");//贷款用途说明
        map.put("13", "D25");//个人住房公积金贷款申请表
        map.put("14", "D26");//贷款还款账户资料
        map.put("15", "D27");//贷款担保资料
        map.put("16", "D15");//婚姻状况证明
        map.put("17", "D8");//其他
        map.put("18", "D28");//房产评估报告

    }


    @Override
    public int etlRun(EtlField etlField) {
        log.info("同步网厅贷款PDF文件开始>>>>>");
        String etlDesc = etlField.getEtlRunDesc();
        // 获取数据库连接
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(DkPdfSyncEtl.class.getName());

        cnfDBExecuteTranMgr cnfDb = new cnfDBExecuteTranMgr("ZJB");
        String ajxxSql = "select ywdjh,\n" +
                "       filename as filename,\n" +
                "       (case\n" +
                "         when a.ywlx = '1' then\n" +
                "          banksignfile\n" +
                "         else\n" +
                "          sealsignfile\n" +
                "       end) as filepath,\n" +
                "       a.ywlx\n" +
                "  from LOAN_SIGN_RECORD a\n" +
                " where wzbs = '0'\n" +
                " group by ywdjh, filename, banksignfile, sealsignfile, ywlx order by YWDJH";

        // 动态分页查询
        BasicLoadDbDynamicFileUtil dbLoadFile = new BasicLoadDbDynamicFileUtil(cnfDb, DkPdfSyncEtl.class.getName());
        boolean flag = false;
        String ajCode = "";
        String ajType = "";
        Map<String, String> mainMap;
        log.info("同步网厅贷款PDF文件开始查询数据>>>>>" + ajxxSql);
        if (dbLoadFile.loadDbData(ajxxSql, 200)) {
            while (dbLoadFile.hasNext()) {
                String msg = "";

                if (etlField.IsStopRunFlag()) {
                    log.info("同步网厅贷款PDF文件——————手动停止!");
                    return 1;
                }
                mainMap = dbLoadFile.next();
                if (mainMap != null && !mainMap.isEmpty()) {
                    String field01 = mainMap.get("YWDJH");
                    log.info("同步网厅贷款PDF文件 : FIELD01=>>>>" + field01);
                    ajCode = dbTranMgr.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01='" + field01 + "'");
                    ajType = dbTranMgr.getFirstSQLFieldValue("select aj_type from loan_main_ajxx where aj_code='" + ajCode + "'");
                    // 添加案卷信息
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        // 添加目录信息
                        String jnxxNo;
                        if ("5".equalsIgnoreCase(mainMap.get("YWLX"))) {
                            jnxxNo = dbTranMgr.getFirstSQLFieldValue("select ID from loan_main_ajxxname where aj_type='" + ajType + "' and YWLX='" + map.get(mainMap.get("YWLX")) + "' AND NAME LIKE '%预告登记%'");
                        } else {
                            jnxxNo = dbTranMgr.getFirstSQLFieldValue("select ID from loan_main_ajxxname where aj_type='" + ajType + "' and YWLX='" + map.get(mainMap.get("YWLX")) + "'");
                        }
                        if (BasicStringUtil.isNotNullString(jnxxNo)) {
                            String title = dbTranMgr.getFirstSQLFieldValue("select NAME from loan_main_ajxxname where ID='" + jnxxNo + "'");
                            docClient client = getDocClient();
                            if (client != null) {
                                if (!dbTranMgr.isExistsData("select 1 from loan_main_jnxx where jnxx_no='" + jnxxNo + "' and aj_code='" + ajCode + "'")) {
                                    if (!client.insertDocJnxx(ajCode, jnxxNo, title)) {
                                        flag = false;
                                        msg = "添加案卷目录失败!" + client.getMessage();
                                        log.error(msg);
                                    }
                                }

                                if (msg.isEmpty()) {
                                    log.info("添加案卷目录" + title + "成功");
                                    String fullFilePath = mainMap.get("FILEPATH");
                                    String str = mainMap.get("FILENAME");
                                    String result = "";
                                    if (BasicStringUtil.isNotNullString(fullFilePath) && BasicStringUtil.isNotNullString(str)) {
                                        char delimiter = '.';
                                        int index = str.indexOf(delimiter);
                                        if (index != -1) {
                                            result = str.substring(0, index);
                                        }
                                        FtpUtil ftpUtil = new FtpUtil(ip, port, username, password);
                                        String localFilePath = BasicFileUtil.getMakeFilePath(getRootTempPath(), BasicFileUtil.getFileName(fullFilePath));
                                        if (ftpUtil.downloadFile(fullFilePath, localFilePath)) {
                                            if (BasicFileUtil.isExistFile(localFilePath) && BasicFileUtil.getFileSize(localFilePath) > 0) {
                                                if (fileUpload(ajCode, jnxxNo, localFilePath, result)) {
                                                    flag = true;
                                                    msg = "文件上传成功！";
                                                } else {
                                                    flag = false;
                                                    msg = "文件上传失败，请检查档案系统日志!";
                                                    log.error(msg);
                                                }
                                            } else {
                                                flag = false;
                                                msg = "文件不存在或大小为0!" + localFilePath;
                                                log.error(msg);
                                            }
                                            // 关闭连接
                                            ftpUtil.disconnect();
                                        } else {
                                            flag = false;
                                            msg = "ftp文件下载失败!" + fullFilePath;
                                            log.error(msg);
                                        }
                                    } else {
                                        flag = false;
                                        msg = "文件路径或文件名为空！FILEPATH = " + fullFilePath + ",FILENAME = " + str;
                                        log.error(msg);
                                    }

                                    client.disConnectServer();
                                }

                            } else {
                                flag = false;
                                msg = "文档服务连接失败!";
                                log.error(msg);
                            }
                        } else {
                            flag = false;
                            msg = "档案目录未配置!ywlx:" + mainMap.get("YWLX") + "," + map.get(mainMap.get("YWLX"));
                            log.error(msg);
                        }
                    } else {
                        flag = false;
                        msg = "关联档案不存在!";
                        log.error(msg);
                    }
                    if (flag) {
                        cnfDb.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_SIGN_RECORD SET WZBS = '1',wztbjg='" + msg + "',WZTBSJ=sysdate WHERE YWDJH = '" + field01 + "' AND YWLX='" + mainMap.get("YWLX") + "' AND filename='" + mainMap.get("FILENAME") + "'");
                    } else {
                        cnfDb.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_SIGN_RECORD SET WZBS = '2',wztbjg='" + msg + "',WZTBSJ=sysdate WHERE YWDJH = '" + field01 + "' AND YWLX='" + mainMap.get("YWLX") + "' AND filename='" + mainMap.get("FILENAME") + "'");
                    }
                }
            }
        }

        log.info("<<<<<同步网厅贷款PDF文件结束");


        return 1;
    }


    private boolean fileUpload(String ajCode, String jnxxNo, String filePath, String result) {
        System.out.println(ajCode);
        System.out.println(jnxxNo);
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                client.setFileDesc(result);
                if (client.appendFile(filePath)) {
                    flag = true;
                    log.info("文件上传成功");
                } else {
                    log.info("文件上传失败!" + client.getMessage());
                }
                client.closeDocument();
            } else {
                log.error("档案目录打开失败!" + client.getMessage());
            }
            client.disConnectServer();
        } else {
            log.error("文档服务连接失败");
        }

        return flag;
    }

    private boolean addJnxx(DBExecuteTranMgr dbTranMgr, String ajCode) {
        boolean flag;
        if (dbTranMgr.isExistsData("SELECT 1 FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_TITLE='材料附件' ")) {
            flag = true;
        } else {
            String ajxxSql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
            Map<String, String> ajxxMap = dbTranMgr.getSelectSQLFieldMap(ajxxSql);
            DbFieldSqlUtil dbFieldSql = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
            dbFieldSql.addInsertField(new DbField("AJ_CODE", ajxxMap.get("AJ_CODE")));
            dbFieldSql.addInsertField(new DbField("AJ_YEAR", ajxxMap.get("AJ_YEAR")));
            dbFieldSql.addInsertField(new DbField("AJ_TYPE", ajxxMap.get("AJ_TYPE")));
            dbFieldSql.addInsertField(new DbField("AJ_BRANCH", ajxxMap.get("AJ_BRANCH")));
            dbFieldSql.addInsertField(new DbField("JNXX_DATE", ajxxMap.get("JNXX_DATE")));
            dbFieldSql.addInsertField(new DbField("JNXX_NO", "1"));
            dbFieldSql.addInsertField(new DbField("JNXX_TITLE", "材料附件"));
            dbFieldSql.addInsertField(new DbField("ITEM_ORDER", "1"));
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbFieldSql.getInsertSql())) {
                flag = true;
            } else {
                log.error("目录插入失败！" + dbFieldSql.getInsertSql());
                flag = false;
            }
        }
        return flag;
    }

    private String addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, String> ajxxMap, String ajType, String field01) {

        String oldAjCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "' ");
        if (BasicStringUtil.isNotNullString(oldAjCode)) {
            log.info("---档案已存在---" + oldAjCode);
            return oldAjCode;
        }
        String ajDate = ajxxMap.get("FILE_NAME").substring(0, 8);
        String ajYear = ajDate.substring(0, 4);
        ajxxMap.put("AJ_YEAR", ajYear);
        String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "alaways", ajDate + "-" + ajType);
        ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
        String ajCode = ajDate + "00" + ajType + ajNo;
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
        dbField.addInsertField(new DbField("AJ_CODE", ajCode));
        dbField.addInsertField(new DbField("AJ_NAME", ajxxMap.get("DWDM") + ajxxMap.get("YWLX") + ajxxMap.get("DABM")));
        dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
        dbField.addInsertField(new DbField("AJ_DATE", ajDate));
        dbField.addInsertField(new DbField("AJ_TYPE", ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH", ajxxMap.get("GLBDM")));
        dbField.addInsertField(new DbField("AJ_NO", ajNo));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", ajxxMap.get("GLBDM")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", ajxxMap.get("sys")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", ajDate));
        dbField.addInsertField(new DbField("FIELD01", ajxxMap.get("FIELD01")));
        dbField.addInsertField(new DbField("FIELD30", "2017年前历史数据"));
        if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            ajCode = "";
            log.error("创建档案失败了，sql:" + dbField.getInsertSql());
        }

        return ajCode;
    }


    public String getRootTempPath() {
        String classpath = DkPdfSyncEtl.class.getClassLoader().getResource("/").getPath();
        String rootTempPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        rootTempPath = BasicFileUtil.getMakeFilePath(rootTempPath, "temp");
        if (!BasicFileUtil.isExistFolder(rootTempPath)) {
            if (!BasicFileUtil.makeDirectory(rootTempPath)) {
                rootTempPath = null;
            }
        }
        return rootTempPath;
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        log.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

}
