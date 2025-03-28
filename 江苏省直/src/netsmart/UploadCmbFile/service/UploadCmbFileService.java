package netsmart.UploadCmbFile.service;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.javaclient.docClient;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

import javax.activation.DataHandler;
import java.io.*;
import java.util.*;

public class UploadCmbFileService {
    private static final int BUFFER_SIZE = 1024;
    int bufferSize = 1024;
    String message = "";
    Logger logger = Logger.getLogger(UploadCmbFileService.class.getName());

    /**
     * 添加案卷信息
     *
     * @param dbTranMgr
     * @param dataMap   解析Map
     * @return
     */
    public boolean addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap) {
        boolean flag = false;

        String ywlsh = (String) dataMap.get("YWLSH");

        if (BasicStringUtil.isNotNullString(ywlsh)) {
            String ajType = (String) dataMap.get("AJ_TYPE");
            String ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
            if (BasicStringUtil.isNotNullString(ajCode)) {
                /*Map ajxxMap = dbTranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                bakData(dbTranMgr, ajxxMap, "LOAN_MAIN_AJXX_BAK");

                Map allJnxxMap = dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "' ORDER BY JNXX_NO");
                Map tmpMap = null;
                for (int i = 1; i < allJnxxMap.size(); i++) {
                    tmpMap = (Map) allJnxxMap.get(String.valueOf(i));
                    bakData(dbTranMgr, tmpMap, "_BAK");
                }

                Map allFileMap = dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' ORDER BY JNXX_NO,PAGE_NO");
                for (int i = 1; i < allFileMap.size(); i++) {
                    tmpMap = (Map) allFileMap.get(String.valueOf(i));
                    bakData(dbTranMgr, tmpMap, "LOAN_MAIN_FILE_BAK");
                }*/
                docClient client = getDocClient();
                if (client != null) {
                    client.deleteMultDocument(ajCode);
                    client.disConnectServer();
                    flag = true;
                    logger.info("删除历史档案成功");
                } else {
                    logger.error("文档服务连接失败" + client.getMessage());

                }


            } else {
                logger.info("档案不存在 SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + ywlsh + "'");
                flag = true;
            }

            if (flag) {
                flag = false;

                String ajtm = (String) dataMap.get("AJTM");
                String ywrq = (String) dataMap.get("YWRQ");
                String ywbljg = (String) dataMap.get("YWBLJGDM");
                String ywcsjg = (String) dataMap.get("YWCSJGDM");
                String czgyzh = (String) dataMap.get("CZGYZH");

                if (BasicStringUtil.isNotNullString(ajtm, ywrq, ywbljg, ywcsjg, czgyzh)) {
                    String ajDate = (String) dataMap.get("YWRQ");
                    String ajYear = ajDate.substring(0, 4);

                    String ajNo = (String) dataMap.get("AJ_NO");
                    ajCode = ajYear + "000" + ajType + ajNo;

                    DbFieldSqlUtil dbField = new DbFieldSqlUtil("LOAN_MAIN_AJXX");
                    dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                    dbField.addInsertField(new DbField("AJ_NAME", ajtm));
                    dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
                    dbField.addInsertField(new DbField("AJ_DATE", ywrq));
                    dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                    dbField.addInsertField(new DbField("AJ_BRANCH", ywbljg));
                    dbField.addInsertField(new DbField("AJ_NO", ajNo));
                    dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("AJ_SCANBRANCH", ywcsjg));
                    dbField.addInsertField(new DbField("AJ_SCANMAN", czgyzh));
                    dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
                    dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
                    //dbField.addInsertField(new DbField("AJ_CUSTOM_ISNEED", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("FIELD01", ywlsh));// 业务流水号(唯一标识)

                    //待明确
                    dbField.addInsertField(new DbField("FIELD02", ywrq));// 业务日期
                    dbField.addInsertField(new DbField("FIELD03", (String) dataMap.get("ZJHM")));// 身份证号
                    dbField.addInsertField(new DbField("FIELD04", (String) dataMap.get("GRZH")));// 个人账号
                    dbField.addInsertField(new DbField("FIELD05", (String) dataMap.get("DWZH")));// 单位账号
                    dbField.addInsertField(new DbField("FIELD06", (String) dataMap.get("DWMC")));// 单位名称
                    dbField.addInsertField(new DbField("FIELD07", (String) dataMap.get("DKHTH")));// 贷款合同号

                    //dbField.addInsertField(new DbField("FIELD08", (String) dataMap.get("YHHB")));// 银行行别
                    //dbField.addInsertField(new DbField("FIELD09", (String) dataMap.get("BLQD")));// 业务办理渠道，柜面、网厅、微信、app
                    //dbField.addInsertField(new DbField("FIELD10", (String) dataMap.get("JE")));// 提取金额\贷款金额\缴存金额
                    //dbField.addInsertField(new DbField("FIELD11", (String) dataMap.get("HTH")));// 合同号
                    //dbField.addInsertField(new DbField("FIELD12", (String) dataMap.get("JKBH")));// 借款编号
                    //dbField.addInsertField(new DbField("FIELD13", (String) dataMap.get("JKR")));// 借款人
                    //dbField.addInsertField(new DbField("FIELD14", (String) dataMap.get("DKQX")));// 贷款期限
                    //dbField.addInsertField(new DbField("FIELD15", (String) dataMap.get("XMBH")));// 项目编号
                    //dbField.addInsertField(new DbField("FIELD16", (String) dataMap.get("XMMC")));// 项目名称
                    //dbField.addInsertField(new DbField("FIELD17", (String) dataMap.get("LPBH")));// 楼盘编号
                    //dbField.addInsertField(new DbField("FIELD18", (String) dataMap.get("LPMC")));// 楼盘名称
                    //dbField.addInsertField(new DbField("FIELD19", (String) dataMap.get("KFSBH")));// 开发商编号
                    //dbField.addInsertField(new DbField("FIELD20", (String) dataMap.get("KFSMC")));// 开发商名称
                    //dbField.addInsertField(new DbField("FIELD21", (String) dataMap.get("YWLB")));// 业务类别(财务类档案)
                    //dbField.addInsertField(new DbField("FIELD22", (String) dataMap.get("DKKSRQ")));// 贷款开始日期
                    //dbField.addInsertField(new DbField("FIELD23", (String) dataMap.get("DKZH")));// 贷款账号
                    //dbField.addInsertField(new DbField("FIELD24", (String) dataMap.get("DKSXH")));// 贷款顺序号
                    //dbField.addInsertField(new DbField("FIELD25", (String) dataMap.get("BGDD")));// 保管地点
                    //dbField.addInsertField(new DbField("FIELD26", (String) dataMap.get("SFCLZZ")));// 是否存留纸质0:无纸质。1:有纸质

                    if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                        logger.info("添加案卷数据成功！aj_code:" + ajCode);
                        flag = true;
                    } else {
                        logger.info("添加案卷数据失败！" + dbField.getInsertSql());
                        message = "添加案卷数据失败！";
                        setMessage("添加案卷数据失败！");
                    }
                } else if (BasicStringUtil.isNullString(ajtm)) {
                    message = "案卷题名为空！";
                    logger.info("案卷题名为空！");
                    setMessage("案卷题名为空！");
                } else if (BasicStringUtil.isNullString(ywrq)) {
                    message = "业务日期为空！";
                    logger.info("业务日期为空！");
                    setMessage("业务日期为空！");
                } else if (BasicStringUtil.isNullString(ywbljg)) {
                    message = "业务办理机构代码为空！";
                    logger.info("业务办理机构代码为空！");
                    setMessage("业务办理机构代码为空！");
                } else if (BasicStringUtil.isNullString(ywcsjg)) {
                    message = "业务从属机构代码为空！";
                    logger.info("业务从属机构代码为空！");
                    setMessage("业务从属机构代码为空！");
                } else if (BasicStringUtil.isNullString(czgyzh)) {
                    message = "操作柜员账号为空！";
                    logger.info("操作柜员账号为空！");
                    setMessage("操作柜员账号为空！");
                }
            } else {
                message = "备份原案卷失败！";
                logger.info("备份原案卷失败！");
                setMessage("备份原案卷失败！");
            }

            if (flag) {
                dataMap.put("AJ_CODE", ajCode);
                flag = addJnxx(dbTranMgr, dataMap, ajType);
            }
        } else {
            message = "档案条码为空！";
            setMessage("档案条码为空！");
        }

        return flag;
    }

    /**
     * 添加目录信息
     *
     * @param dbTranMgr
     * @param dataMap   解析Map
     * @param ajType    档案类型
     * @return
     */
    public boolean addJnxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String ajType) {
        boolean flag = true;

        String ajCode = (String) dataMap.get("AJ_CODE");
        String jnxxNo = "";
        String jnxxTitle = "";
        String sfbw = "";
        //String cjrq = "";
        String ywrq = (String) dataMap.get("YWRQ");
        //String sfbs = "";

        List docList = (List) dataMap.get("mlList");
        Map docMap = null;
        DbFieldSqlUtil dbField = null;
        int i = 0;
        for (Iterator iterator = docList.iterator(); iterator.hasNext(); ) {
            docMap = (Map) iterator.next();
            jnxxNo = (String) docMap.get("MLBH");
            jnxxTitle = (String) docMap.get("MLMC");
            sfbw = (String) docMap.get("SFBW");
            //cjrq = (String) docMap.get("CJRQ");
            //sfbs = (String) docMap.get("SFBS");

            if (BasicStringUtil.isNotNullString(jnxxNo, jnxxTitle)) {
                if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                    dbField = new DbFieldSqlUtil("");
                    dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                    dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
                    dbField.addInsertField(new DbField("ITEM_ORDER", String.valueOf(i++), "NUMBER"));
                    dbField.addInsertField(new DbField("AJ_YEAR", ywrq.substring(0, 4)));
                    dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                    dbField.addInsertField(new DbField("AJ_BRANCH", (String) dataMap.get("YWBLJGDM")));
                    dbField.addInsertField(new DbField("JNXX_DATE", ywrq));
                    dbField.addInsertField(new DbField("JNXX_TITLE", jnxxTitle));
                    /*if ("true".equals(sfbw)) {
                        dbField.addInsertField(new DbField("IS_LIUHEN", "1"));

                    } else {
                        dbField.addInsertField(new DbField("IS_LIUHEN", "0"));

                    }*/
                    //dbField.addInsertField(new DbField("JNXX_CUSTOM_ISNEED", sfbs, "NUMBER"));// 是否必扫。0:非必扫，1:必扫
                    //dbField.addInsertField(new DbField("FIELD01", (String) docMap.get("YCJYS")));// 预采集页数
                    //dbField.addInsertField(new DbField("FIELD02", (String) docMap.get("CJYS")));// 采集影像页数
                    //dbField.addInsertField(new DbField("FIELD03", (String) docMap.get("CJRYGYH")));// 采集人员柜员号
                    //dbField.addInsertField(new DbField("FIELD04", (String) docMap.get("CLLB")));// 材料类别

                    if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                        flag = true;
                    } else {
                        message = "添加目录数据失败！";
                        setMessage("添加目录数据失败！");
                        flag = false;
                        break;
                    }
                } else {
                    flag = true;
                }
            } else if (BasicStringUtil.isNullString(jnxxNo)) {
                message = "目录编号为空！";
                setMessage("目录编号为空！");
                flag = false;
                break;
            } else if (BasicStringUtil.isNullString(jnxxTitle)) {
                message = "目录名称为空！";
                setMessage("目录名称为空！");
                flag = false;
                break;
            }  /*else if (BasicStringUtil.isNullString(cjrq)) {
                message = "目录采集日期为空！";
                setMessage("目录采集日期为空！");
                flag = false;
                break;
            } else if (BasicStringUtil.isNullString(sfbs)) {
                message = "目录是否必扫为空！";
                setMessage("目录是否必扫为空！");
                flag = false;
                break;
            }*/
        }

        logger.info(message);

        return flag;
    }

    /**
     * 上传文件
     *
     * @param dbTranMgr
     * @param dataMap      解析Map
     * @param destDir      解压路径
     * @param field01
     * @param businessCode
     * @return
     */
    public boolean appendFile(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String destDir, String field01, String businessCode) {
        boolean flag = true;

        docClient client = getDocClient();
        if (client != null) {
            List docList = (List) dataMap.get("mlList");
            Map docMap = null;
            Map jnMap = null;

            List<String> fileList = null;

            String ajCode = (String) dataMap.get("AJ_CODE");
            String jnxxNo = "";
            String sfbw = "";
            String fileFullPath = "";
            String folderPath = "";
            String fileDesc = "";

            for (Iterator iterator = docList.iterator(); iterator.hasNext(); ) {
                docMap = (Map) iterator.next();
                jnxxNo = (String) docMap.get("MLBH");
                sfbw = (String) docMap.get("SFBW");
                jnxxNo = (String) docMap.get("MLBH");

                folderPath = BasicFileUtil.getMakeStandardFilePath(destDir, jnxxNo);

                //client.cleanDocument(ajCode, jnxxNo);

                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    logger.info("folderPath:" + folderPath);
                    client.setLocalDirectory(folderPath);
                    fileList = (List<String>) docMap.get("wjList");
                    if (fileList != null) {
                        for (Iterator iterator2 = fileList.iterator(); iterator2.hasNext(); ) {
                            jnMap = (Map) iterator2.next();
                            String fileName = (String) jnMap.get("WJMC");
                            logger.info(fileName);
                            if (fileName.endsWith(".txt")) {
                                fileDesc = "原始报文";
                                client.setFileDescUTF(fileDesc);

                            }
                            if (fileName.endsWith(".xml")) {
                                fileDesc = "报文解析关键信息";
                                client.setFileDescUTF(fileDesc);
                            }
                            /**
                             * 之前因为出现xml内文件名包含一个空格，实际文件名是两个空格导致文件找不到，上传失败。
                             * 银行说修改XML生成部分的代码太麻烦，说保证以后文件名不带中文，xml内文件名没修改，我们这边处理一下，去掉空格。
                             */
                            //fileName=fileName.replace(" ","");
                            logger.info("fileName:"+fileName);
                            if (client.appendFile(fileName)) {

                                //对留痕文件目录进行解析固化
                                if ("true".equals(sfbw)) {
                                    if (fileName.endsWith(".xml")) {
                                        fileFullPath = BasicFileUtil.getMakeStandardFilePath(folderPath, fileName);
                                        logger.info(fileFullPath);
                                        if (getDataFromXml(dbTranMgr, fileFullPath, jnMap, field01, businessCode)) {
                                            logger.info(jnMap);
                                            String pdfFileName = UUID.randomUUID().toString() + ".pdf";
                                            if (getPdfFile(dbTranMgr, folderPath, pdfFileName, jnMap)) {
                                                fileDesc = "关键信息留痕";
                                                client.setFileDescUTF(fileDesc);
                                                if (client.appendFile(pdfFileName)) {
                                                    flag = true;
                                                    logger.info("关键信息留痕固化上传成功");
                                                } else {
                                                    flag = false;
                                                    logger.error("文件上传失败！" + client.getMessage());
                                                    message = "文件上传失败！";
                                                    setMessage("文件上传失败！");
                                                    break;
                                                }
                                            } else {
                                                message = "固化PDF失败,请检查模板！";
                                                setMessage("固化PDF失败,请检查模板！");
                                                flag = false;
                                                break;
                                            }
                                        } else {
                                            message = "读取并记录关键信息xml文件失败！";
                                            setMessage("读取并记录关键信息xml文件失败！");
                                            flag = false;
                                            break;
                                        }
                                    }
                                }

                            } else {
                                flag = false;
                                logger.error("文件上传失败！" + client.getMessage());
                                message = "文件上传失败！";
                                setMessage("文件上传失败！");
                                break;
                            }
                        }
                    }
                } else {
                    flag = false;
                    logger.error("打开案卷失败！" + client.getMessage());
                    message = "打开案卷失败！";
                    setMessage("打开案卷失败！");
                    break;
                }

                client.closeDocument();
                if (!flag) {
                    break;
                }
            }

            if (!flag) {
                client.deleteMultDocument(ajCode);
            }

            client.disConnectServer();
        } else {
            message = "连接文档服务失败！";
            setMessage("连接文档服务失败！");
        }

        return flag;
    }


    //创建pdf文件夹，生成pdf文件
    public boolean getPdfFile(DBExecuteTranMgr dbTran, String localPath, String fileName, Map xmlDataMap) {
        boolean retFlag = false;
        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (BasicFileUtil.makeDirectory(localPath)) {
                retFlag = true;
            } else {
                logger.error("创建文件存放路径失败了，localpath:" + localPath);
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
                logger.error("pdf生成失败!生成的pdf位置在：path:" + BasicFileUtil.getMakeFilePath(localPath, fileName));
            }
        } else {
            logger.info("文件夹创建失败了！");
        }

        return retFlag;
    }

    //生成pdf文件
    public boolean makeXmlPdfFile(DBExecuteTranMgr dbTran, Map flzlGdMap, String localPath, String fileName, String typeCode) {
        String filePathName = BasicFileUtil.getMakeFilePath(localPath, fileName);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(typeCode);
        File outFile = new File(filePathName);
        logger.info("----开始生成PDF文件002，FIELD01:" + flzlGdMap.get("FIELD01"));
        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);
        if (bRet) {
            logger.info("----PDF生成成功了，FIELD01:" + flzlGdMap.get("FIELD01") + ";路径为：" + filePathName);
        } else {
            logger.error("--------PDF生成失败了");
        }
        return bRet;
    }


    public boolean getDataFromXml(DBExecuteTranMgr dbTran, String fullPath, Map xmlDataMap, String field01, String businessCode) {
        boolean flag = false;


        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new File(fullPath));
        } catch (DocumentException localDocumentException) {
            localDocumentException.printStackTrace();
            message = "读取xml配置文件失败！";
            setMessage("读取xml配置文件失败！");
        }


        //String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
        //String business_code = document.selectSingleNode("/flzlGD/business_code").getText().trim();
        String file_type = document.selectSingleNode("/flzlGD/wjdm").getText().trim();
        List data_list = document.selectNodes("/flzlGD/gjxx");
        //表格区数据
        //List bs_data_list = document.selectNodes("/flzlGD/gjxx/gjxx_form");

        //String formTableName = file_type + "_form";


        xmlDataMap.put("FIELD01", field01);
        xmlDataMap.put("BUSINESS_CODE", businessCode);
        xmlDataMap.put("FILE_TYPE", file_type);


        int dataNum = 0;
        Element flzlElement = (Element) data_list.get(0);
        dataNum = flzlElement.elements().size();
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(file_type, "ID");
        String id = dbTran.getSequence("S_" + file_type);
        logger.info("------------------------插入ID-----------------------------" + id);
        dbField.addInsertField(new DbField("ID", id));
        dbField.addInsertField(new DbField("FIELD01", (String) xmlDataMap.get("FIELD01")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", (String) xmlDataMap.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("FILE_TYPE", (String) xmlDataMap.get("FILE_TYPE")));


        String colName = "";
        String colValue = "";

        for (int i = 1; i <= dataNum; i++) {
            colName = "gjxx" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            colValue = "gjxx" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");

            if (!(flzlElement.elementTextTrim(colValue) == null)) {
                dbField.addInsertField(new DbField(colName, flzlElement.elementTextTrim(colValue)));
            }
        }

        String insertSql = dbField.getInsertSql();
        logger.info("获取到的插入sql为:" + insertSql);
        String selectSql = "SELECT ID FROM " + file_type + " WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";
        String oldId = dbTran.getFirstSQLFieldValue(selectSql);
        String updateSql = "UPDATE " + file_type + " SET FIELD01='" + xmlDataMap.get("FIELD01") + "-BAK', BUSINESS_CODE='" + xmlDataMap.get("BUSINESS_CODE") + "-BAK' WHERE ID='" + oldId + "' ";

        if (BasicStringUtil.isNotNullString(oldId)) {
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                logger.info("------历史数据作废");
            } else {
                logger.error("-----进行数据库记录更新操作失败了，失败的sql为：" + updateSql);
            }
        }
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            logger.info("------记录签字固化数据成功了");
            xmlDataMap.put("ID", id);
            flag = true;
        } else {
            logger.error("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
            flag = false;
        }


        //表格区数据
        /*if (bs_data_list.size() > 0) {

            Element formElement;
            int formDataNum;
            DbFieldSqlUtil dbFieldForm;

            String selectFormSql = "SELECT ID FROM " + formTableName + " WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";
            String updateFormSql = "UPDATE " + formTableName + " SET FIELD01='" + xmlDataMap.get("FIELD01") + "-BAK', BUSINESS_CODE='" + xmlDataMap.get("BUSINESS_CODE") + "-BAK' WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";


            if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectFormSql))) {
                if (dbTran.ExecuteUpdateSQL(updateFormSql) > 0) {
                    log.info("------历史数据作废");
                } else {
                    log.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateFormSql);
                }
            }
            for (int j = 0; j < bs_data_list.size(); j++) {
                formElement = (Element) bs_data_list.get(j);
                formDataNum = formElement.elements().size();

                dbFieldForm = new DbFieldSqlUtil(formTableName, "ID");
                String idForm = dbTran.getSequence("S_" + formTableName);
                dbFieldForm.addInsertField(new DbField("ID", idForm));
                dbFieldForm.addInsertField(new DbField("FIELD01", (String) xmlDataMap.get("FIELD01")));
                dbFieldForm.addInsertField(new DbField("BUSINESS_CODE", (String) xmlDataMap.get("BUSINESS_CODE")));
                dbFieldForm.addInsertField(new DbField("FILE_TYPE", (String) xmlDataMap.get("FILE_TYPE")));


                String formColName = "";
                String formColValue = "";

                for (int k = 1; k <= formDataNum; k++) {
                    formColName = "bs_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    formColValue = "bs_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    dbFieldForm.addInsertField(new DbField(formColName, formElement.elementTextTrim(formColValue)));
                }

                String insertFormSql = dbFieldForm.getInsertSql();
                log.info("获取到的表格区插入sql为:" + insertFormSql);


                if (dbTran.ExecuteUpdateOnlyoneSQL(insertFormSql)) {
                    log.info("------记录签字固化数据成功了");
                    flag = true;
                } else {
                    log.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertFormSql);
                    flag = false;
                    break;
                }
            }

        }*/


        return flag;
    }

    public void bakData(DBExecuteTranMgr dbTranMgr, Map tableMap, String tableName) {
        String dataType = "";
        String columnName = "";

        DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);

        Map fieldMap = dbTranMgr.ExecuteSelectAllSQL("SELECT COLUMN_NAME,DATA_TYPE FROM USER_TAB_COLUMNS WHERE TABLE_NAME='" + tableName + "' ORDER BY TO_NUMBER(COLUMN_ID)");
        Map tmpMap = null;
        for (int i = 1; i < fieldMap.size(); i++) {
            tmpMap = (Map) fieldMap.get(String.valueOf(i));

            dataType = (String) tmpMap.get("DATA_TYPE");
            columnName = (String) tmpMap.get("COLUMN_NAME");

            if ("NUMBER".equalsIgnoreCase(dataType) || "INTEGER".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) tableMap.get(columnName))) {
                    dbField.addInsertField(new DbField(columnName, (String) tableMap.get(columnName), "NUMBER"));
                }
            } else if ("DATE".equalsIgnoreCase(dataType)) {
                if (BasicStringUtil.isNotNullString((String) tableMap.get(columnName))) {
                    dbField.addInsertField(new DbField(columnName, "TO_DATE('" + tableMap.get(columnName) + "','YYYY-MM-DD hh24:mi:ss')", "NUMBER"));
                }
            } else if ("VARCHAR2".equalsIgnoreCase(dataType) || "CHAR".equalsIgnoreCase(dataType)) {
                dbField.addInsertField(new DbField(columnName, (String) tableMap.get(columnName)));
            }
        }

        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
            logger.info("备份" + tableName + "数据成功！");
        } else {
            logger.info("备份" + tableName + "数据失败！");
        }
    }

    /**
     * 根据业务代码获取档案类型代码
     *
     * @param dbTranMgr
     * @param businessCode 业务代码
     * @return
     */
    public String getAjTypeFromBusiness(DBExecuteTranMgr dbTranMgr, String businessCode) {
        return dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
    }

    /**
     * 解析xml文件
     *
     * @param xmlPath xml文件路径
     * @return
     */
    public Map<String, Object> getAjxxMapFromXml(String xmlPath) {
        HashMap zipDataMap = new HashMap();
        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new File(xmlPath));
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        if (document != null) {
            Iterator flzlGDIt = document.getRootElement().elementIterator();
            List<Map> mlList = new ArrayList<>();
            while (flzlGDIt.hasNext()) {
                Element docsElement = (Element) flzlGDIt.next();
                if ("ml".equals(docsElement.getName())) {
                    Map<String, Object> mlMap = new TreeMap<>();
                    Iterator mlIt = docsElement.elementIterator();
                    List<Map> wjList = new ArrayList<>();
                    while (mlIt.hasNext()) {
                        Element mlChild = (Element) mlIt.next();
                        if ("wj".equals(mlChild.getName())) {
                            Map<String, Object> wjMap = new TreeMap<>();
                            Iterator wjIt = mlChild.elementIterator();
                            while (wjIt.hasNext()) {
                                Element wjChild = (Element) wjIt.next();
                                wjMap.put(wjChild.getName().toUpperCase(), wjChild.getStringValue());
                            }
                            wjList.add(wjMap);

                        } else {
                            mlMap.put(mlChild.getName().toUpperCase(), mlChild.getStringValue());
                        }
                    }
                    mlMap.put("wjList", wjList);

                    mlList.add(mlMap);
                } else {
                    zipDataMap.put(docsElement.getName().toUpperCase(), docsElement.getStringValue());
                }
            }
            zipDataMap.put("mlList", mlList);
        }
        return zipDataMap;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }

    /**
     * 解析批量xml
     *
     * @param xmlPath xml路径
     * @return
     */
    public List<String> getListFromXml(String xmlPath) {
        List<String> zipList = new ArrayList<String>();

        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            // 通过reader对象的read方法加载books.xml文件,获取docuemnt对象。
            document = reader.read(new File(xmlPath));
        } catch (DocumentException e) {
            e.printStackTrace();
        }

        if (document != null) {
            // 通过document对象获取根节点bookstore
            Element bookStore = document.getRootElement();
            // 通过element对象的elementIterator方法获取迭代器
            Iterator it = bookStore.elementIterator();
            // 遍历迭代器，获取根节点中的信息（书籍）

            while (it.hasNext()) {
                Element book = (Element) it.next();
                if ("zip_list".equals(book.getName())) {
                    Iterator itt = book.elementIterator();
                    while (itt.hasNext()) {
                        zipList.add(((Element) itt.next()).getStringValue());
                    }
                }
            }
        }

        return zipList;
    }

    /**
     * 获取错误信息
     *
     * @return
     */
    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {

        this.message = message;
    }

    /**
     * 获取ROOT文件夹路径
     *
     * @return
     */
    public String getRootPath() {
        String classpath = UploadCmbFileService.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    /**
     * DataHandler 转压缩包
     *
     * @param gdsj DataHandler数据
     * @return
     */
    public String getZipFile(DataHandler gdsj) {
        OutputStream out = null;
        InputStream in = null;

        String fileName = BasicStringUtil.getRandomTimeString(4);
        String destZipFilePath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", fileName + ".zip");
        logger.info("压缩文件临时路径:" + destZipFilePath);
        try {
            File fileSave = new File(destZipFilePath);
            in = gdsj.getInputStream();
            out = new FileOutputStream(fileSave);

            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                out.flush();
            }
            in.close();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("dataHandler 路径错误!!");
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                    in = null;
                }
                if (out != null) {
                    out.close();
                    out = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                logger.error("文件流关闭异常,上传文件失败!");
                return null;
            }
        }

        return destZipFilePath;
    }

