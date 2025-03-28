package ajaxdzda.hfgjj;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import hfgjj.webservice.util.BusinessUtil;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class CreateLiuhenJnxxUtil {
    private static Logger logger = Logger.getLogger(CreateLiuhenJnxxUtil.class.getName());
    private final String qliuhenFielType ="shujuliuhen";

    public void createLiuhenJnxx(String ajCode, String businessCode) {
        logger.info("---------ajcode " + ajCode);
        logger.info("---------businessCode " + businessCode);
        logger.info("---------------进入到留痕接口---------------------");
        logger.info("businesscode:" + businessCode + "\najcode:" + ajCode);
        if (BasicStringUtil.isNullString(businessCode)) {
            logger.info("传入的businessCode为空！！！！！！！！！！");
        }

        Map dataResMap = new HashMap();
        dataResMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT AJ_TYPE,AJ_BRANCH,FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + ajCode + "'");
        String ajType = (String) dataResMap.get("AJ_TYPE");
        String aj_branch = (String) dataResMap.get("AJ_BRANCH");
        String field01 = (String) dataResMap.get("FIELD01");

        /*String ajType = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + ajCode + "'");
        String aj_branch = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + ajCode + "'");
        String field01 = DBExecuteMgr.getFirstSQLFieldValue("SELECT FIELD01 FROM LOAN_MAIN_AJXX WHERE AJ_CODE ='" + ajCode + "'");*/
        String jnxxNo = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + ajType + "' AND FILE_TYPE ='"+qliuhenFielType+"'");

        //String createJnxx = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_TITLE,JNXX_PAPER,JNXX_PAGES,JNXX_PAGESNO,FILE_NUM,DOC_SIZE,SVR_CODE,VOLUME_ID,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG,SHARE_JNXX_NO,SHARE_FILE_NUM,SHARE_USE_FLAG,SHARE_OWNER_FLAG,SHARE_INIT_FLAG) values ('" + ajCode + "'," + jnxxNo + ",99,'" + getSysYear() + "','" + ajType + "','" + aj_branch + "','留痕目录',1,1,0,0,0,0,0,0,1,0,0,0,0,0,0,0)";

