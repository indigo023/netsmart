package dygjj.webservice.util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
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
import systemconfig.systemConfigMgr;

import javax.activation.DataHandler;
import java.io.*;
import java.util.*;

public class WebserviceUtil {
    int bufferSize = 1024;
    String message = "";
    Logger logger = Logger.getLogger(WebserviceUtil.class.getName());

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

                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "'");
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM  WHERE AJ_CODE='" + ajCode + "'");
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

                flag = true;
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
                    dbField.addInsertField(new DbField("AJ_NAME",ajtm));
                    dbField.addInsertField(new DbField("AJ_YEAR", ajYear));
                    dbField.addInsertField(new DbField("AJ_DATE", ywrq));
                    dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                    dbField.addInsertField(new DbField("AJ_BRANCH", ywbljg));
                    dbField.addInsertField(new DbField("AJ_NO", ajNo));
                    dbField.addInsertField(new DbField("AJ_SAVETIME", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("AJ_SCANBRANCH",ywcsjg));
                    dbField.addInsertField(new DbField("AJ_SCANMAN", czgyzh));
                    dbField.addInsertField(new DbField("AJ_SCANDATE", BasicDateUtil.getCurrentDateString()));
                    dbField.addInsertField(new DbField("FLAG", "0", "NUMBER"));
                    //dbField.addInsertField(new DbField("AJ_CUSTOM_ISNEED", "1", "NUMBER"));
                    dbField.addInsertField(new DbField("FIELD01", ywlsh));// 业务流水号(唯一标识)

                    //待明确
                    dbField.addInsertField(new DbField("FIELD02",ywrq));// 业务日期
                    dbField.addInsertField(new DbField("FIELD03", (String) dataMap.get("ZJHM")));// 身份证号
                    dbField.addInsertField(new DbField("FIELD04", (String) dataMap.get("SHXYDM")));// 社会信用代码
                    dbField.addInsertField(new DbField("FIELD05", (String) dataMap.get("DWMC")));// 单位名称

                    //dbField.addInsertField(new DbField("FIELD06", (String) dataMap.get("DWZH")));// 单位账号
                    //dbField.addInsertField(new DbField("FIELD07", (String) dataMap.get("DWMC")));// 单位名称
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
                        logger.info("添加案卷数据成功！");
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
        String mlxh = "";
        //String cjrq = "";
        String ywrq = (String) dataMap.get("YWRQ");
        //String sfbs = "";

        List docList = (List) dataMap.get("docList");
        Map docMap = null;
        DbFieldSqlUtil dbField = null;
        for (Iterator iterator = docList.iterator(); iterator.hasNext(); ) {
            docMap = (Map) iterator.next();
            jnxxNo = (String) docMap.get("MLBH");
            jnxxTitle = (String) docMap.get("MLMC");
            mlxh = (String) docMap.get("MLXH");
            //cjrq = (String) docMap.get("CJRQ");
            //sfbs = (String) docMap.get("SFBS");

            if (BasicStringUtil.isNotNullString(jnxxNo, jnxxTitle, mlxh)) {
                if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                    dbField = new DbFieldSqlUtil("");
                    dbField.addInsertField(new DbField("AJ_CODE", ajCode));
                    dbField.addInsertField(new DbField("JNXX_NO", jnxxNo, "NUMBER"));
                    dbField.addInsertField(new DbField("ITEM_ORDER", mlxh, "NUMBER"));
                    dbField.addInsertField(new DbField("AJ_YEAR", ywrq.substring(0, 4)));
                    dbField.addInsertField(new DbField("AJ_TYPE", ajType));
                    dbField.addInsertField(new DbField("AJ_BRANCH", (String) dataMap.get("YWBLJGDM")));
                    dbField.addInsertField(new DbField("JNXX_DATE", ywrq));
                    dbField.addInsertField(new DbField("JNXX_TITLE", jnxxTitle));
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
            } else if (BasicStringUtil.isNullString(mlxh)) {
                message = "目录序号为空！";
                setMessage("目录序号为空！");
                flag = false;
                break;
            } /*else if (BasicStringUtil.isNullString(cjrq)) {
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
     * @param dataMap   解析Map
     * @param srcPath   解压路径
     * @return
     */
    public boolean appendFile(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String srcPath) {
        boolean flag = true;

        docClient client = getDocClient();
        if (client != null) {
            List docList = (List) dataMap.get("docList");
            Map docMap = null;
            List<String> fileList = null;

            String ajCode = (String) dataMap.get("AJ_CODE");
            String jnxxNo = "";
            String folderPath = "";

            for (Iterator iterator = docList.iterator(); iterator.hasNext(); ) {
                docMap = (Map) iterator.next();
                jnxxNo = (String) docMap.get("MLBH");

                folderPath = BasicFileUtil.getMakeStandardFilePath(srcPath, jnxxNo);

                client.cleanDocument(ajCode, jnxxNo);

                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    System.out.println("folderPath:" + folderPath);
                    client.setLocalDirectory(folderPath);
                    fileList = (List<String>) docMap.get("images");
                    if (fileList != null) {
                        for (Iterator iterator2 = fileList.iterator(); iterator2.hasNext(); ) {
                            String fileName = (String) iterator2.next();
                            System.out.println(fileName);

                            if (client.appendFile(fileName)) {
                                flag = true;
                            } else {
                                flag = false;
                                logger.info("文件上传失败！" + client.getMessage());
                                message = "文件上传失败！";
                                setMessage("文件上传失败！");
                                break;
                            }
                        }
                    }
                } else {
                    flag = false;
                    logger.info("打开案卷失败！" + client.getMessage());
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
            Iterator it = document.getRootElement().elementIterator();
            List<Map> list = new ArrayList<Map>();

            while (it.hasNext()) {
                Element docsElement = (Element) it.next();
                if ("doc".equals(docsElement.getName())) {
                    Map<String, Object> docMap = new TreeMap<String, Object>();

                    Iterator iterator = docsElement.elementIterator();
                    while (iterator.hasNext()) {
                        Element docChild = (Element) iterator.next();
                        if ("images".equals(docChild.getName())) {
                            List<String> imageList = new ArrayList<String>();
                            Iterator iterator4 = docChild.elementIterator();
                            while (iterator4.hasNext()) {
                                imageList.add(((Element) iterator4.next()).getStringValue());
                            }

                            docMap.put("images", imageList);
                        } else {
                            docMap.put(docChild.getName().toUpperCase(), docChild.getStringValue());
                        }
                    }

                    list.add(docMap);
                } else {
                    zipDataMap.put(docsElement.getName().toUpperCase(), docsElement.getStringValue());
                }


            }

            zipDataMap.put("docList", list);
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

    /**
     * 获取ROOT文件夹路径
     *
     * @return
     */
    public String getRootPath() {
        String classpath = WebserviceUtil.class.getClassLoader().getResource("/").getPath();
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
        System.out.println("压缩文件临时路径:" + destZipFilePath);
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
            System.out.println("dataHandler 路径错误!!");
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
                System.out.println("文件流关闭异常,上传文件失败!");
                return null;
            }
        }

        return destZipFilePath;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 压缩包解压
     *
     * @param zipFilename 压缩包路径
     * @param destFolder  解压存放路径
     * @param uniCode     编码方式
     * @return
     */
    public boolean unZip(String zipFilename, String destFolder, String uniCode) {
        System.out.println("开始解压文件");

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
}