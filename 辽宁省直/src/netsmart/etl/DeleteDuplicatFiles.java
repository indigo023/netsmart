package netsmart.etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class DeleteDuplicatFiles implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(DeleteDuplicatFiles.class.getName());


    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DeleteDuplicatFiles.class.getName());
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, DeleteDuplicatFiles.class.getName());
        logger.info("检查并删除档案目录下相同文件……");


        long num = 0;
        Map jnMap = new HashMap();
        String ajCode;
        String jnxxNo;
        String fileName;
//        String pageNo;
        String filePathName;
        String desc = etlField.etlRunDesc;
        String sql;
        String md5;
        Map<String, String> md5Map = new HashMap<>();
        if (ObjectUtils.isEmpty(desc)) {
            sql = "SELECT AJ_CODE,JNXX_NO FROM LOAN_MAIN_JNXX WHERE CHECK_DUPLICAT_FLAG=0 ORDER BY AJ_CODE,JNXX_NO";
        } else {
            sql = "SELECT AJ_CODE,JNXX_NO FROM LOAN_MAIN_JNXX WHERE CHECK_DUPLICAT_FLAG=0 AND" + desc + " ORDER BY AJ_CODE,JNXX_NO";
        }
        logger.info("sql:" + sql);
        if (dbFileUtil.loadDbData(sql, 1000)) {
            while (dbFileUtil.hasNext()) {
                jnMap = dbFileUtil.next();
                if (!jnMap.isEmpty()) {

                    ajCode = String.valueOf(jnMap.get("AJ_CODE"));
                    jnxxNo = String.valueOf(jnMap.get("JNXX_NO"));

                    List<Map<String, String>> fileList = dbTran.ExecuteSelectAllSQL2List("SELECT AJ_CODE,JNXX_NO,PAGE_NO,FILE_SIZE,FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' ORDER BY PAGE_NO");
                    md5Map.clear();
                    for (Map<String, String> tempMap : fileList) {
                        fileName = String.valueOf(tempMap.get("FILE_NAME"));
                        filePathName = getAjxxJnxxPath(dbTran, ajCode, jnxxNo, fileName);
//                        filePathName = BasicFileUtil.getMakeFilePath("H:\\project\\lngzgjj\\hardcdl\\batch", filePathName);

//                        logger.info("filePathName:   " + filePathName);

                        //filePathName = BasicFileUtil.getMakeFilePath((String) map.get("DEVICE_PATH"), filePathName);
                        if (BasicFileUtil.isExistFile(filePathName) && BasicFileUtil.getFileSize(filePathName) > 0) {
                            md5 = getFileMD5Checksum(new File(filePathName));
                            md5Map.put(fileName, md5);
                        }
                    }

                    Set<String> duplicatesFileSets = findDuplicatesAfterFirst(md5Map);
                    if (duplicatesFileSets.isEmpty()) {
//                        logger.info(ajCode + "    " + jnxxNo + "  该目录没有重复文件");
                    } else {
                        logger.info("重复文件列表sets = " + duplicatesFileSets);
                        docClient client = new docClient();
                        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
                        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

                        if (client.connectServer(ip, port, "libo", "888888")) {
                            for (String duplicatesFileName : duplicatesFileSets) {
                                Map<String, String> duplicatesFileMap = dbTran.getSelectSQLFieldMap("select aj_code,jnxx_no,page_no from loan_main_file where aj_code='" + ajCode + "' and jnxx_no='" + jnxxNo + "' and file_name='" + duplicatesFileName + "'");
                                if (client.openDocument(duplicatesFileMap.get("AJ_CODE"), duplicatesFileMap.get("JNXX_NO"), 1)) {
                                    if (client.deleteFile(Integer.parseInt(duplicatesFileMap.get("PAGE_NO")))) {
                                        logger.info("删除重复文件成功");
                                        num += 1;
                                        logger.info("当前已删除" + num + "个重复文件。");

                                    } else {
                                        logger.error("删除重复文件失败：   " + client.getMessage());
                                    }
                                    client.closeDocument();
                                } else {
                                    logger.error("打开文档失败：   " + client.getMessage());
                                }
                            }
                            client.disConnectServer();
                        } else {
                            logger.error("连接文档失败：   " + client.getMessage());

                        }

                    }
//
                    dbTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_JNXX SET CHECK_DUPLICAT_FLAG=1 WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "'");
                }
            }
        }
        logger.info("检查完毕，共删除" + num + "个重复文件。");
        return 1;
    }

    /**
     * 找到Map中除第一个值出现外的所有重复值对应的键
     *
     * @param map 输入的Map
     * @return 重复值对应的非首次出现的键集合
     */
    public static Set<String> findDuplicatesAfterFirst(Map<String, String> map) {
        Map<String, String> firstOccurrence = new HashMap<>();
        Set<String> duplicates = new HashSet<>();

        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (firstOccurrence.containsKey(value)) {
                // 如果值已经存在，说明是重复的，并且不是第一次出现
                duplicates.add(key);
            } else {
                // 第一次出现，记录下来
                firstOccurrence.put(value, key);
            }
        }

        return duplicates;
    }

    /**
     * 获取文件存储路径
     *
     * @param dbTran   数据库链接
     * @param ajCode   档案编号
     * @param jnxxNo   目录编号
     * @param fileName 文件名
     * @return 档案目录下实际文件路径
     */
    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        return BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
    }

    /**
     * 校验文件MD5值
     *
     * @param file 文件file对象
     * @return 文件MD5值
     */
    public String getFileMD5Checksum(File file) {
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
            logger.info("校验文件MD5值出错：    " + e);
        }

        if (sb != null) {
            return sb.toString();
        }
        return null;
    }
}
