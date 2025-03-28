package netsmart.custom.util;

import basic.*;
import database.DBExecuteTranMgr;
import database.DBTableField;
import database.databaseIDMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class SingleGuiDangUtil {
    public static final Logger logger = Logger.getLogger(SingleGuiDangUtil.class.getName());

    /**
     * 校验文件MD5值
     *
     * @param file 文件file对象
     * @return 文件MD5值
     */
    public static String getFileMD5Checksum(File file) {
        StringBuilder sb = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }

            fis.close();
            byte[] md5Bytes = md.digest();
            sb = new StringBuilder();
            for (byte md5Byte : md5Bytes) {
                sb.append(Integer.toString((md5Byte & 0xff) + 0x100, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException | IOException e) {
            System.out.println("校验文件MD5值出错" + e);
        }

        if (sb != null) {
            return sb.toString();
        }
        return null;
    }

    //创建档案
    public String createAjxxJnxxFile(Map<String, Object> xmlMap, String unZipFilePath, String ywlxdm, String ywlsh, String batchNumber, DBExecuteTranMgr dbTranMgr, Map<String, Object> xwMap) {
        String errMessage = "";
        try {
            String[] magic = ywlxdm.split("-", -1);
            String yjmldm = magic.length > 0 ? magic[0] : "";
            logger.info("一级门类：" + yjmldm);
            String ejmldm = magic.length > 1 ? magic[1] : "";
            if (BasicStringUtil.isNotNullString(ejmldm)) {
                logger.info("二级门类：" + ejmldm);
            }
            String wtdm = magic.length > 2 ? magic[2] : "";
            if (BasicStringUtil.isNotNullString(wtdm)) {
                logger.info("问题代码：" + wtdm);
            }
            Map<String, String> ajxxMap;
            String ajCode = "";
            if (BasicStringUtil.isNotNullString(yjmldm)) {
                String ajType = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE DOC_CLASS='" + yjmldm + "'");
                String ajOneEvent = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_SAVE FROM BASIC_DOC_INFO WHERE DOC_CLASS='" + yjmldm + "'");
                //创建档案
                ajxxMap = addAjxx(dbTranMgr, xmlMap, ajType, yjmldm, ejmldm, ywlxdm, ywlsh, wtdm, ajOneEvent);
                if ("1".equals(ajxxMap.get("code"))) {
                    ajCode = ajxxMap.get("ajCode");
                    String sql = "UPDATE ZAIXIAN_JIESHOU_DETAIL SET AJ_CODE='" + ajCode + "' WHERE BATCH_NUMBER='" + batchNumber + "' AND YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'";
                    if (!dbTranMgr.ExecuteUpdateOnlyoneSQL(sql)) {
                        logger.error("更新接收明细表失败,sql:" + sql);
                    }
                    //创建目录

                    errMessage = addJnxx(dbTranMgr, xmlMap, ajCode, ajType, ajxxMap, yjmldm);
                    if (BasicStringUtil.isNullString(errMessage)) {
                        //上传文件
                        errMessage = appendFile(dbTranMgr, xmlMap, unZipFilePath, ajCode);
                        if (BasicStringUtil.isNullString(errMessage)) {
                            logger.info("文件上传成功");
                            try {
                                if (!"KU".equals(yjmldm)) {
                                    //生命周期记录,业务行为元数据不需要记录在档案生命周期
                                    List<Map> xwlhList = (List<Map>) xwMap.get("文件");
                                    String ajName = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                                    for (Map xwmap : xwlhList) {
                                        String userName = dbTranMgr.getFirstSQLFieldValue("SELECT USERNAME FROM USERS WHERE NAME='" + xwmap.get("处理者") + "'");
                                        String id = dbTranMgr.getSequence("S_LOAN_MAIN_MARK_LOG");
                                        String insSql = "INSERT INTO LOAN_MAIN_MARK_LOG(AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME,DO_DESC,ID)VALUES('" + ajCode + "','" + userName + "','" + ajName + "','" + xwmap.get("处理类型") + "',to_date('" + xwmap.get("处理时间") + "','yyyy-mm-dd hh24:mi:ss'),'" + xwmap.get("处理动作") + xwmap.get("处理结果") + "','" + id + "')";
                                        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(insSql)) {
                                            logger.info("记录生命周期表成功");
                                        } else {
                                            logger.error("记录生命周期表失败,sql:" + insSql);
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                logger.error(e.getMessage(), e);
                            }
                        } else {
                            docClient client = getDocClient();
                            if (client != null) {
                                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                                client.deleteMultDocument(ajCode);
                                client.disConnectServer();
                            }
                        }
                    } else {
                        docClient client = getDocClient();
                        if (client != null) {
                            dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                            dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                            client.deleteMultDocument(ajCode);
                            client.disConnectServer();
                        }
                    }
                } else {
                    errMessage = "档案创建错误信息:" + ajxxMap.get("message");
                }
            } else {
                errMessage = "业务类型代码中一级门类为空";
            }

        } catch (Exception e) {
            errMessage = "创建档案异常:" + e.getMessage();
            e.printStackTrace();
        }
        if (BasicStringUtil.isNotNullString(errMessage)) {
            logger.error(errMessage);
        }

        //创建档案
        return errMessage;
    }


    public boolean createJnxxAndUploadFiles(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran, String unZipFilePath) {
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

        if (retFlag) {
            List<String> filePaths = FindFilesUtil.listAllFiles(unZipFilePath);
            if (!filePaths.isEmpty()) {
                for (String filePath : filePaths) {
                    // 开始获取文件名称。
                    logger.info("文件完整路径：" + filePath);

                    if (BasicFileUtil.getFileSize(filePath) > 0) {
                        docClient client = getDocClient();
                        if (client != null) {
                            if (client.openDocument(ajCode, jnxxNo, 1)) {
                                logger.info("aj_code:" + ajCode + "---jnxx_no:" + jnxxNo);
                                client.setFileDescUTF(new File(filePath).getName());
                                if (client.appendFile(filePath)) {
                                    logger.info("上传文件成功！");
                                } else {
                                    logger.error("文档服务器上传文件失败。。。。" + client.getMessage());
                                    retFlag = false;
                                    break;
                                }
                                client.closeDocument();
                            } else {
                                logger.error("打开案卷失败:" + client.getMessage());
                                retFlag = false;
                                break;

                            }
                            client.disConnectServer();
                        } else {
                            logger.error("文档服务器连接失败！");
                            retFlag = false;
                            break;

                        }
                    } else {
                        logger.error("文件不存在或大小为0");
                        retFlag = false;
                        break;
                    }
                }
            } else {
                System.out.println("No files found in the directory.");
            }


        }


        return retFlag;
    }

    public int getJnxxNo(DBExecuteTranMgr dbExecute, String ajCode, int jnxxNo) {
        int res;
        if (dbExecute.isExistsData("SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
            jnxxNo += 1;
            return getJnxxNo(dbExecute, ajCode, jnxxNo);
        } else {
            res = jnxxNo;
            return res;
        }
    }

    public String createAjxxJnxxFileWs(Map<String, String> xmlMap, String unZipFilePath, String ywlxdm, String ywlsh, String batchNumber, DBExecuteTranMgr dbTran) {
        String errMessage = "";
        try {
            String[] magic = ywlxdm.split("-", -1);
            String yjmldm = magic.length > 0 ? magic[0] : "";
            logger.info("一级门类：" + yjmldm);
            String ejmldm = magic.length > 1 ? magic[1] : "";
            if (BasicStringUtil.isNotNullString(ejmldm)) {
                logger.info("二级门类：" + ejmldm);
            }
            String wtdm = magic.length > 2 ? magic[2] : "";
            if (BasicStringUtil.isNotNullString(wtdm)) {
                logger.info("问题代码：" + wtdm);
            }
            Map<String, String> ajxxMap;
            String ajCode = "";
            if (BasicStringUtil.isNotNullString(yjmldm)) {
                String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE DOC_CLASS='" + yjmldm + "'");
                String ajOneEvent = dbTran.getFirstSQLFieldValue("SELECT DOC_SAVE FROM BASIC_DOC_INFO WHERE DOC_CLASS='" + yjmldm + "'");
                //创建档案
                ajxxMap = addAjxxWs(dbTran, xmlMap, ajType, yjmldm, ejmldm, ywlxdm, ywlsh, wtdm, ajOneEvent);
                if ("1".equals(ajxxMap.get("code"))) {
                    ajCode = ajxxMap.get("ajCode");
                    String sql = "UPDATE ZAIXIAN_JIESHOU_DETAIL SET AJ_CODE='" + ajCode + "' WHERE BATCH_NUMBER='" + batchNumber + "' AND YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'";
                    if (!dbTran.ExecuteUpdateOnlyoneSQL(sql)) {
                        logger.error("更新接收明细表失败,sql:" + sql);
                    }
                    //创建目录
                    String jnxxTitle = "文件";
                    String jnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_title ='" + jnxxTitle + "'");
                    if (BasicStringUtil.isNullString(jnxxNo)) {
                        jnxxNo = String.valueOf(getJnxxNo(dbTran, ajCode, 1));
                    }

                    if (createJnxxAndUploadFiles(ajCode, jnxxNo, jnxxTitle, dbTran, unZipFilePath)) {
                        logger.info("文件上传成功");
                    } else {
                        docClient client = getDocClient();
                        if (client != null) {
                            dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                            dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                            client.deleteMultDocument(ajCode);
                            client.disConnectServer();
                        }
                        errMessage = "文件上传失败！";
                    }

                    try {
                        if (!"KU".equals(yjmldm)) {
                            //生命周期记录,业务行为元数据不需要记录在档案生命周期
                                   /* List<Map> xwlhList = (List<Map>) xwMap.get("文件");
                                    String ajName = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_NAME FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
                                    for (Map xwmap : xwlhList) {
                                        String userName = dbTranMgr.getFirstSQLFieldValue("SELECT USERNAME FROM USERS WHERE NAME='" + xwmap.get("处理者") + "'");
                                        String id = dbTranMgr.getSequence("S_LOAN_MAIN_MARK_LOG");
                                        String insSql = "INSERT INTO LOAN_MAIN_MARK_LOG(AJ_CODE,USER_CODE,AJ_NAME,DO_FLAG,CREATE_TIME,DO_DESC,ID)VALUES('" + ajCode + "','" + userName + "','" + ajName + "','" + xwmap.get("处理类型") + "',to_date('" + xwmap.get("处理时间") + "','yyyy-mm-dd hh24:mi:ss'),'" + xwmap.get("处理动作") + xwmap.get("处理结果") + "','" + id + "')";
                                        if (dbTranMgr.ExecuteUpdateOnlyoneSQL(insSql)) {
                                            logger.info("记录生命周期表成功");
                                        } else {
                                            logger.error("记录生命周期表失败,sql:" + insSql);
                                        }
                                    }*/
                        }
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }


                } else {
                    errMessage = "档案创建错误信息:" + ajxxMap.get("message");
                }
            } else {
                errMessage = "业务类型代码中一级门类为空";
            }

        } catch (Exception e) {
            errMessage = "创建档案异常:" + e.getMessage();
            e.printStackTrace();
        }
        if (BasicStringUtil.isNotNullString(errMessage)) {
            logger.error(errMessage);
        }

        //创建档案
        return errMessage;
    }


    /**
     * 添加目录信息
     *
     * @param dbTranMgr 数据库链接
     * @param dataMap   解析Map
     * @param ajType    档案类型
     * @param ajxxMap
     * @param yjmldm
     * @return 报错信息
     */
    public String addJnxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String ajCode, String ajType, Map<String, String> ajxxMap, String yjmldm) {
        String message = "";
        String jnxxNo;
        String jnxxTitle;
//        String sfbw = "";
        String mlxh = "";
        String cjrq = "";
//        String ywrq = String.valueOf(dataMap.get("YWRQ"));
//        String sfbs = "";
        String xmlJnxxNo = "900004";
        String xmlJnxxTitke = "元数据xml";
        boolean xmlJnxxFlag = false;

        try {

            List docList = (List) dataMap.get("docList");
            Map docMap = new HashMap();
//        DbFieldSqlUtil dbField;
            DBTableField jnxxTable = new DBTableField(dbTranMgr, "LOAN_MAIN_JNXX");
            jnxxTable.setShowMessageFlag(true);
            Map<String, String> jnxxMap = new HashMap<>();
//            logger.info("docList---" + docList);
            int item = 0;
            for (Object o : docList) {
                docMap.clear();
                docMap.putAll((Map) o);
                jnxxNo = String.valueOf(docMap.get("MLBH"));
                jnxxTitle = String.valueOf(docMap.get("MLMC"));
                mlxh = String.valueOf(docMap.get("MLXH"));
                cjrq = String.valueOf(docMap.get("CJRQ"));
//                sfbs = String.valueOf(docMap.get("SFBS"));
                if (BasicStringUtil.isNotNullString(jnxxNo, jnxxTitle)) {
                    if (xmlJnxxNo.equals(jnxxNo)) {
                        xmlJnxxFlag = true;
                    }
                    jnxxMap.put("AJ_CODE", ajCode);
                    jnxxMap.put("JNXX_NO", jnxxNo);
                    jnxxMap.put("ITEM_ORDER", mlxh);
                    jnxxMap.put("AJ_YEAR", cjrq.substring(0, 4));
                    jnxxMap.put("AJ_TYPE", ajType);
                    jnxxMap.put("AJ_BRANCH", String.valueOf(dataMap.get("YWCSJGDM")));
                    jnxxMap.put("JNXX_DATE", cjrq);
                    jnxxMap.put("JNXX_TITLE", jnxxTitle);
                    jnxxMap.put("FIELD01", String.valueOf(docMap.get("YCJYS")));// 预采集页数;
                    jnxxMap.put("FIELD02", String.valueOf(docMap.get("CJYS")));// 采集页数;
                    jnxxMap.put("FIELD03", String.valueOf(docMap.get("CJRYZH")));// 采集人员;
                    jnxxMap.put("FIELD04", String.valueOf(docMap.get("CLLB")));// 材料类别(比如：原始资料/留痕资料/odf版式化资料);
                    jnxxMap.put("FIELD05", String.valueOf(docMap.get("ZZYS")));// 纸质页数;
                    jnxxMap.put("FIELD07", String.valueOf(docMap.get("SFBS")));// 是否必扫。0:非必扫，1);
                    jnxxMap.put("FIELD08", String.valueOf(docMap.get("WJBH")));// 文件编号
                    jnxxMap.put("FIELD09", String.valueOf(docMap.get("WJLX")));// 文件类型(电子扫描件、纸质文件。。。)
                    jnxxMap.put("FIELD10", String.valueOf(docMap.get("YH")));// 页号
                    jnxxMap.put("FIELD11", String.valueOf(docMap.get("ZRZ")));// 责任者
                    jnxxMap.put("FIELD12", String.valueOf(docMap.get("BZ")));// 备注
                    if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                        if (!jnxxTable.insert(jnxxMap)) {
                            message = "添加目录数据失败！===" + jnxxTable.getRunSql();
                            break;
                        }

                        Map<String, String> jnxxFieldMap = getJnxxFieldMap();
                        Map transferMap = BasicMapUtil.transferMapReturnMap(docMap, jnxxFieldMap);
                        String fileDocumentNo = String.valueOf(ajxxMap.get("AJ_DOCUMENTNO"));
                        fileDocumentNo = fileDocumentNo + "-" + BasicStringUtil.fillLeftString(mlxh, 3, "0");
                        transferMap.putAll(docMap);
                        transferMap.put("AJ_DOCUMENTNO", fileDocumentNo);
                        logger.info("材料清单map：" + transferMap);
                        item += 1;
                        addCatalog(dbTranMgr, transferMap, String.valueOf(item), ajxxMap, yjmldm);

                    } else {
                        if (!jnxxTable.update(jnxxMap)) {
                            message = "更新目录数据失败！===" + jnxxTable.getRunSql();
                            break;
                        }
                    }
                } else if (BasicStringUtil.isNullString(jnxxNo)) {
                    message = "目录编号为空！";
                    break;
                } else if (BasicStringUtil.isNullString(jnxxTitle)) {
                    message = "目录名称为空！";
                    break;
                } else if (BasicStringUtil.isNullString(cjrq)) {
                    message = "目录采集日期为空！";
                    break;
                } /*else if (BasicStringUtil.isNullString(sfbs)) {
                    message = "目录是否必扫为空！";
                    flag = false;
                    break;
                }*/
            }
            if (!xmlJnxxFlag) {
                jnxxMap.put("AJ_CODE", ajCode);
                jnxxMap.put("JNXX_NO", xmlJnxxNo);
                jnxxMap.put("ITEM_ORDER", String.valueOf(Integer.parseInt(mlxh) + 1));
                jnxxMap.put("AJ_YEAR", cjrq.substring(0, 4));
                jnxxMap.put("AJ_TYPE", ajType);
                jnxxMap.put("AJ_BRANCH", String.valueOf(dataMap.get("YWCSJGDM")));
                jnxxMap.put("JNXX_DATE", cjrq);
                jnxxMap.put("JNXX_TITLE", xmlJnxxTitke);
                jnxxMap.put("FIELD04", xmlJnxxTitke);// 材料类别(比如：原始资料/留痕资料/odf版式化资料);
                if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + xmlJnxxNo)) {
                    if (!jnxxTable.insert(jnxxMap)) {
                        message = "添加xml元数据目录失败！===" + jnxxTable.getRunSql();
                    }
                } else {
                    if (!jnxxTable.update(jnxxMap)) {
                        message = "更新xml元数据目录失败！===" + jnxxTable.getRunSql();
                    }
                }
            }


        } catch (Exception e) {
            message = "档案目录创建异常:" + e.getMessage();
            e.printStackTrace();
        }

        logger.info(message);

        return message;
    }


    public String addJnxxWs(DBExecuteTranMgr dbTranMgr, Map<String, String> dataMap, String ajCode, String ajType, Map<String, String> ajxxMap, String yjmldm) {


        String message = "";
        String jnxxNo;
        String jnxxTitle;
        String mlxh = "";
        String cjrq = "";
        String xmlJnxxNo = "900004";
        String xmlJnxxTitke = "元数据xml";
        boolean xmlJnxxFlag = false;

        try {

            Map docMap = new HashMap();
            DBTableField jnxxTable = new DBTableField(dbTranMgr, "LOAN_MAIN_JNXX");
            jnxxTable.setShowMessageFlag(true);
            Map<String, String> jnxxMap = new HashMap<>();
            int item = 0;
            docMap.clear();
            jnxxNo = String.valueOf(docMap.get("MLBH"));
            jnxxTitle = String.valueOf(docMap.get("MLMC"));
            mlxh = String.valueOf(docMap.get("MLXH"));
            cjrq = String.valueOf(docMap.get("CJRQ"));
            if (BasicStringUtil.isNotNullString(jnxxNo, jnxxTitle)) {
                if (xmlJnxxNo.equals(jnxxNo)) {
                    xmlJnxxFlag = true;
                }
                jnxxMap.put("AJ_CODE", ajCode);
                jnxxMap.put("JNXX_NO", jnxxNo);
                jnxxMap.put("ITEM_ORDER", mlxh);
                jnxxMap.put("AJ_YEAR", cjrq.substring(0, 4));
                jnxxMap.put("AJ_TYPE", ajType);
                jnxxMap.put("AJ_BRANCH", String.valueOf(dataMap.get("YWCSJGDM")));
                jnxxMap.put("JNXX_DATE", cjrq);
                jnxxMap.put("JNXX_TITLE", jnxxTitle);
                jnxxMap.put("FIELD01", String.valueOf(docMap.get("YCJYS")));// 预采集页数;
                jnxxMap.put("FIELD02", String.valueOf(docMap.get("CJYS")));// 采集页数;
                jnxxMap.put("FIELD03", String.valueOf(docMap.get("CJRYZH")));// 采集人员;
                jnxxMap.put("FIELD04", String.valueOf(docMap.get("CLLB")));// 材料类别(比如：原始资料/留痕资料/odf版式化资料);
                jnxxMap.put("FIELD05", String.valueOf(docMap.get("ZZYS")));// 纸质页数;
                jnxxMap.put("FIELD07", String.valueOf(docMap.get("SFBS")));// 是否必扫。0:非必扫，1);
                jnxxMap.put("FIELD08", String.valueOf(docMap.get("WJBH")));// 文件编号
                jnxxMap.put("FIELD09", String.valueOf(docMap.get("WJLX")));// 文件类型(电子扫描件、纸质文件。。。)
                jnxxMap.put("FIELD10", String.valueOf(docMap.get("YH")));// 页号
                jnxxMap.put("FIELD11", String.valueOf(docMap.get("ZRZ")));// 责任者
                jnxxMap.put("FIELD12", String.valueOf(docMap.get("BZ")));// 备注
                if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo)) {
                    if (!jnxxTable.insert(jnxxMap)) {
                        message = "添加目录数据失败！===" + jnxxTable.getRunSql();
                    }

                    Map<String, String> jnxxFieldMap = getJnxxFieldMap();
                    Map transferMap = BasicMapUtil.transferMapReturnMap(docMap, jnxxFieldMap);
                    String fileDocumentNo = String.valueOf(ajxxMap.get("AJ_DOCUMENTNO"));
                    fileDocumentNo = fileDocumentNo + "-" + BasicStringUtil.fillLeftString(mlxh, 3, "0");
                    transferMap.putAll(docMap);
                    transferMap.put("AJ_DOCUMENTNO", fileDocumentNo);
                    logger.info("材料清单map：" + transferMap);
                    item += 1;
                    addCatalog(dbTranMgr, transferMap, String.valueOf(item), ajxxMap, yjmldm);

                } else {
                    if (!jnxxTable.update(jnxxMap)) {
                        message = "更新目录数据失败！===" + jnxxTable.getRunSql();
                    }
                }
            } else if (BasicStringUtil.isNullString(jnxxNo)) {
                message = "目录编号为空！";
            } else if (BasicStringUtil.isNullString(jnxxTitle)) {
                message = "目录名称为空！";
            } else if (BasicStringUtil.isNullString(cjrq)) {
                message = "目录采集日期为空！";
            }

            if (!xmlJnxxFlag) {
                jnxxMap.put("AJ_CODE", ajCode);
                jnxxMap.put("JNXX_NO", xmlJnxxNo);
                jnxxMap.put("ITEM_ORDER", String.valueOf(Integer.parseInt(mlxh) + 1));
                jnxxMap.put("AJ_YEAR", cjrq.substring(0, 4));
                jnxxMap.put("AJ_TYPE", ajType);
                jnxxMap.put("AJ_BRANCH", String.valueOf(dataMap.get("YWCSJGDM")));
                jnxxMap.put("JNXX_DATE", cjrq);
                jnxxMap.put("JNXX_TITLE", xmlJnxxTitke);
                jnxxMap.put("FIELD04", xmlJnxxTitke);// 材料类别(比如：原始资料/留痕资料/odf版式化资料);
                if (dbTranMgr.isNotExistsData("SELECT AJ_CODE FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + xmlJnxxNo)) {
                    if (!jnxxTable.insert(jnxxMap)) {
                        message = "添加xml元数据目录失败！===" + jnxxTable.getRunSql();
                    }
                } else {
                    if (!jnxxTable.update(jnxxMap)) {
                        message = "更新xml元数据目录失败！===" + jnxxTable.getRunSql();
                    }
                }
            }


        } catch (Exception e) {
            message = "档案目录创建异常:" + e.getMessage();
            e.printStackTrace();
        }

        logger.info(message);

        return message;
    }


    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }

    /**
     * 上传文件
     *
     * @param dbTranMgr
     * @param dataMap   解析Map
     * @param destDir   解压路径
     * @param ajCode
     * @return
     */
    public String appendFile(DBExecuteTranMgr dbTranMgr, Map<String, Object> dataMap, String destDir, String ajCode) {
        boolean flag = true;
        String message = "";
        docClient client = getDocClient();
        if (client != null) {
            List docList = (List) dataMap.get("docList");
            Map docMap;
            Map jnMap;

            List<String> fileList;

            String jnxxNo = "";
//            String fileFullPath = "";
            String folderPath = "";
//            String fileDesc = "";

            String xmlJnxxNo = "900004";
//            String xmlJnxxTitke = "元数据xml";
//            boolean xmlJnxxFlag = false;
            try {
                for (Object o : docList) {
                    docMap = (Map) o;
                    jnxxNo = String.valueOf(docMap.get("MLBH"));
                    client.cleanDocument(ajCode, jnxxNo);
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        folderPath = BasicFileUtil.getMakeStandardFilePath(destDir, jnxxNo);
                        client.setLocalDirectory(folderPath);
                        fileList = (List<String>) docMap.get("images");
                        if (fileList != null) {
                            int pageNo = 0;
                            for (Iterator iterator2 = fileList.iterator(); iterator2.hasNext(); ) {
                                jnMap = (Map) iterator2.next();
                                String fileName = String.valueOf(jnMap.get("WJMC"));
                                logger.info("fileName:" + fileName);
                                if ("900000".equals(jnxxNo)) {
                                    client.setFileDescUTF("预检测报告");
                                } else {
                                    client.setFileDescUTF(String.valueOf(jnMap.get("WJBM")));
                                }
                                if (client.appendFile(fileName)) {
                                    DBTableField fileTable = new DBTableField(dbTranMgr, "LOAN_MAIN_FILE");
                                    fileTable.setShowMessageFlag(true);
                                    pageNo++;
                                    Map<String, String> fileMap = new HashMap<>();
                                    fileMap.put("AJ_CODE", ajCode);
                                    fileMap.put("JNXX_NO", jnxxNo);
                                    fileMap.put("PAGE_NO", String.valueOf(pageNo));
                                    fileMap.put("FIELD01", String.valueOf(jnMap.get("YWLSH")));//业务流水号/办文编号
                                    fileMap.put("FIELD02", String.valueOf(jnMap.get("CJSJ")));//创建时间
                                    fileMap.put("FIELD03", String.valueOf(jnMap.get("FJSCSH")));//附件上传时间
                                    fileMap.put("FIELD04", String.valueOf(jnMap.get("ZWBS")));//正文标识(1:是 0:否)
                                    fileMap.put("FIELD05", String.valueOf(jnMap.get("SFYDZJ")));//是否有电子件(1:有 0:无)
                                    fileMap.put("FIELD06", String.valueOf(jnMap.get("DZWJLJ")));//电子文件URL路径
                                    fileMap.put("FIELD07", String.valueOf(jnMap.get("QSZT")));// 签收状态(2:已签收)
                                    fileMap.put("FIELD08", String.valueOf(jnMap.get("WJLX")));//文件类型：01：发文签、02：正本、03：副本、04：试行本、05：修订本、06：定稿、07：花脸稿、08：草稿、09：附件、10：行为元数据、11：其他等 12:呈批表
                                    fileMap.put("FIELD09", String.valueOf(jnMap.get("GSXX")));//格式信息
                                    fileMap.put("FIELD10", String.valueOf(jnMap.get("WJYS")));//文件页数
                                    fileMap.put("FIELD11", String.valueOf(jnMap.get("WJQM")));//文件sm2值（文件hash值进行签名）
                                    fileMap.put("FIELD12", String.valueOf(jnMap.get("QMGZ")));// 签名规则
                                    fileMap.put("FIELD13", String.valueOf(jnMap.get("QMR")));//签名人
                                    fileMap.put("FIELD14", String.valueOf(jnMap.get("QMJG")));//签名结果
                                    fileMap.put("FIELD15", String.valueOf(jnMap.get("SZZS")));//证书
                                    fileMap.put("FIELD16", String.valueOf(jnMap.get("ZSYZ")));//证书引证
                                    fileMap.put("FIELD17", String.valueOf(jnMap.get("QMSFBS")));//签名算法标识
                                    fileMap.put("FIELD18", String.valueOf(jnMap.get("WDCJCX")));//文档创建程序

                                    String download = BasicFileUtil.getMakeStandardFilePath(folderPath, fileName);
//                                    logger.info("下载文件：" + download);
                                    String picHash = BasicFileSHA1.getSHA1(download);
                                    fileMap.put("FILE_SHA1", picHash);

                                    if (!fileTable.update(fileMap)) {
                                        logger.error("更新OA文件元数据失败,sql===" + fileTable.getRunSql());
                                    }

//                                    addFileExif(dbTranMgr, jnMap, download);
                                    flag = true;

                                } else {
                                    flag = false;
                                    message = "文件上传失败！" + client.getMessage();
                                    logger.error(message);
                                    break;
                                }
                            }
                        }
                    } else {
                        flag = false;
                        logger.error("打开案卷失败！" + client.getMessage());
                        message = "打开案卷失败！";
                        break;
                    }

                    client.closeDocument();
                    if (!flag) {
                        break;
                    }
                }

                client.cleanDocument(ajCode, xmlJnxxNo);
                if (client.openDocument(ajCode, xmlJnxxNo, docClient.DOC_WRITE_MODE)) {
                    client.setLocalDirectory(destDir);
                    File file = new File(destDir).getAbsoluteFile();
                    String[] dir = file.list();
                    for (String o : dir) {
                        if (o.contains("xwlh.xml")) {
                            client.setFileDescUTF("行为留痕元数据.xml");
                            if (client.appendFile(o)) {
                                logger.info("行为留痕元数据xml文件上传成功");
                            }
                        }
                        if (o.contains("FLZLGD.xml")) {
                            client.setFileDescUTF("档案元数据.xml");
                            if (client.appendFile(o)) {
                                logger.info("档案元数据xml文件上传成功");
                            }
                        }
                    }

                }
                client.closeDocument();

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!flag) {
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                client.deleteMultDocument(ajCode);
            }

            client.disConnectServer();
        } else {
            message = "连接文档服务失败！";
        }

        return message;
    }


    public String appendFileWs(DBExecuteTranMgr dbTranMgr, Map<String, String> dataMap, String destDir, String ajCode) {
        boolean flag = true;
        String message = "";
        docClient client = getDocClient();
        if (client != null) {
            Map docMap = new HashMap();
            Map jnMap;

            List<String> fileList;
            String jnxxNo = "";
            String folderPath = "";
            String xmlJnxxNo = "900004";

            try {
                jnxxNo = String.valueOf(docMap.get("MLBH"));
                client.cleanDocument(ajCode, jnxxNo);
                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    folderPath = BasicFileUtil.getMakeStandardFilePath(destDir, jnxxNo);
                    client.setLocalDirectory(folderPath);
                    fileList = (List<String>) docMap.get("images");
                    if (fileList != null) {
                        int pageNo = 0;
                        for (Iterator iterator2 = fileList.iterator(); iterator2.hasNext(); ) {
                            jnMap = (Map) iterator2.next();
                            String fileName = String.valueOf(jnMap.get("WJMC"));
                            logger.info("fileName:" + fileName);
                            if ("900000".equals(jnxxNo)) {
                                client.setFileDescUTF("预检测报告");
                            } else {
                                client.setFileDescUTF(String.valueOf(jnMap.get("WJBM")));
                            }
                            if (client.appendFile(fileName)) {
                                flag = true;
                            } else {
                                flag = false;
                                message = "文件上传失败！" + client.getMessage();
                                logger.error(message);
                                break;
                            }
                        }
                    }
                } else {
                    flag = false;
                    logger.error("打开案卷失败！" + client.getMessage());
                    message = "打开案卷失败！";
                }

                client.closeDocument();
                if (!flag) {
                }


                client.cleanDocument(ajCode, xmlJnxxNo);
                if (client.openDocument(ajCode, xmlJnxxNo, docClient.DOC_WRITE_MODE)) {
                    client.setLocalDirectory(destDir);
                    File file = new File(destDir).getAbsoluteFile();
                    String[] dir = file.list();
                    for (String o : dir) {
                        if (o.contains("xwlh.xml")) {
                            client.setFileDescUTF("行为留痕元数据.xml");
                            if (client.appendFile(o)) {
                                logger.info("行为留痕元数据xml文件上传成功");
                            }
                        }
                        if (o.contains("FLZLGD.xml")) {
                            client.setFileDescUTF("档案元数据.xml");
                            if (client.appendFile(o)) {
                                logger.info("档案元数据xml文件上传成功");
                            }
                        }
                    }

                }
                client.closeDocument();

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!flag) {
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                dbTranMgr.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                client.deleteMultDocument(ajCode);
            }

            client.disConnectServer();
        } else {
            message = "连接文档服务失败！";
        }

        return message;
    }


    public boolean addCatalog(DBExecuteTranMgr dbExecute, Map jnxxMap, String item, Map<String, String> ajxxMap, String yjmldm) {
        logger.info("添加材料清单目录，yjmldm： " + yjmldm);
        String wjlx = String.valueOf(jnxxMap.get("FILE_TYPE"));
        if ("1".equals(wjlx)) {
            wjlx = "300";// 复印件
        } else if ("2".equals(wjlx)) {
            wjlx = "400";// 电子扫描件
        } else {
            wjlx = "100";// 原件
        }

        jnxxMap.put("AJ_CODE", ajxxMap.get("AJ_CODE"));
        jnxxMap.put("FILE_DATE", jnxxMap.get("CJRQ"));
        jnxxMap.put("FILE_TYPE", wjlx);
        jnxxMap.put("FILE_GBLX", jnxxMap.get("WJLX"));// OA文件类型作为稿本类型
        jnxxMap.put("ITEM_ORDER", item);// 档案序号

        if ("WS".equals(yjmldm)) {
            jnxxMap.put("FILE_ZZYS", "");// OA纸质页数和页号置空
            jnxxMap.put("FILE_YECI", "");//
        }

        DBTableField dbTable = new DBTableField(dbExecute, "LOAN_MAIN_CATALOG");

        if (dbTable.exist(jnxxMap)) {
            dbTable.update(jnxxMap);
            return true;
        }

        return dbTable.insert(jnxxMap);
    }


    public static Map<String, String> getJnxxFieldMap() {
        Map<String, String> dataMap = new TreeMap<>();
        dataMap.put("MLBH", "JNXX_NO");// 目录编号
        dataMap.put("WJBH", "FILE_BH");// 文件编号
        dataMap.put("ZZYS", "FILE_ZZYS");// 纸质页数
        dataMap.put("CJYS", "FILE_DZYS");// 电子页数
//        dataMap.put("PAGE_NO", "FILE_YECI");// 页次
        dataMap.put("BZ", "FILE_DESC");// 备注
        dataMap.put("ZRZ", "FILE_AUTHOR");// 责任者
        dataMap.put("MLMC", "FILE_NAME");// 题名
        dataMap.put("MLXH", "FILE_NO");// 文件序号
        dataMap.put("AJ_DOCUMENTNO", "FILE_DOCUMENTNO");// 文件档号
        dataMap.put("WJLX", "FILE_TYPE");// 文件类型
//        dataMap.put("WJLX", "FILE_GBLX");// OA文件类型作为稿本类型


        return dataMap;
    }

    public Map<String, String> addAjxx(DBExecuteTranMgr dbTranMgr, Map<String, Object> xmlMap, String ajType, String yjml, String ejml, String ywlxdm, String ywlsh, String wtdm, String ajOneEvent) {
        Map<String, String> resMap = new HashMap<>();
        String className = dbTranMgr.getFirstSQLFieldValue("SELECT CLASS_NAME FROM BASIC_DOC_CHILDCLASS WHERE CLASS_NO='" + ejml + "'");
        if ("KU".equals(yjml)) {
            className = dbTranMgr.getFirstSQLFieldValue("SELECT CLASS_NAME FROM BASIC_DOC_CHILDCLASS WHERE CLASS_NO='" + wtdm + "'");
        }
        //判断档案是否已经生成
        String ajCode;
        String code = "0";
        String message = null;
        String ajDate = String.valueOf(xmlMap.get("YWRQ"));
        String ywlxmc = String.valueOf(xmlMap.get("YWLXMC"));
        String ajYear = ajDate.substring(0, 4);
        String ajSaveTime = String.valueOf(xmlMap.get("BGQXDM"));
        String ajSaveCode = "";

        String ajBranch = String.valueOf(xmlMap.get("YWCSJGDM"));//机构会跟要求的不一样
        String dhBranch = dbTranMgr.getFirstSQLFieldValue("SELECT ARCHIVE_CODE FROM BASIC_BRANCH_INFO WHERE CODE='" + ajBranch + "'");
        if (BasicStringUtil.isNullString(dhBranch)) {
            dhBranch = "00";
        }
        String ajNoDesc;
        String quanZong = "C142";
        String ajNo = "";
        String ajDocumentno = "";
        String clno = "0";
        String No;
        //C142-ZY·GJ·2023-01-Y-000001
        //C142-ZY·TQ·2023-01-D10-000001
        //正式记得调整序列
        //档号维度中件号获取规则
        ajNoDesc = quanZong + "-" + yjml + "·" + ejml + "·" + ajYear + "-" + dhBranch + "-" + ajSaveTime;
        //文书
        if ("WS".equals(yjml)) {
            ajNoDesc = quanZong + "-" + yjml + "·" + ajYear + "-" + ajSaveTime;
        }
        //会计
        if ("KU".equals(yjml)) {
            ajNoDesc = quanZong + "-" + yjml + "·" + ajYear + "-" + wtdm + "-" + ajSaveTime;
        }
        if ("ZY".equals(yjml)) {
            //项目贷款档号中没有机构代码
            if ("XD".equals(ejml)) {
                ajNoDesc = quanZong + "-" + yjml + "·" + ejml + "·" + ajYear + "-" + ajSaveTime;
            }
        }
        ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajNoDesc);
        //档号件数
        if ("WS".equals(yjml) || "KU".equals(yjml)) {
            ajNo = BasicStringUtil.fillLeftString(ajNo, 4, "0");
        } else if ("CG".equals(ejml) || "XD".equals(ejml) || "SJ".equals(ejml)) {
            ajNo = BasicStringUtil.fillLeftString(ajNo, 3, "0");
        } else {
            ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");
        }


        ajDocumentno = ajNoDesc + "-" + ajNo;
        if ("ZY".equals(yjml)) {
            clno = getString(ejml);
        }
        if ("WS".equals(yjml)) {
            clno = getString(ejml);
        }
        if ("KU".equals(yjml)) {
            clno = wtdm;
        }

        ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TIME FROM BASIC_DOC_CHILDCLASS WHERE CLASS_NO='" + ywlxdm + "'");
        if (BasicStringUtil.isNullString(ajSaveCode)) {
            ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TIME FROM BASIC_DOC_CLASSINFO_TEXT WHERE TEXT_NO='" + ywlxdm + "'");
        }

        if (BasicStringUtil.isNullString(ajSaveCode)) {
            if ("D30".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '30年' AND SAVE_CODE='D30'");
            }
            if ("D10".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '10年' AND SAVE_CODE='D10'");
            }
            if ("Y".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '永久' AND SAVE_CODE='Y'");
            }
            if ("D5".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE SAVE_CODE='D5'");
            }
        }


        No = ajDate + ajType + clno;
        No = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_CODE", "always", No);
        No = BasicStringUtil.fillLeftString(No, 6, "0");
        ajCode = ajDate + ajType + clno + No;
        DBTableField ajxxTable = new DBTableField(dbTranMgr, "LOAN_MAIN_AJXX");
        ajxxTable.setShowMessageFlag(true);
        Map<String, String> ajxxMap = new TreeMap<>();
        ajxxMap.put("AJ_CODE", ajCode);
        ajxxMap.put("AJ_NAME", String.valueOf(xmlMap.get("AJTM")));
        ajxxMap.put("AJ_YEAR", ajYear);
        ajxxMap.put("AJ_DATE", ajDate);
        ajxxMap.put("AJ_TYPE", ajType);
        ajxxMap.put("AJ_BRANCH", String.valueOf(xmlMap.get("YWCSJGDM")));
        ajxxMap.put("AJ_NO", ajNo);
        ajxxMap.put("AJ_SAVETIME", ajSaveCode);
        ajxxMap.put("AJ_SCANBRANCH", String.valueOf(xmlMap.get("YWBLJGDM")));
        ajxxMap.put("AJ_SCANMAN", String.valueOf(xmlMap.get("CZGYZH")));
        ajxxMap.put("AJ_SCANDATE", ajDate);
        ajxxMap.put("AJ_CLASSNAME", className);
        ajxxMap.put("GL_FLAG", "10");
        ajxxMap.put("AJ_ONEEVENT", ajOneEvent);
        ajxxMap.put("AJ_DOCUMENTNO", ajDocumentno);
        ajxxMap.put("DOC_SHARE", "2");
        //field字段元数据对应
        String ajxxfield;
        String xmlCode;
        List<Map<String, String>> fieldList;
        if ("KU".equals(yjml)) {
            ajxxMap.put("AJ_CLASSNO", wtdm);
            fieldList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT * FROM DOC_CREATEAJXX_XMLFIELD WHERE DOC_TYPE='" + yjml + "' AND XML_CODE IS NOT NULL");
        } else {
            ajxxMap.put("AJ_CLASSNO", ejml);
            fieldList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT * FROM DOC_CREATEAJXX_XMLFIELD WHERE DOC_TYPE='" + ejml + "' AND XML_CODE IS NOT NULL");
        }
        if ("WS".equals(yjml)) {
            ajxxMap.put("BUSINESS_CODE", ejml + "-" + wtdm);
        } else {
            ajxxMap.put("BUSINESS_CODE", ywlxdm);
        }
        ajxxMap.put("ARCHIVE_CODE", ywlxdm);
        ajxxMap.put("BUSINESS_NAME", ywlxmc);
        ajxxMap.put("PAPER_FLAG", String.valueOf(xmlMap.get("SFLCZZ")));

        for (Map<String, String> map : fieldList) {
            ajxxfield = map.get("AJXX_FIELD");
            xmlCode = map.get("XML_CODE");
            ajxxMap.put(ajxxfield, String.valueOf(xmlMap.get(xmlCode)));
        }
        ajxxMap.put("FIELD01", ywlsh);
        if ("WS".equals(yjml)) {
            ajxxMap.put("FIELD17", "OA");//办理渠道,OA系统默认给OA，业务系统默认值91，详见接口文档
            String oldAjCode = dbTranMgr.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and ARCHIVE_CODE='" + ywlxdm + "'");
            if (BasicStringUtil.isNotNullString(oldAjCode)) {
                ajxxMap.put("AJ_CODE", oldAjCode);
                ajxxMap.remove("GL_FLAG");
                ajxxMap.remove("AJ_NO");
                ajxxMap.remove("AJ_DOCUMENTNO");
                if (ajxxTable.update(ajxxMap)) {
                    logger.info("文书档案更新成功,ajcode=" + oldAjCode);
                    code = "1";
                    ajCode = oldAjCode;
                } else {
                    message = "文书档案更新失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
                    logger.error(message);
                }
            } else {
                if (ajxxTable.insert(ajxxMap)) {
                    logger.info("文书档案创建成功,ajcode=" + ajCode);
                    code = "1";
                } else {
                    message = "文书档案创建失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
                    logger.error(message);
                }
            }
        } else if ("KU".equals(yjml)) {
            String oldAjCode = dbTranMgr.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and ARCHIVE_CODE='" + ywlxdm + "'");
            if (BasicStringUtil.isNotNullString(oldAjCode)) {
                ajxxMap.put("AJ_CODE", oldAjCode);
                ajxxMap.remove("GL_FLAG");
                ajxxMap.remove("AJ_NO");
                ajxxMap.remove("AJ_DOCUMENTNO");
                if (ajxxTable.update(ajxxMap)) {
                    logger.info("会计档案更新成功,ajcode=" + oldAjCode);
                    code = "1";
                    ajCode = oldAjCode;
                } else {
                    message = "会计档案更新失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
                    logger.error(message);
                }
            } else {
                if (ajxxTable.insert(ajxxMap)) {
                    logger.info("会计档案创建成功,ajcode=" + ajCode);
                    code = "1";
                } else {
                    message = "会计档案创建失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
                    logger.error(message);
                }
            }
        } else {
            if (ajxxTable.insert(ajxxMap)) {
                logger.info("业务档案创建成功,ajcode=" + ajCode);
                code = "1";
            } else {
                message = "业务档案创建失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
                logger.error(message);
            }
        }
        resMap.putAll(ajxxMap);
        resMap.put("ajCode", ajCode);
        resMap.put("code", code);
        resMap.put("message", message);
        return resMap;
    }

    public Map<String, String> addAjxxWs(DBExecuteTranMgr dbTranMgr, Map<String, String> xmlMap, String ajType, String yjml, String ejml, String ywlxdm, String ywlsh, String wtdm, String ajOneEvent) {
        Map<String, String> resMap = new HashMap<>();
        String className = dbTranMgr.getFirstSQLFieldValue("SELECT CLASS_NAME FROM BASIC_DOC_CHILDCLASS WHERE CLASS_NO='" + ejml + "'");

        //判断档案是否已经生成
        String ajCode;
        String code = "0";
        String message = null;
        String ajDate = xmlMap.get("成文日期").replace("-", "");
        String ywlxmc = xmlMap.get("文种");
        String ajYear = xmlMap.get("年度");
        String ajSaveTime = "Y";
        String ajSaveCode = "";
        String ajBranch = xmlMap.get("机构或问题");
        String ajNoDesc;
        String quanZong = "C142";
        String ajNo = "";
        String ajDocumentno = "";
        String clno = "0";
        String No;
        //C142-ZY·GJ·2023-01-Y-000001
        //C142-ZY·TQ·2023-01-D10-000001
        //正式记得调整序列
        //档号维度中件号获取规则
        ajNoDesc = quanZong + "-" + yjml + "·" + ajYear + "-" + ajSaveTime;

        ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajNoDesc);
        //档号件数
        ajNo = BasicStringUtil.fillLeftString(ajNo, 4, "0");

        ajDocumentno = ajNoDesc + "-" + ajNo;

        clno = getString(ejml);


        ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TIME FROM BASIC_DOC_CHILDCLASS WHERE CLASS_NO='" + ywlxdm + "'");
        if (BasicStringUtil.isNullString(ajSaveCode)) {
            ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT DOC_TIME FROM BASIC_DOC_CLASSINFO_TEXT WHERE TEXT_NO='" + ywlxdm + "'");
        }

        if (BasicStringUtil.isNullString(ajSaveCode)) {
            if ("D30".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '30年' AND SAVE_CODE='D30'");
            }
            if ("D10".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '10年' AND SAVE_CODE='D10'");
            }
            if ("Y".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE NAME = '永久' AND SAVE_CODE='Y'");
            }
            if ("D5".equals(ajSaveTime)) {
                ajSaveCode = dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM CNF_DOC_SAVETIME WHERE SAVE_CODE='D5'");
            }
        }


        No = ajDate + ajType + clno;
        No = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_CODE", "always", No);
        No = BasicStringUtil.fillLeftString(No, 6, "0");
        ajCode = ajDate + ajType + clno + No;
        DBTableField ajxxTable = new DBTableField(dbTranMgr, "LOAN_MAIN_AJXX");
        ajxxTable.setShowMessageFlag(true);
        Map<String, String> ajxxMap = new TreeMap<>();
        ajxxMap.put("AJ_CODE", ajCode);
        ajxxMap.put("AJ_NAME", xmlMap.get("标题"));
        ajxxMap.put("AJ_YEAR", ajYear);
        ajxxMap.put("AJ_DATE", ajDate);
        ajxxMap.put("AJ_TYPE", ajType);
        ajxxMap.put("AJ_BRANCH", ajBranch);
        ajxxMap.put("AJ_NO", ajNo);
        ajxxMap.put("AJ_SAVETIME", ajSaveCode);
        ajxxMap.put("AJ_SCANBRANCH", ajBranch);
        ajxxMap.put("AJ_SCANMAN", xmlMap.get("处理者"));
        ajxxMap.put("AJ_SCANDATE", ajDate);
        ajxxMap.put("AJ_CLASSNAME", className);
        ajxxMap.put("GL_FLAG", "10");
        ajxxMap.put("AJ_ONEEVENT", ajOneEvent);
        ajxxMap.put("AJ_DOCUMENTNO", ajDocumentno);
        ajxxMap.put("DOC_SHARE", "2");
        //field字段元数据对应
        String ajxxfield;
        String xmlCode;
        List<Map<String, String>> fieldList;

        ajxxMap.put("AJ_CLASSNO", ejml);
        fieldList = dbTranMgr.ExecuteSelectAllSQL2List("SELECT * FROM DOC_CREATEAJXX_XMLFIELD WHERE DOC_TYPE='" + ejml + "' AND XML_CODE IS NOT NULL");
        ajxxMap.put("ARCHIVE_CODE", ywlxdm);
        ajxxMap.put("BUSINESS_NAME", ywlxmc);
        ajxxMap.put("PAPER_FLAG", String.valueOf(xmlMap.get("SFLCZZ")));
        for (Map<String, String> map : fieldList) {
            ajxxfield = map.get("AJXX_FIELD");
            xmlCode = map.get("XML_CODE");
            ajxxMap.put(ajxxfield, String.valueOf(xmlMap.get(xmlCode)));
        }
        ajxxMap.put("FIELD01", ywlsh);
        if (ajxxTable.insert(ajxxMap)) {
            logger.info("文书档案创建成功,ajcode=" + ajCode);
            code = "1";
        } else {
            message = "文书档案创建失败," + ajxxTable.getMessage() + "\nSql===" + ajxxTable.getRunSql();
            logger.error(message);
        }

        resMap.putAll(ajxxMap);
        resMap.put("ajCode", ajCode);
        resMap.put("code", code);
        resMap.put("message", message);
        return resMap;
    }


    private String getString(String ejml) {
        String clNo = "0";
        //提取
        if ("TQ".equals(ejml)) {
            clNo = "01";
        }
        //归集
        if ("GJ".equals(ejml)) {
            clNo = "02";
        }
        //个贷
        if ("GD".equals(ejml)) {
            clNo = "03";
        }
        //项目贷款
        if ("XD".equals(ejml)) {
            clNo = "04";
        }
        //执法
        if ("ZF".equals(ejml)) {
            clNo = "05";
        }

        //文书
        if ("DQGZ".equals(ejml)) {
            clNo = "01";
        }
        if ("XZGL".equals(ejml)) {
            clNo = "02";
        }
        if ("YWGL".equals(ejml)) {
            clNo = "03";
        }
        return clNo;
    }


}
