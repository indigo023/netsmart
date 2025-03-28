package hdgjj.webservice;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.ZipCompressor;
import util.linkHelpUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 联合推送
 */
public class docAjxxJnxxOutDownloadServiceUtil {

    private static Logger logger = Logger.getLogger(docAjxxJnxxOutDownloadServiceUtil.class.getName());

    // 网厅地址
    private static final String WTADDR = systemConfigMgr.getConfigString("wtAddr");
    // 网厅的一个渠道: 高拍仪
    private static final String CHANNEL = "wt_gpy";
    private static final String SUCCESS = "1";
    private static final String IDCCARDFTPID = "71";
    private static String MESSAGE = "";

    public String uploadCaFile(String field01, String instruct, String businessCode) {

        logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----field01:" + field01);
        logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----instruct:" + instruct);//推送机构
        logger.info("commitLetterAjxxJnxxLoanUpLoadServiceUtil接收参数-----businessCode:" + businessCode);

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(docAjxxJnxxOutDownloadServiceUtil.class.getName());

        Map resultMap = new HashMap();
        Map dataMap = new HashMap();
        dataMap.put("FIELD01", field01);
        dataMap.put("BUSINESS_CODE", businessCode);
        dataMap.put("instruct", instruct);

        if (DocumentUtil.getAjType(dbTran, dataMap, resultMap)) {//获取aj-type
            //获取文件
            if (getFile(dbTran, dataMap, resultMap)) {
                System.out.println("打包文件成功");
                resultMap.put("code", String.valueOf(1));
                resultMap.put("message", "操作成功!");
            }
        } else {
            System.out.println("未配置该业务类型");
        }


        Element root = DocumentHelper.createElement("root");
        root.addElement("code").addText((String) resultMap.get("code"));
        root.addElement("msg").addText((String) resultMap.get("message"));
        Document document = DocumentHelper.createDocument(root);

        System.out.println("返回信息：" + document.asXML());
        return document.asXML();
    }