//        String sysYear = BusinessUtil.getSysYear();
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("","AJ_CODE");

        dbField.addInsertField(new DbField("AJ_CODE",ajCode));
        dbField.addInsertField(new DbField("JNXX_NO",jnxxNo,"NUMBER"));
        dbField.addInsertField(new DbField("ITEM_ORDER","200","NUMBER"));
        dbField.addInsertField(new DbField("AJ_YEAR", BasicDateUtil.getCurrentYearString()));
        dbField.addInsertField(new DbField("AJ_TYPE",ajType));
        dbField.addInsertField(new DbField("AJ_BRANCH",aj_branch));
        dbField.addInsertField(new DbField("JNXX_TITLE","留痕目录"));
        dbField.addInsertField(new DbField("JNXX_PAPER","1","NUMBER"));
        dbField.addInsertField(new DbField("JNXX_PAGES","1","NUMBER"));
        dbField.addInsertField(new DbField("JNXX_PAGESNO","0","NUMBER"));
        dbField.addInsertField(new DbField("FILE_NUM","0","NUMBER"));
        dbField.addInsertField(new DbField("DOC_SIZE","0","NUMBER"));
        dbField.addInsertField(new DbField("SVR_CODE","0","NUMBER"));
        dbField.addInsertField(new DbField("VOLUME_ID","0","NUMBER"));
        dbField.addInsertField(new DbField("DOC_FLAG","0","NUMBER"));
        dbField.addInsertField(new DbField("IMAGE_FLAG","1","NUMBER"));
        dbField.addInsertField(new DbField("PROCESS_FLAG","0","NUMBER"));
        dbField.addInsertField(new DbField("MODIFY_FLAG","0","NUMBER"));
        dbField.addInsertField(new DbField("SHARE_JNXX_NO","0","NUMBER"));
        dbField.addInsertField(new DbField("SHARE_FILE_NUM","0","NUMBER"));
        dbField.addInsertField(new DbField("SHARE_USE_FLAG","0","NUMBER"));
        dbField.addInsertField(new DbField("SHARE_OWNER_FLAG","0","NUMBER"));
        dbField.addInsertField(new DbField("SHARE_INIT_FLAG","0","NUMBER"));


        String createJnxx=dbField. getInsertSql ();


        Map ajMap = new HashMap();

        String tempBusinessCode = "TEMP_LIUHEN";
        ajMap.put("BUSINESS_CODE",tempBusinessCode);
        String tempField01 = businessCode + "-" + field01;
        String tempAjType = BusinessUtil.getAjTypeByBusiness(tempBusinessCode);//----写基类。
        String tempAjCode = BusinessUtil.getAjCode(tempAjType, tempField01, aj_branch);//----写基类。包括年度日期等
        logger.info("temBusinessCode:" + tempBusinessCode + "\ttempField01" + tempField01 + "\ttemajType:" + tempAjType + "\ttempAjCode" + tempAjCode);

        String haveLiuhen = "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO =" + jnxxNo;

        String tempJnxxNo = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE ='" + tempAjType + "' AND FILE_TYPE ='"+qliuhenFielType+"'");
        String pdfurl = DBExecuteMgr.getFirstSQLFieldValue("SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE ='" + tempAjCode + "' AND JNXX_NO =" + tempJnxxNo + "AND PAGE_NO = 1");
        if (tempAjCode != null) {
            if (pdfurl != null) {
                if (DBExecuteMgr.isNotExistsData(haveLiuhen)) {
                    if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(createJnxx)) {
                        logger.info("---------创建留痕目录成功！！！");

                        int mode = 1;

                        docClient client = BusinessUtil.getServiceCon();

                        String fullPath = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootTempPath(), pdfurl); //	-------------	BasicFileUtil.getMakeStandardFilePath(arg0, arg1)
                        logger.info(fullPath);
                        if (client != null) {
                            downloadAllJnxxFileNotDir(client, tempAjCode, tempJnxxNo);

                            String destSignPdfPath = BasicFileUtil.getMakeStandardFilePath(BusinessUtil.getRootTempPath(), BasicStringUtil.getRandomTimeString(4) + ".pdf");//------getMakeFilePath需要改动。取名不要用System.currentTimeMillis()。 去掉systemConfigMgr.getConfigString，需要用基类获取ROOTpath
                            if (BusinessUtil.certPdf(fullPath, destSignPdfPath, jnxxNo)) {
                                if (appendFileNoDir(client, ajCode, jnxxNo, mode, destSignPdfPath)) {
                                    logger.info("------------------案卷目录上传文件成功！");
                                    BasicFileUtil.deleteFile(fullPath);
                                    BasicFileUtil.deleteFile(destSignPdfPath);
                                    if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD01 = FIELD01 || '_bak' WHERE AJ_CODE = '" + tempAjCode + "'")) {
                                        logger.info("临时留痕案卷作废成功！！");
//                                        logger.info("临时留痕案卷作废成功!!!");
                                    } else {
                                        logger.info("临时留痕案卷作废失败！！");
//                                        logger.info("临时留痕案卷作废失败!!!");
                                    }
                                } else {
                                    logger.info("------------------案卷目录上传文件失败！");
//                                    logger.info("案卷目录上传文件失败！");
                                }
                            } else {
                                logger.info("签章失败了！原文件路径为fullPath：" + fullPath);
                            }
                            client.disConnectServer();
                        } else {
                            logger.info("------------------文档服务连接失败！");
//                            logger.info("文档服务连接失败！");
                        }
                    } else {
                        logger.info("---------创建留痕目录失败！！！");
//                        logger.info("---------创建留痕目录失败！！！");
                    }
                } else {
                    logger.info("---------留痕目录已存在！！！");
//                    logger.info("---------留痕目录已存在！！！");
                }
            } else {
                logger.info("----------没有对应的留痕PDF文件！！");
//                logger.info("----------没有对应的留痕PDF文件！！！");
            }
        } else {
            logger.info("----------没有临时留痕案卷");
//            logger.info("----------没有临时留痕案卷");
        }
    }

