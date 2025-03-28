package netsmart.custom;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ZipUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import netsmart.custom.services.YuJianCeService;
import netsmart.custom.util.DetectionUtil;
import netsmart.custom.util.FindFilesUtil;
import netsmart.custom.util.SingleGuiDangUtil;
import netsmart.custom.util.XmlToMapConverter;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

import java.io.File;
import java.nio.charset.Charset;
import java.util.*;

public class UploadGuidangZipCustom implements customBasicSqlRunInterface {
    private final Logger log = Logger.getLogger(UploadGuidangZipCustom.class.getName());

    public static void main(String[] args) {
        File fileFolder = new File("E:\\桌面\\流程测试--1(1)");
        String parentUnzipDestPath = DetectionUtil.findZipFile(fileFolder);
        System.out.println("parentUnzipDestPath = " + parentUnzipDestPath);
    }

    public static Map<String, String> convertStringToMap(String input) {
        Map<String, String> result = new HashMap<>();

        // Split the input string by semicolon (;)
        String[] keyValuePairs = input.split(";");

        for (String pair : keyValuePairs) {
            // Split each pair by equal sign (=)
            String[] keyValue = pair.split("=", 2); // Limit split to 2 parts

            // Check if the pair has at least two parts after splitting
            if (keyValue.length == 2) {
                String key = keyValue[0];
                String value = keyValue[1];

                // Add the key-value pair to the map
                result.put(key, value);
            }
        }

        return result;
    }

