package ajax;

import basic.*;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataTrackingAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(DataTrackingAction.class.getName());

    public static void main(String[] args) {
        String url = "http://192.168.0.205:8080/docAjxxJnxxCreateAction.do?user=9981&AJ_SCANMAN=9981&BUSINESS_CODE=YJS005&AJ_BRANCH=00087102&AJ_DATE=20240830&AJ_NAME=张三&FIELD01=262035247&AJ_LOAN=&AJ_SHARE_ID=&mode=scan";
        System.out.println("url = " + url);

        try {
            url = URLEncoder.encode(url, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        System.out.println("url = " + url);
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        logger.info("进入数据留痕!");
        String keyinfoJnxxNo = "60000";
        String keyinfoJnxxTitle = "第三方关键信息留痕文件";

        String baowenJnxxNo = "70000";
        String baowenJnxxTitle = "报文原文文件";
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String data = "";
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        try {
            data = myMethod(request);
        } catch (Exception e) {
            logger.error("获取参数异常", e);
            e.printStackTrace();
        }

        String field01 = "";
        String business_code = "";
        Map reqMap;
        List<Map> dataList;
        String code = "0";
        String message = "";

        Map<String, String> resultMap = new HashMap<String, String>();


        if (data != null && !data.isEmpty()) {
            try {
                WriteTxtToFile(BasicFileUtil.getMakeStandardFilePath(getRootTempPath(), BasicDateUtil.getCurrentDateFormatString("yyyy-MMdd-HHmm-ss-SSS") + ".json"), data);
                reqMap = BasicJsonUtil.getMapFromJson(data);
                if (!reqMap.isEmpty()) {
                    field01 = String.valueOf(reqMap.get("field01"));
                    business_code = String.valueOf(reqMap.get("business_code"));
                    if (BasicStringUtil.isNullString(field01, business_code)) {
                        message = "field01或business_code为空";
                        logger.error(message);
                    } else {
                        dataList = BasicJsonUtil.getListFromJson(String.valueOf(reqMap.get("data")));
                        if (!dataList.isEmpty()) {
                            String source_type;
                            for (Map<String, Object> map : dataList) {
                                code = "0";
                                source_type = String.valueOf(map.get("source_type"));
                                if (!source_type.isEmpty()) {
                                    String tableName;
                                    Map<String, String> ghMap = new HashMap();
                                    boolean flag = false;
                                    if ("LH001".equals(source_type)) {
                                        tableName = "lh001_list";
                                        keyinfoJnxxNo = "16182";
                                        keyinfoJnxxTitle = "婚姻信息";
                                        flag = insListData(dbTran, field01, business_code, resultMap, map, tableName, ghMap, flag);
                                    } else if ("LH002".equals(source_type)) {
                                        tableName = "lh002_float";
                                        keyinfoJnxxNo = "16183";
                                        keyinfoJnxxTitle = "楼盘信息";
                                        flag = insData(dbTran, field01, business_code, resultMap, map, tableName, ghMap, flag);
                                    } else if ("LH003".equals(source_type)) {
                                        tableName = "lh003_list";
                                        keyinfoJnxxNo = "16185";
                                        keyinfoJnxxTitle = "身份信息";
                                        flag = insListData(dbTran, field01, business_code, resultMap, map, tableName, ghMap, flag);
                                    } else if ("LH004".equals(source_type)) {
                                        tableName = "lh004_float";
                                        keyinfoJnxxNo = "16191";
                                        keyinfoJnxxTitle = "收款账户信息";
                                        flag = insData(dbTran, field01, business_code, resultMap, map, tableName, ghMap, flag);
                                    } else if ("LH005".equals(source_type)) {
                                        tableName = "lh005_list";
                                        keyinfoJnxxNo = "16187";
                                        keyinfoJnxxTitle = "解除止付信息";
                                        flag = insListData(dbTran, field01, business_code, resultMap, map, tableName, ghMap, flag);
                                    } else if ("LH006".equals(source_type)) {
                                        tableName = "lh006";
                                        keyinfoJnxxNo = "16189";
                                        keyinfoJnxxTitle = "合同备案信息";
                                        flag = insLH006Data(dbTran, field01, business_code, resultMap, map, ghMap, flag, tableName);
                                    } else if ("LH007".equals(source_type)) {
                                        tableName = "lh007";
                                        keyinfoJnxxNo = "16220";
                                        keyinfoJnxxTitle = "止付信息表";
                                        flag = insLH006Data(dbTran, field01, business_code, resultMap, map, ghMap, flag, tableName);
                                    }
                                    if (flag) {
                                        String ajType = getAjType(dbTran, business_code);
                                        if (BasicStringUtil.isNotNullString(ajType)) {
                                            String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE='" + ajType + "' AND FIELD01='" + field01 + "'");
                                            if (BasicStringUtil.isNotNullString(ajCode)) {
                                                //                                            if (createJnxx(ajCode, baowenJnxxNo, baowenJnxxTitle, dbTran)) {
                                                //                                                logger.info("创建原始报文留目录成功！");
                                                //                                            } else {
                                                //                                                message = "创建原始报文留目录失败！ajCode：" + ajCode + ",baowenJnxxNo:" + baowenJnxxNo;
                                                //                                                logger.error(message);
                                                //                                                break;
                                                //                                            }
                                                if (createJnxx(ajCode, keyinfoJnxxNo, keyinfoJnxxTitle, dbTran)) {
                                                    if (getYewuPdfAndUpload(source_type, ajCode, keyinfoJnxxNo, ghMap)) {
                                                        message = "成功！";
                                                        logger.info(keyinfoJnxxTitle + "固化上传成功！");
                                                        code = "1";
                                                    } else {
                                                        message = keyinfoJnxxTitle + "固化上传失败！";
                                                        logger.error(message);
                                                        logger.error("data: " + data);
                                                        break;
                                                    }
                                                } else {
                                                    message = "创建关键信息留痕文件目录失败！ajCode：" + ajCode + ",keyinfoJnxxNo:" + keyinfoJnxxNo;
                                                    logger.error(message);
                                                    logger.error("data: " + data);

                                                    break;
                                                }
                                            } else {
                                                message = "档案不存在，field01： " + field01;
                                                logger.error(message);
                                                logger.error("data: " + data);

                                                break;

                                            }
                                        } else {
                                            message = "业务代码未配置，business_code： " + business_code;
                                            logger.error(message);
                                            logger.error("data: " + data);
                                            break;
                                        }

                                    } else {
                                        message = "固化数据记表失败，请检查日志";
                                        logger.error(message);
                                        logger.error("data: " + data);

                                        break;
                                    }


                                } else {
                                    message = "source_type为空";
                                    logger.error(message);
                                    logger.error("data: " + data);
                                    break;
                                }
                            }
                        } else {
                            message = "协查数据对象data为空";
                            logger.error(message);
                            logger.error("data: " + data);

                        }

                    }
                } else {
                    message = "json格式有误，请检查！";
                    logger.error(message);
                    logger.error("data: " + data);

                }
            } catch (Exception e) {
                message = "data参数解析异常";
                logger.error(message);
                logger.error("data: " + data);
                e.printStackTrace();
            }
        } else {
            message = "json数据为空，请检查！";
            logger.error(message);
        }


        resultMap.put("code", code);
        resultMap.put("message", message);
        ajaxJsonActionItem.setAjaxContentType("application/json;charset=UTF-8");
        ajaxJsonActionItem.setAjaxReturnString(BasicJsonUtil.getJsonFromMap(resultMap));
        logger.info("数据留痕结束!");

        return true;
    }

    private boolean insData(DBExecuteTranMgr dbTran, String field01, String business_code, Map<String, String> resultMap, Map map, String tableName, Map<String, String> ghMap, boolean flag) {
        dbTran.ExecuteUpdateSQL("delete from " + tableName + " where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        String message;
        try {
            Map<String, Object> pdfDataMap = (Map) map.get("pdf_data");
            if (pdfDataMap == null || pdfDataMap.isEmpty()) {
                message = "没有获取到浮动区数据，请检查json格式！";
                logger.error(message);
                logger.error(map.get("pdf_data"));
                resultMap.put("message", message);
                return false;
            }
            String colValue;
            String colName;
            DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
//        String id = dbTran.getSequence("S_" + tableName);
            String id = dbTran.getFirstSQLFieldValue("select max(id)+1 from " + tableName);
            if (BasicStringUtil.isNullString(id)) {
                id = "1";
            }
            dbField.addInsertField(new DbField("ID", id));
            dbField.addInsertField(new DbField("YWLSH", field01));
            dbField.addInsertField(new DbField("YWLXDM", business_code));
            System.out.println("pdfDataMap = " + pdfDataMap);
            for (Map.Entry entry : pdfDataMap.entrySet()) {
                colName = String.valueOf(entry.getKey());
                colValue = String.valueOf(entry.getValue());
                dbField.addInsertField(new DbField(colName, colValue));
            }
            String insertSql = dbField.getInsertSql();
            logger.info("获取到的插入sql为:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                logger.info("------记录留痕数据成功了");
                flag = true;
            } else {
                message = "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql;
                logger.error(message);
                resultMap.put("message", message);
            }
            ghMap.put("id", id);
        } catch (Exception e) {
            message = "浮动区数据解析异常，请检查日志！";
            logger.error(message);
            resultMap.put("message", message);
            e.printStackTrace();

        }
        return flag;
    }

    private boolean insLH006Data(DBExecuteTranMgr dbTran, String field01, String business_code, Map<String, String> resultMap, Map map, Map<String, String> ghMap, boolean flag, String tableName) {
        dbTran.ExecuteUpdateSQL("delete from " + tableName + "_float where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        dbTran.ExecuteUpdateSQL("delete from " + tableName + "_list_001 where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        if ("lh006".equals(tableName)) {
            dbTran.ExecuteUpdateSQL("delete from " + tableName + "_list_002 where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        }
        String message;
        try {
            Map<String, Object> pdfDataMap = (Map) map.get("pdf_data");
            if (pdfDataMap == null || pdfDataMap.isEmpty()) {
                message = "没有获取到浮动区数据，请检查json格式！";
                logger.error(message);
                logger.error(map.get("pdf_data"));
                resultMap.put("message", message);
                return false;
            }
            String colValue;
            String colName;
            DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName + "_float");
            String id = dbTran.getFirstSQLFieldValue("select max(id)+1 from " + tableName + "_float");
            if (BasicStringUtil.isNullString(id)) {
                id = "1";
            }
            dbField.addInsertField(new DbField("ID", id));
            dbField.addInsertField(new DbField("YWLSH", field01));
            dbField.addInsertField(new DbField("YWLXDM", business_code));
            for (Map.Entry entry : pdfDataMap.entrySet()) {
                colName = String.valueOf(entry.getKey());
                if ("list_01".equals(colName)) {
                    String list01 = tableName + "_list_001";
                    List<Map<String, String>> pdfDataList = BasicJsonUtil.getListFromJson(String.valueOf(entry.getValue()));
                    if (pdfDataList.size() == 0) {
                        message = "没有获取到list_01表格区数据，请检查json格式！";
                        logger.error(message);
                        logger.error(String.valueOf(map.get("pdf_data")));
                        resultMap.put("message", message);
                        return false;
                    }
                    flag = insLH006ListData(dbTran, field01, business_code, pdfDataList, list01, flag);
                    if (!flag) {
                        return false;
                    }
                } else if ("list_02".equals(colName)) {
                    String list02 = tableName + "_list_002";
                    List<Map<String, String>> pdfDataList = BasicJsonUtil.getListFromJson(String.valueOf(entry.getValue()));
                    if (pdfDataList.size() == 0) {
                        message = "没有获取到list_02表格区数据，请检查json格式！";
                        logger.error(message);
                        logger.error(String.valueOf(map.get("pdf_data")));
                        resultMap.put("message", message);
                        return false;
                    }
                    flag = insLH006ListData(dbTran, field01, business_code, pdfDataList, list02, flag);
                    if (!flag) {
                        return false;
                    }
                } else {
                    colValue = String.valueOf(entry.getValue());
                    dbField.addInsertField(new DbField(colName, colValue));
                }

            }
            String insertSql = dbField.getInsertSql();
            logger.info("获取到的插入sql为:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                flag = true;
            } else {
                message = "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql;
                logger.error(message);
                resultMap.put("message", message);
                flag = false;
            }
            ghMap.put("id", id);
            ghMap.put("ywlsh", field01);
            ghMap.put("ywlxdm", business_code);
        } catch (Exception e) {
            message = "浮动区数据解析异常，请检查日志！";
            logger.error(message);
            resultMap.put("message", message);
            e.printStackTrace();
        }
        return flag;
    }

    private boolean insListData(DBExecuteTranMgr dbTran, String field01, String business_code, Map<String, String> resultMap, Map map, String tableName, Map<String, String> ghMap, boolean flag) {
        dbTran.ExecuteUpdateSQL("delete from " + tableName + " where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        String message;
        String colValue;
        String colName;
        List<Map<String, String>> pdfDataList = BasicJsonUtil.getListFromJson(String.valueOf(map.get("pdf_data")));
        if (pdfDataList.size() == 0) {
            message = "没有获取到表格区数据，请检查json格式！";
            logger.error(message);
            logger.error(String.valueOf(map.get("pdf_data")));
            resultMap.put("message", message);
            return false;
        }
        String id = "1";
        for (Map<String, String> pdfData : pdfDataList) {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);

//            String id = dbTran.getSequence("S_" + tableName);
            id = dbTran.getFirstSQLFieldValue("select max(id)+1 from " + tableName);
            if (BasicStringUtil.isNullString(id)) {
                id = "1";
            }
            dbField.addInsertField(new DbField("ID", id));
            dbField.addInsertField(new DbField("YWLSH", field01));
            dbField.addInsertField(new DbField("YWLXDM", business_code));
            for (Map.Entry<String, String> entry : pdfData.entrySet()) {
                colName = entry.getKey();
                colValue = entry.getValue();
                dbField.addInsertField(new DbField(colName, colValue));
            }
            String insertSql = dbField.getInsertSql();
            logger.info("获取到的插入sql为:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                logger.info("------记录留痕数据成功了");
                flag = true;
            } else {
                message = "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql;
                logger.error(message);
                resultMap.put("message", message);
                flag = false;
                break;
            }
        }
        ghMap.put("ywlsh", field01);
        ghMap.put("ywlxdm", business_code);
        return flag;
    }

    private boolean insLH006ListData(DBExecuteTranMgr dbTran, String field01, String business_code, List<Map<String, String>> pdfDataList, String tableName, boolean flag) {

        dbTran.ExecuteUpdateSQL("delete from " + tableName + " where ywlsh = '" + field01 + "' and ywlxdm ='" + business_code + "'");
        String message;
        String colValue;
        String colName;
        String id = "1";
        for (Map<String, String> pdfData : pdfDataList) {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
            id = dbTran.getFirstSQLFieldValue("select max(id)+1 from " + tableName);
            if (BasicStringUtil.isNullString(id)) {
                id = "1";
            }
            dbField.addInsertField(new DbField("ID", id));
            dbField.addInsertField(new DbField("YWLSH", field01));
            dbField.addInsertField(new DbField("YWLXDM", business_code));
            for (Map.Entry<String, String> entry : pdfData.entrySet()) {
                colName = entry.getKey();
                colValue = entry.getValue();
                dbField.addInsertField(new DbField(colName, colValue));
            }
            String insertSql = dbField.getInsertSql();
            logger.info("获取到的插入sql为:" + insertSql);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                logger.info("------记录留痕数据成功了");
                flag = true;
            } else {
                message = "记录留痕数据失败，请检查数据完整性！失败的sql为：" + insertSql;
                logger.error(message);
                flag = false;
                break;
            }
        }

        return flag;
    }


    private boolean getYewuPdfAndUpload(String source_type, String ajCode, String keyinfoJnxxNo, Map<String, String> ghMap) {
        boolean retFlag = false;
        String fileName = source_type + BasicStringUtil.getRandomTimeString(4) + ".pdf";
        String pdfPath = BasicFileUtil.getMakeFilePath(getRootTempPath(), fileName);
        File ghPdfFile = new File(pdfPath);
        Map<String, String> paramMap = new HashMap();
        paramMap.put("id", ghMap.get("id"));
        paramMap.put("ywlsh", ghMap.get("ywlsh"));
        paramMap.put("ywlxdm", ghMap.get("ywlxdm"));
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(source_type);
        retFlag = tmpField.writePdfTemplateFile(ghPdfFile, paramMap);
        if (retFlag) {
            // 开始获取文件名称。
            docClient client = getDocClient();
            if (client != null) {
                client.cleanDocument(ajCode, keyinfoJnxxNo);
                if (client.openDocument(ajCode, keyinfoJnxxNo, 1)) {
                    if (!client.appendFile(pdfPath)) {
                        logger.error("文档服务器上传文件失败。。。。" + client.getMessage());
                        return false;
                    }
                    client.closeDocument();
                } else {
                    logger.error("打开案卷失败:" + client.getMessage());
                    return false;
                }
            } else {
                logger.error("文档服务器连接失败！");
                return false;
            }
            client.disConnectServer();

        } else {
            logger.error("业务PDF固化失败了！" + tmpField.getMessage());
        }
        return retFlag;


    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }


    //创建目录（操作留痕）
    public boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;

        if (!dbTran.isExistsData("select aj_code from loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no =" + jnxxNo + "")) {
            Map ajxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_branch,aj_type from loan_main_ajxx where aj_code ='" + ajCode + "'");
            Map jnxxMap = new HashMap();
            String itemOrder = dbTran.getFirstSQLFieldValue("select max(item_order)+1 from loan_main_jnxx where aj_code ='" + ajCode + "' ");
            if (BasicStringUtil.isNullString(itemOrder)) {
                itemOrder = "1";
            }
            jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
            jnxxMap.put("JNXX_TITLE", jnxxTitle);
            jnxxMap.put("JNXX_NO", jnxxNo);
            jnxxMap.put("ITEM_ORDER", itemOrder);
            String insertSql = "insert into  loan_main_jnxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}','{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
            insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                retFlag = true;
            } else {
                logger.info("创建目录失败了，insertSql :" + insertSql);
            }
        } else {
            logger.info("案卷：" + ajCode + "目录jnxx_no" + jnxxNo + "已存在，无需创建");
            retFlag = true;
        }

        return retFlag;
    }


    /**
     * @param Url  请求链接
     * @param data 请求参数
     * @return 返回结果
     */
    public static String sendEncodePost(String Url, String data) {
        String res = "";
        try {
            // 创建URL对象
            URL url = new URL(Url);
            // 创建HttpURLConnection对象
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置请求方法为POST
            connection.setRequestMethod("POST");
            // 设置请求头
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "");

            // 启用输出流和输入流
            connection.setDoOutput(true);
            connection.setDoInput(true);
            // 构建请求体参数
            // 将请求体参数写入连接
            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(data.getBytes());
            outputStream.flush();
            outputStream.close();
            // 发送请求并获取响应
            int responseCode = connection.getResponseCode();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            // 打印响应结果
            System.out.println("Response Code: " + responseCode);
            System.out.println("Response Body: " + response.toString());
            res = response.toString();
            // 关闭连接
            connection.disconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return res;
    }

    /**
     * @return ROOT根目录下temp文件夹绝对路径
     */

    public static String getRootTempPath() {
        String classpath = DataTrackingAction.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }

    /**
     * 根据业务码(ywlxdm)查询对应的CODE值。
     *
     * @param dbTranMgr 数据库事务管理器，用于执行SQL查询。
     * @param ywlxdm    业务码，用于指定查询的特定业务。
     * @return 返回查询到的第一个CODE值，如果没有匹配的记录则返回null。
     */
    public String getAjType(DBExecuteTranMgr dbTranMgr, String ywlxdm) {
        // 构造SQL语句，通过业务码查询BASIC_DOC_INFO表中的CODE值
        return dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "')");
    }

    /**
     * post获取传参
     */
    public String myMethod(HttpServletRequest request) {
        System.out.println("读取参数开始时间：" + BasicDateUtil.getCurrentDateFormatString("yyyy-MMdd-HHmm-ss-SSS"));
        StringBuilder sb = new StringBuilder();
        try {
            // 增加缓冲区大小以提高效率
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(request.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            logger.error("Error reading request body", e);
            // 可以返回一个错误消息或空字符串
            return "";
        }
        System.out.println("读取参数结束时间：" + BasicDateUtil.getCurrentDateFormatString("yyyy-MMdd-HHmm-ss-SSS"));

        return sb.toString();
    }


    private static void WriteTxtToFile(String filePath, String textToWrite) {
        try {
            // 创建文件对象
            File file = new File(filePath);

            // 创建 FileWriter 对象，如果文件不存在则会自动创建
            FileWriter fileWriter = new FileWriter(file);

            // 可选：包装 FileWriter 为 BufferedWriter
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            // 写入文本
            bufferedWriter.write(textToWrite);

            // 关闭 BufferedWriter 也会关闭 FileWriter
            bufferedWriter.close();

            System.out.println("Text has been written to the file successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
