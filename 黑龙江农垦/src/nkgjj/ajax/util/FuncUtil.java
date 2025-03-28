package nkgjj.ajax.util;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import cn.biceng.service.IBicengRSASealService;
import cn.biceng.service.IBicengUserService;
import cn.biceng.service.impl.BiengRSASealServiceImpl;
import cn.biceng.service.impl.BiengUserServiceImpl;
import cn.biceng.util.FileUtil;
import cn.biceng.util.ParmUtil;
import cn.eseals.seal.data.SealInfo;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import sun.misc.BASE64Decoder;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FuncUtil {
    private final static Logger log = Logger.getLogger("netsmart.tzgjj.ajax.util.FuncUtil");
    private final Logger logger = Logger.getLogger(FuncUtil.class);
    IBicengUserService userService = new BiengUserServiceImpl();
    IBicengRSASealService sealService = new BiengRSASealServiceImpl();

    //获取root路径
    public static String getRootPath() {
        String classpath = FuncUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }


    public static Map<String, String> getStringToMap(String str) {

        // 根据&截取
        String[] strings = str.split("&");
        // 设置HashMap长度
//        int mapLength = strings.length;
//        Map<String, String> map = new HashMap<>(mapLength);
//        // 循环加入map集合
//        for (String string : strings) {
//            // 截取一组字符串
//            String[] strArray = string.split("=");
//            // strArray[0]为KEY strArray[1]为值
//            
//            map.put(strArray[0], strArray[1]);
//        }

        Map dataMap = new HashMap();
        for (int i = 0; i < strings.length; i++) {
            String a01 = strings[i];
            String aKey = a01.substring(0, a01.indexOf("="));
            String aValue = a01.substring(a01.indexOf("=") + 1, a01.length());
            dataMap.put(aKey, aValue);
        }


        return dataMap;
    }

    public static boolean makePath(String localPath) {
        boolean retFlag = false;
        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (BasicFileUtil.makeDirectory(localPath)) {
                retFlag = true;
            } else {
                log.error("创建文件存放路径失败了，localpath:" + localPath);
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    /*
     * 将base64串转为xml文件（需默认为utf-8编码）
     * base64Code：base串
     * targetPath：文件的全路径（要加上后缀如.xml）
     */
    public static void decoderBase64File(String base64Code, String targetPath) throws Exception {
        byte[] buffer = new BASE64Decoder().decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }

    //创建pdf文件夹，生成pdf文件
    public static boolean getPdfFile(DBExecuteTranMgr dbTran, String localPath, String fileName, Map xmlDataMap) {
        boolean retFlag = false;
        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (BasicFileUtil.makeDirectory(localPath)) {
                retFlag = true;
            } else {
                log.error("创建文件存放路径失败了，localpath:" + localPath);
            }
        } else {
            retFlag = true;
        }
        if (retFlag) {
            retFlag = false;
            String fileTypeCode = (String) xmlDataMap.get("FILE_TYPE");

            if (makeXmlPdfFile(dbTran, xmlDataMap, localPath, fileName, fileTypeCode)) {
                retFlag = true;
            } else {
                retFlag = false;
                log.info("pdf生成成功!生成的pdf位置在：path:" + BasicFileUtil.getMakeFilePath(localPath, fileName));
            }
        } else {
            log.info("文件夹创建失败了！");
        }

        return retFlag;
    }

    //生成pdf文件
    public static boolean makeXmlPdfFile(DBExecuteTranMgr dbTran, Map flzlGdMap, String localPath, String fileName, String typeCode) {
        String filePathName = BasicFileUtil.getMakeFilePath(localPath, fileName);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(typeCode);
        File outFile = new File(filePathName);
        log.info("----开始生成PDF文件002，FIELD01:" + flzlGdMap.get("FIELD01"));
        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);
        if (bRet) {
            log.info("----PDF生成成功了，FIELD01:" + flzlGdMap.get("FIELD01") + ";路径为：" + filePathName);
        } else {
            log.info("--------PDF生成失败了");
        }
        return bRet;
    }

    public static boolean deletereloaddata(String tablename, String ywlsh, String businessCode, DBExecuteTranMgr dbTran) {
        boolean retflag = false;
        String selsql = "";
        String updatsql = "";
        String uid = UUID.randomUUID().toString();
        if (BasicStringUtil.isNotNullString(businessCode)) {
            selsql = "select field01 from " + tablename + " where field01 ='" + ywlsh + "' and business_code = '" + businessCode + "' ";
            updatsql = "update " + tablename + " set field01 = field01||'" + uid + "_bak' where field01 = '" + ywlsh + "' and business_code = '" + businessCode + "'  ";
        } else {
            selsql = "select field01 from " + tablename + " where field01 ='" + ywlsh + "' ";
            updatsql = "update " + tablename + " set field01 = field01||'" + uid + "_bak' where field01 = '" + ywlsh + "'  ";
        }

        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selsql))) {
            if (dbTran.ExecuteUpdateOnlyoneSQL(updatsql)) {
                log.info("注释旧数据成功");
                retflag = true;
            } else {
                log.error("注释旧数据失败！tablename:" + tablename + "，updatsql:" + updatsql);
                return false;
            }
        } else {
            retflag = true;
        }

        return retflag;
    }

    public static boolean cleanFile(String ajCode) {
        boolean bRet = false;

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            bRet = client.scanCleanFile(ajCode);
        }

        return bRet;
    }

    //上传文件
    public static boolean appendAjxxFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath) {
        boolean bRet = false;

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            log.info("文档服务连接成功");

            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {
                // 设置工作路径。即指定待上传图片/文件所在的路径。
                client.setLocalDirectory(localPath);
                log.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, 1)) {
                    client.setFileDescUTF(fileDesc);
                    System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                    if (client.appendFile(fileName)) {
                        System.out.println(fileName + "上传成功");
                        bRet = true;
                    } else {
                        log.info("文件上传失败了：" + client.getMessage());
                    }
                } else {
                    log.info("打开案卷失败!" + client.getMessage());
                }
            } else {
                System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }

        return bRet;
    }

    public static boolean ajcleanDocuments(String ajCode, String jnxxNo) {

        boolean bRet = false;

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            log.info("文档服务连接成功");
            if (client.cleanDocument(ajCode, jnxxNo)) {
                bRet = true;
                log.info("删除旧文件成功，ajCode：" + ajCode + ",jnxxNo:" + jnxxNo);
            } else {
                log.info("删除旧文件失败了：" + client.getMessage());
            }

        } else {
            log.info("文档服务连接失败了。。。。");
        }

        return bRet;


    }

    public static boolean appendAjxxAndCleanFile(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName, String fileDesc, String localPath) {
        boolean bRet = false;

        docClient client = FuncUtil.getDocClient();

        if (client != null) {
            log.info("文档服务连接成功");

            String existData = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo);
            if (BasicStringUtil.isNotNullString(existData)) {
                if (client.cleanDocument(ajCode, jnxxNo)) {
                    // 设置工作路径。即指定待上传图片/文件所在的路径。
                    client.setLocalDirectory(localPath);
                    log.info("准备打开案卷：" + ajCode + "  目录：" + jnxxNo);
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        client.setFileDescUTF(fileDesc);
                        System.out.println("案卷：" + ajCode + "  目录：" + jnxxNo + "打开案卷成功");
                        if (client.appendFile(fileName)) {
                            System.out.println(fileName + "上传成功");
                            bRet = true;
                        } else {
                            log.info("文件上传失败了：" + client.getMessage());
                        }
                    } else {
                        log.info("打开案卷失败!" + client.getMessage());
                    }
                } else {
                    log.info("删除旧文件失败了：" + client.getMessage());
                }


            } else {
                System.out.println("案卷" + ajCode + "下不存在目录:" + jnxxNo);
            }
            client.closeDocument();
            client.disConnectServer();
        } else {
            log.info("文档服务连接失败了。。。。");
        }

        return bRet;
    }

    //获取文档服务
    public static docClient getDocClient() {
        docClient client = new docClient();

        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

//		String ip = docServerConfig.getConfigString("proxy.svrAddr");
//
//		int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("proxy.svrPort"));

        return client.connectServer(ip, port, "libo", "8080") ? client : null;
    }

    //创建目录（操作留痕）
    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_branch,aj_type from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();

            jnxxMap.put("JNXX_DATE", (String) ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            String itemOrder = dbTran.getFirstSQLFieldValue("SELECT (NVL(MAX(ITEM_ORDER),0)+1) FROM  WHERE AJ_CODE='" + ajCode + "'");
            jnxxMap.put("ITEM_ORDER", itemOrder);
            String insertSql = "insert into  (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}','{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                log.info("10080-创建存放报文签名文件的目录失败了，insertSql :" + insertSql);
            }
        } else {
            log.info("10081-案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }

        return retFlag;
    }

    public String getAjtypebyBusinessCode(String businessCode, DBExecuteTranMgr dbTran) {
        String ajType = "";
        String selsql = "select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code = '" + businessCode + "')";
        ajType = dbTran.getFirstSQLFieldValue(selsql);
        if (BasicStringUtil.isNullString(ajType)) {
            log.error("此业务类型没有配置！");
        }

        return ajType;
    }

    public boolean certPdf(DBExecuteTranMgr dbTran, String newPdfPath, String signPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;

        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        String certSN = dbTran.getFirstSQLFieldValue("SELECT CERT_SN FROM BS_TYPE_CODE_INFO WHERE TYPE_CODE = (SELECT FILE_TYPE_CODE FROM LOAN_MAIN_AJXXNAME WHERE ID =" + pdfTmpJnxxNo + ")");

        if (BasicStringUtil.isNullString(certSN)) {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }

        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));
            if (BasicStringUtil.isNotNullString(certSN)) {
                ChannelMessage pdfSign = anySignClientTool.pdfSign(certSN, pdfBty);

                log.info("66667-2-签章状态码：" + pdfSign.getStatusCode());
                log.info("666607-3-签章状态信息：" + pdfSign.getStatusInfo());

                if ("200".equals(pdfSign.getStatusCode())) {
                    ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());
                    bRet = true;
                }
            } else {
                log.info("66667-4-签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return bRet;
    }

    public boolean signPdf(DBExecuteTranMgr dbTran, String makeFilePath, String localPath, String newPdfFileName, String jnxxNo) {
        boolean flag;
        File file = new File(makeFilePath);
        // 将pdf文档转为byte[]
        byte[] pdfData = FileUtil.File2byte(file);
        // 从印章平台取章
        String UserId = "12345678";
        String url = "http://10.51.11.150:8080/SealServer/";
        String keyWord = "签章";
        String sealString = null;
        try {
            sealString = userService.getSealByMobile(UserId, url);
            // 将印章字符串转为SealInfo对象
            SealInfo info = ParmUtil.dealResSeal(sealString, "");
            // 用用户手机号和密码从平台取证书
            String userStr = userService.getPFXfromPersonalPlat(UserId, "a1234567", url);
            // 将字符串类型证书解析为byte[]
            byte[] cert = ParmUtil.dealResPfx(userStr);
            // 在pdf文档最后一页盖章
            byte[] end = sealService.pdfStampWithKeyWordBox(info, cert, "11111111", pdfData, keyWord, 1, 0f, 0f);
            // 将byte[]的pdf文档转为File
            FileUtil.byte2File(end, localPath, newPdfFileName);
            flag = true;
        } catch (Exception e) {
            flag = false;

            e.printStackTrace();


        }

        logger.info("pdf签章任务状态-----------"+flag);
        return flag;


    }

    public boolean certreocrd(DBExecuteTranMgr dbTran, String newPdfPath, String signPdf, String pdfTmpJnxxNo) {
        boolean bRet = false;

        String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");

        String certSN = dbTran.getFirstSQLFieldValue("SELECT CERT_SN FROM BS_TYPE_CODE_INFO WHERE jnxx_NO =" + pdfTmpJnxxNo);

        if (BasicStringUtil.isNullString(certSN)) {
            certSN = systemConfigMgr.getConfigString("ca.certSN");
        }
        log.info("本文件签章代码为:" + certSN);
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(newPdfPath));
            if (BasicStringUtil.isNotNullString(certSN)) {
                ChannelMessage pdfSign = anySignClientTool.pdfSign(certSN, pdfBty);

                log.info("66667-2-签章状态码：" + pdfSign.getStatusCode());
                log.info("666607-3-签章状态信息：" + pdfSign.getStatusInfo());

                if ("200".equals(pdfSign.getStatusCode())) {
                    ClientUtil.writeByteArrayToFile(new File(signPdf), pdfSign.getBody());
                    bRet = true;
                }
            } else {
                log.info("66667-4-签章规则编号未配置");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return bRet;
    }


}