//    // 获取本地zip包
//    public static void unzipByPath( String localPath ) {
//        try {
//            File file = new File(localPath);
//            ZipInputStream zin; // 创建ZipInputStream对象
//            InputStream inputStream = new FileInputStream(file);
//            zin = new ZipInputStream(inputStream, Charset.forName("GBK")); // 实例化对象，指明要解压的文件
//            java.util.zip.ZipEntry entry;
//            while ((entry = zin.getNextEntry()) != null) {
//                System.out.println(entry.getName());
//                BufferedInputStream bs = new BufferedInputStream(zin);
//                // 将文件信息写到byte数组中
//                byte[] bytes = new byte[(int) entry.getSize()];
//                bs.read(bytes, 0, (int) entry.getSize());
//                if ("zip".equals(entry.getName().substring(entry.getName().lastIndexOf(".") + 1))) {
//                    ZipInputStream secondZip = new ZipInputStream(new ByteArrayInputStream(bytes), Charset.forName("GBK"));
//                    // 循环解压
//                }
//            }
//            zin.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    /**
     * zip解压
     *
     * @param srcFile     zip源文件
     * @param destDirPath 解压后的目标文件夹
     * @throws RuntimeException 解压失败会抛出运行时异常
     */

    public static void unZip(File srcFile, String destDirPath) throws RuntimeException {

        long start = System.currentTimeMillis();

        // 判断源文件是否存在

        if (!srcFile.exists()) {

            throw new RuntimeException(srcFile.getPath() + "所指文件不存在");

        }

        // 开始解压

        java.util.zip.ZipFile zipFile = null;

        try {

            zipFile = new java.util.zip.ZipFile(srcFile);

            Enumeration<?> entries = zipFile.entries();

            while (entries.hasMoreElements()) {

                java.util.zip.ZipEntry entry = (java.util.zip.ZipEntry) entries.nextElement();

                System.out.println("解压" + entry.getName());

                // 如果是文件夹，就创建个文件夹

                if (entry.isDirectory()) {

                    String dirPath = destDirPath + "/" + entry.getName();

                    File dir = new File(dirPath);

                    dir.mkdirs();

                } else {

                    // 如果是文件，就先创建一个文件，然后用io流把内容copy过去

                    File targetFile = new File(destDirPath + "/" + entry.getName());

                    // 保证这个文件的父文件夹必须要存在

                    if (!targetFile.getParentFile().exists()) {

                        targetFile.getParentFile().mkdirs();

                    }

                    targetFile.createNewFile();

                    // 将压缩文件内容写入到这个文件中

                    InputStream is = zipFile.getInputStream(entry);

                    FileOutputStream fos = new FileOutputStream(targetFile);

                    int len;

                    byte[] buf = new byte[BUFFER_SIZE];

                    while ((len = is.read(buf)) != -1) {

                        fos.write(buf, 0, len);

                    }

                    // 关流顺序，先打开的后关闭

                    fos.close();

                    is.close();

                }

            }

            long end = System.currentTimeMillis();

            System.out.println("解压完成，耗时：" + (end - start) + " ms");

        } catch (Exception e) {

            throw new RuntimeException("unzip error from ZipUtils", e);

        } finally {

            if (zipFile != null) {

                try {

                    zipFile.close();

                } catch (IOException e) {

                    e.printStackTrace();

                }

            }

        }

    }

