package netsmart.dodzda.service;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import netsmart.dodzda.service.util.ZipCompressor;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class loadPicService {

    private final Logger logger = Logger.getLogger(loadPicService.class.getName());

    public Map downloadAllAjxxFile(String field01, String businessCode, String userCode) {

        Map zipMap = new HashMap();

        if (BasicStringUtil.isNotNullString(field01, businessCode)) {
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr(loadPicService.class.getName());
            String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
            String ajType = dbTran.getFirstSQLFieldValue(getAjTypeSql);
            if (BasicStringUtil.isNotNullString(ajType)) {
                String ajCodeSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE ='" + ajType + "'";
                String ajCode = dbTran.getFirstSQLFieldValue(ajCodeSql);
                if (BasicStringUtil.isNotNullString(ajCode)) {

                    String tempPath = getRootTempPath();//系统Root/temp路径
                    String zipDirPath = BasicFileUtil.getMakeStandardFilePath(tempPath, BasicDateUtil.getCurrentDateString());
                    docClient client = getDocClient();
                    if (client!=null){
                        client.setLocalDirectory(zipDirPath);//设置文件路径，程序运行系统可以直接访问，绝对路径
                        boolean loadAllAjxxFile = client.loadAllAjxxFile(ajCode);//下载案卷下所有文件
                        if (loadAllAjxxFile) {
                            String zipFilePath = BasicFileUtil.getMakeStandardFilePath(zipDirPath, ajCode);
                            String zipFileName = zipFilePath + ".zip";
                            if (zipFile(zipFilePath, zipFileName)) {
                                zipMap.put("zipFileName",zipFileName);
                                zipMap.put("ajCode",ajCode);
                                logger.info("文件压缩成功!");
                            }else {
                                logger.error("文件压缩失败!文件路径:"+zipFilePath);
                            }
                        }else {
                            logger.error("案卷下载失败!"+client.getMessage());
                        }
                        client.closeDocument();
                        client.disConnectServer();
                    }else {
                        logger.error("文档服务链接失败!"+client.getMessage());
                    }

                } else {
                    logger.error("案卷不存在!field01:"+field01+";businessCode:"+businessCode+";查询sql:"+ajCodeSql);
                }
            } else {
                logger.error("未查询到此类业务,businessCode:"+businessCode);
            }

        } else {
            logger.error("部分参数为空!field01:"+field01+";businessCode:"+businessCode);
        }

        return zipMap;
    }



    public static docClient getDocClient()
    {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }



    /**
     * 获取系统temp文件夹路径
     * @return
     */
    public static String getRootTempPath() {
        String classpath = loadPicService.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }

    /**
     * 将文件压缩打包
     *
     * @param zipPath      待压缩的文件路径
     * @param filenamePath 压缩输出的文件路径
     * @return
     */
    private boolean zipFile(String zipPath, String filenamePath) {
        boolean flag = false;

        System.out.println("待压缩的文件路径：" + zipPath);
        System.out.println("压缩输出的文件路径：" + filenamePath);
        List<File> fileList = new ArrayList<File>();
        try {

            File file = new File(zipPath);
            File[] tempList = file.listFiles();
            ZipCompressor zc = new ZipCompressor(filenamePath);

            for (int i = 0; i < tempList.length; i++) {

                //文件路径
                String fileName = tempList[i].getAbsolutePath();
                System.out.println(fileName);
                fileList.add(new File(fileName));
            }
            zc.compress(fileList);

            //判断打包生成的文件.zip存在不
            if (BasicFileUtil.isExistFile(filenamePath)) {
                flag = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return flag;
    }

}
