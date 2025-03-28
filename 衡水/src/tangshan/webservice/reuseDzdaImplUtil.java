package tangshan.webservice;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.taskdefs.Zip;
import org.apache.tools.ant.types.FileSet;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import tangshan.utils.FuncUtil;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class reuseDzdaImplUtil {

    private Logger logger = Logger.getLogger(reuseDzda.class.getName());

    /**
     * 档案复用功能，档案系统将该流水对应的档案文件数据，直接返回给业务系统。
     *
     * @param field01
     * @param businessCode
     * @return
     */
    public DataHandler getReuserDzdaResult(String field01, String businessCode) {
        Map resultMap = new HashMap();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        // 获取案卷数据，并
        String ajCode = getAjCode(field01, businessCode, dbTran);
        if (BasicStringUtil.isNotNullString(ajCode)) {
            // 判断是否有文件数据
            if (existAjxxFile(ajCode, dbTran)) {
                // 获取文件数据
                DataHandler dataHandler = getReturnDatahandler(field01, businessCode, ajCode, dbTran, resultMap);
                if (dataHandler != null) {
                    logger.info("操作结束了！");

//					resultMap.put("code", "1");
//					resultMap.put("message", "成功返回压缩包数据！");
//					resultMap.put("zipbytebase", retStr);
//
//					JSONObject jsob = new JSONObject();
//					jsob.putAll(resultMap);
//					return jsob.toString();
                    return dataHandler;
                } else {
                    logger.error("操作失败了，未成功获取到文件数据！");
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "操作失败了，未成功获取到文件数据！");
                    }
                }

            } else {
                logger.error("档案系统并没有该档案资料文件！");
                resultMap.put("message", "档案系统并没有该档案资料文件！");
            }
        } else {
            logger.error("档案系统并没有该档案！");
            resultMap.put("message", "档案系统并没有该档案！");
        }