//    /**
//     * 解压zip文件
//     *
//     * @param sourceFile 待解压的zip文件
//     * @param descDir 解压后的存放路径
//     * @return 解压后的文件夹 D:\解压后问价夹
//     * @throws Exception
//     **/
//    public static String unZipFiles(String sourceFile, String descDir) throws IOException {
//
//        // 解压目录不存在，就创建
//        File descDirFile = new File(descDir);
//        if (!descDirFile.exists()) {
//            descDirFile.mkdirs();
//        }
//        // 创建zip压缩对象
////        ZipFile zip = new ZipFile(sourceFile, Charset.forName("GBK"));
//        ZipFile zip = new ZipFile(sourceFile);
//        // 解压后的文件夹 D:\解压后问价夹
//        String orgMkdirs = "";
//        for (Enumeration entries = zip.entries(); entries.hasMoreElements(); ) {
//            ZipEntry entry = (ZipEntry) entries.nextElement();
//            String zipEntryName = entry.getName();
//            String outPath = (descDir + "/" + zipEntryName).replaceAll("\\*", "/");
//            //判断路径是否存在,不存在则创建文件路径
//            File file = new File(outPath.substring(0, outPath.lastIndexOf('/')));
//            if (!file.exists()) {
//                file.mkdirs();
//            }
//            orgMkdirs = outPath.substring(0, outPath.lastIndexOf('/'));
//            //判断文件全路径是否为文件夹,如果是上面已经上传,不需要解压
//            if (new File(outPath).isDirectory()) {
//                continue;
//            }
//            try(InputStream in =zip.getInputStream(entry);
//                OutputStream out =new FileOutputStream(outPath)){
//                byte[] buf1 = new byte[1024];
//                int len;
//                while ((len = in.read(buf1)) > 0) {
//                    out.write(buf1, 0, len);
//                }
//            }catch(IOException e){
//                e.printStackTrace();
//            }
//        }
//        zip.close();
//        return orgMkdirs;
//    }


