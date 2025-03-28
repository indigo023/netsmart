package netsmart.shanghai.etl;

import basic.*;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.CaUtil;
import netsmart.shanghai.util.FileBase64Utils;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.apache.tika.Tika;
import org.springframework.util.ObjectUtils;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author HuangXing
 * @Create 2024-10-24 18:02:33
 * @Version 1.0
 * Description:归档ETL
 */
public class GuidangEtl_04 implements EtlCustomRunInterface {

    public static final Logger log = Logger.getLogger(GuidangEtl_04.class.getName());

    public static void main(String[] args) {
        System.out.println(BasicFileUtil.getFileNameNotType("\"E:\\桌面\\222"));

        /*String filePath = "E:\\桌面\\223";
        String mimeType = "";
        if (!filePath.contains(".")) {
            log.info("该文件无后缀名，开始检查文件类型。" + filePath);
            Tika tika = new Tika();
            try {
                mimeType = tika.detect(new java.io.File("E:\\桌面\\223"));
                System.out.println("实际文件类型: " + mimeType);
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (BasicStringUtil.isNotNullString(mimeType)) {
                String targetChar = "/";

                // 找到目标字符的位置
                int targetIndex = mimeType.indexOf(targetChar);

                if (targetIndex == -1) {
                    System.out.println("目标字符 '" + targetChar + "' 未找到");
                } else {
                    // 计算起始索引
                    int startIndex = targetIndex + 1;

                    // 截取字符串
                    String result = mimeType.substring(startIndex);
                    String newName = filePath + "." + result;
                    BasicFileUtil.CopyFile(filePath, newName);
                    if (BasicFileUtil.getFileSize(newName) > 0) {
                        filePath = newName;
                    }
                }
            }
        }*/
    }

    private static boolean extracted(String msg) {
        msg = "456";
        return true;
    }

