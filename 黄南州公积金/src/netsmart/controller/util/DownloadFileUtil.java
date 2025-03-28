package netsmart.controller.util;

import basic.*;
import cn.org.bjca.anysign.components.bean.message.ExternalAnyWriteInfo;
import cn.org.bjca.anysign.components.bean.message.ExternalEncryptPackageInfo;
import cn.org.bjca.anysign.components.bean.message.MessageBodyReference;
import cn.org.bjca.common.model.DocumentExtType;
import cn.org.bjca.common.model.GeneratePDFInfo;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.DBExecuteTranInterface;
import docftp.javaclient.docClient;
import junit.framework.Assert;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public class DownloadFileUtil {
    private static final Logger logger = Logger.getLogger(DownloadFileUtil.class.getName());

    public boolean appendFile(String ajCode, String jnxxNo, String filePath) {
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            client.cleanDocument(ajCode, jnxxNo);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (client.appendFile(filePath)) {
                    flag = true;
                } else {
                    logger.info("文件上传失败！" + client.getMessage());
                }
                client.closeDocument();
            } else {
                logger.info("打开案卷目录失败！" + client.getMessage());
            }
            client.disConnectServer();
        } else {
            logger.info("文档服务器连接失败");
        }
        return flag;
    }

    public String baseToFile(String base64Content, String filePath) {
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            byte[] decode = Base64.getDecoder().decode(base64Content);
            ByteArrayInputStream byteInputStream = new ByteArrayInputStream(decode);
            bis = new BufferedInputStream(byteInputStream);
            File file = new File(filePath);
            File path = file.getParentFile();
            if (!path.exists())
                path.mkdirs();
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);
            byte[] buffer = new byte[1024];
            int length = bis.read(buffer);
            while (length != -1) {
                bos.write(buffer, 0, length);
                length = bis.read(buffer);
            }
            bos.flush();
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bis != null)
                    bis.close();
                if (bos != null)
                    bos.close();
                if (fos != null)
                    fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "";
    }

    public boolean downloadFile(String ajCode, String jnxxNo, String filePath, String fileName) {
        boolean bRet = false;
        docClient clientUtil = getDocClient();
        if (clientUtil == null) {
            logger.info("文档服务器连接失败");
            return false;
        }
        logger.info("临时存放文件夹:" + filePath);
        if (!BasicFileUtil.isExistFolder(filePath))
            BasicFileUtil.makeDirectory(filePath);
        clientUtil.setLocalDirectory(filePath);
        if (clientUtil.openDocument(ajCode, jnxxNo, 1)) {
            if (clientUtil.loadFile(1, fileName)) {
                logger.info("下载成功！");
                bRet = true;
            } else {
                logger.info("下载失败！" + clientUtil.getMessage());
            }
            clientUtil.closeDocument();
        }
        clientUtil.disConnectServer();
        return bRet;
    }

    public String getBaseFromFile(String filePath) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FileInputStream fin = null;
        try {
            fin = new FileInputStream(filePath);
            byte[] bytes = new byte[1024];
            int read;
            while ((read = fin.read(bytes)) > 0)
                out.write(bytes, 0, read);
            bytes = out.toByteArray();
            fin.close();
            out.close();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fin != null)
                    fin.close();
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public boolean getnewPositionByKw(Map<String, String> oldPosiMap, int signedCount, String nextWidth) {
        boolean bRet = false;
        String Keyword = (String) oldPosiMap.get("Keyword");
        String KeywordIndex = (String) oldPosiMap.get("KeywordIndex");
        String XOffset = (String) oldPosiMap.get("XOffset");
        String YOffset = (String) oldPosiMap.get("YOffset");
        String Width = (String) oldPosiMap.get("Width");
        String Height = (String) oldPosiMap.get("Height");
        String signStr = "";
        if (BasicStringUtil.isNotNullString(KeywordIndex, XOffset, YOffset, Width, Height)) {
            String newSignLeft = String.valueOf(XOffset) + "+" + String.valueOf(signedCount) + "*(" + nextWidth + "+" + "(" + XOffset + "+" + Width + "))";
            logger.info("newSignLeft:" + newSignLeft);
            newSignLeft = BasicStringCalUtil.computeString(newSignLeft);
            logger.info("newSignLeft:" + newSignLeft);
            signStr = "Keyword=" + Keyword + ";KeywordIndex=" + KeywordIndex + ";XOffset=" + newSignLeft + ";YOffset=" + YOffset + ";Width=" + Width + ";Height=" + Height;
            if (BasicStringUtil.isNotNullString(signStr)) {
                oldPosiMap.put("signStr", signStr);
                bRet = true;
            }
        }
        return bRet;
    }

    public String getRootPath() {
        String classPath = DownloadFileUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classPath));
    }

    public boolean getSignPositionByKw(DBExecuteTranInterface dbTran, Map uuidMap, String ajCode, String jnxxNo) {
        boolean bRet = false;
        String relationName = (String) uuidMap.get("RELATION_NAME");
        logger.info("rsmemory.json.bjca.GetSignPdfAction.getSignPositionByKw.relationName:" + relationName);
        String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=1 AND RELATION_NAME='" + relationName + "'";
        logger.info("99999999999999999999999999999" + selSql);
        String getSql = "SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='{:RELATION_NAME}' AND SIGN_PDF_ID='" + jnxxNo + "'";
        String posiSql = "SELECT SIGN_POSITION,NEXT_WIDTH FROM COMBINE_KW_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER={:ITEM_ORDER}";
        Map relationMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(getSql, uuidMap));
        logger.info("relationMap:" + relationMap.toString());
        if (relationMap.size() > 0) {
            Map signedPersonMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(posiSql, relationMap));
            if (signedPersonMap.size() > 0) {
                String posiStr = (String) signedPersonMap.get("SIGN_POSITION");
                String nextWidth = (String) signedPersonMap.get("NEXT_WIDTH");
                int signedCount = dbTran.getRowCount(BasicParamString.getParseString(selSql, relationMap));
                logger.info("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&" + signedCount);
                Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);
                if (oldPosiMap.size() > 0)
                    if (getnewPositionByKw(oldPosiMap, signedCount, nextWidth)) {
                        uuidMap.put("signStr", oldPosiMap.get("signStr"));
                        uuidMap.putAll(signedPersonMap);
                        bRet = true;
                    }
            }
        }
        return bRet;
    }

    /**
     * @param txtFilePath 签名文件路径
     * @param newPdfPath  签名后pdf文件路径
     * @return 签名成功返回true，否则返回false
     */
    public boolean signPdf1(String txtFilePath, String newPdfPath) {
        boolean bRet = false;
        String add = systemConfigMgr.getConfigString("ca.address");
        String port = systemConfigMgr.getConfigString("ca.port");
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(add, Integer.parseInt(port));
            byte[] encDataBty = ClientUtil.readFileToByteArray(new File(txtFilePath));
            long begin = System.currentTimeMillis();
            ChannelMessage message = anySignClientTool.anyWriteEncPackage(encDataBty);
            long end = System.currentTimeMillis();
            System.out.println("********************运行时间:" + ((float) (end - begin) / 1000.0F) + "s");
            System.out.println("状态码：" + message.getStatusCode());
            System.out.println("状态信息：" + message.getStatusInfo());
            Assert.assertEquals("200", message.getStatusCode());
            if ("200".equals(message.getStatusCode())) {
                System.out.println("成功,PDF保存路径:" + newPdfPath);
                List<MessageBodyReference> messageBodyReferenceList = message.getMessageBodyReferenceList();
                MessageBodyReference messageBodyReference = null;
                for (int i = 0; i < messageBodyReferenceList.size(); i++) {
                    messageBodyReference = messageBodyReferenceList.get(i);
                    ClientUtil.writeByteArrayToFile(new File(newPdfPath), messageBodyReference.getFileBty());
                    bRet = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bRet;
    }


    public static boolean signPdf(String secretFilePath, String oldPdfPath, String newPdfPath) {
        boolean bRet = false;

        logger.info("加密包文件:" + secretFilePath);
        logger.info("源PDF文件:" + oldPdfPath);
        logger.info("新PDF文件:" + newPdfPath);
        try {
            String add = systemConfigMgr.getConfigString("ca.address");
            String port = systemConfigMgr.getConfigString("ca.port");
            String Channel = systemConfigMgr.getConfigString("ca.Channel");
            AnySignClientTool anySignClientTool = new AnySignClientTool(add, Integer.parseInt(port));
            List<ExternalAnyWriteInfo> externalAnyWriteInfoList = new ArrayList<>();
            byte[] encDataBty = ClientUtil.readFileToByteArray(new File(secretFilePath));
            ExternalAnyWriteInfo externalAnyWriteInfo = new ExternalAnyWriteInfo();
            externalAnyWriteInfo.setChannel(Channel);
            ExternalEncryptPackageInfo encryptPackageInfo = new ExternalEncryptPackageInfo(encDataBty);
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(oldPdfPath));
            List<GeneratePDFInfo> generatePDFInfoList = new ArrayList<>();
            GeneratePDFInfo generatePDFInfo1 = new GeneratePDFInfo();
            generatePDFInfo1.setDocContent(pdfBty);
            generatePDFInfo1.setDocumentExtType(DocumentExtType.PDF);
            generatePDFInfoList.add(generatePDFInfo1);
            List<ExternalEncryptPackageInfo> encryptPackageInfoList = new ArrayList<>();
            encryptPackageInfoList.add(encryptPackageInfo);
            externalAnyWriteInfo.setEncryptPackageInfoList(encryptPackageInfoList);
            externalAnyWriteInfo.setGeneratePDFInfoList(generatePDFInfoList);
            externalAnyWriteInfoList.add(externalAnyWriteInfo);
            long begin = System.currentTimeMillis();
            ChannelMessage message = anySignClientTool.anyWritePDFSignFacade(externalAnyWriteInfoList);
            long end = System.currentTimeMillis();
            logger.info("********************运行时间:" + (end - begin) / 1000.0F + "s");
            logger.info("状态码：" + message.getStatusCode());
            logger.info("状态信息：" + message.getStatusInfo());
            Assert.assertEquals("200", message.getStatusCode());
            if ("200".equals(message.getStatusCode())) {
                logger.info("成功,PDF保存路径:" + newPdfPath);
                List<MessageBodyReference> messageBodyReferenceList = message.getMessageBodyReferenceList();
                MessageBodyReference messageBodyReference;
                for (MessageBodyReference o : messageBodyReferenceList) {
                    messageBodyReference = o;
                    ClientUtil.writeByteArrayToFile(new File(newPdfPath), messageBodyReference.getFileBty());
                }
                bRet = true;
            } else {
                logger.error(message.getStatusInfo());
                return false;
            }
        } catch (Exception ex) {
            logger.error("电子签名有误!");
        }
        return bRet;
    }


    public boolean signPdf(String txtFilePath, String newPdfPath) {
        boolean bRet = false;
        String add = systemConfigMgr.getConfigString("ca.address");
        String port = systemConfigMgr.getConfigString("ca.port");
        String Channel = systemConfigMgr.getConfigString("ca.Channel");
        logger.info("ip = " + add + " port = " + port + " Channel = " + Channel);
        try {
            AnySignClientTool anySignClientTool = new AnySignClientTool(add, Integer.parseInt(port));
            byte[] encDataBty = ClientUtil.readFileToByteArray(new File(txtFilePath));// 加密包
            List<ExternalAnyWriteInfo> externalAnyWriteInfoList = new ArrayList<>();
            ExternalEncryptPackageInfo encryptPackageInfo = new ExternalEncryptPackageInfo(encDataBty);
            ExternalAnyWriteInfo externalAnyWriteInfo = new ExternalAnyWriteInfo();
            externalAnyWriteInfo.setChannel(Channel);
            List<ExternalEncryptPackageInfo> encryptPackageInfoList = new ArrayList<>();
            encryptPackageInfoList.add(encryptPackageInfo);
            externalAnyWriteInfo.setEncryptPackageInfoList(encryptPackageInfoList);
            externalAnyWriteInfoList.add(externalAnyWriteInfo);
            long begin = System.currentTimeMillis();
            ChannelMessage message = anySignClientTool.anyWritePDFSignFacade(externalAnyWriteInfoList);
            long end = System.currentTimeMillis();
            System.out.println("********************运行时间:" + (end - begin) / 1000f + "s");
            System.out.println("状态码：" + message.getStatusCode());
            System.out.println("状态信息：" + message.getStatusInfo());
            org.junit.Assert.assertEquals("200", message.getStatusCode());
            if ("200".equals(message.getStatusCode())) {// 成功
                System.out.println("成功,PDF保存路径:" + newPdfPath);
                List<MessageBodyReference> messageBodyReferenceList = message.getMessageBodyReferenceList();
                MessageBodyReference messageBodyReference;
                for (MessageBodyReference bodyReference : messageBodyReferenceList) {
                    messageBodyReference = bodyReference;
                    ClientUtil.writeByteArrayToFile(new File(newPdfPath), messageBodyReference.getFileBty());
                }
                bRet = true;
            }
        } catch (Exception e) {
            logger.error("电子签名异常!", e);
            e.printStackTrace();
        }
        return bRet;
    }
}