    public int sqlExecute(RSMemoryMgr rsmgr, String custDesc) {
        int res = 0;
        log.info("开始进行归档包处理...");
        String batchNumber = BasicDateUtil.getCurrentDateFormatString("yyyyMMddHHmmssSSS");
        String filePath = "E:\\桌面\\batch-20240226195913236-d7f1dfc4-15c1-4e4e-a1d3-0385e58e3c08.zip";
        filePath = "E:\\桌面\\流程测试--1(1).zip";
        String guiDangType = "batch";
        Map<String, String> keyMap = convertStringToMap(custDesc);
        if (keyMap.isEmpty()) {
            rsmgr.actionMessage("custom备注转换map失败!");
            log.error("custom备注转换map失败!");
            return 0;
        }
        batchNumber = keyMap.get("pch");
        filePath = keyMap.get("zip");
        if (BasicStringUtil.isNullString(batchNumber, filePath)) {
            log.error("批次号或归档包路径为空，pch： " + batchNumber + "，zip：" + filePath);
            rsmgr.actionMessage("批次号或归档包路径为空，pch： " + batchNumber + "，zip：" + filePath);
            return 0;
        }
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(UploadGuidangZipCustom.class.getName());
        DetectionUtil detectionUtil = new DetectionUtil();
//        List<Map<String, Object>> resData = new ArrayList<>();

        String yewu = "guidang";

        long startTime = System.currentTimeMillis();
        long startBatchTime = System.currentTimeMillis();
        boolean chuliFlag = false;
        boolean guidangFlag = true;

        String detectionType = "YGDJC";
        String unZipFilePath;
        String dateTime = BasicDateUtil.getCurrentDateString();
        String MD5;
        List<Map<String, Object>> data = new ArrayList<>();
//        String batchCode = "0";
        String ywlsh;
        String ywlxdm;
        String uuid = UUID.randomUUID().toString();
        String message;
        String systemcode = "ywxt";
        //批次号
        String ownFilePath = DetectionUtil.getTempFileName(yewu, batchNumber, uuid);

        if (BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0) {
            MD5 = SingleGuiDangUtil.getFileMD5Checksum(new File(filePath));
            unZipFilePath = BasicStringUtil.cutRightString(ownFilePath, ".zip".length());
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("ZAIXIAN_JIESHOU", "BATCH_NUMBER");

            DBTableField jieshouTable = new DBTableField(dbTran, "ZAIXIAN_JIESHOU");
            jieshouTable.setShowMessageFlag(true);
            Map<String, String> jieshouMap = new HashMap<>();
            jieshouMap.put("BATCH_NUMBER", batchNumber);
            jieshouMap.put("ZIP_MD5", MD5);
            jieshouMap.put("DETECTION_TYPE", detectionType);
            jieshouMap.put("ZIP_PATH", filePath);
            jieshouMap.put("DATA_SOURCES", systemcode);
            jieshouMap.put("YWRQ", dateTime);
            if (dbTran.isExistsData("SELECT 1 FROM ZAIXIAN_JIESHOU WHERE BATCH_NUMBER='" + batchNumber + "'")) {
                if (jieshouTable.update(jieshouMap)) {
                    log.info("更新表成功");
                } else {
                    log.error("更新表失败,sql:" + jieshouTable.getRunSql());
                }
            } else {
                if (jieshouTable.insert(jieshouMap)) {
                    log.info("插入表成功");
                } else {
                    log.error("插入表失败,sql:" + jieshouTable.getRunSql());
                }
            }

            if (filePath.endsWith(".zip")) {
                try {
                    File fatherZipPath = null;
                    log.info("开始解压： " + filePath);
                    try {
                        fatherZipPath = ZipUtil.unzip(new File(filePath), new File(unZipFilePath), Charset.forName("GBK"));
                    } catch (Exception e) {
                        e.printStackTrace();
                        message = "压缩包解压失败," + e.getMessage();
                        log.error(message);
                    }
                    if (ObjectUtil.isEmpty(fatherZipPath)) {
                        message = "压缩包解压失败,可能存在乱码文件,请检查压缩包格式===" + new File(filePath).getName();
                        log.error(message);
                    } else {
                        // 解压好了以后，我们就开始循环处理解压后文件夹下的所有压缩包文件了。
                        File fileFolder = new File(unZipFilePath);
                        String parentUnzipDestPath = DetectionUtil.findZipFile(fileFolder);
                        if (BasicStringUtil.isNotNullString(parentUnzipDestPath)) {
                            String zipName;
                            File file = new File(parentUnzipDestPath).getAbsoluteFile();
                            String[] dir = file.list();
                            int zipFileSize;
                            if (!ObjectUtil.isEmpty(dir)) {
                                zipFileSize = dir != null ? dir.length : 0;
                                //归档压缩包数量
                                int zipNum = 0;
                                String dzwjgddjb;
                                String pdfUploadPath = "";
                                for (int i = 0; i < zipFileSize; i++) {
                                    if (dir[i].endsWith(".zip")) {
                                        zipNum++;
                                        // 得到的压缩包的名称为：
                                        zipName = dir[i];
                                        //子压缩包绝对路径
                                        String childZipPathName = BasicFileUtil.getMakeFilePath(parentUnzipDestPath, zipName);
                                        //子压缩包解压路径
                                        String childLocalUnZipFolder = BasicStringUtil.cutRightString(childZipPathName, ".zip".length());
                                        if (BasicFileUtil.makeDirectory(childLocalUnZipFolder)) {
                                            Map<String, Object> xmlMap = new HashMap<>();
                                            Map<String, Object> xwMap = new HashMap<>();
                                            File childZipPath = null;
                                            try {
                                                childZipPath = ZipUtil.unzip(new File(childZipPathName), new File(childLocalUnZipFolder), Charset.forName("GBK"));
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            if (!ObjectUtil.isEmpty(childZipPath)) {
                                                /* 解压预归档检测子压缩包 */
                                                File fileFolderChild = new File(childLocalUnZipFolder);
                                                String[] dirChild = fileFolderChild.list();
                                                if (!ObjectUtil.isEmpty(dirChild)) {
                                                    boolean dirChildZip = true;
                                                    for (String name : dirChild != null ? dirChild : new String[0]) {
                                                        if (name.endsWith(".zip")) {
                                                            message = "子压缩包内还有压缩包,格式有误请检查:  " + childLocalUnZipFolder + File.separator + name;
                                                            log.error(message);
                                                            dirChildZip = false;
                                                            guidangFlag = false;
                                                            break;
                                                        }
                                                    }
                                                    if (dirChildZip) {
                                                        //解析xml文件
                                                        try {
                                                            xmlMap = detectionUtil.getAjxxMapFromXml(BasicFileUtil.getMakeStandardFilePath(childLocalUnZipFolder, "FLZLGD.xml"));
                                                        } catch (Exception e) {
                                                            message = "FLZLGD.xml格式有误,请检查:  " + e.getMessage();
                                                            log.error(message);
                                                            e.printStackTrace();
                                                        }

                                                        try {
                                                            xwMap = detectionUtil.getXwlhMapFromXml(BasicFileUtil.getMakeStandardFilePath(childLocalUnZipFolder, "xwlh.xml"));
                                                        } catch (Exception e) {
                                                            message = "xwlh.xml格式有误,请检查:  " + e.getMessage();
                                                            log.error(message);
                                                            e.printStackTrace();
                                                        }

                                                        if (!xmlMap.isEmpty()) {
                                                            boolean existFlag = false;
                                                            ywlsh = String.valueOf(xmlMap.get("YWLSH"));
                                                            ywlxdm = String.valueOf(xmlMap.get("YWLXDM"));
                                                            if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm)) {
                                                                String selSql = "select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and ARCHIVE_CODE='" + ywlxdm + "'";
                                                                if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selSql))) {
                                                                    existFlag = true;
                                                                } else {
                                                                    YuJianCeService yuJianCeService = new YuJianCeService();
                                                                    //在线接收子表记录
                                                                    yuJianCeService.detectionSingle(childZipPathName, batchNumber, xmlMap, dbTran);
                                                                }
                                                            }
                                                            //单笔归档
                                                            Map<String, Object> guidangResMap = SingleGuidang(systemcode, childLocalUnZipFolder, xmlMap, dbTran, batchNumber, existFlag, xwMap);
                                                            chuliFlag = true;
                                                            data.add(guidangResMap);
//                                                                resData.addAll(data);
                                                            if (!"1".equals(guidangResMap.get("code"))) {
                                                                guidangFlag = false;
                                                            }
                                                        } else {
                                                            guidangFlag = false;
                                                        }

                                                    }

                                                }

                                            } else {
                                                message = "子压缩包解压失败,请检查压缩包格式===" + new File(childZipPathName).getName();
                                                log.error(message);
                                            }
                                            //预检测完成删除小压缩包及解压文件夹
                                            BasicFileUtil.deleteFile(childZipPathName);
                                            BasicFileUtil.deleteFolder(childLocalUnZipFolder);
                                        } else {
                                            log.error("子包解压目录创建失败===:" + childLocalUnZipFolder);
                                        }
                                    } else if (dir[i].endsWith(".pdf")) {
                                        //电子文件归档登记表完整路径
                                        dzwjgddjb = BasicFileUtil.getMakeStandardFilePath(parentUnzipDestPath, dir[i]);
                                        //上传文件,匹配相对路径,拿到文件对象,进行上传
                                        try {
                                            //将电子文件归档登记表保存在此目录下。统一按日期保存。
                                            String pdfLocalPath = docServerConfig.getConfigString("debug.filepath");
                                            pdfLocalPath = BasicFileUtil.getMakeFilePath(pdfLocalPath, "电子文件归档登记表", BasicDateUtil.getCurrentDateString());
                                            String pdfName = guiDangType + "-" + batchNumber + ".pdf";
                                            if (!BasicFileUtil.isExistFolder(pdfLocalPath)) {
                                                if (!BasicFileUtil.makeDirectory(pdfLocalPath)) {
                                                    log.error("创建文件夹失败：" + pdfLocalPath);
                                                }
                                            }
                                            pdfName = BasicFileUtil.getMakeFilePath(pdfLocalPath, pdfName);
                                            if (BasicFileUtil.CopyFile(dzwjgddjb, pdfName)) {
                                                pdfUploadPath = pdfName;
                                            }
                                        } catch (Exception e) {
                                            log.error("归档登记表处理环节异常");
                                            e.printStackTrace();
                                        }
                                    }
                                }

                                dbField.addWhereField(new DbField("BATCH_NUMBER", batchNumber));
                                dbField.addUpdateField(new DbField("ARCHIVES_NUMBERS", String.valueOf(zipNum)));
                                dbField.addUpdateField(new DbField("REGISTRATION_FORM_PATH", pdfUploadPath));
                                String updateSql = dbField.getUpdateSql();
                                if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                    log.error("更新电子文件归档登记表路径失败,sql:" + updateSql);
                                } else {
                                    log.info("更新电子文件归档登记表路径成功");
                                }

                            }

                        } else {
                            systemcode = "oaxt";
                            message = "归档包内未找到子压缩包,判断作为文书类型归档包进行处理.";
                            log.info(message);
                            String smXml = FindFilesUtil.findFile(unZipFilePath, "说明文件.xml");
                            String ysjXml = FindFilesUtil.findFile(unZipFilePath, "元数据.xml");

                            Map<String, String> smMap = XmlToMapConverter.convertXmlToMap(smXml);
                            Map<String, String> ysjMap = XmlToMapConverter.convertXmlToMap(ysjXml);
                            ysjMap.putAll(smMap);
                            if (!ysjMap.isEmpty()) {
                                ysjMap.put("YWLXDM", "WSDA-");
                                //单笔归档
                                Map<String, Object> guidangResMap = SingleGuidangWs(systemcode, unZipFilePath, ysjMap, dbTran, batchNumber);
                                chuliFlag = true;
                                data.add(guidangResMap);
                                if (!"1".equals(guidangResMap.get("code"))) {
                                    guidangFlag = false;
                                }
                            } else {
                                guidangFlag = false;
                            }
                            dbField.addWhereField(new DbField("BATCH_NUMBER", batchNumber));
                            dbField.addWhereField(new DbField("DATA_SOURCES", "oaxt"));
                            String updateSql = dbField.getUpdateSql();
                            if (!dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                log.error("更新文书信息失败,sql:" + updateSql);
                            } else {
                                log.info("更新文书信息成功");
                            }
                        }
                    }
                    //删除大解压路径
                    BasicFileUtil.deleteFolder(unZipFilePath);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (chuliFlag) {
                if (guidangFlag) {
                    res = 1;
                    log.info("压缩包归档成功");
                } else {
                    //如果其中一笔归档失败,全部回滚删除
                    for (Map<String, Object> map : data) {
                        ywlsh = String.valueOf(map.get("ywlsh"));
                        ywlxdm = String.valueOf(map.get("ywlxdm"));
                        String aj_code = dbTran.getFirstSQLFieldValue("select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and ARCHIVE_CODE='" + ywlxdm + "'");
                        if (BasicStringUtil.isNotNullString(aj_code)) {
                            docClient client = SingleGuiDangUtil.getDocClient();
                            if (client != null) {
                                dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + aj_code + "'");
                                dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + aj_code + "'");
                                client.deleteMultDocument(aj_code);
                                client.disConnectServer();
                            }
                        }
                    }
                    dbTran.ExecuteUpdateSQL("delete from zaixian_jieshou_detail where BATCH_NUMBER ='" + batchNumber + "'");
                    dbTran.ExecuteUpdateSQL("delete from zaixian_jieshou where BATCH_NUMBER ='" + batchNumber + "'");
                    log.error("归档压缩包归档失败");
                }
            } else {
                dbTran.ExecuteUpdateSQL("delete from zaixian_jieshou_detail where BATCH_NUMBER ='" + batchNumber + "'");
                dbTran.ExecuteUpdateSQL("delete from zaixian_jieshou where BATCH_NUMBER ='" + batchNumber + "'");
                log.error("归档压缩包处理失败");
            }

        } else {
            log.error("归档包不存在,可能已被清理..." + filePath);
            dbTran.ExecuteUpdateOnlyoneSQL("update BASIC_GUIDANG_INFO set CHULI_FLAG = -2 where BATCH_NUMBER='" + batchNumber + "'");
        }

        long nowTime = System.currentTimeMillis();
        long timeBatch = nowTime - startBatchTime;
        long timeNum = nowTime - startTime;
        log.info(batchNumber + "当前批次包归档耗时" + timeBatch / 1000 + "秒,归档任务已运行" + timeNum / 1000 + "秒.");

        return res;
    }


    public Map<String, Object> SingleGuidang(String systemcode, String unZipFilePath, Map<String, Object> xmlMap, DBExecuteTranMgr dbTran, String batchNumber, boolean existFlag, Map<String, Object> xwMap) {

        Map<String, Object> reschildMap = new HashMap<>();
        String message;
        String code;
        String ywlsh;
        String ywlxdm;
        ywlsh = String.valueOf(xmlMap.get("YWLSH"));
        ywlxdm = String.valueOf(xmlMap.get("YWLXDM"));
        if (BasicStringUtil.isNotNullString(ywlxdm, ywlxdm)) {
            if (existFlag) {
                code = "1";
                message = "业务流水号:" + ywlsh + "的档案已存在";
                log.error(message);
            } else {
                SingleGuiDangUtil singleGuiDangUtil = new SingleGuiDangUtil();
                message = singleGuiDangUtil.createAjxxJnxxFile(xmlMap, unZipFilePath, ywlxdm, ywlsh, batchNumber, dbTran, xwMap);
                if (BasicStringUtil.isNullString(message)) {
                    message = "归档成功";
                    code = "1";
                    log.info(message);

                } else {
                    code = "0";
                    log.error("档案创建失败:" + message);
                }
            }
        } else {
            code = "0";
            message = "业务流水号或业务类型代码为空值,ywlsh:" + ywlsh + ",ywlxdm:" + ywlxdm;
            log.error(message);
        }


        reschildMap.put("code", code);
        reschildMap.put("message", message);
        reschildMap.put("systemcode", systemcode);
        reschildMap.put("ywlsh", ywlsh);
        reschildMap.put("ywlxdm", ywlxdm);
        reschildMap.put("wjlj", "");

        return reschildMap;
    }

    public Map<String, Object> SingleGuidangWs(String systemcode, String unZipFilePath, Map<String, String> xmlMap, DBExecuteTranMgr dbTran, String batchNumber) {

        Map<String, Object> reschildMap = new HashMap<>();
        String message;
        String code;
        String ywlsh;
        String ywlxdm;
        ywlsh = String.valueOf(xmlMap.get("公文标识"));
        ywlxdm = String.valueOf(xmlMap.get("YWLXDM"));
        if (BasicStringUtil.isNotNullString(ywlxdm, ywlxdm)) {
            String selSql = "select aj_code from loan_main_ajxx where field01='" + ywlsh + "' and ARCHIVE_CODE='" + ywlxdm + "'";
            String ajCode = dbTran.getFirstSQLFieldValue(selSql);
            if (BasicStringUtil.isNotNullString(ajCode)) {
                log.info("档案已存在，进行删除重新创建。");
                docClient client = SingleGuiDangUtil.getDocClient();
                if (client != null) {
                    dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_CATALOG WHERE AJ_CODE='" + ajCode + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                    client.deleteMultDocument(ajCode);
                    client.disConnectServer();
                }
            }
            SingleGuiDangUtil singleGuiDangUtil = new SingleGuiDangUtil();
            message = singleGuiDangUtil.createAjxxJnxxFileWs(xmlMap, unZipFilePath, ywlxdm, ywlsh, batchNumber, dbTran);
            if (BasicStringUtil.isNullString(message)) {
                message = "归档成功";
                code = "1";
                log.info(message);
            } else {
                code = "0";
                log.error("档案创建失败:" + message);
            }

        } else {
            code = "0";
            message = "业务流水号或业务类型代码为空值,ywlsh:" + ywlsh + ",ywlxdm:" + ywlxdm;
            log.error(message);
        }

        reschildMap.put("code", code);
        reschildMap.put("message", message);
        reschildMap.put("systemcode", systemcode);
        reschildMap.put("ywlsh", ywlsh);
        reschildMap.put("ywlxdm", ywlxdm);
        reschildMap.put("wjlj", "");

        return reschildMap;
    }

}
