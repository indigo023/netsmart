package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class YwLiuhenEtl01 implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(YwLiuhenEtl01.class.getName());


    public boolean addJnxx(DBExecuteTranMgr dbTranMgr, String ajCode, String jnxxNo) {
        boolean flag = true;
        if (dbTranMgr.isExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
            flag = true;
        } else {
            Map ajxxMap = dbTranMgr.getSelectSQLFieldMap("SELECT AJ_YEAR,AJ_BRANCH,AJ_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
            Map jnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT ID,AJ_TYPE,NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_JNXX");
            dbField.addInsertField(new DbField("AJ_CODE", ajCode));
            dbField.addInsertField(new DbField("JNXX_NO", (String) jnxxMap.get("ID"), "NUMBER"));
            dbField.addInsertField(new DbField("ITEM_ORDER", (String) jnxxMap.get("ITEM_ORDER"), "NUMBER"));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) jnxxMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("AJ_DATE")));
            dbField.addInsertField(new DbField("JNXX_TITLE", (String) jnxxMap.get("NAME")));
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                flag = true;
            } else {
                this.logger.error("添加目录数据失败！");
                flag = false;
            }
        }
        return flag;
    }

    public boolean appendFile(String ajCode, String jnxxNo, String filePath) {
        boolean flag = false;
        docClient client = getDocClient();
        if (client != null) {
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (client.appendFile(filePath)) {
                    this.logger.info("------------文件上传成功");
                    flag = true;
                } else {
                    this.logger.info("------------文件上传失败");
                }
                client.closeDocument();
            }
            client.disConnectServer();
        } else {
            this.logger.info("------------文档服务器链接失败");
        }
        return flag;
    }

    public int etlRun(EtlField etlField) {
        String field01 = etlField.getEtlRunDesc();
        this.logger.info("----------------------业务留痕开始运行--------------------");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(YwLiuhenEtl01.class.getName());
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr(YwLiuhenEtl01.class.getName(), "ywxt");
        int i = cnfTranMgr.ExecuteUpdateSQL("UPDATE ARC_DZDA_XCBW_S05 SET TBBS='0' WHERE TBBS='-2' AND TSSJ < SYSDATE - INTERVAL '30' MINUTE");
        logger.info("更新未生成档案超过30分钟数据量 = " + i);
        String sql = "SELECT * FROM ARC_DZDA_XCBW_S05 WHERE TBBS='0' ORDER BY TBBS";
        if (BasicStringUtil.isNotNullString(field01))
            sql = "SELECT * FROM ARC_DZDA_XCBW_S05 WHERE TBBS='0' AND YWLSH='" + field01 + "' ORDER BY WJDM";
        this.logger.info("sql----  " + sql);
        BasicLoadDbDynamicFileUtil dbLoadFile = new BasicLoadDbDynamicFileUtil(cnfTranMgr, YwLiuhenEtl01.class.getName());
        if (dbLoadFile.loadDbData(sql, 500)) {
            boolean flag = false;
            String wjdm = "";
            String uuid = "";
            String ywlsh = "";
            String ywlxdm = "";
            String bwxx = "";
            String ajCode = "";
            String filePath = "";
            Map next = null;
            Map dataMap = null;
            while (dbLoadFile.hasNext()) {
                next = dbLoadFile.next();
                String errFlag = "0";
                if (next != null) {
                    uuid = (String) next.get("UUID");
                    wjdm = (String) next.get("WJDM");
                    ywlsh = (String) next.get("YWLSH");
                    ywlxdm = (String) next.get("YWLXDM");
                    bwxx = (String) next.get("BWGJXX");
                    System.out.println("WJDM:" + wjdm + "   YWLSH:" + ywlsh + "   YWLXDM:" + ywlxdm + "   BWGJXX:" + bwxx);
                    String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            dataMap = getDataFromXml(bwxx, wjdm);
                            this.logger.info("dataMap:" + dataMap);
                            filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
                            this.logger.info("wjdm:" + wjdm);
                            filePath = makePdfFile(dataMap, wjdm, filePath);
                            if (BasicStringUtil.isNotNullString(filePath) && BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0L) {
                                String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND NAME='固化PDF'");
                                if (BasicStringUtil.isNotNullString(jnxxNo)) {
                                    if (addJnxx(dbTran, ajCode, jnxxNo)) {
                                        String signPath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", String.valueOf(BasicStringUtil.getRandomTimeString(4)) + ".pdf");
                                        if (signPdf(filePath, signPath)) {
                                            flag = appendFile(ajCode, jnxxNo, signPath);
                                        } else {
                                            flag = false;
                                            this.logger.error("文件签章失败！");
                                            errFlag = "-6";
                                        }
                                    } else {
                                        flag = false;
                                        this.logger.error("添加归档目录失败！");
                                        errFlag = "-5";
                                    }
                                } else {
                                    flag = false;
                                    errFlag = "-4";
                                    this.logger.error("未配置归档目录！SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND NAME='固化PDF'");
                                }
                            } else {
                                flag = false;
                                this.logger.error("固化文件失败！");
                                errFlag = "-3";
                            }
                        } else {
                            flag = false;
                            this.logger.error("业务档案数据不存在！SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
                            errFlag = "-2";
                        }
                    } else {
                        flag = false;
                        this.logger.error("业务代码未配置！SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
                        errFlag = "-1";
                    }
                    if (flag) {
                        String time = BasicDateUtil.getCurrentDateTimeString();
                        String upSql = "UPDATE ARC_DZDA_XCBW_S05 SET TBBS='1',ERRMSG='更新时间：" + time + "' WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "' AND WJDM='" + wjdm + "' AND UUID='" + uuid + "'";
                        boolean bool = cnfTranMgr.ExecuteUpdateOnlyoneSQL(upSql);
                        this.logger.info(upSql + bool);
                    } else {
                        String time = BasicDateUtil.getCurrentDateTimeString();
                        String upSql = "UPDATE ARC_DZDA_XCBW_S05 SET TBBS='" + errFlag + "', ERRMSG='错误更新时间：" + time + "' WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "' AND WJDM='" + wjdm + "' AND UUID='" + uuid + "'";
                        boolean bool = cnfTranMgr.ExecuteUpdateOnlyoneSQL(upSql);
                        this.logger.error(upSql + bool);
                    }
                }
            }
        }
        this.logger.info("----------------------结束---------------------");
        return 1;
    }

    public static void main(String[] args) {
        YwLiuhenEtl01 etl = new YwLiuhenEtl01();
        String a = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root><ywlxdm>980301</ywlxdm><ywlsh>2505736</ywlsh><bwlx>BW_002</bwlx><czy>王慧堂</czy><cxr>兰卡才让</cxr><sj>2025-03-26 17:07:42.0</sj><bs_data><bs_01>同仁县民政局婚姻登记处</bs_01><bs_02>1</bs_02><bs_03>632321198809150016</bs_03><bs_04>0323380561</bs_04><bs_05>156</bs_05><bs_06>IA</bs_06><bs_07></bs_07><bs_08>兰卡才让</bs_08><bs_09>夏吾娘毛</bs_09><bs_10>1</bs_10><bs_11>J632321-2016-000188</bs_11><bs_12>0323380545</bs_12><bs_13>63232119870320002X</bs_13><bs_14>1</bs_14><bs_15>156</bs_15><bs_16>2016-11-01</bs_16><bs_17>1</bs_17></bs_data><bs_data><bs_01>同仁市民政局婚姻登记处</bs_01><bs_02>1</bs_02><bs_03>632321198809150016</bs_03><bs_04>0115029790</bs_04><bs_05>2016-11-01</bs_05><bs_06>156</bs_06><bs_07>IB</bs_07><bs_08></bs_08><bs_09>兰卡才让</bs_09><bs_10>夏吾娘毛</bs_10><bs_11>1</bs_11><bs_12>L632321-2022-000089</bs_12><bs_13>0115029789</bs_13><bs_14>63232119870320002X</bs_14><bs_15>1</bs_15><bs_16>156</bs_16><bs_17>同仁县民政局婚姻登记处</bs_17><bs_18>1668650488000</bs_18><bs_19>1</bs_19><bs_20>J632321-2016-000188</bs_20></bs_data></root>";
        final Map bw_002 = etl.getDataFromXml(a, "BW_002");
        bw_002.forEach(
                (key, value) -> {
                    System.out.println(key + ":" + value);
                }
        );
    }

    public Map<String, Object> getDataFromXml(String xmlString, String wjdm) {
        Map<String, Object> zipDataMap = new TreeMap<>();
        try {
            Document document = DocumentHelper.parseText(xmlString);
            Element root = document.getRootElement();
            // 处理根节点基础字段
            for (Iterator<Element> it = root.elementIterator(); it.hasNext(); ) {
                Element element = it.next();
                if (!"bs_data".equals(element.getName())) {
                    zipDataMap.put(element.getName().toUpperCase(), element.getTextTrim());
                }
            }
            // 获取所有bs_data节点
            List<Element> bsDataList = root.elements("bs_data");
            if (bsDataList.isEmpty()) return zipDataMap;
            // 根据wjdm选择处理策略
            Element targetBsData = "BW_002".equals(wjdm)
                    ? bsDataList.get(bsDataList.size() - 1)  // 取最后一个
                    : bsDataList.get(0);                      // 取第一个
            // 处理选中的bs_data节点
            if ("BW_002".equals(wjdm)) {
                // BW_002特殊逻辑：判断婚姻状态并映射字段
                boolean isDivorce = targetBsData.element("bs_07") != null
                        && "IB".equals(targetBsData.elementTextTrim("bs_07"));
                Map<String, String> fieldMapping = new HashMap<>();
                fieldMapping.put("bs_01", "bs_01");
                fieldMapping.put("bs_02", "bs_02");
                fieldMapping.put("bs_03", "bs_03");
                fieldMapping.put("bs_04", "bs_04");
                fieldMapping.put("bs_05", "bs_06");
                fieldMapping.put("bs_06", "bs_07");
                fieldMapping.put("bs_07", "bs_08");
                fieldMapping.put("bs_08", "bs_09");
                fieldMapping.put("bs_09", "bs_10");
                fieldMapping.put("bs_10", "bs_11");
                fieldMapping.put("bs_11", "bs_12");
                fieldMapping.put("bs_12", "bs_13");
                fieldMapping.put("bs_13", "bs_14");
                fieldMapping.put("bs_14", "bs_15");
                fieldMapping.put("bs_15", "bs_16");
                fieldMapping.put("bs_16", "bs_05");
                fieldMapping.put("bs_17", "bs_19");
                fieldMapping.put("bs_18", "bs_17");
                fieldMapping.put("bs_19", "bs_18");
                fieldMapping.put("bs_20", "bs_20");


                if (isDivorce) {
                    // 离婚状态使用字段映射
                    for (Map.Entry<String, String> entry : fieldMapping.entrySet()) {
                        Element sourceElement = targetBsData.element(entry.getValue());
                        if (sourceElement != null) {
                            zipDataMap.put(entry.getKey().toUpperCase(), sourceElement.getTextTrim());
                        }
                    }
                } else {
                    // 结婚状态直接使用字段
                    for (Iterator<Element> it = targetBsData.elementIterator(); it.hasNext(); ) {
                        Element field = it.next();
                        zipDataMap.put(field.getName().toUpperCase(), field.getTextTrim());
                    }
                }

            } else {
                // 非BW_002逻辑：直接存储所有字段
                for (Iterator<Element> it = targetBsData.elementIterator(); it.hasNext(); ) {
                    Element field = it.next();
                    zipDataMap.put(field.getName().toUpperCase(), field.getTextTrim());
                }
            }

        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return zipDataMap;
    }


/*
    public Map<String, Object> getDataFromXml(String xmlString, String wjdm) {
        Map<String, Object> zipDataMap = new TreeMap<>();
        Map<String, String> firstBsDataMapping = new HashMap<String, String>() {{
            put("bs_01", "bs_01");
            put("bs_02", "bs_02");
            put("bs_03", "bs_03");
            put("bs_04", "bs_04");
            put("bs_05", "bs_06");
            put("bs_06", "bs_07");
            put("bs_07", "bs_08");
            put("bs_08", "bs_09");
            put("bs_09", "bs_10");
            put("bs_10", "bs_11");
            put("bs_11", "bs_12");
            put("bs_12", "bs_13");
            put("bs_13", "bs_14");
            put("bs_14", "bs_15");
            put("bs_15", "bs_16");
            put("bs_16", "bs_05");
            put("bs_17", "bs_19");
            put("bs_18", "bs_17");
            put("bs_19", "bs_18");
            put("bs_20", "bs_20");
        }};

        try {
            Document document = DocumentHelper.parseText(xmlString);
            Element root = document.getRootElement();

            // 处理非bs_data的根元素
            List<Element> bsDataList = new ArrayList<>();
            for (Iterator<Element> it = root.elementIterator(); it.hasNext(); ) {
                Element element = it.next();
                if ("bs_data".equals(element.getName())) {
                    bsDataList.add(element);
                } else {
                    zipDataMap.put(element.getName().toUpperCase(), element.getTextTrim());
                }
            }

            // 处理最后一个bs_data
            if (!bsDataList.isEmpty()) {
                Element lastBsData = bsDataList.get(bsDataList.size() - 1);

                // 判断婚姻状态
                boolean isDivorce = lastBsData.element("bs_07") != null &&
                        "IB".equals(lastBsData.elementTextTrim("bs_07"));

                if (isDivorce) {
                    // 离婚状态使用字段映射
                    for (Map.Entry<String, String> entry : firstBsDataMapping.entrySet()) {
                        Element sourceElement = lastBsData.element(entry.getValue());
                        if (sourceElement != null) {
                            zipDataMap.put(entry.getKey().toUpperCase(), sourceElement.getTextTrim());
                        }
                    }
                } else {
                    // 结婚状态直接使用字段
                    for (Iterator<Element> it = lastBsData.elementIterator(); it.hasNext(); ) {
                        Element field = it.next();
                        zipDataMap.put(field.getName().toUpperCase(), field.getTextTrim());
                    }
                }
            }

        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return zipDataMap;
    }
*/


/*    public Map getDataFromXml(String xmlString, String wjdm) {
        Map<String, Object> zipDataMap = new TreeMap<>();
        Document document = null;
        try {
            document = DocumentHelper.parseText(xmlString);
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        if (document != null) {
            Iterator<Element> it = document.getRootElement().elementIterator();
            Iterator<Element> data = null;
            Element resultElement = null;
            Element dataElement = null;
            while (it.hasNext()) {
                resultElement = it.next();

                if ("bs_data".equals(resultElement.getName())) {
                    data = resultElement.elementIterator();
                    while (data.hasNext()) {
                        dataElement = data.next();
                        zipDataMap.put(dataElement.getName().toUpperCase(), dataElement.getStringValue());
                    }
                    break;
                }

                zipDataMap.put(resultElement.getName().toUpperCase(), resultElement.getStringValue());

            }
        }
        return zipDataMap;
    }*/

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public String getRootPath() {
        String classpath = YwLiuhenEtl01.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public String makePdfFile(Map printMap, String modeCode, String filePath) {
        modeCode = String.valueOf(modeCode) + "_1";
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(modeCode);
        if (tmpField == null) {
            String id = DBExecuteMgr.getFirstSQLFieldValue("SELECT ID FROM PDF_TEMPLATE WHERE CODE='" + modeCode + "'");
            tmpField = PdfTemplateUtil.getTemplateField(id);
        }
        File outFile = new File(filePath);
        if (tmpField.writePdfTemplateFile(outFile, printMap))
            return filePath;
        return "";
    }

    public boolean signPdf(String signFile, String toDocPath) {
        boolean flag = false;
        try {
            byte[] pdfBty = ClientUtil.readFileToByteArray(new File(signFile));
            String ruleNum = "1193952CAF9815EB";
            this.logger.info("签章规则编号:" + ruleNum);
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
                this.logger.info("签章完成！" + toDocPath);
                flag = true;
            } else {
                this.logger.info("签章失败！" + message.getStatusInfo());
                flag = false;
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }
}
