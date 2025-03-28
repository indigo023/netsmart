package storeMgr.doccreate;

import basic.*;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;

import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;
import netsmart.fileTransfer.util.Base64FileUtils;
import netsmart.fileTransfer.util.HttpPostUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * 档案复用功能
 */
public class dangAnFuYong {
    static final Logger logger = Logger.getLogger(dangAnFuYong.class.getName());

    public static void main(String[] args) {
        String filePath = "E:\\桌面\\20241013-202408_8800005580383.json";
        StringBuilder sb = new StringBuilder();
        String line = null;
        try {
            BufferedReader reader = Files.newBufferedReader(Paths.get(filePath));

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Map<String, Object> map = BasicJsonUtil.getMapFromJson(sb.toString());
        for (String key : map.keySet())
            System.out.println(key + ":" + map.get(key));
//        System.out.println(map);
        if ("1".equals(map.get("code"))) {
            for (String key : map.keySet()) {
                String jnxx_no = key;
                System.out.println("jnxx_no = " + jnxx_no);
                if (jnxx_no != null && !jnxx_no.isEmpty()) {
                    List jnxxFileBaseList = null;
                    try {
                        jnxxFileBaseList = BasicJsonUtil.getListFromJson(String.valueOf(map.get(jnxx_no)));
                    } catch (Exception e) {
                        System.out.println("map.get(jnxx_no) = " + map.get(jnxx_no));
                        e.printStackTrace();
                    }
                    if (jnxxFileBaseList != null && !jnxxFileBaseList.isEmpty()) {
                        System.out.println("jnxxFileBaseList = ");
                        System.out.println(jnxxFileBaseList);
                        for (Object o : jnxxFileBaseList) {
                            Map fileMap = null;
                            try {
                                fileMap = (Map) o;
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            if (fileMap != null && !fileMap.isEmpty()) {
                                System.out.println("fileMap.size() = " + fileMap.size());
                                String base64 = String.valueOf(fileMap.get("base64"));
                                String file_name = String.valueOf(fileMap.get("file_name"));
                                if (BasicStringUtil.isNotNullString(base64)) {
                                    // 测试Base64转文件
                                    String outputPath = "E:\\桌面" + File.separator + file_name;
                                    try {
                                        Base64FileUtils.base64ToFile(base64, outputPath);
                                        System.out.println("base64转文件成功: " + outputPath);
                                    } catch (Exception e) {
                                        System.out.println("Base64转文件失败！");
                                        e.printStackTrace();
                                    }
                                    if (BasicFileUtil.isExistFile(outputPath)) {

                                    }
                                }
                            }

                        }
                    }


                } else {
                }


            }


        } else {
            logger.error("获取被复用档案失败！" + map.get("msg"));
        }

    }

    public void execute(String ajCode, String ywlxdm, String gmOrwt) {

        logger.info("进入档案复用、、、");
        long sTime = System.currentTimeMillis();
        logger.info("新生成ajCode = " + ajCode);
        logger.info("ywlxdm = " + ywlxdm);
        String clbh;
        String ywlsh;

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(dangAnFuYong.class.getName());


        Map<String, String> ajMap = dbTran.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        clbh = ajMap.get("CLBH");
        ywlsh = ajMap.get("FIELD01");
        logger.info("clbh = " + clbh + ",  ywlsh = " + ywlsh);

        boolean fyFlag = false;
        if (BasicStringUtil.isNotNullString(clbh, ywlsh)) {
            List<Map<String, String>> fuYongPeiZhi = dbTran.ExecuteSelectAllSQL2List("SELECT * FROM FUYONG_PEIZHI WHERE ywlxdm='" + ywlxdm + "'");
            if (fuYongPeiZhi != null && fuYongPeiZhi.isEmpty()) {
                logger.error("该业务类型没有配置复用规则，ywlxdm = " + ywlxdm);
            } else {
                StringBuilder GuiMianFuYongSb = new StringBuilder();
                for (Map<String, String> fuYongPeiZhiMap : fuYongPeiZhi) {
                    String FUYONG_JNXX_NO = fuYongPeiZhiMap.get("FUYONG_JNXX_NO");
                    GuiMianFuYongSb.append(FUYONG_JNXX_NO).append(",");
                }
                docClient client = getDocClient();
                String fy_ywlxdm = "";
                if (client != null) {
                    for (Map<String, String> fuYongPeiZhiMap : fuYongPeiZhi) {
                        String JNXX_NO = fuYongPeiZhiMap.get("JNXX_NO");
                        String FUYONG_JNXX_NO = fuYongPeiZhiMap.get("FUYONG_JNXX_NO");
                        String FUYONG_YWLXDM = fuYongPeiZhiMap.get("FUYONG_YWLXDM");

                        String WT_FUYONG_JNXX_NO = fuYongPeiZhiMap.get("WT_FUYONG_JNXX_NO");
                        String WT_FUYONG_YWLXDM = fuYongPeiZhiMap.get("WT_FUYONG_YWLXDM");
                        fy_ywlxdm = FUYONG_YWLXDM;
                        //网厅优先复用网厅自己的档案
                        if ("wt".equals(gmOrwt)) {
                            FUYONG_JNXX_NO = WT_FUYONG_JNXX_NO;
                            FUYONG_YWLXDM = WT_FUYONG_YWLXDM;
                        }

                        String FUYONG_AJ_CODE = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE (FIELD01='" + clbh + "' OR  CLBH='" + clbh + "') AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + FUYONG_YWLXDM + "'))");
                        if (BasicStringUtil.isNotNullString(FUYONG_AJ_CODE)) {
                            logger.info("已检索到被复用档案、、、");
                            logger.info("被复用档案编号 = " + FUYONG_AJ_CODE + ",被复用目录编号 = " + FUYONG_JNXX_NO + ", 新档案编号 = " + ajCode + ", 新目录编号 = " + JNXX_NO);
                            if (dbTran.isExistsData("select 1 from loan_main_file where aj_code='" + ajCode + "' and jnxx_no='" + JNXX_NO + "'")) {
                                logger.info("新档案目录已存在文件，无需复用！");
                            } else {
                                if (dbTran.isExistsData("select 1 from loan_main_file where aj_code='" + FUYONG_AJ_CODE + "' and jnxx_no='" + FUYONG_JNXX_NO + "'")) {
                                    if (copyDocumentWithJnxxNo(FUYONG_AJ_CODE, FUYONG_JNXX_NO, ajCode, JNXX_NO, client, dbTran)) {
                                        fyFlag = true;
                                        logger.info("档案复用成功！");
                                    } else {
                                        logger.error("档案复用失败！");
                                    }
                                } else {
                                    logger.error("被复用档案" + FUYONG_AJ_CODE + "目录编号" + FUYONG_JNXX_NO + "下无文件数据!");
                                }
                            }

                        } else {
                            logger.info("档案库中不存在复用档案，CLBH = " + clbh);
                            fyFlag = false;
                            break;
                        }
                    }

                    client.disConnectServer();
                }

                //不是网厅档案或已复用成功有文件，则返回
                if ("gm".equals(gmOrwt) || fyFlag) {
                    return;
                }

                if (GuiMianFuYongSb.length() > 0) {
                    GuiMianFuYongSb.setLength(GuiMianFuYongSb.length() - 1);
                }

                logger.info("开始向内网寻找复用档案、、、");
                String neiwang = systemConfigMgr.getConfigString("nwhostAddr");
                String res = HttpPostUtil.sendPost(neiwang + "/netsmart/fileTransfer/FileTransferController/getFileTransfer?clbh=" + clbh + "&ywlxdm=" + fy_ywlxdm + "&jnxx_nos=" + GuiMianFuYongSb, "");

                if (res.isEmpty()) {
                    logger.error("向柜面复用请求失败！");
                    return;
                }
                HttpPostUtil.writeTxt(res, BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString() + "-" + ywlsh + ".json"));

                Map<String, Object> map = BasicJsonUtil.getMapFromJson(res);
                if (map != null && !map.isEmpty()) {
                    if ("1".equals(map.get("code"))) {
                        client = getDocClient();
                        if (client != null) {
                            String[] jnxx_noItems = GuiMianFuYongSb.toString().split(",");
                            logger.info("jnxx_noItems = " + jnxx_noItems);
                            for (String fyJnxx_no : jnxx_noItems) {
                                logger.info("柜面被复用Jnxx_no = " + fyJnxx_no);
                                String newJnxx_no = dbTran.getFirstSQLFieldValue("select jnxx_no from fuyong_peizhi where ywlxdm = '" + ywlxdm + "' and fuyong_ywlxdm='" + fy_ywlxdm + "' and FUYONG_JNXX_NO='" + fyJnxx_no + "'");
                                if (newJnxx_no != null && !newJnxx_no.isEmpty()) {
                                    List jnxxFileBaseList = null;
                                    try {
                                        jnxxFileBaseList = BasicJsonUtil.getListFromJson(String.valueOf(map.get(fyJnxx_no)));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                    if (jnxxFileBaseList != null && !jnxxFileBaseList.isEmpty()) {
                                        client.cleanDocument(ajCode, newJnxx_no);
                                        if (client.openDocument(ajCode, newJnxx_no, 1)) {

                                            for (Object o : jnxxFileBaseList) {
                                                Map fileMap = null;
                                                try {
                                                    fileMap = (Map) o;
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                                if (fileMap != null && !fileMap.isEmpty()) {
                                                    String base64 = String.valueOf(fileMap.get("base64"));
                                                    String file_name = String.valueOf(fileMap.get("file_name"));
                                                    if (BasicStringUtil.isNotNullString(base64)) {
                                                        // 测试Base64转文件
                                                        String outputPath = getRootTempPath() + File.separator + file_name;
                                                        try {
                                                            Base64FileUtils.base64ToFile(base64, outputPath);
                                                            System.out.println("base64转文件成功: " + outputPath);
                                                        } catch (Exception e) {
                                                            logger.error("Base64转文件失败！");
                                                            e.printStackTrace();
                                                        }
                                                        if (BasicFileUtil.isExistFile(outputPath)) {
                                                            if (!client.appendFile(outputPath)) {
                                                                logger.error("文件复用上传失败！" + client.getMessage());
                                                            }
                                                        }
                                                    }
                                                }

                                            }
                                            client.closeDocument();

                                        } else {
                                            logger.error("打开新案卷失败！" + client.getMessage());
                                        }

                                    }
                                } else {
                                    logger.error("未查询到jnxx_no！sql = select jnxx_no from fuyong_peizhi where ywlxdm = '" + ywlxdm + "' and fuyong_ywlxdm='" + fy_ywlxdm + "' and FUYONG_JNXX_NO='" + fyJnxx_no + "'");
                                }


                            }
                        }

                    } else {
                        logger.error("获取被复用档案失败！" + map.get("msg"));
                    }
                } else {
                    logger.error("解析回参json失败，请检查回参格式！");
                }

            }
        }
        long eTime = System.currentTimeMillis();
        long costTime = eTime - sTime;
        logger.info("dangAnFuYong cost Time:" + costTime);
    }

    private static boolean copyDocumentWithJnxxNo(String fuyong_aj_code, String fuyong_jnxx_no, String aj_code, String jnxx_no, docClient client, DBExecuteTranMgr dbTran) {
        boolean success = false;
        String localPath = getRootTempPath();//文件路径，下载文件存储路径
        client.setLocalDirectory(localPath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        int fileNum = Integer.parseInt(dbTran.getFirstSQLFieldValue("select FILE_NUM from loan_main_jnxx where aj_code='" + fuyong_aj_code + "' and jnxx_no='" + fuyong_jnxx_no + "'"));
        for (int i = 1; i <= fileNum; i++) {
            if (client.openDocument(fuyong_aj_code, fuyong_jnxx_no, 1)) {
                logger.info("打开被复用档案目录成功！" + fuyong_aj_code + "-" + fuyong_jnxx_no);
                String loadFile = client.loadFile(i);//下载ajCode档案，jnxxNo目录下第 i个文件，返回文件名
                if (loadFile != null && !loadFile.isEmpty()) {
                    logger.info("下载文件成功！" + loadFile);
                    String filePath = BasicFileUtil.getMakeStandardFilePath(localPath, loadFile);
//            String fileName = dbTran.getFirstSQLFieldValue("select file_name from loan_main_file where aj_code='" + fuyong_aj_code + "' and jnxx_no='" + fuyong_jnxx_no + "' and page_no='" + i + "'");
//            String filePath = getAjxxJnxxPath(dbTran, aj_code, jnxx_no, fileName);
                    if (BasicFileUtil.isExistFile(filePath)) {
                        logger.info("文件完整路径 = " + filePath);
                        client.closeDocument();
                        String newAJ_CODE = dbTran.getFirstSQLFieldValue("select aj_code from loan_main_jnxx where aj_code='" + aj_code + "' and jnxx_no='" + jnxx_no + "'");
                        if (BasicStringUtil.isNotNullString(newAJ_CODE)) {
                            logger.info("新档案目录存在，继续");
                            client.cleanDocument(aj_code, jnxx_no);
                            if (client.openDocument(aj_code, jnxx_no, 1)) {
                                logger.info("打开新档案目录成功！" + aj_code + "-" + jnxx_no);

                                if (!client.appendFile(filePath)) {
                                    logger.error("文件复用上传失败！" + client.getMessage());
                                    success = false;
                                } else {
                                    success = true;
                                }
                                client.closeDocument();
                            } else {
                                logger.error("打开新案卷失败！" + client.getMessage());
                                logger.info("打开新档案目录失败！" + aj_code + "-" + jnxx_no);

                            }
                        } else {
                            logger.error("新档案" + aj_code + "目录" + jnxx_no + "不存在，跳过！");
                        }
                        BasicFileUtil.deleteFile(filePath);
                    } else {
                        logger.error("文件实际不存在！" + filePath);
                    }
                } else {
                    System.out.println("下载文件失败！" + client.getMessage());
                }
                client.closeDocument();
            } else {
                System.out.println("打开被复用案卷失败！" + client.getMessage());
            }
        }


        return success;

    }

    /**
     * @return 返回系统ROOT下temp路径
     */
    public static String getRootTempPath() {
        String classpath = dangAnFuYong.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");

    }

    public static String getValueByUpperKey(Map paramMap, String paramString) {
        String str = null;
        if (paramMap != null && BasicStringUtil.isNotNullString(paramString))
            if (BasicStringUtil.isNullString(str = (String) paramMap.get(paramString)))
                str = (String) paramMap.get(paramString.toUpperCase());
        return str;
    }


    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }

    /**
     * @param dbTran   数据库链接
     * @param ajCode   档案编号
     * @param jnxxNo   目录编号
     * @param fileName 文件名
     * @return 档案目录下实际文件路径
     */
    public static String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        return BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
    }
}
