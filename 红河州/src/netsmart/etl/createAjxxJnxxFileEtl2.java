package netsmart.etl;

import basic.*;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class createAjxxJnxxFileEtl2
        implements EtlCustomRunInterface {
    static int count = 0;
    static int error = 0;
    private String startPath = "/edoc/wzedoc";

    public Logger log = Logger.getLogger("netsmart.etl.createAjxxJnxxFileEtl");

    public DBExecuteTranMgr dbTran = new DBExecuteTranMgr("netsmart.etl.createAjxxJnxxFileEtl");

    public cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr("netsmart.etl.createAjxxJnxxFileEtl", "huaxin");

    public static String getRootPath() {
        System.out.println("getRootPath执行");
        String classpath = createAjxxJnxxFileEtl2.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    private boolean addJnxxFile(DBExecuteTranMgr dbTran, Map ajxxMap, createAjxxJnxxFileEtl2 util) {
        boolean bRet = false;

        String selectJnxxSQL = "SELECT CODE,CLBM,JNXX_TITLE,JNXX_DATE,AJ_SCANDATE,JNXX_ORDER FROM HX_LS_JNXX WHERE CODE='{:FIELD01}' ORDER BY CODE DESC";
        String exist = "SELECT * FROM  WHERE AJ_CODE='" + (String) ajxxMap.get("AJ_CODE") + "' AND JNXX_NO={:CLBM}";
        String ajxxSql = "SELECT AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + (String) ajxxMap.get("AJ_CODE") + "' AND FIELD01='" + (String) ajxxMap.get("FIELD01") + "'";

        Map temMap = null;
        Map jnxxMap = this.cnfDbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selectJnxxSQL, ajxxMap));
        System.out.println("jnxxMap.size(): " + jnxxMap.size());
        Map temAjxxMap = dbTran.getSelectSQLFieldMap(ajxxSql);

        for (int i = 1; i < jnxxMap.size(); i++) {
            temMap = (Map) jnxxMap.get(String.valueOf(i));
            this.log.info("temMap" + temMap);
            this.log.info("exist  " + BasicParamString.getParseString(exist, temMap, ajxxMap));
            if (dbTran.isNotExistsData(BasicParamString.getParseString(exist, temMap, ajxxMap))) {
                DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");

                dbField.addInsertField(new DbField("AJ_CODE", (String) ajxxMap.get("AJ_CODE")));
                dbField.addInsertField(new DbField("JNXX_NO", (String) temMap.get("CLBM"), "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", (String) temMap.get("JNXX_ORDER")));
                dbField.addInsertField(new DbField("AJ_YEAR", (String) temAjxxMap.get("AJ_YEAR")));
                dbField.addInsertField(new DbField("AJ_TYPE", (String) temAjxxMap.get("AJ_TYPE")));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String) temAjxxMap.get("AJ_BRANCH")));
                dbField.addInsertField(new DbField("JNXX_DATE", (String) temMap.get("JNXX_DATE")));
                dbField.addInsertField(new DbField("JNXX_TITLE", (String) temMap.get("JNXX_TITLE")));

                this.log.info("插入目录sql: " + dbField.getInsertSql());
                if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    this.log.info("目录插入成功！--3");
                    bRet = true;
                } else {
                    System.out.println("目录插入失败！" + dbField.getInsertSql());
                    bRet = false;
                }
            } else {
                bRet = true;
            }
        }

        if (bRet) {
            dbTran.commitTran();
            this.log.info("目录创建成功");
            if (insertFile(dbTran, ajxxMap, util)) {
                bRet = true;
                this.log.info("文件上传成功--5");
            } else {
                bRet = false;
                this.log.info("文件上传失败！！！");
            }
        } else {
            dbTran.roolbackTran();
            bRet = false;
        }

        return bRet;
    }

    private boolean createAjxx(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, Map ajxxTepMap, Map ywmxMap) {
        boolean flag = false;
        String ywName = (String) ajxxTepMap.get("T_YW_NAME");

        DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");

        dbField.addInsertField(new DbField("AJ_CODE", (String) ajxxTepMap.get("AJ_CODE")));
        dbField.addInsertField(new DbField("AJ_NAME", (String) ajxxTepMap.get("AJ_NAME")));
        dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxTepMap.get("AJ_BRANCH")));
        dbField.addInsertField(new DbField("AJ_DATE", (String) ajxxTepMap.get("AJ_DATE")));
        dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxTepMap.get("AJ_TYPE")));
        dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxTepMap.get("AJ_YEAR")));
        dbField.addInsertField(new DbField("AJ_NO", (String) ajxxTepMap.get("AJ_NO")));
        dbField.addInsertField(new DbField("AJ_ONEEVENT", "1", "NUMBER"));
        dbField.addInsertField(new DbField("AJ_SAVETIME", "10", "NUMBER"));
        dbField.addInsertField(new DbField("FLAG", "1000"));
        dbField.addInsertField(new DbField("AJ_SCANBRANCH", (String) ajxxTepMap.get("AJ_SCANBRANCH")));
        dbField.addInsertField(new DbField("AJ_SCANDATE", (String) ajxxTepMap.get("AJ_DATE")));
        dbField.addInsertField(new DbField("AJ_SCANMAN", (String) ajxxTepMap.get("AJ_SCANMAN")));
        dbField.addInsertField(new DbField("FIELD01", (String) ajxxTepMap.get("FIELD01")));
        dbField.addInsertField(new DbField("VER_STRING", "2", "NUMBER"));

        if ("HX_LS_TQ".equals(ywName)) {
            dbField.addInsertField(new DbField("FIELD04", (String) ywmxMap.get("ZJHM")));
            dbField.addInsertField(new DbField("FIELD05", (String) ywmxMap.get("DWZH")));
            dbField.addInsertField(new DbField("FIELD06", (String) ywmxMap.get("DWMC")));
            dbField.addInsertField(new DbField("FIELD07", (String) ywmxMap.get("TQJE")));
            dbField.addInsertField(new DbField("FIELD08", (String) ywmxMap.get("GRZH")));
            dbField.addInsertField(new DbField("FIELD09", (String) ywmxMap.get("YHHBDM")));
            dbField.addInsertField(new DbField("FIELD10", (String) ywmxMap.get("GRCKZHHM")));
        } else if ("HX_LS_GJ_DW".equals(ywName)) {
            dbField.addInsertField(new DbField("FIELD05", (String) ywmxMap.get("DWZH")));
            dbField.addInsertField(new DbField("FIELD15", (String) ywmxMap.get("ZZJGDM")));
            dbField.addInsertField(new DbField("FIELD09", (String) ywmxMap.get("YHHBDM")));
        } else if ("HX_LS_GJ_GR".equals(ywName)) {
            dbField.addInsertField(new DbField("FIELD08", (String) ywmxMap.get("GRZH")));
            dbField.addInsertField(new DbField("FIELD03", (String) ywmxMap.get("AJTM")));
            dbField.addInsertField(new DbField("FIELD16", (String) ywmxMap.get("GRKHZH")));
            dbField.addInsertField(new DbField("FIELD07", (String) ywmxMap.get("JCJE")));
            dbField.addInsertField(new DbField("FIELD04", (String) ywmxMap.get("ZJHM")));
        } else if ("HX_LS_DK".equals(ywName)) {
            dbField.addInsertField(new DbField("FIELD04", (String) ywmxMap.get("ZJHM")));
            dbField.addInsertField(new DbField("FIELD08", (String) ywmxMap.get("GRZH")));
            dbField.addInsertField(new DbField("FIELD07", (String) ywmxMap.get("DKJE")));
            dbField.addInsertField(new DbField("FIELD11", (String) ywmxMap.get("DKFFE")));
            dbField.addInsertField(new DbField("FIELD12", (String) ywmxMap.get("DKQX")));
            dbField.addInsertField(new DbField("FIELD13", (String) ywmxMap.get("XMMC")));
            dbField.addInsertField(new DbField("FIELD10", (String) ywmxMap.get("DKZH")));
            dbField.addInsertField(new DbField("FIELD14", (String) ywmxMap.get("JKHTBH")));
            dbField.addInsertField(new DbField("FIELD09", (String) ywmxMap.get("YHHBDM")));
        } else if ("HX_LS_KFS".equals(ywName)) {
            dbField.addInsertField(new DbField("FIELD17", (String) ywmxMap.get("XMBH")));
            dbField.addInsertField(new DbField("FIELD18", (String) ywmxMap.get("XMMC")));
            dbField.addInsertField(new DbField("FIELD19", (String) ywmxMap.get("KFSBH")));
            dbField.addInsertField(new DbField("FIELD20", (String) ywmxMap.get("KFSMC")));
        } else {
            System.out.println("传入业务明细表表名不正确！！！！！" + ywName);
        }

        System.out.println("插入案卷sql---:" + dbField.getInsertSql());
        if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            this.log.info("案卷添加成功--2");
            flag = true;
        } else {
            System.out.println("案卷添加失败！" + dbField.getInsertSql());
            flag = false;
        }

        return flag;
    }

    public int etlRun(EtlField etlField) {
        this.log.info("etl start......");
        String etlDesc = etlField.etlRunDesc;
        this.log.info("etlDesc:" + etlDesc);
        String[] data = etlDesc.split(",");

        String date = data[0];
        String date2 = data[1];

        if (selectAjxx(this.dbTran, this.cnfDbTran, date, date2)) {
            System.out.println("数据迁移成功,成功个数为:" + count);
            return 1;
        }

        error += 1;
        System.out.println("数据迁移失败,失败个数为:" + error);

        this.log.info("etl end......");
        return 1;
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private boolean insertFile(DBExecuteTranMgr dbTran, Map ajxxMap, createAjxxJnxxFileEtl2 util) {
        boolean bRet = false;
        Map tepMap = null;

        String selectFileSQL = "SELECT CODE,CLBM,JNXX_TITLE,FILE_PATH,FILE_NAME,FILE_ORDER,FILE_FLAG FROM HX_LS_FILE WHERE CODE='{:FIELD01}' AND FILE_FLAG=0";
        Map fileMap = this.cnfDbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(selectFileSQL, ajxxMap));

        String jnxx_title = null;
        String imgName = null;
        String clbm = null;

        docClient client = getDocClient();
        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }

        for (int i = 1; i < fileMap.size(); i++) {
            tepMap = (Map) fileMap.get(String.valueOf(i));

            jnxx_title = (String) tepMap.get("JNXX_TITLE");
            clbm = (String) tepMap.get("CLBM");
            this.log.info("jnxx_title:******************" + jnxx_title + "*****clbm:******************" + clbm);

            String imgPath = (String) tepMap.get("FILE_PATH");
            imgPath = BasicFileUtil.getFileParent(imgPath);
            if (BasicStringUtil.isNotNullString(imgPath)) {
                imgPath = imgPath.substring(5);
            }
            imgPath = this.startPath + imgPath;
            imgName = (String) tepMap.get("FILE_NAME");

            this.log.info("imgPath:******************" + imgPath + "*****imgName:******************" + imgName);

            String rootPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", (String) ajxxMap.get("AJ_CODE"));
            System.out.println("rootPath: " + rootPath);

            if (!BasicFileUtil.isExistFolder(rootPath)) {
                BasicFileUtil.makeDirectory(rootPath);
            }

            String filePath = BasicFileUtil.getMakeStandardFilePath(rootPath, imgName);
            boolean b = BasicFileUtil.CopyFile(BasicFileUtil.getMakeStandardFilePath(imgPath, imgName), filePath);
            if (b) {
                if ((BasicStringUtil.isNotNullString(filePath)) && (BasicFileUtil.isExistFile(filePath)) && (BasicFileUtil.getFileSize(filePath) > 0L)) {
                    this.log.info("图片下载成功！！！上传的路径filePath为：" + filePath);
                    this.log.info("ajCode++++" + (String) ajxxMap.get("AJ_CODE"));
                    this.log.info("JNXX_NO******" + clbm);

                    if (client.openDocument((String) ajxxMap.get("AJ_CODE"), clbm, 1)) {
                        this.log.info("打开文档成功******AJ_CODE:" + (String) ajxxMap.get("AJ_CODE") + ",JNXX_NO:" + clbm);
                        client.setFileDesc(imgName);
                        if (client.appendFile(filePath)) {
                            this.log.info("文件上传成功！---4");
                            String updateSql3 = "UPDATE HX_LS_FILE SET FILE_FLAG = '1' WHERE CODE = '" + (String) ajxxMap.get("FIELD01") + "'";
                            this.cnfDbTran.ExecuteUpdateOnlyoneSQL(updateSql3);
                            if (BasicFileUtil.deleteFolder(rootPath)) {
                                bRet = true;
                            }
                        } else {
                            String updateSql4 = "UPDATE HX_LS_FILE SET FILE_FLAG = '3' WHERE CODE = '" + (String) ajxxMap.get("FIELD01") + "'";
                            this.cnfDbTran.ExecuteUpdateOnlyoneSQL(updateSql4);
                            this.log.info("文件上传失败！" + client.getMessage());
                        }
                        client.closeDocument();
                    } else {
                        this.log.info("打开文档失败！" + client.getMessage());
                        bRet = false;
                    }
                } else {
                    String updateSql5 = "UPDATE HX_LS_FILE SET FILE_FLAG = '2' WHERE CODE = '" + (String) ajxxMap.get("FIELD01") + "'";
                    this.cnfDbTran.ExecuteUpdateOnlyoneSQL(updateSql5);
                    this.log.info("图片下载失败！" + client.getMessage() + "路径为:" + imgPath + "/" + imgName);
                }
            } else {
                this.log.info("文件复制失败！");
            }
        }
        client.disConnectServer();
        return bRet;
    }

    private boolean selectAjxx(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String date, String date2) {
        boolean flag = false;
        String selectAjxxSQL = null;
        if (BasicStringUtil.isNotNullString(date)) {
            selectAjxxSQL = "SELECT * FROM HX_LS_AJXX WHERE DZDA_FLAG='0' AND AJ_DATE>= '" + date + "'  AND AJ_DATE<='" + date2 + "' ORDER BY AJ_DATE DESC";
        } else {
            selectAjxxSQL = "SELECT * FROM HX_LS_AJXX WHERE DZDA_FLAG='0' ORDER BY AJ_DATE DESC";
        }
        this.log.info("selectAjxxSQL: " + selectAjxxSQL);

        createAjxxJnxxFileEtl2 util = new createAjxxJnxxFileEtl2();

        String existSQL = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}'";
        String ajCode = "";
        String ajYear = "";
        String ajType = "";
        String businessCode = "";
        String ywName = "";
        String field01 = "";
        Map ajxxTepMap = null;
        Map ajxxMap = new HashMap();

        BasicLoadDbDynamicFileUtil fileutil = new BasicLoadDbDynamicFileUtil(cnfDbTran, createAjxxJnxxFileEtl2.class.getName());

        this.log.info("--------selectAjxxSQL-----------:" + selectAjxxSQL);

        if (fileutil.loadDbData(selectAjxxSQL, 200)) {
            while (fileutil.hasNext()) {
                count += 1;
                ajxxTepMap = fileutil.next();
                if (ajxxTepMap != null) {
                    String hourInt = BasicDateUtil.getCurrentTimeString();
                    String[] data = hourInt.split(":");
                    String hh = data[0];
                    String mm = data[1];

                    this.log.info("此业务开始迁移*******************************************************");
                    this.log.info("ajxxTepMap:" + ajxxTepMap);
                    this.log.info("查询案卷数据成功--1");

                    ajYear = ((String) ajxxTepMap.get("AJ_DATE")).substring(0, 4);
                    businessCode = (String) ajxxTepMap.get("BUSINESS_CODE");
                    this.log.info("BUSINESS_CODE:" + businessCode);

                    Map typeMap = dbTran.getSelectSQLFieldMap("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
                    ajType = (String) typeMap.get("CODE");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        ajxxMap.put("AJ_TYPE", ajType);
                    } else {
                        System.out.println("此业务代码未配置，请检查！！！");
                    }

                    System.out.println("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
                    this.log.info("ajType-------" + ajType);

                    field01 = (String) ajxxTepMap.get("CODE");
                    ajxxTepMap.put("FIELD01", field01);
                    ajxxTepMap.put("AJ_YEAR", ajYear);
                    ajxxTepMap.put("AJ_TYPE", ajType);

                    ywName = (String) ajxxTepMap.get("T_YW_NAME");
                    System.out.println("ywName 1111: " + ywName);
                    Map ywmxMap = cnfDbTran.getSelectSQLFieldMap("SELECT * FROM bsprun." + ywName + " WHERE CODE = '" + field01 + "'");
                    System.out.println("查询业务明细：SELECT * FROM bsprun." + ywName + " WHERE CODE = '" + field01 + "' ORDER BY CODE DESC");
                    System.out.println("业务明细表ywmxMap: " + ywmxMap);

                    ajCode = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(existSQL, ajxxTepMap));

                    if (dbTran.beginTran("createAjxxJnxxFileEtl")) {
                        this.log.info("existSQL   :" + BasicParamString.getParseString(existSQL, ajxxTepMap));

                        if (BasicStringUtil.isNullString(ajCode)) {
                            String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
                            ajCode = ajYear + "000" + (String) ajxxTepMap.get("AJ_TYPE") + BasicStringUtil.fillLeftString(ajNo, 5, "0");
                            ajxxTepMap.put("AJ_CODE", ajCode);
                            ajxxTepMap.put("AJ_NO", ajNo);

                            if (createAjxx(dbTran, cnfDbTran, ajxxTepMap, ywmxMap)) {
                                flag = true;
                            } else {
                                flag = false;
                            }
                        } else {
                            flag = true;
                        }
                    } else {
                        this.log.info("开启事务失败");
                    }

                    if (flag) {
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            ajxxMap.put("AJ_CODE", ajCode);
                            ajxxMap.put("FIELD01", field01);

                            if (addJnxxFile(dbTran, ajxxMap, util)) {
                                this.log.info("此业务迁移成功--6");
                                this.log.info("此业务迁移结束*******************************************************");
                                String updateSql = "UPDATE HX_LS_AJXX SET DZDA_FLAG = '1' WHERE CODE = '" + (String) ajxxMap.get("FIELD01") + "'";
                                cnfDbTran.ExecuteUpdateOnlyoneSQL(updateSql);
                                flag = true;
                            } else {
                                this.log.info("此业务迁移失败！！！");
                                String updateSql2 = "UPDATE HX_LS_AJXX SET DZDA_FLAG = '2' WHERE CODE = '" + (String) ajxxMap.get("FIELD01") + "'";
                                cnfDbTran.ExecuteUpdateOnlyoneSQL(updateSql2);
                                flag = false;
                            }
                        } else {
                            this.log.info("案卷未创立--2");
                            flag = false;
                            dbTran.roolbackTran();
                        }
                    } else {
                        dbTran.roolbackTran();
                        flag = false;
                    }
                }
            }

        }

        this.log.info("无可迁移的历史数据");
        flag = true;

        return flag;
    }
}