    @Override
    public int etlRun(EtlField etlField) {

        log.info("业务归档etl启动...");

        String etlDesc = etlField.getEtlRunDesc();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, GuidangEtl_04.class.getName());
        String sql;
        String ywlsh = "";
        String fileDirPath = "";
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务归档etletl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
            } else {
                log.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }

            log.info("备注获取结构化数据  = " + paramMap);

        }

        if (BasicStringUtil.isNotNullString(ywlsh)) {
            sql = "SELECT YWLSH AS FIELD01,YWLXDM AS FIELD03,YWRQ AS AJ_DATE,AJTM AS AJ_NAME,YWBLJGDM AS AJ_SCANBRANCH, YWBLJGDM AS AJ_BRANCH,CZGYZH AS AJ_SCANMAN,A.* FROM YEWU_DETAIL A WHERE FLAG = 0 AND LIST_ID NOT IN (SELECT LIST_ID FROM YEWU_DETAIL_XXGH WHERE FLAG=0) AND YWLSH='" + ywlsh + "' ORDER BY YWRQ,ID";
        } else {
            sql = "SELECT YWLSH AS FIELD01,YWLXDM AS FIELD03,YWRQ AS AJ_DATE,AJTM AS AJ_NAME,YWBLJGDM AS AJ_SCANBRANCH, YWBLJGDM AS AJ_BRANCH,CZGYZH AS AJ_SCANMAN,A.* FROM YEWU_DETAIL A WHERE FLAG = 0 AND LIST_ID NOT IN (SELECT LIST_ID FROM YEWU_DETAIL_XXGH WHERE FLAG=0) ORDER BY YWRQ,ID";
        }
        String errMessage;
        Map<String, String> errMsgMap = new HashMap<>();
        log.info("sql:{}" + sql);
        if (util.loadDbData(sql)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======业务归档etl——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                String detaiId = nextMap.get("ID");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET FLAG = 5 WHERE FLAG = 0 AND ID='" + detaiId + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + detaiId);
                    continue;
                }

                String message;
                String code;
                String ywlxdm;
                String ajType;
                ywlsh = String.valueOf(nextMap.get("FIELD01"));
                ywlxdm = String.valueOf(nextMap.get("FIELD03"));
                String YWDL = nextMap.get("YWDL");
                //业务大类
                if ("KSTB".equals(YWDL)) {
                    fileDirPath = systemConfigMgr.getConfigString("kstb.fileDirPath");
                } else {
                    fileDirPath = systemConfigMgr.getConfigString("ywxt.fileDirPath");
                    if (BasicStringUtil.isNullString(fileDirPath)) {
                        message = "业务待归档文件存放路径未配置，归档任务停止。";
                        log.error(message);
                        etlField.setEtlRunMessage(message);
                        break;
                    }
                }


                if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm)) {
                    ajType = getAjType(dbTran, ywlxdm);
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        // 获取数据进行创建案卷
                        nextMap.put("AJ_TYPE", ajType);
                        if (BasicStringUtil.isNullString(nextMap.get("AJ_NAME"))) {
                            errMessage = "必填项档案题名为空！";
                            log.error(errMessage);
                            recordYw(dbTran, nextMap, 2, errMessage);
                            continue;
                        }
                       /* if (BasicStringUtil.isNullString(nextMap.get("AJ_YEAR"))){
                            errMessage = "必填项档案年度为空！";
                            log.error(errMessage);
                            recordYw(dbTran, nextMap, 2, errMessage);
                            continue;
                        }*/
                        if (nextMap.get("AJ_DATE").length() != 8) {
                            errMessage = "必填项业务日期需为8位！";
                            log.error(errMessage);
                            recordYw(dbTran, nextMap, 2, errMessage);
                            continue;
                        }
                        if (BasicStringUtil.isNullString(nextMap.get("AJ_BRANCH"))) {
                            errMessage = "必填项机构编码为空！";
                            log.error(errMessage);
                            recordYw(dbTran, nextMap, 2, errMessage);
                            continue;
                        }
                        if (syncAjxxData(dbTran, nextMap, ajType, ywlsh, ywlxdm)) {
                            log.info("同步业务案卷数据成功,准备开始处理文件。。。。FIELD01:" + nextMap.get("FIELD01"));
                            // 判断案卷是否已经创建成功或者已经存在
                            // 下载上传文件
                            if (uploadAjxxFiles(dbTran, nextMap, ywlsh, ywlxdm, fileDirPath)) {
//                                String ipPort = systemConfigMgr.getConfigString("localServerAddress");
//                                log.info("本机配置访问地址为：" + ipPort);
//                                String sxjc = HttpPostUtil.sendPost("http://" + ipPort + "/netsmart/sixingjiance/SixingJianceController/checkAjxxData?aj_code=" + nextMap.get("AJ_CODE"), "");
                                if (!"HSGL".equals(YWDL)) {
                                    String sxjc = AutoSxjcEtl.checkAjxxData(nextMap.get("AJ_CODE"));
                                    if (BasicStringUtil.isNotNullString(sxjc)) {
                                        String SOURCE_CHECK_FLAG = dbTran.getFirstSQLFieldValue("SELECT SOURCE_CHECK_FLAG FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + nextMap.get("AJ_CODE") + "'");
                                        if ("10".equals(SOURCE_CHECK_FLAG)) {
                                            dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='1' WHERE YWLSH ='" + nextMap.get("FIELD01") + "' AND YWLXDM='" + nextMap.get("FIELD03") + "'");
                                        } else if ("20".equals(SOURCE_CHECK_FLAG)) {
                                            log.error("该笔档案四性检测未通过，档案编号： " + nextMap.get("AJ_CODE"));
                                            dbTran.ExecuteUpdateOnlyoneSQL("UPDATE YEWU_DETAIL SET SIXING_FLAG='2' WHERE YWLSH ='" + nextMap.get("FIELD01") + "' AND YWLXDM='" + nextMap.get("FIELD03") + "'");
                                        }
                                    } else {
                                        log.error("档案" + nextMap.get("AJ_CODE") + "四性检测失败！返回结果：   " + sxjc);
                                    }
                                }

                                log.info("流水号为：" + nextMap.get("FIELD01") + ",业务代码：" + nextMap.get("FIELD03") + ",迁移成功！");
                                List<Map<String, String>> pdfLists = dbTran.ExecuteSelectAllSQL2List("SELECT * FROM YEWU_DETAIL_XXGH WHERE  FLAG = 1 AND YWLSH='" + ywlsh + "' AND YWLXDM ='" + ywlxdm + "'");
                                if (!ObjectUtils.isEmpty(pdfLists)) {
                                    log.info("开始固化业务表单文件：" + pdfLists);
                                    for (Map<String, String> pdfMap : pdfLists) {
                                    /*if ("DA_001".equals(pdfMap.get("GHLXDM"))) {
                                        pdfMap.put("PDF_CODE", "");
                                        pdfMap.put("PDF_TABLE_NAME", "DA_001");
                                        pdfMap.put("PDF_JNXX_TITLE", "");
                                    }*/
                                        if ("DA_002".equals(pdfMap.get("GHLXDM"))) {
                                            pdfMap.put("PDF_CODE", "GFTQ");
                                            pdfMap.put("PDF_TABLE_NAME", "DA_002");
                                            pdfMap.put("PDF_JNXX_TITLE", "购房提取申请表");
                                        }
                                        if ("DA_003".equals(pdfMap.get("GHLXDM"))) {
                                            pdfMap.put("PDF_CODE", "TXCX");
                                            pdfMap.put("PDF_TABLE_NAME", "DA_003");
                                            pdfMap.put("PDF_JNXX_TITLE", "离退休人员信息核查表");
                                            pdfMap.put("PDF_MLBH", "txhcb");
                                        }
                                        if ("DZXX".equals(pdfMap.get("GHLXDM"))) {
                                            pdfMap.put("PDF_CODE", "DZXX");
                                            pdfMap.put("PDF_TABLE_NAME", "HS_002");
                                            pdfMap.put("PDF_JNXX_TITLE", "动账信息");
                                            pdfMap.put("PDF_MLBH", "dzxx");
                                        }
                                        if ("JZPZ".equals(pdfMap.get("GHLXDM"))) {
                                            pdfMap.put("PDF_CODE", "JZPZ");
                                            pdfMap.put("PDF_TABLE_NAME", "HS_001_LIST01");
                                            pdfMap.put("PDF_JNXX_TITLE", "记账凭证");
                                            pdfMap.put("PDF_MLBH", "jzpz");
                                        }
                                        String id = dbTran.getFirstSQLFieldValue("SELECT ID FROM " + pdfMap.get("PDF_TABLE_NAME") + " WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'");

                                        if (BasicStringUtil.isNotNullString(id)) {
                                            pdfMap.put("ID", id);
                                            pdfMap.put("YWLSH", ywlsh);
                                            pdfMap.put("YWLXDM", ywlxdm);
                                            if (createYewuPdfUtil(dbTran, nextMap, pdfMap)) {
                                                if ("DZXX".equals(pdfMap.get("GHLXDM"))) {
                                                    List<Map<String, String>> idLists = dbTran.ExecuteSelectAllSQL2List("SELECT ID FROM " + pdfMap.get("PDF_TABLE_NAME") + " WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'");
                                                    for (Map<String, String> idMap : idLists) {
                                                        pdfMap.put("ID", idMap.get("ID"));
                                                        if (getYewuPdfAndUpload(pdfMap)) {
                                                            log.info("业务表单" + pdfMap.get("PDF_JNXX_TITLE") + "固化上传成功！");
                                                        }
                                                    }
                                                } else {
                                                    if (getYewuPdfAndUpload(pdfMap)) {
                                                        log.info("业务表单" + pdfMap.get("PDF_JNXX_TITLE") + "固化上传成功！");
                                                    }
                                                }

                                            } else {
                                                log.error("业务表单" + pdfMap.get("PDF_JNXX_TITLE") + "创建目录失败！");
                                            }
                                        } else {
                                            log.error("业务表单" + pdfMap.get("PDF_JNXX_TITLE") + "无固化数据！");
                                        }

                                    }
                                }
                                recordYw(dbTran, nextMap, 1, "归档成功");
                            } else {
                                errMessage = "流水号为：" + nextMap.get("FIELD01") + ",业务代码：" + nextMap.get("FIELD03") + ",文件迁移失败！";
                                log.error(errMessage);
                                recordYw(dbTran, nextMap, 2, errMessage);
                            }
                        } else {
                            errMessage = "流水号为：" + nextMap.get("FIELD01") + ",业务代码为：" + nextMap.get("FIELD03") + ",业务数据同步失败，档案创建失败！";
                            log.error(errMessage);
                            recordYw(dbTran, nextMap, 2, nextMap.get("errMsg"));
                        }
                    } else {
                        errMessage = "流水号(field01)为" + nextMap.get("FIELD01") + "的档案类型代码没有配置，业务代码：" + nextMap.get("FIELD03");
                        log.error(errMessage);
                        recordYw(dbTran, nextMap, 3, errMessage);
                    }
                } else {
                    message = "业务流水号或业务类型代码为空值,ywlsh:" + ywlsh + ",ywlxdm:" + ywlxdm;
                    log.error(message);
                }
            }
        }
        return 1;
    }


    private boolean createYewuPdfUtil(DBExecuteTranMgr dbTran, Map<String, String> dataMap, Map<String, String> pdfMap) {
        String ajCode = dataMap.get("AJ_CODE");
        boolean retFlag = false;

        String jnxxTitle = pdfMap.get("PDF_JNXX_TITLE");
        String jnxxNo;
        if ("DA_003".equals(pdfMap.get("GHLXDM")) || "DZXX".equals(pdfMap.get("GHLXDM")) || "JZPZ".equals(pdfMap.get("GHLXDM"))) {
            jnxxTitle = dbTran.getFirstSQLFieldValue("SELECT NAME FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + dataMap.get("AJ_TYPE") + "' AND YEWU_MLBH='" + pdfMap.get("PDF_MLBH") + "'");
            if (BasicStringUtil.isNullString(jnxxTitle)) {
                jnxxTitle = pdfMap.get("PDF_JNXX_TITLE");
            }
            jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + dataMap.get("AJ_TYPE") + "' AND YEWU_MLBH='" + pdfMap.get("PDF_MLBH") + "'");
        } else {
            jnxxNo = dbTran.getFirstSQLFieldValue(" select jnxx_no from loan_main_jnxx where aj_code = '" + ajCode + "' and jnxx_title = '" + jnxxTitle + "' ");
        }

        if (BasicStringUtil.isNullString(jnxxNo)) {
            jnxxNo = String.valueOf(getJnxxNo(dbTran, ajCode, 1));
        }

        if (!dbTran.isExistsData("select jnxx_no from  loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no ='" + jnxxNo + "'")) {
            String itemOder = dbTran.getFirstSQLFieldValue("select max(item_order)+1 from loan_main_jnxx where aj_code ='" + ajCode + "' ");
            if (BasicStringUtil.isNullString(itemOder)) {
                itemOder = "1";
            }

            // 如果为空，我们就创建一个目录。
            if (createJnxx(ajCode, jnxxNo, jnxxTitle, dbTran, itemOder)) {
                retFlag = true;
                log.info("目录创建成功");

            } else {
                log.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
            }
        } else {
            retFlag = true;
            log.info("目录已存在，继续。。。");
        }
        pdfMap.put("PDF_JNXX_NO", jnxxNo);
        pdfMap.put("PDF_AJ_CODE", ajCode);
        return retFlag;
    }

    private boolean getYewuPdfAndUpload(Map<String, String> pdfMap) {
        String caUrl = systemConfigMgr.getConfigString("ywxt.ca.caUrl");
        boolean retFlag;
        String fileName = pdfMap.get("PDF_JNXX_TITLE") + BasicStringUtil.getRandomTimeString(4) + ".pdf";
        pdfMap.put("FILE_PATH_NAME", BasicFileUtil.getMakeFilePath(HttpPostUtil.getRootTempPath(), fileName));
        String pdfPath = pdfMap.get("FILE_PATH_NAME");
        File ghPdfFile = new File(pdfPath);
        Map<String, String> paramMap = new HashMap<>(pdfMap);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(pdfMap.get("PDF_CODE"));
        retFlag = tmpField.writePdfTemplateFile(ghPdfFile, paramMap);
        if (retFlag) {
            log.info("业务PDF固化成功！");
            if ("DA_003".equals(pdfMap.get("PDF_TABLE_NAME")) || "DA_002".equals(pdfMap.get("PDF_TABLE_NAME"))) {
                if ("DA_003".equals(pdfMap.get("PDF_TABLE_NAME"))) {
                    paramMap.put("position_x", "28000");
                    paramMap.put("position_y", "18000");
                }
                if ("DA_002".equals(pdfMap.get("PDF_TABLE_NAME"))) {
                    paramMap.put("position_x", "15000");
                    paramMap.put("position_y", "1000");
                }
                if (BasicStringUtil.isNotNullString(caUrl)) {
                    String base64Str = FileBase64Utils.fileToBase64(pdfPath);
                    System.out.println("Base64 String: " + base64Str.length());
                    String paramjson = CaUtil.callBgrsjk1(base64Str, paramMap);
                    String content = HttpPostUtil.sendPost(caUrl, paramjson);
                    if (!content.isEmpty()) {
                        Map<String, String> param = BasicJsonUtil.getMapFromJson(content);
                        if (!param.isEmpty()) {
                            if ("0".equals(param.get("ret_code"))) {
                                log.info("盖章成功！");
                                String pdfBase64 = param.get("pdf").replace("\n", "");
                                try {
                                    FileBase64Utils.base64ToFile(pdfBase64, pdfPath);
                                    log.info("base64转文件成功！");
                                } catch (Exception e) {
                                    log.error("base64转文件失败！");
                                    e.printStackTrace();
                                }
                            } else {
                                log.error("签章失败！msg:    " + param.get("ret_msg"));
                            }
                        } else {
                            log.error("签章返回参数转换结构化数据失败，返回原文:    " + content);
                        }
                    }
                } else {
                    log.error("签章服务地址配置为空！请检查系统配置文件ywxt.ca.caUrl标签。");
                }

            }
            // 开始获取文件名称。
            docClient client = getDocClient();
            if (client != null) {
                if (client.openDocument(pdfMap.get("PDF_AJ_CODE"), pdfMap.get("PDF_JNXX_NO"), 1)) {
                    if (client.appendFile(pdfPath)) {
                        retFlag = true;
                    } else {
                        log.error("文档服务器上传文件失败。。。。" + client.getMessage());
                        retFlag = false;
                    }
                    client.closeDocument();
                } else {
                    log.error("打开案卷失败:" + client.getMessage());
                    retFlag = false;
                }
                client.disConnectServer();
            } else {
                log.error("文档服务器连接失败！");
                retFlag = false;
            }

        } else {
            log.error("业务PDF固化失败了！" + tmpField.getMessage());
        }
        return retFlag;


    }


    // 记录已经迁移得数据信息
    private boolean recordYw(DBExecuteTranMgr dbTran, Map ywMap, int i, String message) {
        String updatsql = "update YEWU_DETAIL set flag ='" + i + "',MESSAGE='" + message + "',AJBH='" + ywMap.get("AJ_CODE") + "' where YWLSH='{:FIELD01}' and YWLXDM = '{:FIELD03}' AND ID ='" + ywMap.get("ID") + "' AND FLAG=5";
        return dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(updatsql, ywMap)) > 0;
    }


    // 对目录里面得文件进行下载然后上传到档案系统
    private boolean uploadAjxxFiles(DBExecuteTranMgr dbTran, Map ajDataMap, String ywlsh, String ywlxdm, String fileDirPath) {
        boolean uploadFlag = true;
        String ajCode = (String) ajDataMap.get("AJ_CODE");

        String selectSql = " SELECT * from yewu_detail_file where YWLSH ='" + ywlsh + "' AND  YWLXDM ='" + ywlxdm + "'  order by mlxh,wjxh ";  //加上 order by 目录序号,文件序号 。

        // 查询上面的语句，结果以一条数据为一个map值得形式返回
        Map fileJnxxMap = dbTran.ExecuteSelectAllSQL(selectSql);
        // id+mxid 是目录ID的唯一
        Map fileTempMap = new HashMap();
        if (fileJnxxMap.size() > 1) {
            for (int i = 1; i < fileJnxxMap.size(); i++) {
                // 获取每条目录的信息 1.所属案卷 2.目录名称 name 3.文件名称 4.文件路径
                fileTempMap.clear();
                fileTempMap.putAll((Map) fileJnxxMap.get(String.valueOf(i)));
                String MLBH = String.valueOf(fileTempMap.get("MLBH"));// 目录编号
                String jnxxTitle = String.valueOf(fileTempMap.get("MLMC"));// 目录名称
                String itemOder = String.valueOf(fileTempMap.get("MLXH"));// 目录顺序号
                String PAGE_NO = String.valueOf(fileTempMap.get("WJXH"));// 文件序号
                String filePath = String.valueOf(fileTempMap.get("WJLJ")); // 文件路径
                filePath = BasicFileUtil.getMakeStandardFilePath(fileDirPath, filePath);
                boolean appendFlag = false;
                String jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajDataMap.get("AJ_TYPE") + "' AND YEWU_MLBH='" + MLBH + "'");

                if (BasicStringUtil.isNullString(jnxxNo)) {
                    jnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from  loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_title ='" + jnxxTitle + "'");
                    if (BasicStringUtil.isNullString(jnxxNo)) {
                        jnxxNo = String.valueOf(getJnxxNo(dbTran, ajCode, i));
                    }
                }

                if (!dbTran.isExistsData("select jnxx_no from  loan_main_jnxx where aj_code ='" + ajCode + "' and jnxx_no ='" + jnxxNo + "'")) {
                    // 如果为空，我们就创建一个目录。
                    if (createJnxx(ajCode, jnxxNo, jnxxTitle, dbTran, itemOder)) {
                        log.info("目录创建成功");
                    } else {
                        log.info("ajCode:" + ajCode + ";jnxxNo:" + jnxxNo + ";资料名称:" + jnxxTitle + "；创建目录失败了！");
                        return false;
                    }
                } else {
                    log.info("目录已存在，继续。。。");
                }

                // 开始获取文件名称。
                log.info("文件完整路径：" + filePath);
                if (BasicFileUtil.getFileSize(filePath) > 0) {
                    docClient client = getDocClient();
                    if (client != null) {

                        if (client.openDocument(ajCode, jnxxNo, 1)) {

                            log.info("aj_code:" + ajCode + "---jnxx_no:" + jnxxNo);
                            client.setFileDescUTF(new File(filePath).getName());
                            String mimeType = "";

                            if (!filePath.contains(".")) {
                                log.info("该文件无后缀名，开始检查文件类型。" + filePath);
                                Tika tika = new Tika();
                                try {
                                    mimeType = tika.detect(new java.io.File(filePath));
                                    System.out.println("实际文件类型: " + mimeType);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                if (BasicStringUtil.isNotNullString(mimeType)) {
                                    String targetChar = "/";

                                    // 找到目标字符的位置
                                    int targetIndex = mimeType.indexOf(targetChar);

                                    if (targetIndex == -1) {
                                        System.out.println("目标字符 '" + targetChar + "' 未找到");
                                    } else {
                                        // 计算起始索引
                                        int startIndex = targetIndex + 1;

                                        // 截取字符串
                                        String result = mimeType.substring(startIndex);
                                        String newName = BasicFileUtil.getMakeFilePath(HttpPostUtil.getRootTempPath(), BasicFileUtil.getFileName(filePath) + "." + result);
                                        BasicFileUtil.CopyFile(filePath, newName);
                                        if (BasicFileUtil.getFileSize(newName) > 0) {
                                            filePath = newName;
                                        }
                                    }
                                }
                            }
                            appendFlag = client.appendFile(filePath);
                            if (appendFlag) {
                                if (filePath.contains("ROOT") && filePath.contains("temp")) {
                                    BasicFileUtil.deleteFile(filePath);
                                }
                                // 记录已经迁移得数据信息
                                String updatsql = "update YEWU_DETAIL_FILE set flag ='1' where ywlsh='" + ywlsh + "' AND ywlxdm='" + ywlxdm + "' and WJID='" + fileTempMap.get("WJID") + "' and WJLJ='" + fileTempMap.get("WJLJ") + "'";
                                if (dbTran.ExecuteUpdateOnlyoneSQL(updatsql)) {
                                    log.info("上传文件后中间表状态更新成功！field01:" + ywlsh);
                                } else {
                                    log.error("上传后，记录失败了updatsql:" + updatsql);
                                }

                            } else {
                                log.error("文档服务器上传文件失败。。。。" + client.getMessage());
                                return false;
                            }
                            client.closeDocument();

                        } else {
                            log.error("打开案卷失败:" + client.getMessage());
                            return false;
                        }
                    } else {
                        log.error("文档服务器连接失败！");
                        return false;
                    }
                    client.disConnectServer();
                } else {
                    String message = "文件不存在或大小为0";
                    log.error(message);
                    String updatsql = "update YEWU_DETAIL_FILE set flag ='2',MESSAGE='" + message + "' where ywlsh='" + ywlsh + "' AND ywlxdm='" + ywlxdm + "' and WJID='" + fileTempMap.get("WJID") + "' and WJLJ='" + fileTempMap.get("WJLJ") + "'";
                    dbTran.ExecuteUpdateOnlyoneSQL(updatsql);
                    return false;
                }

            }

        } else {
            log.info("该笔档案没有文件数据");

        }

        return uploadFlag;
    }


    /**
     * @param dbExecute 数据库执行器
     * @param ajCode    档案编号
     * @param jnxxNo    目录编号
     * @return 生成的目录编号
     */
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

    private boolean markErrorFile(String field01, Map ajDataMap, DBExecuteTranMgr dbTran, String message) {
        boolean retFlag = false;
        // 并且回写状态。
        String updateSql = "update YEWU_DETAIL set flag ='" + message + "' where field01 ='" + field01 + "' and field03 ='" + ajDataMap.get("BUSINESS_CODE") + "'";
        if (dbTran.ExecuteUpdateSQL(updateSql) > 0) {
            retFlag = true;
        }
        return retFlag;
    }


    private boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle, DBExecuteTranMgr dbTran, String itemOrder) {
        boolean retFlag = false;

        Map<String, String> ajxxMap = dbTran.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code ='" + ajCode + "'");
        Map<String, String> jnxxMap = new HashMap<>();

        jnxxMap.put("JNXX_DATE", ajxxMap.get("AJ_DATE"));
        jnxxMap.put("JNXX_TITLE", jnxxTitle);
        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("ITEM_ORDER", itemOrder);

        String insertSql = "insert into  loan_main_jnxx (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_DATE,JNXX_TITLE) values ('{:AJ_CODE}'," +
                "'{:JNXX_NO}','{:ITEM_ORDER}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_DATE}','{:JNXX_TITLE}')";
        insertSql = BasicParamString.getParseString(insertSql, ajxxMap, jnxxMap);

        if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
            retFlag = true;
        } else {
            log.info("创建目录失败了，insertSql :" + insertSql);
        }


        return retFlag;
    }


    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, Object jnxxNo, Object fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, (String) jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, (String) fileName);
        return fileNamePath;
    }

    /**
     * 删除指定案卷下案卷目录文件数据及存储文件
     *
     * @param client
     * @param ajCode
     */
    public static void deleteAjxx(docClient client, String ajCode) {
        boolean deleteMultDocument = client.deleteMultDocument(ajCode);
        log.info("删除空档案:" + deleteMultDocument);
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

    // 获取数据进行创建案卷
    private boolean syncAjxxData(DBExecuteTranMgr dbTran, Map<String, String> nextMap, String ajType, String ywlsh, String ywlxdm) {
        String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + ywlsh + "' AND AJ_TYPE ='" + ajType + "'");
        if (BasicStringUtil.isNotNullString(ajCode)) {
            log.info("流水号为" + ywlsh + "的档案已存在,进行删除重新创建,aj_code:   " + ajCode);
            docClient client = getDocClient();
            if (client != null) {
                if (!client.deleteMultDocument(ajCode)) {
                    log.error("删除案卷失败:   " + client.getMessage());
                }
                client.disConnectServer();
            }
        }
        boolean syncFlag = false;
        //field字段元数据对应
        String ajxxField;
        String yewuCode;
        String yewuValue;
//        String priKey = systemConfigMgr.getConfigString("ywxt.priKey");
        String key = systemConfigMgr.getConfigString("sign.key");
        List<Map<String, String>> fieldList = dbTran.ExecuteSelectAllSQL2List("SELECT * FROM YEWU_AJXX_FIELD");

        for (Map<String, String> map : fieldList) {
            ajxxField = map.get("AJXX_FIELD");
            yewuCode = map.get("YEWU_CODE");
            yewuValue = nextMap.get(yewuCode);
            if (BasicStringUtil.isNotNullString(yewuValue)) {
                nextMap.put(ajxxField, yewuValue);
            }
        }

        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(dbTran);
        nextMap.put("mode", "scan");
        log.info("档案创建map集合： " + nextMap);
        syncFlag = createUtil.createDocument(ywlxdm, nextMap, null);

        if (syncFlag) {
            log.info("流水号(field01)为" + ywlsh + "的档案创建成功！");

            nextMap.put("AJ_CODE", createUtil.getAjCode());

           /* //档案创建成功后对字段数据进行数据库加密
            if (BasicStringUtil.isNotNullString(key)) {
                key = key.toUpperCase();
                dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD07=CFALGORITHMSENCRYPT(FIELD07,514,'" + key + "'),FIELD08=CFALGORITHMSENCRYPT(FIELD08,514,'" + key + "'), FIELD10=CFALGORITHMSENCRYPT(FIELD10,514,'" + key + "'),ENCRYPT_FLAG=1 WHERE AJ_CODE='" + createUtil.getAjCode() + "' AND ENCRYPT_FLAG=0");
            } else {
                log.error("配置文件未配置字段加密密钥！");
            }*/

        } else {
            log.error("流水号(field01)为" + ywlsh + "的档案创建失败了，错误信息:  " + createUtil.getMessage());
            nextMap.put("errMsg", createUtil.getMessage());
        }

        return syncFlag;
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }
}
