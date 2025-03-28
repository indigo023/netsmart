package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.SocketException;
import java.util.Map;

public class OneMoveUploadEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(storeMgr.etl.OneMoveUploadEtl.class.getName());

    String ajCode;

    String jnxxNo = "8901";

    cnfDBExecuteTranMgr dbTranMgr = new cnfDBExecuteTranMgr("storeMgr.etl.OneMoveUploadEtl", "NMGJJ");

    DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    public int etlRun(EtlField etlField) {
        String bcode = etlField.getEtlRunDesc();
        String findSql = "SELECT * FROM bsprun.pb990 WHERE FLAG=0 AND BUSINESS_CODE='" + bcode + "' ORDER BY FIELD04,FLAG";
        String firstSQLFieldValue = this.dbTranMgr.getFirstSQLFieldValue(findSql);
        System.out.println("-----firstSQLFieldValue:" + firstSQLFieldValue);
        System.out.println("-----findSql:" + findSql);
        BasicLoadDbFileUtil fileUtil = new BasicLoadDbFileUtil((DBExecuteTranInterface) this.dbTranMgr, storeMgr.etl.OneMoveUploadEtl.class.getName());
        Map tmpMap = null;
        int flag = 0;
        this.logger.info("------------进入etl");
        if (fileUtil.loadDbData(findSql, 200))
            while (fileUtil.hasNext()) {
                tmpMap = fileUtil.next();
                String field01 = (String) tmpMap.get("FIELD01");
                String field01t = ((String) tmpMap.get("FIELD01")).trim();
                String businessCode = (String) tmpMap.get("BUSINESS_CODE");
                this.logger.info("--fidle01:" + field01 + "   BUSINESS_CODE:" + businessCode);
                if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                    if (createAjxx(tmpMap)) {
                        if (createJnxx(tmpMap)) {
                            String ftpPath = this.dbTranMgr.getFirstSQLFieldValue("SELECT REASON FROM bsprun.pb990 WHERE FIELD01='" + field01 + "'");
                            this.logger.info("------ftpPath:" + ftpPath);
                            String[] split1 = ftpPath.split(";");
                            for (int i = 0; i < split1.length; i++) {
                                String localPath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", "OneMoveTemp", field01t);
                                String[] split = split1[i].split("/");
                                String fileName = split[split.length - 1];
                                ftpPath = "";
                                for (int j = 0; j < split.length - 1; j++) {
                                    if (j == 0) {
                                        ftpPath = split[j];
                                    } else {
                                        ftpPath = String.valueOf(ftpPath) + "/" + split[j];
                                    }
                                }
                                this.logger.info("------fileName:" + fileName + "  ftpPath:" + ftpPath + "   localPath:" + localPath);
                                String localComPath = BasicFileUtil.getMakeStandardFilePath(localPath, fileName);
                                if (downloadFtpFile(ftpPath, localPath, fileName)) {
                                    if (BasicFileUtil.isExistFile(localComPath)) {
                                        docClient client = new docClient();
                                        if (connDocClient(client)) {
                                            if (appendFileNoDir(client, this.ajCode, localComPath)) {
                                                String ajData = (String) tmpMap.get("FIELD04");
                                                String rebackUrl = "/docAjxxJnxxCreateAction.do?mode=query&BUSINESS_CODE=" + businessCode + "&FLOW_CODE=0&FIELD01=" + field01t + "&user=9999&AJ_BRANCH=00004711&AJ_NAME=" + "SDTQ" + "&AJ_SCANBRANCH=04711301&AJ_DATE=" + ajData;
                                                boolean updateFlag = this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=1 WHERE FIELD01='" + field01 + "'");
                                                boolean rebackFlag = this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET REMARK='" + rebackUrl + "' WHERE FIELD01='" + field01 + "'");
                                                if (updateFlag && rebackFlag) {
                                                    this.logger.info("创建成功！");
                                                    flag = 1;
                                                } else {
                                                    this.logger.error("修改中间表失败");
                                                }
                                            } else {
                                                this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=6 WHERE FIELD01='" + field01 + "'");
                                                this.logger.error("下载失败");
                                            }
                                        } else {
                                            this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=5 WHERE FIELD01='" + field01 + "'");
                                            this.logger.error("文档服务连接失败");
                                        }
                                        client.disConnectServer();
                                    } else {
                                        this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=4 WHERE FIELD01='" + field01 + "'");
                                        this.logger.error("本地文件不存在");
                                    }
                                } else {
                                    this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=3 WHERE FIELD01='" + field01 + "'");
                                    this.logger.error("FTP下载失败");
                                }
                            }
                            continue;
                        }
                        this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=2 WHERE FIELD01='" + field01 + "'");
                        this.logger.error("生成jnxx信息失败");
                        continue;
                    }
                    this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE bsprun.pb990 SET FLAG=1 WHERE FIELD01='" + field01 + "'");
                    this.logger.error("生成ajxx信息失败");
                    continue;
                }
                this.logger.error("FIELD01或BUSINESS_CODE不能为空");
            }
        return flag;
    }

    public boolean createAjxx(Map tmpMap) {
        boolean flag = false;
        String field01 = (String) tmpMap.get("FIELD01");
        String field02 = (String) tmpMap.get("FIELD02");
        String field03 = (String) tmpMap.get("FIELD03");
        String field04 = (String) tmpMap.get("FIELD04");
        String field05 = (String) tmpMap.get("FIELD05");
        String field06 = (String) tmpMap.get("FIELD06");
        String field07 = (String) tmpMap.get("FIELD07");
        String field08 = (String) tmpMap.get("FIELD08");
        String ajType = this.dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ((String) tmpMap.get("BUSINESS_CODE")).trim() + "')");
        String nextValue = databaseIDMgr.getFieldNextValue((DBExecuteTranInterface) this.dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "always", "sdtq" + BasicDateUtil.getCurrentDateString());
        this.ajCode = "TQ" + field04 + "99" + BasicStringUtil.fillLeftString(nextValue, 5, "0");
        if (BasicStringUtil.isNullString(this.dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01.trim() + "'"))) {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX", "AJ_CODE");
            dbField.addInsertField(new DbField("AJ_CODE", this.ajCode));
            dbField.addInsertField(new DbField("AJ_NAME", field03));
            dbField.addInsertField(new DbField("AJ_TYPE", ajType));
            dbField.addInsertField(new DbField("AJ_BRANCH", "00004711"));
            dbField.addInsertField(new DbField("AJ_DATE", field04));
            dbField.addInsertField(new DbField("AJ_YEAR", field04.substring(0, 4)));
            dbField.addInsertField(new DbField("AJ_NO", "00001"));
            dbField.addInsertField(new DbField("AJ_SCANBRANCH", "00004711"));
            dbField.addInsertField(new DbField("AJ_SCANMAN", "9999"));
            dbField.addInsertField(new DbField("AJ_SCANDATE", field04));
            dbField.addInsertField(new DbField("AJ_SAVETIME", "10", "NUMBER"));
            dbField.addInsertField(new DbField("FIELD01", field01.trim()));
            dbField.addInsertField(new DbField("FIELD02", field02));
            dbField.addInsertField(new DbField("FIELD03", ajType));
            dbField.addInsertField(new DbField("FIELD04", field04));
            dbField.addInsertField(new DbField("FIELD05", field05));
            dbField.addInsertField(new DbField("FIELD06", field06));
            dbField.addInsertField(new DbField("FIELD07", field07));
            dbField.addInsertField(new DbField("FIELD08", field08));
            System.out.println("---------sql:" + dbField.getInsertSql());
            if (this.dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
                flag = true;
        } else {
            System.out.println(String.valueOf(field01) + "此流水号已经存在案卷");
        }
        return flag;
    }

    public boolean createJnxx(Map tmpMap) {
        boolean flag = false;
        String jnxxTitle = "材料";
        String ajType = this.dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ((String) tmpMap.get("BUSINESS_CODE")).trim() + "')");
        String field04 = (String) tmpMap.get("FIELD04");
        String itemOrder = this.dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM  WHERE AJ_CODE='" + this.ajCode + "'");
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
        dbField.addInsertField(new DbField("AJ_CODE", this.ajCode));
        dbField.addInsertField(new DbField("JNXX_NO", this.jnxxNo, "NUMBER"));
        dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder, "NUMBER"));
        dbField.addInsertField(new DbField("AJ_YEAR", field04.substring(0, 4)));
        dbField.addInsertField(new DbField("AJ_TYPE", ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH", "00004711"));
        dbField.addInsertField(new DbField("JNXX_DATE", field04));
        dbField.addInsertField(new DbField("JNXX_TITLE", jnxxTitle));
        if (this.dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql()))
            flag = true;
        return flag;
    }

    public boolean appendFileNoDir(docClient client, String ajCode, String filePath) {
        boolean flag = false;
        if (client.openDocument(ajCode, this.jnxxNo, 1)) {
            if (client.appendFile(filePath)) {
                System.out.println("文件上传成功！");
                flag = true;
            } else {
                System.out.println("文件上传失败！" + client.getMessage());
            }
            client.closeDocument();
        } else {
            System.out.println("打开案卷失败！" + client.getMessage());
        }
        return flag;
    }

    public boolean connDocClient(docClient client) {
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = Integer.valueOf(systemConfigMgr.getConfigString("docsvrconfig.docsvrport")).intValue();
        String name = "libo";
        String password = "888888";
        if (client.connectServer(ip, port, name, password)) {
            System.out.println("文档服务连接成功！");
            return true;
        }
        System.out.println("文档服务连接失败！" + client.getMessage());
        return false;
    }

    private String getRootPath() {
        String classpath = storeMgr.etl.OneMoveUploadEtl.class.getClassLoader().getResource("/").getPath();
        System.out.println(classpath);
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean downloadFtpFile(String ftpPath, String localPath, String fileName) {
//        String ftpIp = "192.168.203.17";
        String ftpIp = "192.168.202.47";
        String ftpUserName = "workflow";
        String ftpPassword = "workflow";
        int ftpPort = 21;
        FTPClient ftpClient = null;
        boolean flag = false;
        try {
            ftpClient = getFTPClient(ftpIp, ftpUserName, ftpPassword, ftpPort);
            ftpClient.setControlEncoding("UTP-8");
            ftpClient.setFileType(2);
            ftpClient.enterLocalActiveMode();
            ftpClient.changeWorkingDirectory(ftpPath);
            ftpClient.enterLocalPassiveMode();
            File file1 = new File(localPath);
            if (!file1.exists())
                file1.mkdirs();
            File localFile = new File(BasicFileUtil.getMakeStandardFilePath(localPath, fileName));
            OutputStream os = new FileOutputStream(localFile);
            ftpClient.retrieveFile(fileName, os);
            os.close();
            ftpClient.logout();
            flag = true;
        } catch (FileNotFoundException e) {
            System.out.println("没有找到文件");
        } catch (SocketException e) {
            System.out.println("连接失败");
        } catch (IOException e) {
            System.out.println("读写异常");
        }
        return flag;
    }

    public FTPClient getFTPClient(String ftpIp, String ftpUserName, String ftpPassword, int ftpPort) {
        FTPClient ftpClient = new FTPClient();
        try {
            ftpClient = new FTPClient();
            ftpClient.connect(ftpIp, ftpPort);
            ftpClient.login(ftpUserName, ftpPassword);
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                System.out.println("未连接到FTP");
            } else {
                System.out.println("连接成功");
            }
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ftpClient;
    }
}
