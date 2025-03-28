//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package hdgjj.webservice;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.FileToBase64;

import java.io.File;
import java.util.*;

public class IdCardDownloadServiceUtil {
    private static Logger logger = Logger.getLogger(IdCardDownloadServiceUtil.class.getName());
    private static final String BdcChannel = "15";
    private static final String BdcType = "4";

    public IdCardDownloadServiceUtil() {
    }

    public String uploadViewFile(String centerId, String channel, String xingming, String zjhm, String ywlsh, String type) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(IdCardDownloadServiceUtil.class.getName());
        Map resultMap = new LinkedHashMap();
        Map dataMap = new HashMap();
        List<Map<Object, Object>> MlxxList = new ArrayList();
        logger.info("IdCardDownloadServiceUtil接收参数-----centerId:" + centerId);
        logger.info("IdCardDownloadServiceUtil接收参数-----channel:" + channel);
        logger.info("IdCardDownloadServiceUtil接收参数-----xingming:" + xingming);
        logger.info("IdCardDownloadServiceUtil接收参数-----zjhm:" + zjhm);
        logger.info("IdCardDownloadServiceUtil接收参数-----ywlsh:" + ywlsh);
        logger.info("IdCardDownloadServiceUtil接收参数-----type:" + type);
        if ("15".equals(channel)) {
            dataMap.put("CHANNEL", "bdc");
        } else {
            System.out.println("未找到此渠道的查询代码，请检查渠道参数");
            resultMap.put("code", 0);
            resultMap.put("msg", "未找到此渠道的查询代码，请检查渠道参数");
        }

        dataMap.put("FIELD01", ywlsh);
        dataMap.put("FIELD02", zjhm);
        String branchVolumn = systemConfigMgr.getConfigString("BRANCH_VOLUMN");
        System.out.println("branchVolumn 为-------------" + branchVolumn);
        if (branchVolumn.equals(centerId)) {
            if (this.getFile(dbTran, dataMap, resultMap, MlxxList)) {
                System.out.println("推送成功");
                resultMap.put("code", "1");
                resultMap.put("msg", "推送成功");
            } else {
                System.out.println("获取文件失败");
            }
        } else {
            System.out.println("无此城市代码，请输入正确的城市代码");
            resultMap.put("code", 0);
            resultMap.put("msg", "无此城市代码，请输入正确的城市代码");
        }