//    public boolean appendLiuhenFile() {
//        boolean isSucess = false;
//
//        return isSucess;
//    }

    /*public static String getAjTypeByBusiness(String business_code) { ---转入基类中
        String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + business_code + "')";
        String ajType = DBExecuteMgr.getFirstSQLFieldValue(getAjTypeSql);
        if (BasicStringUtil.isNotNullString(ajType)) {
            return ajType;
        }
        return null;
    }*/

   /* public static String getAjCode(String ajType, String field01, String aj_branch) { //---转入基类中
        String getAjCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'AND AJ_TYPE = '" + ajType + "'AND AJ_BRANCH= '" + aj_branch + "'";
        String ajCode = DBExecuteMgr.getFirstSQLFieldValue(getAjCodeSql);
        if (BasicStringUtil.isNotNullString(ajCode)) {
            return ajCode;
        }
        return null;
    }*/

    /*public static docClient getServiceCon() { ---转入基类中
        String ip = systemConfigMgr.getConfigString("svrAddr");
        int port = Integer.parseInt(systemConfigMgr.getConfigString("svrPort"));
        String name = systemConfigMgr.getConfigString("svrUser");
        String passwd = systemConfigMgr.getConfigString("svrPassword");
        docClient client = new docClient();
        if (client.connectServer(ip, port, name, passwd)) {
            return client;
        }
        return null;
    }*/

    /*public static String getSysYear() {   //---转入基类中
        Calendar date = Calendar.getInstance();
        String year = String.valueOf(date.get(1));
        return year;
    }*/

    public static void downloadAllJnxxFileNotDir(docClient client, String ajCode, String jnxxNo) {
        String filePath = BusinessUtil.getRootTempPath();
        client.setLocalDirectory(filePath);

        boolean loadAllJnxxFile = client.loadAllJnxxFileNotDirectory(ajCode, jnxxNo);
        logger.info(loadAllJnxxFile);
    }

    public static boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode, String fullPath) {
        boolean flag = false;
        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(fullPath)) {
                logger.info("文件上传成功！");
                flag = true;
            } else {
                logger.info("文件上传失败！" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("打开案卷失败！" + client.getMessage());
        }
        return flag;
    }

	

    /*public static boolean certPdf(String newPdfPathA, String signPdfB, String pdfJnxxNo) {
        boolean bRet = false;

        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");

        String selectCertNoSql = "SELECT CERT_SN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + pdfJnxxNo;
        String certSN = DBExecuteMgr.getFirstSQLFieldValue(selectCertNoSql);
        if (BasicStringUtil.isNullString(certSN)) {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            if (BasicStringUtil.isNotNullString(certSN)) {
                String[] split = certSN.split(",");
                for (int i = 0; i < split.length; i++) {
                    byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPathA));

                    logger.info("签章规则编号:" + split[i]);

                    ChannelMessage pdfSign = anySignClientTool.pdfSign(split[i], pdfBty);

                    logger.info("签章状态码：" + pdfSign.getStatusCode());
                    logger.info("签章状态信息：" + pdfSign.getStatusInfo());

                    if ("200".equals(pdfSign.getStatusCode())) {
                        ClientUtil.writeByteArrayToFile(new File(signPdfB), pdfSign.getBody());
                        bRet = true;
                    } else {
                        bRet = false;
                        break;
                    }
                }
            } else {
                logger.info("签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bRet;
    }*/
}