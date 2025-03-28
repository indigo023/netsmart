package netsmart.controller;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.message.ClientSignBean;
import cn.org.bjca.seal.esspdf.client.message.ClientSignMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.BlobField;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import netsmart.controller.util.DownloadFileUtil;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@CrossOrigin(origins = {"*"}, maxAge = 3600L, methods = {RequestMethod.POST, RequestMethod.GET})
@RequestMapping({"/netsmart/controller/docUKSignController"})
public class DocUKSignController {
    Logger logger = Logger.getLogger(getClass());

    @RequestMapping(value = {"/appendFile"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String appendFile(HttpServletRequest request, HttpServletResponse response) {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        String pdfBase = request.getParameter("pdfbase");
        String jdxx = request.getParameter("JDXX");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo + "    pdfBase:" + pdfBase.length() + "    jdxx:" + jdxx);
        Map<Object, Object> signMap = new TreeMap<>();
        DownloadFileUtil fileUtil = new DownloadFileUtil();
        String folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
        String pdfFile = fileUtil.baseToFile(pdfBase, BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".pdf"));
        String appendFile = "";
        this.logger.info("上传文件：" + pdfFile);
        DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(DocUKSignController.class.getName());
        if (!dbExecute.isExistsData("SELECT AJ_CODE FROM COMBINE_FILE_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' AND JDXX='" + jdxx + "'"))
            if (dbExecute.ExecuteUpdateOnlyoneSQL("INSERT INTO COMBINE_FILE_INFO(AJ_CODE,JNXX_NO,JDXX) VALUES('" + ajCode + "','" + jnxxNo + "','" + jdxx + "')")) {
                BlobField bolbfield = new BlobField();
                bolbfield.setBlobFilePath(pdfFile);
                DBExecuteMgr.UpdateBlobField("UPDATE COMBINE_FILE_INFO SET FILE_BASE=? WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' AND JDXX='" + jdxx + "'", bolbfield);
            }
        boolean flag = false;
        Map fieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT SIGN_FLAG,RULE_NUM,BANK_FLAG FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        if ("FH".equalsIgnoreCase(jdxx)) {
            String toDocPath = BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".pdf");
            try {
                byte[] pdfBty = ClientUtil.readFileToByteArray(new File(pdfFile));
                String ruleNum = (String) fieldMap.get("RULE_NUM");
                this.logger.info("签章规则编号:" + ruleNum);
                if (BasicStringUtil.isNotNullString(ruleNum)) {
                    String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
                    String port = systemConfigMgr.getConfigString("ca.pdfSignport");
                    this.logger.info("address:" + address + "   port:" + port);
                    AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.parseInt(port));
                    long begin = System.currentTimeMillis();
                    ChannelMessage message = anySignClientTool.pdfSign(ruleNum, pdfBty);
                    long end = System.currentTimeMillis();
                    System.out.println("********************运行时间:" + ((float) (end - begin) / 1000.0F) + "s");
                    System.out.println("状态码：" + message.getStatusCode());
                    System.out.println("状态信息：" + message.getStatusInfo());
                    if ("200".equals(message.getStatusCode())) {
                        ClientUtil.writeByteArrayToFile(new File(toDocPath), message.getBody());
                        appendFile = toDocPath;
                        this.logger.info("签章完成！" + appendFile);
                        flag = true;
                    } else {
                        this.logger.info("签章失败！");
                        signMap.put("code", "0");
                        signMap.put("message", "签章失败:" + message.getStatusInfo());
                        flag = false;
                    }
                } else {
                    this.logger.info("签章规则未配置！");
                    signMap.put("code", "0");
                    signMap.put("message", "签章规则未配置！");
                    flag = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            flag = true;
            appendFile = pdfFile;
            this.logger.info("不用签章！" + appendFile);
        }
        String bankFlag = (String) fieldMap.get("BANK_FLAG");
        if ("1".equalsIgnoreCase(bankFlag) && "YH".equalsIgnoreCase(jdxx)) {
            String ajBranch = DBExecuteMgr.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            String ruleNum = DBExecuteMgr.getFirstSQLFieldValue("SELECT RULE_NUM FROM BASIC_BRANCH_INFO WHERE CODE='" + ajBranch + "'");
//            String ruleNum = DBExecuteMgr.getFirstSQLFieldValue("SELECT RULE_NUM FROM BASIC_BRANCH_INFO WHERE CODE=(SELECT BRANCH_CODE FROM USERS WHERE NAME =(SELECT AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'))");

            try {
                byte[] pdfBty = ClientUtil.readFileToByteArray(new File(appendFile));
                this.logger.info("签章规则编号:" + ruleNum);
                if (BasicStringUtil.isNotNullString(ruleNum)) {
                    String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
                    String port = systemConfigMgr.getConfigString("ca.pdfSignport");
                    this.logger.info("address:" + address + "   port:" + port);
                    AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.parseInt(port));
                    long begin = System.currentTimeMillis();
                    ChannelMessage message = anySignClientTool.pdfSign(ruleNum, pdfBty);
                    long end = System.currentTimeMillis();
                    System.out.println("********************运行时间:" + ((float) (end - begin) / 1000.0F) + "s");
                    System.out.println("状态码：" + message.getStatusCode());
                    System.out.println("状态信息：" + message.getStatusInfo());
                    if ("200".equals(message.getStatusCode())) {
                        folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode, BasicStringUtil.getRandomTimeString(4) + ".pdf");
                        ClientUtil.writeByteArrayToFile(new File(folderPath), message.getBody());
                        appendFile = folderPath;
                        this.logger.info("签章完成！" + appendFile);
                        flag = true;
                    } else {
                        this.logger.info("签章失败！");
                        signMap.put("code", "0");
                        signMap.put("message", "签章失败:" + message.getStatusInfo());
                        flag = false;
                    }
                } else {
                    flag = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (flag && fileUtil.appendFile(ajCode, jnxxNo, appendFile)) {
            signMap.put("code", "1");
            signMap.put("message", "签字上传成功！");
            signMap.put("fileBase", fileUtil.getBaseFromFile(appendFile));

            if ("FH".equalsIgnoreCase(jdxx)) {
                heBingPdf(ajCode, fileUtil);
            }

        } else {
            signMap.put("code", "0");
            signMap.put("message", "签字上传失败！");
        }


        return JSONArray.fromObject(signMap).toString();
    }

    /**
     * 签名完成后合并贷款申请审批表pdf目录
     *
     * @param ajCode   档案编号
     * @param fileUtil 文件工具类
     */
    private void heBingPdf(String ajCode, DownloadFileUtil fileUtil) {
        String wjdm1 = "DKSQSPB";
        String wjdm2 = "DKSQSPB2";
        String jnxx_no1 = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE FILE_CODE='" + wjdm1 + "'");
        String jnxx_no2 = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE FILE_CODE='" + wjdm2 + "'");
        if (DBExecuteMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxx_no2 + "'")) {
            String filePath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
            String fileName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
            if (fileUtil.downloadFile(ajCode, jnxx_no2, filePath, fileName)) {
                filePath = BasicFileUtil.getMakeStandardFilePath(filePath, fileName);
            }
            docClient client = getDocClient();
            if (client != null) {
                if (client.openDocument(ajCode, jnxx_no1, 1)) {
                    if (client.appendFile(filePath)) {
                        logger.info("贷款申请审批表合并成功！");
                        client.deleteDocument(ajCode, jnxx_no2);
                    } else {
                        logger.error("贷款申请审批表合并失败！" + client.getMessage());
                    }
                    client.closeDocument();
                } else {
                    logger.error("贷款申请审批表合并打开案卷目录失败！" + client.getMessage());
                }
                client.disConnectServer();
            } else {
                logger.error("文档服务器连接失败");
            }
            BasicFileUtil.deleteFile(filePath);
        }

    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    @RequestMapping(value = {"/genClientSign"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String genClientSign(HttpServletRequest request) throws Exception {
        String signDataJson = request.getParameter("signDataJson");
        System.out.println("状态码：" + signDataJson);
        String ip = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        this.logger.info("ip:" + ip + "   port:" + port);
        AnySignClientTool anySignClientTool = null;
        try {
            anySignClientTool = new AnySignClientTool(ip, Integer.parseInt(port));
        } catch (Exception e) {
            this.logger.error("连接CA失败！", e);
        }
        if (anySignClientTool != null) {
            anySignClientTool.setTimeout(10000);
            anySignClientTool.setRespTimeout(10000);
        }
        ChannelMessage message = anySignClientTool.genClientSign(signDataJson);
        System.out.println("状态码：" + message.getStatusCode());
        System.out.println("状态信息：" + message.getStatusInfo());
        Map<Object, Object> signMap = new TreeMap<>();
        if ("200".equals(message.getStatusCode())) {
            DownloadFileUtil fileUtil = new DownloadFileUtil();
            String folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4));
            List<ClientSignBean> signBeanList = message.getClientSignList();
            for (ClientSignBean beanObj : signBeanList) {
                String newPdfFile = BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".pdf");
                ClientUtil.writeByteArrayToFile(new File(newPdfFile), beanObj.getPdfBty());
                signMap.put("code", "200");
                signMap.put("message", "获取成功！");
                signMap.put("fileBase", fileUtil.getBaseFromFile(newPdfFile));
            }
        } else {
            signMap.put("code", message.getStatusCode());
            signMap.put("message", message.getStatusInfo());
        }
        return JSONArray.fromObject(signMap).toString();
    }