//    public boolean unzip(String filePath, String zipDir) {
//        int result = 0;
//        try {
//            BufferedOutputStream dest = null;
//            BufferedInputStream is = null;
//            ZipEntry entry;
//            //这一步很重要，如果Windows和Linux编码不统一，要在这一步设定好解压时编码，否则文件名会是乱码
//			ZipFile zipfile = new ZipFile(filePath, Charset.forName("UTF-8"));
//
//            File dirFile = new File(zipDir);
//            if (!dirFile.exists()) {
//                dirFile.mkdir();
//            }
//
//            Enumeration<?> dir = zipfile.entries();
//            while (dir.hasMoreElements()) {
//                entry = (ZipEntry) dir.nextElement();
//
//                if (entry.isDirectory()) {
//                    File fileObject = new File(zipDir.concat("/").concat(entry.getName()));
//                    fileObject.mkdir();
//                }
//            }
//
//            Enumeration<?> e = zipfile.entries();
//            while (e.hasMoreElements()) {
//                entry = (ZipEntry) e.nextElement();
//                if (entry.isDirectory()) {
//                    continue;
//                } else {
//                    is = new BufferedInputStream(zipfile.getInputStream(entry));
//                    int count;
//                    byte[] dataByte = new byte[1024];
//                    FileOutputStream fos = new FileOutputStream(zipDir.concat(
//                            "/").concat(entry.getName()));
//                    dest = new BufferedOutputStream(fos, 1024);
//                    while ((count = is.read(dataByte, 0, 1024)) != -1) {
//                        dest.write(dataByte, 0, count);
//                    }
//                    dest.flush();
//                    dest.close();
//                    is.close();
//                }
//            }
//            zipfile.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//        return true;
//    }


    /**
     * 压缩包解压
     *
     * @param zipFilename 压缩包路径
     * @param destFolder  解压存放路径
     * @param uniCode     编码方式
     * @return
     */
    public boolean unZip(String zipFilename, String destFolder, String uniCode) {
        logger.info("开始解压文件");

        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(zipFilename, uniCode);

            Enumeration e = zipFile.getEntries();
            while (e.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) e.nextElement();

                String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());

                if (zipEntry.isDirectory()) {
                    File file = new File(outPutPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                } else {
                    String folderPath = FilenameUtils.getFullPath(outPutPath);
                    File file = new File(folderPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }

                    bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
                    bos = new BufferedOutputStream(new FileOutputStream(outPutPath), bufferSize);

                    int readCount = 0;
                    byte[] data = new byte[1024];
                    while ((readCount = bis.read(data, 0, 1024)) != -1) {
                        bos.write(data, 0, readCount);
                    }
                    bis.close();
                    bos.close();
                }
            }

            return true;
        } catch (Exception ex) {
            logger.info(ex.getMessage());
            return false;
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
                if (bos != null) {
                    bos.close();
                }
                if (zipFile != null) {
                    ZipFile.closeQuietly(zipFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

//    public static boolean unZip(String filePath, String zipDir, String uniCode) {
//        int result = 0;
//        try {
//            BufferedOutputStream dest = null;
//            BufferedInputStream is = null;
//            ZipEntry entry;
//            //这一步很重要，如果Windows和Linux编码不统一，要在这一步设定好解压时编码，否则文件名会是乱码
//            ZipFile zipfile = new ZipFile(filePath, Charset.forName(uniCode));
//
//            File dirFile = new File(zipDir);
//            if (!dirFile.exists()) {
//                dirFile.mkdir();
//            }
//
//            Enumeration<?> dir = zipfile.entries();
//            while (dir.hasMoreElements()) {
//                entry = (ZipEntry) dir.nextElement();
//
//                if (entry.isDirectory()) {
//                    File fileObject = new File(zipDir.concat("/").concat(entry.getName()));
//                    fileObject.mkdir();
//                }
//            }
//
//            Enumeration<?> e = zipfile.entries();
//            while (e.hasMoreElements()) {
//                entry = (ZipEntry) e.nextElement();
//                if (entry.isDirectory()) {
//                    continue;
//                } else {
//                    is = new BufferedInputStream(zipfile.getInputStream(entry));
//                    int count;
//                    byte[] dataByte = new byte[1024];
//                    FileOutputStream fos = new FileOutputStream(zipDir.concat(
//                            "/").concat(entry.getName()));
//                    dest = new BufferedOutputStream(fos, 1024);
//                    while ((count = is.read(dataByte, 0, 1024)) != -1) {
//                        dest.write(dataByte, 0, count);
//                    }
//                    dest.flush();
//                    dest.close();
//                    is.close();
//                }
//            }
//            zipfile.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return false;
//        }
//        return true;
//    }


    public String getOwnstring(DBExecuteTranMgr dbTranMgr, String parentId, String ownString) {
        String newParentId = DBExecuteMgr.getFirstSQLFieldValue("SELECT PARENT_ID FROM BASIC_DOC_INFO WHERE ID=" + parentId);
        if ("0".equals(newParentId) || BasicStringUtil.isNullString(newParentId)) {
            return parentId + "-" + ownString;
        } else {
            return getOwnstring(dbTranMgr, newParentId, parentId + "-" + ownString);
        }
    }

    public boolean addBusinessInfo(DBExecuteTranMgr dbTranMgr, String docId, String businessId, String businessCode, String name) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_DOC_BUSINESS");
        dbField.addInsertField(new DbField("DOC_ID", docId, "NUMBER"));
        dbField.addInsertField(new DbField("BUSINESS_ID", businessId, "NUMBER"));
        dbField.addInsertField(new DbField("BUSINESS_CODE", businessCode));
        dbField.addInsertField(new DbField("BUSINESS_NAME", name));

        return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    public boolean addDocInfo(DBExecuteTranMgr dbTranMgr, String id, String parentId, String name) {
        if (dbTranMgr.isExistsData("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + id)) {
            return false;
        } else {
            String ownString = getOwnstring(dbTranMgr, parentId, "") + id + "-";

            DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_DOC_INFO");
            dbField.addInsertField(new DbField("ID", id, "NUMBER"));
            dbField.addInsertField(new DbField("PARENT_ID", parentId, "NUMBER"));
            dbField.addInsertField(new DbField("OWNSTRING", ownString));
            dbField.addInsertField(new DbField("CODE", id));
            dbField.addInsertField(new DbField("NAME", name));
            dbField.addInsertField(new DbField("LEVELS", String.valueOf(ownString.split("-").length), "NUMBER"));
            dbField.addInsertField(new DbField("HAS_CHILD", "0", "NUMBER"));
            dbField.addInsertField(new DbField("DOC_CLASS", id));
            dbField.addInsertField(new DbField("DOC_TYPE", "01"));
            dbField.addInsertField(new DbField("DOC_TIME", "1", "NUMBER"));
            dbField.addInsertField(new DbField("DOC_SAVE", "1", "NUMBER"));

            return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }
    }

    public boolean addDocParam(DBExecuteTranMgr dbTranMgr, String paramId, String docId, String businessId, String processId, String paramDesc) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_DOC_PROCESS_PARAM");
        dbField.addInsertField(new DbField("PARAM_ID", paramId, "NUMBER"));
        dbField.addInsertField(new DbField("DOC_ID", docId, "NUMBER"));
        dbField.addInsertField(new DbField("BUSINESS_ID", businessId, "NUMBER"));
        dbField.addInsertField(new DbField("PROCESS_ID", processId, "NUMBER"));
        dbField.addInsertField(new DbField("PARAM_CODE", "0"));
        dbField.addInsertField(new DbField("DOC_CODE", "AJXX_SQL_FIELD"));
        dbField.addInsertField(new DbField("PARAM_DESC", paramDesc));
        dbField.addInsertField(new DbField("PARAM_TYPE", "PROCESS"));

        return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    public boolean addDocProcess(DBExecuteTranMgr dbTranMgr, String docId, String businessId, String processId, String code, String name) {
        DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_DOC_BUSINESS_PROCESS");
        dbField.addInsertField(new DbField("DOC_ID", docId, "NUMBER"));
        dbField.addInsertField(new DbField("BUSINESS_ID", businessId, "NUMBER"));
        dbField.addInsertField(new DbField("PROCESS_ID", processId, "NUMBER"));
        dbField.addInsertField(new DbField("PROCESS_CODE", code));
        dbField.addInsertField(new DbField("PROCESS_NAME", name));

        return dbTranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
    }

    public boolean addYwlxAndUserAndBranch(DBExecuteTranMgr dbTranMgr, Map<String, Object> xmlMap) {
        boolean flag = false;

        if (addUse(dbTranMgr, xmlMap)) {

            if (addBranch(dbTranMgr, xmlMap)) {
                String id = "";
                String parentId = "";
                String businessCode = "";
                String name = "";
                String businessId = "";
                String processId = "";
                String paramId = "";
                String paramDesc = "AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30";

                if (BasicStringUtil.isNullString(dbTranMgr.getFirstSQLFieldValue("select id from basic_doc_info where parent_id='0' and name='招行贷款业务'"))) {
                    id = dbTranMgr.getSequence("S_BASIC_DOC_INFO");
                    parentId = "0";
                    name = "招行贷款业务";
                    if (addDocInfo(dbTranMgr, id, parentId, name)) {
                        logger.info("添加基础招行贷款业务类别成功!");
                    } else {
                        message = "添加基础招行贷款业务类别失败！";
                        setMessage("添加基础招行贷款业务类别失败！");
                        return false;
                    }
                }


                id = dbTranMgr.getSequence("S_BASIC_DOC_INFO");
                parentId = dbTranMgr.getFirstSQLFieldValue("select id from basic_doc_info where parent_id='0' and name='招行贷款业务'");
                businessCode = (String) xmlMap.get("YWLXDM");
                name = (String) xmlMap.get("YWLXMC");
                if (BasicStringUtil.isNotNullString(dbTranMgr.getFirstSQLFieldValue("SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "'"))) {
                    return true;
                } else {
                    logger.info("新增业务类型---" + businessCode + "---id:" + id);
                }

                flag = false;

                if (addDocInfo(dbTranMgr, id, parentId, name)) {
                    businessId = dbTranMgr.getSequence("S_BASIC_DOC_BUSINESS");
                    if (addBusinessInfo(dbTranMgr, id, businessId, businessCode, name)) {
                        processId = dbTranMgr.getSequence("S_BASIC_DOC_BUSINESS");
                        if (addDocProcess(dbTranMgr, id, businessId, processId, "create", "创建")) {
                            paramId = dbTranMgr.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                            if (addDocParam(dbTranMgr, paramId, id, businessId, processId, paramDesc)) {
                                flag = true;
                            } else {
                                message = "添加create配置失败！";
                                setMessage("添加create配置失败！");
                                logger.error(message);
                            }
                        } else {
                            message = "添加create失败！";
                            setMessage("添加create失败！");
                            logger.error(message);

                        }
                    } else {
                        message = "添加业务代码失败！";
                        setMessage("添加业务代码失败！");
                        logger.error(message);

                    }
                } else {
                    message = "添加档案类型失败！";
                    setMessage("添加档案类型失败！");
                    logger.error(message);

                }


                if (flag) {
                    flag = false;
                    processId = dbTranMgr.getSequence("S_BASIC_DOC_BUSINESS");
                    if (addDocProcess(dbTranMgr, id, businessId, processId, "query", "查看")) {
                        paramId = dbTranMgr.getSequence("S_BASIC_DOC_PROCESS_PARAM");
                        if (addDocParam(dbTranMgr, paramId, id, businessId, processId, "FIELD01")) {
                            flag = true;
                        } else {
                            message = "添加query配置失败！";
                            setMessage("添加query配置失败！");
                            logger.error(message);

                        }
                    } else {
                        message = "添加query失败！";
                        setMessage("添加query失败！");
                        logger.error(message);

                    }
                }
            }
        }


        return flag;
    }

    private boolean addUse(DBExecuteTranMgr dbTranMgr, Map<String, Object> xmlMap) {
        boolean flag = false;

        String code = (String) xmlMap.get("CZGYZH");
        String name = (String) xmlMap.get("CZGYMC");
        String branchCode = (String) xmlMap.get("YWBLJGDM");

        if (BasicStringUtil.isNotNullString(dbTranMgr.getFirstSQLFieldValue("select CODE, NAME,BRANCH_CODE from CMB_USERS where CODE='" + code + "'"))) {
            return true;
        } else {
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into cmb_users (code, name, branch_code) values ('" + code + "', '" + name + "', '" + branchCode + "')")) {
                flag = true;
            } else {
                message = "cmb_users用户表内数据插入失败！sql:";
                setMessage("cmb_users用户表内数据插入失败！");
                logger.error(message);
            }
        }

        return flag;
    }


    private boolean addBranch(DBExecuteTranMgr dbTranMgr, Map<String, Object> xmlMap) {
        boolean flag = false;
        boolean flag1 = false;

        String code = (String) xmlMap.get("YWBLJGDM");
        String name = (String) xmlMap.get("YWBLJGMC");
        String parentCode = "01";

        if (BasicStringUtil.isNotNullString(dbTranMgr.getFirstSQLFieldValue("select BRANCH_CODE, NAME,BRANCH_CODE from CMB_BRANCH where BRANCH_CODE='" + code + "'"))) {
            flag = true;
        } else {
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into CMB_BRANCH (BRANCH_CODE, NAME, PARENT_BRANCH_CODE) values ('" + code + "', '" + name + "', '" + parentCode + "')")) {
                flag = true;
            } else {
                message = "CMB_BRANCH机构表内数据插入失败！";
                setMessage("CMB_BRANCH机构表内数据插入失败！");
                logger.error(message);

            }
        }

        String code1 = (String) xmlMap.get("YWCSJGDM");
        String name1 = (String) xmlMap.get("YWCSJGMC");

        if (BasicStringUtil.isNotNullString(dbTranMgr.getFirstSQLFieldValue("select BRANCH_CODE, NAME,BRANCH_CODE from CMB_BRANCH where BRANCH_CODE='" + code1 + "'"))) {
            flag1 = true;
        } else {
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL("insert into CMB_BRANCH (BRANCH_CODE, NAME, PARENT_BRANCH_CODE) values ('" + code1 + "', '" + name1 + "', '" + parentCode + "')")) {
                flag1 = true;
            } else {
                message = "CMB_BRANCH机构表内数据插入失败！";
                setMessage("CMB_BRANCH机构表内数据插入失败！");
                logger.error(message);
            }
        }
        if (flag && flag1) {
            return true;
        } else {
            return false;
        }

    }
}