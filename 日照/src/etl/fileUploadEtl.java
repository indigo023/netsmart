package etl;

import basic.*;
import com.google.gson.Gson;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class fileUploadEtl implements EtlCustomRunInterface {
    static final Logger log = Logger.getLogger(fileUploadEtl.class.getName());

    public static void main(String[] args) {
        // 创建一个Map
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");

        // 将Map转换为String
        String mapString = new Gson().toJson(map);
        System.out.println("Map转换为String：" + mapString);

        // 将String转换为Map
        Map<String, String> newMap = new HashMap<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            newMap.put(entry.getKey(), entry.getValue());
        }
        System.out.println("String转换为Map：" + newMap);
    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("进入数字化双层PDF文件上传程序……");
        long startTime = System.currentTimeMillis();

        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(tranMgr, fileUploadEtl.class.getName());


        String sql;
        String filePath;
        String fileName;
        Map<String, String> map = new HashMap<>();
        String desc = etlField.getEtlRunDesc();

        log.info("备注样例如下：");
        log.info("ajCode=20230620012487000035,filePath=pdfPath,host=文件保存所在主机ip,port=21,user=主机账号,password=主机密码,month=202310");
        log.info("如pdf文件存放路径为D:\\pdf，ftp服务主目录路径设置为D盘根路径，则filePath须填写相对路径，filePath=pdf");
        if (BasicStringUtil.isNotNullString(desc)) {
            map = getMapFromString(desc);
            log.info("备注信息：" + map);
        }

        BasicFtpUtil util1 = new BasicFtpUtil();
        String ajCode = map.get("ajCode");
        filePath = map.get("filePath");
        String month = map.get("month");
        String host = map.get("host");
        int port = Integer.parseInt(map.get("port"));
        String user = map.get("user");
        String password = map.get("password");

        if (BasicStringUtil.isNotNullString(host, user, password)) {
            String jnxxNo = "99999";
            String jnxxTitle = "双层PDF目录";
            if (BasicStringUtil.isNotNullString(ajCode)) {
                sql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_DATE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE FILE_UPLOAD_FLAG='0' AND AJ_CODE ='" + ajCode + "'";
            } else if (BasicStringUtil.isNotNullString(month)) {
                sql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_DATE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE FILE_UPLOAD_FLAG='0' AND AJ_CODE LIKE '%SM%' AND AJ_DATE LIKE '" + month + "%' ORDER BY AJ_DATE DESC";
            } else {
                sql = "SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_DATE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE FILE_UPLOAD_FLAG='0' AND AJ_CODE LIKE '%SM%' ORDER BY AJ_DATE DESC";
            }
            Map<String, Object> nextMap = new HashMap<>();
            int i = 0;
            log.info("查询sql：" + sql);

            try {
                if (util1.loginFtp(host, port, user, password)) {
                    log.info("FTP服务连接成功！" + host);
                    if (util.loadDbData(sql, 100)) {
                        while (util.hasNext()) {
                            i++;
                            nextMap = util.next();
                            ajCode = String.valueOf(nextMap.get("AJ_CODE"));
                            fileName = ajCode + ".pdf";
                            String sourceFile;
                            String destinationFile = getRootTempPath();
                            sourceFile = BasicFileUtil.getMakeStandardFilePath(filePath, fileName);
                            destinationFile = BasicFileUtil.getMakeStandardFilePath(destinationFile, fileName);

                            log.info("源文件路径：" + sourceFile);

                            if (util1.getFile(sourceFile, destinationFile)) {
                                System.out.println("文件拷贝成功！" + destinationFile);


                                if (BasicFileUtil.isExistFile(destinationFile) && new File(destinationFile).length() > 0) {
                                    createJnxxAndAppendFile(tranMgr, destinationFile, ajCode, jnxxNo, jnxxTitle, nextMap);
                                } else {
                                    log.error("待上传文件不存在或文件大小为0");
                                    tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FILE_UPLOAD_FLAG='2' WHERE AJ_CODE ='" + ajCode + "'");
                                }
                            } else {
                                String sourceFile1 = BasicFileUtil.getMakeStandardFilePath(filePath, "LS" + fileName);
                                String destinationFile1 = BasicFileUtil.getMakeStandardFilePath(getRootTempPath(), "LS" + fileName);

                                log.info("源文件路径：" + sourceFile1);
                                if (util1.getFile(sourceFile1, destinationFile1)) {
                                    System.out.println("文件拷贝成功！" + destinationFile1);

                                    if (BasicFileUtil.isExistFile(destinationFile1) && new File(destinationFile1).length() > 0) {
                                        createJnxxAndAppendFile(tranMgr, destinationFile1, ajCode, jnxxNo, jnxxTitle, nextMap);
                                    } else {
                                        log.error("待上传文件不存在或文件大小为0");
                                        tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FILE_UPLOAD_FLAG='2' WHERE AJ_CODE ='" + ajCode + "'");
                                    }
                                } else {
                                    log.error("文件拷贝失败，源文件可能不存在：" + sourceFile1);
                                    tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FILE_UPLOAD_FLAG='2' WHERE AJ_CODE ='" + ajCode + "'");
                                }
                                BasicFileUtil.deleteFile(destinationFile1);

                            }
                            BasicFileUtil.deleteFile(destinationFile);


                            long nowTime = System.currentTimeMillis();
                            long timeNum = nowTime - startTime;
                            if (timeNum > 3600000) {
                                log.info("etl运行时间超过一小时,已break重新运行");
                                break;
                            }
                        }

                        log.info(i + "个文件上传完成!");
                    }
                    util1.logoutFtp();

                } else {
                    log.error("ftp连接失败：" + util1.getMessage());
                }


            } catch (Exception e) {
                e.printStackTrace();
                log.error("运行异常：" + e.getMessage());

            }


        } else {
            log.error("备注中IP及用户密码为空");
        }

        return 1;
    }

    private void createJnxxAndAppendFile(DBExecuteTranMgr tranMgr, String filePath, String ajCode, String jnxxNo, String jnxxTitle, Map<String, Object> nextMap) {
        if (insertJnxxUtil(tranMgr, nextMap, jnxxNo, jnxxTitle)) {
            docClient client = getDocClient();
            if (client != null) {
                if (appendFileNoDir(client, ajCode, jnxxNo, 1, filePath)) {
                    tranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FILE_UPLOAD_FLAG='1' WHERE AJ_CODE ='" + ajCode + "'");
                }
                client.disConnectServer();
            } else {
                log.error("文档服务连接失败");
            }
        }
    }

    public static boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode, String filePath) {
        boolean flag = false;
        client.cleanDocument(ajCode, jnxxNo);
        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(filePath)) {
                log.info("文件上传成功！");
                flag = true;
            } else {
                log.error("文件上传失败！" + client.getMessage());//client.getMessage() 获取失败原因
            }

            client.closeDocument();//关闭案卷
        } else {
            log.error("打开案卷失败！" + client.getMessage());
        }

        return flag;
    }

    private boolean insertJnxxUtil(DBExecuteTranMgr dbTran, Map tmpMap, String jnxxNo, String jnxxTitle) {
        boolean retFlag = false;

        if (dbTran.isExistsData("SELECT 1 FROM LOAN_MAIN_JNXX WHERE AJ_CODE = '" + tmpMap.get("AJ_CODE") + "' AND JNXX_NO ='" + jnxxNo + "' AND JNXX_TITLE='" + jnxxTitle + "'")) {
            retFlag = true;
        } else {
            tmpMap.put("JNXX_NO", jnxxNo);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_DATE", BasicDateUtil.getCurrentDateString());
            String insertJnxxSql = "";
            String i = dbTran.getFirstSQLFieldValue("select max(item_order)+1 from loan_main_jnxx where aj_code='" + tmpMap.get("AJ_CODE") + "'");
            if (BasicStringUtil.isNullString(i)) {
                i = "0";
            }
            insertJnxxSql = "INSERT INTO LOAN_MAIN_JNXX (AJ_CODE,JNXX_NO,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,JNXX_TITLE,ITEM_ORDER) VALUES ('{:AJ_CODE}','{:JNXX_NO}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:AJ_DATE}','{:JNXX_TITLE}'," + i + ")";
            insertJnxxSql = BasicParamString.getParseString(insertJnxxSql, tmpMap);
            if (dbTran.ExecuteUpdateOnlyoneSQL(insertJnxxSql)) {
                retFlag = true;
            } else {
                log.error("创建档案时，添加目录失败了，sql:" + insertJnxxSql);
            }
        }
        return retFlag;
    }

    public static String getRootTempPath() {
        String classpath = fileUploadEtl.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }


    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map = null;


        try {
            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");

            // 创建一个HashMap来存储键值对
            map = new HashMap<>();

            // 遍历键值对数组，将每个键值对添加到map中
            for (String pair : keyValuePairs) {
                // 按等号分割键值对
                String[] entry = pair.split("=");

                // 检查数组长度，处理空值情况
                if (entry.length == 2) {
                    // 将键值对添加到map中
                    map.put(entry[0], entry[1]);
                } else if (entry.length == 1) {
                    // 将没有值的键值对添加到map中，值为空字符串
                    map.put(entry[0], "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }


    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }

}