    @RequestMapping(value = {"/getSignDigest"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String getSignDigest(HttpServletRequest request, HttpServletResponse response) {
        String signCert = request.getParameter("signCert");
        String sealImg = request.getParameter("sealImg");
        String fileBase = request.getParameter("fileBase");
        String jnxxNo = request.getParameter("JNXX_NO");
        String signType = request.getParameter("signType");
        DownloadFileUtil fileUtil = new DownloadFileUtil();
        String folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", jnxxNo);
        String pdfFile = fileUtil.baseToFile(fileBase, BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".pdf"));
        this.logger.info("pdfFile:" + pdfFile);
        String keyWord = "";
        float sealWidth = 0;
        float sealHeight = 0;
        if ("0".equalsIgnoreCase(signType)) {
            keyWord = DBExecuteMgr.getFirstSQLFieldValue("SELECT JBR_KEYWORD FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        } else if ("1".equalsIgnoreCase(signType)) {
            keyWord = DBExecuteMgr.getFirstSQLFieldValue("SELECT FR_KEYWORD FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
            sealWidth = 80;
            sealHeight = 80;
        } else if ("2".equalsIgnoreCase(signType)) {
            keyWord = DBExecuteMgr.getFirstSQLFieldValue("SELECT CS_KEYWORD FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        } else if ("3".equalsIgnoreCase(signType)) {
            keyWord = DBExecuteMgr.getFirstSQLFieldValue("SELECT FS_KEYWORD FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        }
        this.logger.info("keyWord:" + keyWord + "   sealWidth:" + sealWidth + "   sealHeight:" + sealHeight);
        List<ClientSignMessage> clientSignMessages = new ArrayList<>();
        ClientSignMessage clientSignMessage = new ClientSignMessage();
        byte[] pdfBty = null;
        try {
            pdfBty = ClientUtil.readFileToByteArray(new File(pdfFile));
        } catch (IOException e) {
            this.logger.error("读取待签字文件失败！", e);
        }
        String moveType = "3";
        String searchOrder = "1";
        clientSignMessage.setRuleType("1");
        clientSignMessage.setKeyword(keyWord);
        clientSignMessage.setMoveType(moveType);
        clientSignMessage.setSearchOrder(searchOrder);
        clientSignMessage.setPdfBty(pdfBty);
        clientSignMessage.setFileUniqueId(BasicStringUtil.getRandomTimeString(4));
        clientSignMessage.setMoveSize(10);
        clientSignMessages.add(clientSignMessage);
        String ip = systemConfigMgr.getConfigString("ca.pdfSignaddress");
        String port = systemConfigMgr.getConfigString("ca.pdfSignport");
        this.logger.info("ip:" + ip + "   port:" + port);
        AnySignClientTool anySignClientTool = null;
        try {
            anySignClientTool = new AnySignClientTool(ip, Integer.parseInt(port));
        } catch (Exception e) {
            this.logger.error("连接CA失败！", e);
        }
        anySignClientTool.setTimeout(10000);
        anySignClientTool.setRespTimeout(10000);
        System.out.println(anySignClientTool);
        ChannelMessage message = null;
        try {
            message = anySignClientTool.genClientSignDigest(clientSignMessages, signCert, sealImg, sealWidth, sealHeight);
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("调用CA接口失败！", e);
        }
        System.out.println("状态码：" + message.getStatusCode());
        System.out.println("状态信息：" + message.getStatusInfo());
        Map<Object, Object> signMap = new TreeMap<>();
        if (message.getStatusCode().equals("200")) {
            String newPdfFile = fileUtil.baseToFile(fileBase, BasicFileUtil.getMakeStandardFilePath(folderPath, BasicStringUtil.getRandomTimeString(4) + ".pdf"));
            try {
                ClientUtil.writeByteArrayToFile(new File(newPdfFile), message.getBody());
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println("状态信息：" + new String(message.getBody()));
            signMap.put("code", "200");
            signMap.put("message", "获取成功！");
            signMap.put("data", new String(message.getBody()));
        } else {
            signMap.put("code", message.getStatusCode());
            signMap.put("message", message.getStatusInfo());
        }
        return JSONArray.fromObject(signMap).toString();
    }

    @RequestMapping(value = {"/processRollback"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String processRollback(HttpServletRequest request) {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        String jdxx = request.getParameter("JDXX");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo + "    jdxx:" + jdxx);
        Map<Object, Object> signMap = new TreeMap<>();
        DownloadFileUtil fileUtil = new DownloadFileUtil();
        String filePath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), BasicStringUtil.getRandomTimeString(4) + ".pdf");
        BlobField bolbfield = new BlobField();
        bolbfield.setBlobFilePath(filePath);
        bolbfield = DBExecuteMgr.SelectBlobField("SELECT FILE_BASE FROM COMBINE_FILE_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' AND JDXX='" + jdxx + "'", bolbfield);
        if (BasicStringUtil.isNotNullString(filePath) && BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0L) {
            signMap.put("filebase", fileUtil.getBaseFromFile(filePath));
            signMap.put("code", "1");
            signMap.put("msg", "未记录上一流程文件！");
        } else {
            signMap.put("code", "0");
            signMap.put("msg", "未记录上一流程文件！");
        }
        return JSONArray.fromObject(signMap).toString();
    }
}
