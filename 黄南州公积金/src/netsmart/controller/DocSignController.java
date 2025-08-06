package netsmart.controller;

import basic.BasicFileUtil;
import basic.BasicStringCalUtil;
import basic.BasicStringUtil;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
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
import java.io.UnsupportedEncodingException;
import java.util.*;

@Controller
@CrossOrigin(origins = {"*"}, maxAge = 3600L, methods = {RequestMethod.POST, RequestMethod.GET})
@RequestMapping({"/netsmart/controller/docSignController"})
public class DocSignController {
    Logger logger = Logger.getLogger(getClass());

    public static void main(String[] args) {
        Map<String, Object> map = new HashMap<>();
        map.put("a", "a");
        map.put("b", "b");
        System.out.println(map.get("a"));
        System.out.println(String.valueOf(map.get("c")));
        System.out.println(map.get("c").toString());

        System.out.println("123 = " + 123);
    }


    @RequestMapping(value = {"/appendFile"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String appendFile(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        String uuid = request.getParameter("UUID");
        String txtBase = request.getParameter("txtBase");
        String jdxx = request.getParameter("JDXX");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo + "    uuid:" + uuid + "    jdxx:" + jdxx);
        Map<Object, Object> signMap = new TreeMap<>();
        boolean flag = false;
        DownloadFileUtil fileUtil = new DownloadFileUtil();
        String folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
        String txtFile = BasicFileUtil.getMakeStandardFilePath(folderPath, String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".txt");
        BasicFileUtil.writeFileString(txtFile, txtBase, "UTF-8");
        this.logger.info("txtFile:" + txtFile);
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(DocSignController.class.getName());
        String toDocPath = BasicFileUtil.getMakeStandardFilePath(folderPath, String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
        Map fieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT SIGN_FLAG,RULE_NUM,BANK_FLAG FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
        String signFile = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode, String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
        if (!fileUtil.signPdf(txtFile, signFile)) {
            signMap.put("code", "0");
            signMap.put("message", "调用CA签字失败！");
            return JSONArray.fromObject(signMap).toString();
        }
        this.logger.info("signFile:" + signFile);
        String appendFile = "";
        String singFlag = (String) fieldMap.get("SIGN_FLAG");
        if ("1".equals(singFlag) && "FH".equalsIgnoreCase(jdxx)) {
            try {
                byte[] pdfBty = ClientUtil.readFileToByteArray(new File(signFile));
                String ruleNum = (String) fieldMap.get("RULE_NUM");
                this.logger.info("签章规则编号:" + ruleNum);
                if (BasicStringUtil.isNotNullString(ruleNum)) {
                    String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
                    String port = systemConfigMgr.getConfigString("ca.pdfSignport");
                    this.logger.info("address:" + address + "   port:" + port);
                    AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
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
            } catch (IOException e) {
                e.printStackTrace();
            } catch (NumberFormatException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            flag = true;
            appendFile = signFile;
            this.logger.info("不用签章！" + appendFile);
        }
        String bankFlag = (String) fieldMap.get("BANK_FLAG");
        if ("1".equalsIgnoreCase(bankFlag) && "YH".equalsIgnoreCase(jdxx)) {
            String ajBranch = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            String ruleNum = dbTranMgr.getFirstSQLFieldValue("SELECT RULE_NUM FROM BASIC_BRANCH_INFO WHERE CODE='" + ajBranch + "'");
//            String ruleNum = dbTranMgr.getFirstSQLFieldValue("SELECT RULE_NUM FROM BASIC_BRANCH_INFO WHERE CODE=(SELECT BRANCH_CODE FROM USERS WHERE NAME =(SELECT AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'))");

            try {
                byte[] pdfBty = ClientUtil.readFileToByteArray(new File(appendFile));
                this.logger.info("签章规则编号:" + ruleNum);
                if (BasicStringUtil.isNotNullString(ruleNum)) {
                    String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
                    String port = systemConfigMgr.getConfigString("ca.pdfSignport");
                    this.logger.info("address:" + address + "   port:" + port);
                    AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
                    long begin = System.currentTimeMillis();
                    ChannelMessage message = anySignClientTool.pdfSign(ruleNum, pdfBty);
                    long end = System.currentTimeMillis();
                    System.out.println("********************运行时间:" + ((float) (end - begin) / 1000.0F) + "s");
                    System.out.println("状态码：" + message.getStatusCode());
                    System.out.println("状态信息：" + message.getStatusInfo());
                    if ("200".equals(message.getStatusCode())) {
                        folderPath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode, String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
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
            } catch (IOException e) {
                e.printStackTrace();
            } catch (NumberFormatException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.logger.info("上传文件：" + appendFile);
        if (flag && fileUtil.appendFile(ajCode, jnxxNo, appendFile)) {
            if ("SQ".equalsIgnoreCase(jdxx)) {
                if (dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE COMBINE_PERSON_INFO SET SIGN_FLAG=1 WHERE UUID='" + uuid + "' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                    signMap.put("code", "1");
                    signMap.put("message", "签字上传成功！");
                    signMap.put("fileBase", fileUtil.getBaseFromFile(appendFile));
                } else {
                    signMap.put("code", "0");
                    signMap.put("message", "更新签字状态失败！");
                }
            } else {
                signMap.put("code", "1");
                signMap.put("message", "签字上传成功！");
                signMap.put("fileBase", fileUtil.getBaseFromFile(appendFile));
            }
        } else {
            signMap.put("code", "0");
            signMap.put("message", "签字上传失败！");
        }
        return JSONArray.fromObject(signMap).toString();
    }

    @RequestMapping(value = {"/backData"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String backData(HttpServletRequest request) throws UnsupportedEncodingException {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo);
        Map<Object, Object> signMap = new TreeMap<>();
        DownloadFileUtil fileUtil = new DownloadFileUtil();
        String filePath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
        String fileName = String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf";
        if (fileUtil.downloadFile(ajCode, jnxxNo, filePath, fileName)) {
            signMap.put("fileBase", fileUtil.getBaseFromFile(BasicFileUtil.getMakeStandardFilePath(filePath, fileName)));
            signMap.put("code", "1");
            signMap.put("message", "获取签字文件成功！");
        } else {
            signMap.put("code", "0");
            signMap.put("message", "获取签字文件失败！");
        }
        return JSONArray.fromObject(signMap).toString();
    }

    @RequestMapping(value = {"/getFile"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String getFile(HttpServletRequest request) throws UnsupportedEncodingException {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        String uuid = request.getParameter("UUID");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo + "    uuid:" + uuid);
        Map<Object, Object> signMap = new TreeMap<>();
        if (BasicStringUtil.isNotNullString(uuid)) {
            DBExecuteTranMgr dbExecute = new DBExecuteTranMgr(DocSignController.class.getName());
            String strSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER,JNXX_NO FROM COMBINE_PERSON_INFO WHERE UUID='" + uuid + "' AND AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo;
            Map uuidMap = DBExecuteMgr.getSelectSQLFieldMap(strSql);
            System.out.println(uuidMap);
            DownloadFileUtil fileUtil = new DownloadFileUtil();
            String filePath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
            String fileName = String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf";
            if (fileUtil.downloadFile(ajCode, jnxxNo, filePath, fileName)) {
                String itemOrder = dbExecute.getFirstSQLFieldValue("SELECT ITEM_ORDER FROM COMBINE_RELATION_POSITION WHERE RELATION_NAME='" + uuidMap.get("RELATION_NAME") + "' AND SIGN_PDF_ID='" + jnxxNo + "'");
                String posiSql = "SELECT SIGN_POSITION,NEXT_WIDTH FROM COMBINE_KW_POSITION WHERE SIGN_PDF_ID='" + jnxxNo + "' AND ITEM_ORDER=" + itemOrder;
                Map signedPersonMap = dbExecute.getSelectSQLFieldMap(posiSql);
                if (signedPersonMap.size() > 0) {
                    String posiStr = (String) signedPersonMap.get("SIGN_POSITION");
                    String nextWidth = (String) signedPersonMap.get("NEXT_WIDTH");
                    String selSql = "SELECT AJ_CODE,SIGN_NAME,ID_CARD,RELATION_NAME,SIGN_ORDER FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND SIGN_FLAG=1 AND RELATION_NAME='" + uuidMap.get("RELATION_NAME") + "' AND JNXX_NO='" + jnxxNo + "'";
                    int signedCount = dbExecute.getRowCount(selSql);
                    System.out.println(selSql + "     :" + signedCount);
                    Map oldPosiMap = BasicStringUtil.getParseMapString(posiStr);
                    if (oldPosiMap.size() > 0) {
                        String Keyword = (String) oldPosiMap.get("Keyword");
                        String KeywordIndex = (String) oldPosiMap.get("KeywordIndex");
                        String XOffset = (String) oldPosiMap.get("XOffset");
                        String YOffset = (String) oldPosiMap.get("YOffset");
                        String Width = (String) oldPosiMap.get("Width");
                        String Height = (String) oldPosiMap.get("Height");
                        if (BasicStringUtil.isNotNullString(KeywordIndex, XOffset, YOffset, Width, Height)) {
                            String newSignLeft = XOffset + "+" + signedCount + "*(" + nextWidth + "+" + Width + ")";
                            System.out.println("newSignLeft:" + newSignLeft);
                            newSignLeft = BasicStringCalUtil.computeString(newSignLeft);
                            System.out.println("newSignLeft:" + newSignLeft);
                            signMap.put("Keyword", Keyword);
                            signMap.put("KeywordIndex", KeywordIndex);
                            signMap.put("XOffset", newSignLeft);
                            signMap.put("YOffset", YOffset);
                            signMap.put("Width", Width);
                            signMap.put("Height", Height);
                        }
                        Map sqlFieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT JBR_SIGN,FR_SIGN,CS_SIGN,FS_SIGN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
                        signMap.put("jbrSign", sqlFieldMap.get("JBR_SIGN"));
                        signMap.put("frSign", sqlFieldMap.get("FR_SIGN"));
                        signMap.put("csSign", sqlFieldMap.get("CS_SIGN"));
                        signMap.put("fsSign", sqlFieldMap.get("FS_SIGN"));
                        signMap.put("fileBase", fileUtil.getBaseFromFile(BasicFileUtil.getMakeStandardFilePath(filePath, fileName)));
                        signMap.put("code", "1");
                        signMap.put("message", "获取待签字文件成功！");
                    }
                } else {
                    signMap.put("code", "0");
                    signMap.put("message", "签字位置未配置！");
                    this.logger.info("签字位置未配置！" + posiSql);
                }
            } else {
                signMap.put("code", "0");
                signMap.put("message", "获取签字文件失败！");
            }
        } else {
            DownloadFileUtil fileUtil = new DownloadFileUtil();
            String filePath = BasicFileUtil.getMakeStandardFilePath(fileUtil.getRootPath(), "temp", ajCode);
            String fileName = String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf";
            if (fileUtil.downloadFile(ajCode, jnxxNo, filePath, fileName)) {
                Map sqlFieldMap = DBExecuteMgr.getSelectSQLFieldMap("SELECT JBR_SIGN,FR_SIGN,CS_SIGN,FS_SIGN FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
                signMap.put("jbrSign", sqlFieldMap.get("JBR_SIGN"));
                signMap.put("frSign", sqlFieldMap.get("FR_SIGN"));
                signMap.put("csSign", sqlFieldMap.get("CS_SIGN"));
                signMap.put("fsSign", sqlFieldMap.get("FS_SIGN"));
                signMap.put("fileBase", fileUtil.getBaseFromFile(BasicFileUtil.getMakeStandardFilePath(filePath, fileName)));
                signMap.put("code", "1");
                signMap.put("message", "获取待签字文件成功！");
            }
        }
        return JSONArray.fromObject(signMap).toString();
    }

    @RequestMapping(value = {"/initData"}, produces = {"text/json;charset=UTF-8"})
    @ResponseBody
    public String initData(HttpServletRequest request) throws UnsupportedEncodingException {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("JNXX_NO");
        System.out.println("ajCode:" + ajCode + "    jnxxNo:" + jnxxNo);
        String getPersonSql = "SELECT UUID,ID_CARD,SIGN_NAME FROM COMBINE_PERSON_INFO WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND SIGN_FLAG=0 ORDER BY RELATION_NAME ASC";
        System.out.println("getPersonSql:" + getPersonSql);
        Map personMap = DBExecuteMgr.ExecuteSelectAllSQL(getPersonSql);
        List<Map<Object, Object>> list = new ArrayList();
        Map tmpMap = null;
        for (int i = 1; i < personMap.size(); i++) {
            tmpMap = (Map) personMap.get(String.valueOf(i));
            Map<Object, Object> dataMap = new HashMap<>();
            dataMap.put("id", tmpMap.get("UUID"));
            dataMap.put("idcard", tmpMap.get("ID_CARD"));
            dataMap.put("text", tmpMap.get("SIGN_NAME"));
            list.add(dataMap);
        }
        System.out.println(JSONArray.fromObject(list).toString());
        System.out.println("list:" + list);
        return JSONArray.fromObject(list).toString();
    }


}