        resultMap.put("mlxx", MlxxList);
        return JSONObject.fromObject(resultMap).toString();
    }

    private boolean getFile(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap, List<Map<Object, Object>> MlxxList) {
        boolean flag = false;
        String ajxxMapSql = "SELECT AJ_CODE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND FIELD02='{:FIELD02}'";
            String ajxxNameSql = "SELECT ID,CATALOG_CODE FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND CATALOG_CODE IN (SELECT CATALOG_CODE FROM IDCARD_PIC_ML)";
        String fileExistSql = "SELECT FILE_NUM FROM  WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO= '{:JNXX_NO}'  AND FILE_NUM > 0";
        String fileMapSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO = '{:JNXX_NO}'";
        List<Map<Object, Object>> FjxxList = null;
        Map<Object, Object> MlxxMap = null;
        Map<Object, Object> fixxMap = null;
        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(ajxxMapSql, dataMap));
        Map fileMap = null;
        Map fileTempMap = null;
        Map ajxxnameMap = null;
        Map ajxxnameTempMap = null;
        String fileNum = "";
        String pageNo = "";
        String fileName = "";
        String filePath = "";
        String base64 = "";
        String rootTempDirStr = "";
        String rootTempDir = "";
        String catalogCode = "";
        String jnxxNo = "";
        if (BasicStringUtil.isNotNullString((String)ajxxMap.get("AJ_CODE"))) {
            rootTempDirStr = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", "dabao", (String)dataMap.get("AJ_CODE"));
            ajxxnameMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(ajxxNameSql, ajxxMap));
            System.out.println("ajxxNameSql 为：" + BasicParamString.getParseString(ajxxNameSql, ajxxMap));


            for(int i = 1; i < ajxxnameMap.size(); ++i) {
                logger.info("ajxxnameMap 循环开始");
                ajxxnameTempMap = (Map)ajxxnameMap.get(String.valueOf(i));
                catalogCode = (String)ajxxnameTempMap.get("CATALOG_CODE");
                jnxxNo = (String)ajxxnameTempMap.get("ID");
                System.out.println("要生成的材料项目录为***************************************：" + catalogCode);
                System.out.println("文件目录号为***************************************：" + jnxxNo);
                dataMap.put("JNXX_NO", jnxxNo);
                rootTempDir = BasicFileUtil.getMakeFilePath(rootTempDirStr, (String)dataMap.get("FIELD01"), catalogCode);
                if (!BasicFileUtil.isExistFolder(rootTempDir)) {
                    BasicFileUtil.makeDirectory(rootTempDir);
                }

                System.out.println("-------------------------创建的目录：" + rootTempDir);
                logger.info("fileExistSql *****  ： " + BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap));
                if (!dbTran.isExistsData(BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap))) {
                    System.out.println("此推送目录未拍摄影像资料");
                } else {
                    fileNum = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap));
                    logger.info("此目录编码 " + catalogCode + "的影像资料数量为" + fileNum);
                    fileMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(fileMapSql, dataMap, ajxxMap));
                    docClient client = DocumentUtil.getDocClient();
                    logger.info("-------------开始使用文档服务----------------------");


                    FjxxList = new ArrayList();
                    if (client != null) {
                        for(int j = 1; j < fileMap.size(); ++j) {
                            logger.info("fileMap 循环开始");
                            fileTempMap = (Map)fileMap.get(String.valueOf(j));
                            pageNo = (String)fileTempMap.get("PAGE_NO");
                            System.out.println("文件目录PAGE_NO 序号为:" + (String)fileTempMap.get("PAGE_NO"));
                            if (client.openDocument((String)ajxxMap.get("AJ_CODE"), (String)dataMap.get("JNXX_NO"), 1)) {
                                System.out.println("开始打开案卷");
                                client.setLocalDirectory(rootTempDir);
                                fileName = client.loadFile(Integer.parseInt((String)fileTempMap.get("PAGE_NO")));
                                if (!BasicStringUtil.isNotNullString(fileName)) {
                                    flag = false;
                                    logger.info("文件下载失败----------2");
                                    client.closeDocument();
                                    client.disConnectServer();
                                    break;
                                }

                                System.out.println("首次下载文件名 为 : " + fileName);
                                filePath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                                String fileDesc=null;
                                if("9998".equals(catalogCode)){
                                    fileDesc =dbTran.getFirstSQLFieldValue("select FILE_DESC from LOAN_MAIN_FILE WHERE JNXX_NO IN(SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE CATALOG_CODE =9999)  AND PAGE_NO=1 AND AJ_CODE='"+(String)ajxxMap.get("AJ_CODE")+"'");
                                }else{
                                    fileDesc = (String)fileTempMap.get("FILE_DESC");
                                }
                                filePath = changeFileName(filePath, fileDesc);
                                System.out.println("下载路劲为filePath : " + filePath);
                                System.out.println("最终下载文件名 为 : " + fileDesc);

                                try {
                                    base64 = FileToBase64.encodeBase64File(filePath);
                                    if (base64 != null) {
                                        flag = true;
                                        logger.info("---------------base64转码成功");
                                        fixxMap = new LinkedHashMap();
                                        fixxMap.put("fj", base64);
                                        fixxMap.put("fjmc", fileDesc);
                                        fixxMap.put("fjml", catalogCode);
                                        fixxMap.put("xh", pageNo);
                                        FjxxList.add(fixxMap);
                                    } else {
                                        flag = false;
                                        logger.info("base64转化失败");
                                    }
                                } catch (Exception var32) {
                                    var32.printStackTrace();
                                }
                            } else {
                                flag = false;
                                System.out.println("打开案卷失败！");
                                resultMap.put("code", String.valueOf(0));
                                resultMap.put("message", "打开案卷失败！");
                            }

                            client.closeDocument();
                        }

                        MlxxMap = new LinkedHashMap();
                        MlxxMap.put("fjml", catalogCode);
                        MlxxMap.put("fjsl", fileNum);
                        MlxxMap.put("fjxx", FjxxList);
                        MlxxMap.put("fyjsl", "0");
                        MlxxMap.put("yjsl", fileNum);
                        MlxxList.add(MlxxMap);
                    } else {
                        flag = false;
                        System.out.println("文档服务器连接失败");
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "文档服务连接失败！");
                    }

                    client.disConnectServer();
                }
            }
        } else {
            flag = false;
            resultMap.put("code", 0);
            resultMap.put("msg", "此人未办理电子影像采集");
            System.out.println("此人未办理电子影像采集");
        }

        if (flag) {
            if (BasicFileUtil.isExistFolder(rootTempDirStr)) {
                BasicFileUtil.deleteFolder(rootTempDirStr);
            } else {
                System.out.println("清除文件失败");
            }
        }

        return flag;
    }

    private static String changeFileName(String filePath, String newFileName) {
        File f = new File(filePath);
        if (!f.exists()) {
            return null;
        } else if (!"".equals(newFileName) && newFileName != null) {
            newFileName = newFileName.trim();
            String newFilePath = null;
            if (f.isDirectory()) {
                newFilePath = filePath.substring(0, filePath.lastIndexOf("/")) + "/" + newFileName;
            } else {
                newFilePath = filePath.substring(0, filePath.lastIndexOf("/")) + "/" + newFileName + filePath.substring(filePath.lastIndexOf("."));
                if (".bmp".equals(newFilePath.substring(newFilePath.lastIndexOf("."))) || ".png".equals(newFilePath.substring(newFilePath.lastIndexOf(".")))) {
                    newFilePath = newFilePath.substring(0, newFilePath.lastIndexOf(".")) + ".jpg";
                }
            }

            File nf = new File(newFilePath);

            try {
                f.renameTo(nf);
                return newFilePath;
            } catch (Exception var6) {
                var6.printStackTrace();
                return null;
            }
        } else {
            return null;
        }
    }
}