//		resultMap.put("code", "0");

        DataHandler errResultDataHandler = getErrResultDataHandler(field01, businessCode, resultMap);
        return errResultDataHandler;
    }


    private DataHandler getErrResultDataHandler(String field01, String businessCode, Map resultMap) {
        String rootTempDir = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", (field01 + "-" + System.currentTimeMillis()));
        if (BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.deleteFolder(rootTempDir);
            BasicFileUtil.makeDirectory(rootTempDir);
        }

        String zipFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, field01 + ".zip");
        if (downloadResultFile(field01, businessCode, resultMap, rootTempDir)) {
            if (BasicFileUtil.isExistFile(zipFilePath)) {
                DataHandler dataHandler = getHandleFromZip(zipFilePath);
                return dataHandler;
            } else {
                logger.error("生成zip包失败了！");
            }
        } else {
            logger.error("操作失败了！");
        }
        return null;

    }

    private DataHandler getReturnDatahandler(String field01, String businessCode, String ajCode, DBExecuteTranMgr dbTran, Map resultMap) {
        String rootTempDir = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", (field01 + "-" + System.currentTimeMillis()));
        if (BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.deleteFolder(rootTempDir);
        }

        String zipFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, field01 + ".zip");
        if (downloadFile(field01, businessCode, ajCode, dbTran, resultMap, rootTempDir)) {
            logger.info("文件下载并打包成功");

            if (BasicFileUtil.isExistFile(zipFilePath)) {

                DataHandler dataHandler = getHandleFromZip(zipFilePath);
                if (dataHandler != null) {
                    return dataHandler;
                }

//				byte[] retByte = getBytes(zipFilePath);
//				if (retByte != null)
//				{
//					logger.info("压缩包文件打包并转byte成功！");
//					// 对字节数组Base64编码
////					BASE64Encoder encoder = new BASE64Encoder();
////					// 返回 Base64 编码过的字节数组字符串
////					return encoder.encode(retByte);
//
//					System.out.println("-----------------------:"+retByte.length);
//					String encodeBase64String = Base64.encodeBase64String(retByte);
//					return encodeBase64String;
//
//				} else
//				{
//					logger.error("将压缩包转byte失败了！field01:" + field01);
//					resultMap.put("message", "将压缩包转byte失败了！field01:" + field01);
//				}
            } else {
                resultMap.put("message", "压缩包文件并不存在！field01:" + field01);
                logger.error("压缩包文件并不存在！field01:" + field01);
            }
        } else {
            logger.error("下载打包文件操作失败了！field01:" + field01);
            if (resultMap.isEmpty()) {
                resultMap.put("message", "下载打包文件操作失败了！field01:" + field01);
            }
        }

        return null;
    }


    private DataHandler getHandleFromZip(String filePath) {
        //文件转datahandler
        // filePath 文件所处绝对路径
        DataHandler dataHandler = new DataHandler(new FileDataSource(new File(filePath)));
        return dataHandler;
    }

    private boolean downloadFile(String field01, String businessCode, String ajCode, DBExecuteTranMgr dbTran, Map resultMap, String rootTempDir) {
        boolean bRet = false;

        String jnxxSql = "SELECT * FROM  WHERE AJ_CODE = '" + ajCode + "' AND FILE_NUM > 0";

        String fileSql = "";
        Map fileMap = new HashMap();
        Map fileMapCell = null;
        Map jnxxMap = dbTran.ExecuteSelectAllSQL(jnxxSql);
        Map jnxxMapCell = null;
        Element rootReturn = DocumentHelper.createElement("root");
        Document document = DocumentHelper.createDocument(rootReturn);
        rootReturn.addElement("businesscode").addText(businessCode);
        rootReturn.addElement("ywlsh").addText(field01);
        rootReturn.addElement("code").addText("1");
        rootReturn.addElement("message").addText("获取档案成功");

//		String rootTempDir = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", field01);1
        if (!BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.makeDirectory(rootTempDir);
        }
        Element docsEle = rootReturn.addElement("docs");

        docClient client = FuncUtil.getDocClient();
        if (client != null) {
            logger.info("文档服务器连接成功");
            for (int i = 1; i < jnxxMap.size(); i++) {
                jnxxMapCell = (Map) jnxxMap.get(String.valueOf(i));
                String jnxxNo = (String) jnxxMapCell.get("JNXX_NO");
                Element docE = docsEle.addElement("doc");

                docE.addElement("mlxh").addText((String) jnxxMapCell.get("ITEM_ORDER"));
                docE.addElement("mlmc").addText((String) jnxxMapCell.get("JNXX_TITLE"));
                docE.addElement("mlbh").addText((String) jnxxMapCell.get("JNXX_NO"));
                docE.addElement("cjys").addText((String) jnxxMapCell.get("FILE_NUM"));
                Element docEfile = docE.addElement("images");

                if (!BasicFileUtil.isExistFolder(BasicFileUtil.getMakeFilePath(rootTempDir, jnxxNo))) {
                    BasicFileUtil.makeDirectory(BasicFileUtil.getMakeFilePath(rootTempDir, jnxxNo));
                }

                client.setLocalDirectory(BasicFileUtil.getMakeFilePath(rootTempDir, (String) jnxxMapCell.get("JNXX_NO")));
                if (client.openDocument(ajCode, (String) jnxxMapCell.get("JNXX_NO"), 1)) {
                    logger.info("field01:" + field01 + "打开案卷成功！AJ_CODE:" + ajCode);
                    fileSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO = '{:JNXX_NO}' order by aj_code,jnxx_no,page_no";
                    fileMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(fileSql, jnxxMapCell));

                    String endName = "";
                    for (int j = 1; j < fileMap.size(); j++) {
                        fileMapCell = (Map) fileMap.get(String.valueOf(j));

                        endName = (String) fileMapCell.get("FILE_NAME");
                        endName = endName.substring(endName.lastIndexOf("."));

                        String newFileName = "image[" + (String) fileMapCell.get("PAGE_NO") + "]-" + (String) fileMapCell.get("JNXX_NO") + endName;
                        String nXmlFilename = newFileName + "||||" + (String) fileMapCell.get("SIGN_DATA");
//						if (client.loadFile(BasicNumberUtil.getNumber((String) fileMapCell.get("PAGE_NO")), (String) fileMapCell.get("FILE_NAME")))
                        if (client.loadFile(BasicNumberUtil.getNumber((String) fileMapCell.get("PAGE_NO")), newFileName)) {
                            logger.info("field01:" + field01 + "单个目录文件下载成功，file_count:" + j);
                            docEfile.addElement("wjmc").addText(nXmlFilename);
                            bRet = true;

                        } else {
                            logger.error("field01:" + field01 + ";下载失败：" + client.getMessage());
                            if (resultMap.isEmpty()) {
                                resultMap.put("message", "field01:" + field01 + ";下载失败：" + client.getMessage());
                            }
                            bRet = false;
                            break;
                        }
                    }

                    client.closeDocument();

                } else {
                    logger.error("打开案卷失败！" + "field01:" + field01 + ";打开案卷失败：" + client.getMessage());
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "field01:" + field01 + ";打开案卷失败：" + client.getMessage());
                    }
                    bRet = false;
                    break;
                }

                if (!bRet) {
                    logger.error("操作失败了！");
                    break;
                }

            }

            client.disConnectServer();

        } else {
            logger.error("文档服务器连接失败：" + client.getMessage());
            if (resultMap.isEmpty()) {
                resultMap.put("message", "压缩失败,field01:" + field01 + ";文档服务器连接失败：" + client.getMessage());
            }
            bRet = false;
            return false;
        }

        String returnXml = "";
        if (bRet) {
            bRet = false;
            returnXml = document.asXML();
            String xmlFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, "FLZLLB.xml");
            String zipFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, field01 + ".zip");
            new File(xmlFilePath);
            if (BasicFileUtil.writeFileString(xmlFilePath, returnXml, "utf-8")) {
                logger.info("写xml文件成功");
                logger.info("--------------------rootTempDir:" + rootTempDir + ";zipFilePath:" + zipFilePath);
                if (zip(rootTempDir, zipFilePath)) {
                    logger.info("压缩成功");
                    bRet = true;
                } else {
                    logger.error("压缩失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "压缩失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                    }
                }
            } else {
                logger.error("写xml文件失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                if (resultMap.isEmpty()) {
                    resultMap.put("message", "写xml文件失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                }
            }
        }
        return bRet;
    }


    private boolean downloadResultFile(String field01, String businessCode, Map resultMap, String rootTempDir) {
        boolean bRet = false;


        Element rootReturn = DocumentHelper.createElement("root");
        Document document = DocumentHelper.createDocument(rootReturn);
        rootReturn.addElement("businesscode").addText(businessCode);
        rootReturn.addElement("ywlsh").addText(field01);
        rootReturn.addElement("code").addText("0");

        String message = (String) resultMap.get("message");
        if (BasicStringUtil.isNullString(message)) {
            message = "接口调用失败了，具体原因不明！";
        }
        rootReturn.addElement("message").addText(message);

        if (!BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.makeDirectory(rootTempDir);
        }

        String returnXml = document.asXML();


        String xmlFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, "FLZLLB.xml");
        String zipFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, field01 + ".zip");
        new File(xmlFilePath);
        if (BasicFileUtil.writeFileString(xmlFilePath, returnXml, "utf-8")) {
            logger.info("接口调用失败后，写xml文件成功");
            logger.info("--------------------rootTempDir:" + rootTempDir + ";zipFilePath:" + zipFilePath);
            if (zip(rootTempDir, zipFilePath)) {
                logger.info("接口调用失败后，压缩成功");
                bRet = true;
            } else {
                logger.error("接口调用失败后，压缩失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                if (resultMap.isEmpty()) {
                    resultMap.put("message", "接口调用失败后，压缩失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
                }
            }
        } else {
            logger.error("接口调用失败后，写xml文件失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
            if (resultMap.isEmpty()) {
                resultMap.put("message", "接口调用失败后，写xml文件失败,field01:" + field01 + ";xmlFilePath:" + xmlFilePath);
            }
        }


        return bRet;

    }

    public static boolean zip(String srcFolder, String destZipFilePath) {
        File file = new File(srcFolder);
        if (!file.exists()) {
            return false;
        }
        File srcdir = new File(srcFolder);

        Project prj = new Project();
        Zip zip = new Zip();

        zip.setProject(prj);
        zip.setDestFile(new File(destZipFilePath));

        zip.setEncoding("GBK");

        FileSet fileSet = new FileSet();
        fileSet.setProject(prj);
        fileSet.setDir(srcdir);

        zip.addFileset(fileSet);
        try {
            zip.execute();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    private byte[] getBytes(String filePath) {
        byte[] buffer = null;

        FileInputStream fis = null;
        ByteArrayOutputStream bos = null;
        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);
            bos = new ByteArrayOutputStream(1000);
            byte[] b = new byte[1000];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            buffer = bos.toByteArray();
            fis.close();
            bos.close();
            bos.flush();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }


            if (bos != null) {
                try {
                    bos.flush();
                    bos.close();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

            }
        }
        return buffer;
    }

    private boolean existAjxxFile(String ajCode, DBExecuteTranMgr dbTran) {
        return dbTran.isExistsData("select aj_code from loan_main_file where aj_code ='" + ajCode + "'");
    }

    private String getAjCode(String field01, String businessCode, DBExecuteTranMgr dbTran) {
        String getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'))  ";
        String ajCode = dbTran.getFirstSQLFieldValue(getAjCodesql);
        if (BasicStringUtil.isNullString(ajCode)) {
            logger.error("sql:" + getAjCodesql);
        }
        return ajCode;

    }

}