    //获取文件
    public boolean getFile(DBExecuteTranMgr dbExecuteTranMgr, Map dataMap, Map resultMap) {
        System.out.println("getFile执行");
        boolean flag = false;
        boolean isWtArchives = false;
        JSONObject result = null;
        Map<String, String> jnxxNoMap = null;
        String wtUrl = "";

        String ajxxfile = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = '" + (String) dataMap.get("AJ_TYPE") + "'AND FIELD01='" + (String) dataMap.get("FIELD01") + "' AND AJ_FILE > 0 ";
        String ajCode = dbExecuteTranMgr.getFirstSQLFieldValue(ajxxfile);
        System.out.println("aj_code:" + ajCode);

        if (BasicStringUtil.isNotNullString(ajCode)) {
            dataMap.put("AJ_CODE", ajCode);
            String getUserSql = "SELECT AJ_SCANMAN FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
            String user = dbExecuteTranMgr.getFirstSQLFieldValue(getUserSql);
            if (CHANNEL.equalsIgnoreCase(user)) {
                wtUrl = WTADDR + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=GetJnxxNoAction&JsFrame=miniui&vailduserlogin=false" + "&AJ_CODE=" + ajCode;
                logger.info("网厅地址:" + wtUrl);
                result = linkHelpUtil.GetJson(wtUrl);
                logger.info("网厅服务器相应的数据:" + result);
                if (SUCCESS.equalsIgnoreCase(String.valueOf(result.get("CODE")))) {
                    jnxxNoMap = (Map<String, String>) result.get("JNXXNOLIST");
                    isWtArchives = true;
                    System.out.println("*******该业务是网厅办理的业务**********");
                    logger.info("jnxxNOMap 为 ----" + jnxxNoMap);
                    if (packFile(dbExecuteTranMgr, dataMap, resultMap, jnxxNoMap, isWtArchives)) {
                        flag = true;
                    } else {
                        flag = false;
                        System.out.println("********文件打包失败*********");
                    }
                } else {
                    flag = false;
                    MESSAGE = String.valueOf(result.get("MESSAGE"));
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("message", MESSAGE);
                    logger.info("网厅服务器相应的错误信息:" + MESSAGE);
                }
            } else {
                System.out.println("*******该业务是柜台办理的业务**********");
                if (packFile(dbExecuteTranMgr, dataMap, resultMap, jnxxNoMap, isWtArchives)) {
                    flag = true;
                } else {
                    flag = false;
                    System.out.println("********文件打包失败*********");
                }
            }


        } else {
            flag = false;
            logger.info("未办理该案卷！");
            System.out.println("未办理该案卷！");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "案卷不存在，请先采集!");

        }
        return flag;
    }

    //下载打包文件到指定路径
    private boolean packFile(DBExecuteTranMgr dbExecuteTranMgr, Map dataMap, Map resultMap, Map<String, String> jnxxNoMap, boolean isWtArchives) {

        boolean flag = false;
        System.out.println("packFile执行");
        String instruct = (String) dataMap.get("instruct");//推送机构

        String rootTempDir = "";   //生成材料项目录
        String filenamePath = "";  //压缩文件的输出的路径
        String zipPath = "";       //压缩的文件路径
        String url = "";     //上传到服务器的地址
        int port = 0;     //上传的服务的端口
        String username = "";  //ftp 用户
        String password = "";  //ftp 密码
        //案卷打包放置的临时文件路径
        String rootTempDirStr = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", "dabao", (String) dataMap.get("AJ_CODE"));//每笔案卷目录

        String fileNameDir = systemConfigMgr.getConfigString("loansFTP." + instruct + ".filename");//获取要生成的目录
        logger.info("要打包目录为------  " + fileNameDir);

        String[] split = fileNameDir.split(",");
        for (String s : split) {
            dataMap.put("FTPID", s);//材料项编号
            System.out.println("要生成的材料项目录为***************************************：" + dataMap.get("FTPID"));
            rootTempDir = BasicFileUtil.getMakeFilePath(rootTempDirStr, (String) dataMap.get("FIELD01"), s);//生成材料项目录

            //生成目录后将对应材料放入目录
            if (makeFilepath(dbExecuteTranMgr, rootTempDir, dataMap, resultMap, jnxxNoMap, isWtArchives)) {
                flag = true;
            } else {
                flag = false;
                break;
            }
        }
        System.out.println("*************+打包的东西状态为 :" + flag);

        if (flag) {
            filenamePath = BasicFileUtil.getMakeFilePath(rootTempDirStr, (String) dataMap.get("FIELD01") + ".zip");
            zipPath = BasicFileUtil.getMakeFilePath(rootTempDirStr, (String) dataMap.get("FIELD01"));
            if (zipFile(zipPath, filenamePath)) {
                System.out.println("压缩文件成功");
            } else {
                System.out.println("压缩文件失败");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "压缩文件失败!");
                return false;
            }
            //获取对应推送的地址，端口，服务器密码
            url = systemConfigMgr.getConfigString("loansFTP." + instruct + ".ftpIp");
            port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("loansFTP." + instruct + ".ftpport"));
            username = systemConfigMgr.getConfigString("loansFTP." + instruct + ".username");
            password = systemConfigMgr.getConfigString("loansFTP." + instruct + ".password");
            //上传文件到ftp服务器上
            if (upLoadFileByFTP(filenamePath, url, port, username, password, (String) dataMap.get("FIELD01") + ".zip")) {
                System.out.println("文件上传成功");

                if (BasicFileUtil.isExistFolder(rootTempDirStr)) {
                    BasicFileUtil.deleteFolder(rootTempDirStr);
                } else {
                    System.out.println("清除文件失败");
                    return false;
                }

            } else {
                System.out.println("文件上传失败");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "文件上传到ftp失败!");
                return false;
            }
        }


        return flag;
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

    /**
     * 将要打包的影像资料放入对应目录里
     *
     * @param rootTempDir  创建的目录
     * @param isWtArchives 是否网厅渠道的文件
     * @return
     */
    private boolean makeFilepath(DBExecuteTranMgr dbExecuteTranMgr, String rootTempDir, Map dataMap, Map resultMap, Map<String, String> jnxxNoMap, boolean isWtArchives) {
        boolean flag = false;
        if (!BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.makeDirectory(rootTempDir);
        }
        System.out.println("创建的目录：" + rootTempDir);
        //将对应的文件下载到对应的目录中
        if (isWtArchives) {
            logger.info("开始打包网厅录入的影像资料");
            if (PackWTFile(dbExecuteTranMgr, dataMap, resultMap, jnxxNoMap, rootTempDir)) {
                flag = true;
            } else {
                flag = false;
                logger.info("下载文件失败！");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "请联系管理员查看文件推送失败原因");
            }
        } else {
            logger.info("开始打包柜台录入的影像资料");
            if (downLoadFile(dbExecuteTranMgr, rootTempDir, dataMap, resultMap)) {
                flag = true;
            } else {
                flag = false;
                logger.info("下载文件失败！");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "请联系管理员查看文件推送失败原因");
            }
        }
        return flag;
    }

    //下载柜台业务文件
    private boolean downLoadFile(DBExecuteTranMgr dbExecuteTranMgr, String rootTempDir, Map dataMap, Map resultMap) {
        System.out.println("downLoadFile执行");

        Map IdMap = new HashMap();
        boolean flag = false;
        Map fileMap = null;
        Map fileTempMap = null;
        Map tempMap = null;
        String Id = "";
        String fileDesc = "";
        String ftpId = (String) dataMap.get("FTPID");
        String downLoadFilePath = "";
        String newFilePath = "";
        String fileName = "";

        String jnxxMapSql = "SELECT AJ_CODE,JNXX_NO FROM  WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO= '{:ID}'  AND FILE_NUM > 0";
        String fileMapSql = "SELECT PAGE_NO,FILE_DESC FROM LOAN_MAIN_FILE WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO = '{:JNXX_NO}'";
        String ajxxNameSql = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND FTPID ='{:FTPID}'";


        // 是柜台档案
        Map MapID = dbExecuteTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString(ajxxNameSql, dataMap));
        logger.info("ajxxNameSql：" + BasicParamString.getParseString(ajxxNameSql, dataMap) + "MapID :" + MapID);
        if (MapID.size() > 1) {

            for (int i = 1; i < MapID.size(); i++) {
                tempMap = (Map) MapID.get(String.valueOf(i));
                Id = (String) tempMap.get("ID");
                if (BasicStringUtil.isNotNullString(Id)) {
                    System.out.println("****打包的内网目录jnxx_no为***********：" + Id);
                    IdMap.put("ID", Id);
                    Map jnxxMap = dbExecuteTranMgr.getSelectSQLFieldMap(BasicParamString.getParseString(jnxxMapSql, IdMap, dataMap));
                    System.out.println("jnxxSQL:" + BasicParamString.getParseString(jnxxMapSql, IdMap, dataMap));
                    //获取要打包的目录jnxxno号 ,aj_code
                    System.out.println("jnxxMap------------" + jnxxMap);
                    docClient client = DocumentUtil.getDocClient();
                    if (jnxxMap.size() > 0) {
                        if (client != null) {
                            System.out.println("开始使用文档服务");

                            if (client.openDocument((String) jnxxMap.get("AJ_CODE"), (String) jnxxMap.get("JNXX_NO"), 1)) {
                                System.out.println("开始打开案卷");
                                client.setLocalDirectory(rootTempDir);

                                fileMap = dbExecuteTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString(fileMapSql, jnxxMap));
                                System.out.println("*********fileMapSql:" + BasicParamString.getParseString(fileMapSql, jnxxMap));
                                System.out.println("fileMap:" + fileMap);

                                for (int j = 1; j < fileMap.size(); j++) {
                                    fileTempMap = (Map) fileMap.get(String.valueOf(j));
                                    System.out.println("fileTimeMap:" + fileTempMap);
                                    System.out.println("PAGE_NO:" + (String) fileTempMap.get("PAGE_NO"));
                                    fileName = client.loadFile(Integer.parseInt((String) fileTempMap.get("PAGE_NO")));

                                    if (BasicStringUtil.isNotNullString(fileName)) {
                                        if (IDCCARDFTPID.equals(ftpId)) {
                                            fileDesc = (String) fileTempMap.get("FILE_DESC");
                                            System.out.println("fileName :" + fileName + "----FILE_DESC ：" + fileDesc);
                                            downLoadFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                                            logger.info("文件下载生成的路径为： " + downLoadFilePath);
                                            newFilePath = changeFileName(downLoadFilePath, fileDesc);//修改身份证目录头像名
                                            logger.info("newFilePath :" + newFilePath);
                                            if (BasicFileUtil.isExistFile(newFilePath)) {
                                                flag = true;
                                                logger.info("文件名替换成功");
                                            } else {
                                                flag = false;
                                                logger.info("文件名替换失败");
                                                resultMap.put("code", String.valueOf(0));
                                                resultMap.put("message", "请检查身份证头像目录下，是否拍取的是身份证头像！");
                                            }
                                        } else {
                                            flag = true;
                                            logger.info("此目录不是存储身份证头像目录");
                                        }
                                    } else {
                                        flag = false;
                                        client.closeDocument();
                                        client.disConnectServer();
                                        break;
                                    }
                                }
                                client.closeDocument();
                            } else {
                                flag = false;
                                System.out.println("打开案卷失败！");
                                resultMap.put("code", String.valueOf(0));
                                resultMap.put("message", "打开案卷失败！");
                            }
                        } else {
                            flag = false;
                            System.out.println("文档服务器连接失败");
                            resultMap.put("code", String.valueOf(0));
                            resultMap.put("message", "文档服务连接失败！");
                        }
                        client.disConnectServer();
                    } else {
                        flag = true;
                        System.out.println("该目录未扫描文件");
                    }
                } else {
                    flag = true;
                    System.out.println("该业务无此目录的打包文件");
                }
            }

        } else {
            flag = true;
            System.out.println("该业务未配置该ftpid的目录");
        }

        return flag;
    }

    /**
     * 向FTP服务器上传文件
     *
     * @param url      FTP服务器hostname
     * @param port     FTP服务器端口
     * @param username FTP登录账号
     * @param password FTP登录密码
     * @param path     FTP服务器保存目录
     * @param filename 上传到FTP服务器上的文件名
     * @param input    输入流
     * @return 成功返回true，否则返回false
     */
    public boolean uploadFile(String url, int port, String username, String password, String path, String filename, InputStream input) {

        boolean flag = false;

        FTPClient ftp = new FTPClient();
        ftp.setControlEncoding("UTF-8");//设置编码格式

        int reply;
        try {
            ftp.connect(url, port);//连接服务器
            ftp.login(username, password);//登录ftp
            reply = ftp.getReplyCode();//获取返回的转态码
            if (!FTPReply.isPositiveCompletion(reply)) {//判断返回的状态码是否合法
                ftp.disconnect();
                return flag;
            }
            ftp.setFileType(FTPClient.BINARY_FILE_TYPE);//设置文件类型
            ftp.makeDirectory(path);//服务器端创建目录
            ftp.changeWorkingDirectory(path);//修改文件路径
            ftp.storeFile(filename, input);
            input.close();
            ftp.logout();
            flag = true;

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (ftp.isConnected()) {
                try {
                    ftp.disconnect();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return flag;
    }

    /**
     * 上传ftp 服务器
     *
     * @param orginfilename 输入的文件路径
     * @param url           FTP服务器hostname
     * @param port          FTP服务器端口
     * @param username      FTP登录账号
     * @param password      FTP登录密码
     * @param filename      上传到FTP服务器上的文件名
     * @return
     */
    public boolean upLoadFileByFTP(String orginfilename, String url, int port, String username, String password, String filename) {
        boolean flag = false;

        String path = "./";     //FTP服务器保存目录
        System.out.println("输入的文件路径：" + orginfilename);
        System.out.println("url:" + url);
        System.out.println("port" + port);
        System.out.println("username" + username);
        System.out.println("password" + password);
        System.out.println("path" + path);
        System.out.println("filename" + filename);

        try {
            FileInputStream in = new FileInputStream(new File(orginfilename));
            flag = uploadFile(url, port, username, password, path, filename, in);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }

    /**
     * 通过文件路径直接修改文件名
     *
     * @param filePath    需要修改的文件的完整路径
     * @param newFileName 需要修改的文件的名称
     * @return
     */
    private static String changeFileName(String filePath, String newFileName) {
        File f = new File(filePath);
        if (!f.exists()) { // 判断原文件是否存在（防止文件名冲突）
            return null;
        }

        if ("".equals(newFileName) || newFileName == null) {
            // 文件名不能为空
            return null;
        } else {
            newFileName = newFileName.trim();
        }

        String newFilePath = null;
        if (f.isDirectory()) { // 判断是否为文件夹
            newFilePath = filePath.substring(0, filePath.lastIndexOf("/")) + "/" + newFileName;
        } else {
            newFilePath = filePath.substring(0, filePath.lastIndexOf("/")) + "/" + newFileName
                    + filePath.substring(filePath.lastIndexOf("."));

            if (".bmp".equals(newFilePath.substring(newFilePath.lastIndexOf("."))) || ".png".equals(newFilePath.substring(newFilePath.lastIndexOf(".")))) {
                newFilePath = newFilePath.substring(0, newFilePath.lastIndexOf(".")) + ".jpg";
            }
        }
        File nf = new File(newFilePath);
        try {
            f.renameTo(nf); // 修改文件名
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return newFilePath;
    }

    /**
     * 打包网厅推送的影像
     *
     * @param dbExecuteTranMgr
     * @param dataMap
     * @param resultMap
     * @param jnxxNoMap
     * @return
     */
    public boolean PackWTFile(DBExecuteTranMgr dbExecuteTranMgr, Map dataMap, Map resultMap, Map<String, String> jnxxNoMap, String rootTempDir) {

        logger.info("PackWTFile开始执行");
        boolean flag = false;
        String WtFtpID = "";
        String WtJnxxNO = "";
        String ftpId = (String) dataMap.get("FTPID");
        logger.info("需要添加文件的目录为  ----" + ftpId);

        //通过keySet取出map数据[Iterator遍历]
        Iterator<String> it = jnxxNoMap.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            WtFtpID = key;
            WtJnxxNO = jnxxNoMap.get(key);
            System.out.println("FTPID:" + WtFtpID + "---JNXX_NO:" + WtJnxxNO);
            if ("2".equals(WtFtpID)) {
                WtFtpID = "1";
            }
            if ("3".equals(WtFtpID)) {
                WtFtpID = "1";
            }

            if ("69".equals(WtFtpID)) {
                WtFtpID = "68";
            }
            if (ftpId.equals(WtFtpID)) {
                if (downLoadWtFile(dbExecuteTranMgr, rootTempDir, dataMap, resultMap, WtFtpID, WtJnxxNO)) {
                    flag = true;
                } else {
                    flag = false;
                    System.out.println("下载文件失败！");
                }
            } else {
                flag = true;
                System.out.println("此目录不是需要推送的材料文件");
            }
        }

        return flag;
    }

    //下载网厅文件
    private boolean downLoadWtFile(DBExecuteTranMgr dbExecuteTranMgr, String rootTempDir, Map dataMap, Map resultMap, String WtFtpID, String WtJnxxNO) {
        boolean flag = false;
        String wtFileMapSql = "";
        Map fileMap = null;
        Map fileTempMap = null;
        String fileDesc = "";

        String downLoadFilePath = "";
        String newFilePath = "";
        String fileName = "";
        String ajCode = (String) dataMap.get("AJ_CODE");

        docClient client = DocumentUtil.getDocClient();

        if (client != null) {
            logger.info("wt-开始使用文档服务");
            if (client.openDocument(ajCode, WtJnxxNO, 1)) {
                logger.info("wt-开始打开案卷");
                client.setLocalDirectory(rootTempDir);
                wtFileMapSql = "SELECT PAGE_NO,FILE_DESC FROM LOAN_MAIN_FILE WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + WtJnxxNO + "'";
                logger.info("wtFileMapSql:" + wtFileMapSql);
                fileMap = dbExecuteTranMgr.ExecuteSelectAllSQL(wtFileMapSql);
                logger.info("wtFileMap:" + fileMap);
                for (int j = 1; j < fileMap.size(); j++) {
                    fileTempMap = (Map) fileMap.get(String.valueOf(j));
                    fileName = client.loadFile(Integer.parseInt((String) fileTempMap.get("PAGE_NO")));
                    if (BasicStringUtil.isNotNullString(fileName)) {
                        if (IDCCARDFTPID.equals(WtFtpID)) {
                            fileDesc = (String) fileTempMap.get("FILE_DESC");
                            System.out.println("fileName :" + fileName + "----FILE_DESC ：" + fileDesc);
                            downLoadFilePath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                            logger.info("文件下载生成的路径为： " + downLoadFilePath);
                            newFilePath = changeFileName(downLoadFilePath, fileDesc);//修改身份证头像名

                            logger.info("newFilePath :" + newFilePath);
                            if (BasicFileUtil.isExistFile(newFilePath)) {
                                flag = true;
                                logger.info("文件名替换成功");
                            } else {
                                flag = false;
                                logger.info("文件名替换失败");
                                resultMap.put("code", String.valueOf(0));
                                resultMap.put("message", "请检查身份证头像目录下，是否拍取的是身份证头像！");
                            }
                        } else {
                            flag = true;
                            logger.info("此目录不是存储身份证头像目录");
                        }
                    } else {
                        logger.info("下载文件失败");
                        flag = false;
                        client.closeDocument();
                        client.disConnectServer();
                        break;
                    }
                }
                client.closeDocument();
            } else {
                flag = false;
                System.out.println("打开案卷失败！");
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "打开案卷失败！");
            }
        } else {
            System.out.println("文档服务器连接失败");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "文档服务连接失败！");
            return false;
        }

        client.disConnectServer();

        return flag;

    }

}
