package netsmart.fileTransfer;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import netsmart.fileTransfer.util.Base64FileUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@CrossOrigin(
        origins = {"*"},
        maxAge = 3600L
)
@RequestMapping({"/netsmart/fileTransfer/FileTransferController"})
public class FileTransferController {

    private static final Logger logger = Logger.getLogger(FileTransferController.class.getName());
    final String verifySignUrl = systemConfigMgr.getConfigString("sign.verifySignUrl");
    final String certAlias = systemConfigMgr.getConfigString("sign.certAlias");
    //渠道编码
    private static final String CLIENT_ID = "DAXT";


    /**
     * 回调地址，通过此接口获取授权码
     *
     * @return
     */
    @RequestMapping(value = {"/getFileTransfer"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String getFileTransfer(HttpServletRequest request, HttpServletResponse response) {

        logger.info("---查询复用文件---");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String errmsg = "";
        String code = "0";
        Map<String, Object> resultMap = new TreeMap<>();

        String clbh = request.getParameter("clbh");
        String ywlxdm = request.getParameter("ywlxdm");
        String jnxx_nos = request.getParameter("jnxx_nos");

        // 使用split方法按逗号分隔字符串
        String[] jnxx_noItems = jnxx_nos.split(",");

        // 使用for循环遍历分隔后的数组
        docClient client = getDocClient();
        if (client != null) {
            for (String jnxx_no : jnxx_noItems) {
                logger.info(jnxx_no);
                if (BasicStringUtil.isNotNullString(clbh) && BasicStringUtil.isNotNullString(ywlxdm) && BasicStringUtil.isNotNullString(jnxx_no)) {
                    logger.info("clbh = " + clbh + ",ywlxdm = " + ywlxdm + ",jnxx_no = " + jnxx_no);
                    String aj_code = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE (FIELD01='" + clbh + "' OR  CLBH='" + clbh + "') AND AJ_TYPE=(SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywlxdm + "'))");
                    if (aj_code != null && !aj_code.isEmpty()) {
                        logger.info("已检索到被复用档案、、、");
                        logger.info("被复用档案编号 = " + aj_code + ",被复用目录编号 = " + jnxx_no);
                        if (dbTran.isExistsData("select 1 from loan_main_file where aj_code='" + aj_code + "' and jnxx_no='" + jnxx_no + "'")) {

                            String localPath = getRootTempPath();//文件路径，下载文件存储路径
                            client.setLocalDirectory(localPath);//设置文件路径，程序运行系统可以直接访问，绝对路径

                            int fileNum = Integer.parseInt(dbTran.getFirstSQLFieldValue("select FILE_NUM from loan_main_jnxx where aj_code='" + aj_code + "' and jnxx_no='" + jnxx_no + "'"));
                            List jnxxFileList = new ArrayList();

                            for (int i = 1; i <= fileNum; i++) {
                                if (client.openDocument(aj_code, jnxx_no, 1)) {
                                    logger.info("打开被复用档案目录成功！" + aj_code + "-" + jnxx_no);

                                    String loadFile = client.loadFile(i);//下载ajCode档案，jnxxNo目录下第 i个文件，返回文件名
                                    if (loadFile != null && !loadFile.isEmpty()) {
                                        logger.info("下载文件成功！" + loadFile);
                                        String filePath = BasicFileUtil.getMakeStandardFilePath(localPath, loadFile);
                                        if (BasicFileUtil.isExistFile(filePath)) {
                                            logger.info("文件完整路径 = " + filePath);
                                            String base64String = "";
                                            try {
                                                base64String = Base64FileUtils.fileToBase64(filePath);
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            if (BasicStringUtil.isNotNullString(base64String)) {
                                                Map<String, String> fileMap = new TreeMap<>();
                                                fileMap.put("file_name", loadFile);
                                                fileMap.put("base64", base64String);
                                                jnxxFileList.add(fileMap);
                                                code = "1";
                                                errmsg = "获取复用成功";
                                            }
                                            BasicFileUtil.deleteFile(filePath);
                                        } else {
                                            logger.error("文件实际不存在！" + filePath);
                                        }
                                    } else {
                                        errmsg = "下载文件失败！" + client.getMessage();
                                        logger.error(errmsg);
                                    }
                                    client.closeDocument();
                                } else {
                                    errmsg = "打开被复用案卷失败！" + client.getMessage();
                                    logger.error(errmsg);
                                }
                            }
                            resultMap.put(jnxx_no, jnxxFileList);
                        } else {
                            logger.error("被复用档案" + aj_code + "目录编号" + jnxx_no + "下无文件数据!");
                            errmsg="被复用档案" + aj_code + "目录编号" + jnxx_no + "下无文件数据!";
                        }
                    } else {
                        logger.info("档案库中不存在复用档案，CLBH = " + clbh);
                        errmsg="档案库中不存在复用档案，CLBH = " + clbh;
                    }

                } else {
                    errmsg = "部分参数为空";
                    logger.error(errmsg);
                }
            }
            client.disConnectServer();
        }
        resultMap.put("code", code);
        resultMap.put("msg", errmsg);

        return BasicJsonUtil.getJsonFromMap(resultMap);
    }


    /**
     * @return 返回系统ROOT下temp路径
     */
    public static String getRootTempPath() {
        String classpath = FileTransferController.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");

    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return (client.connectServer(ip, port, "libo", "888888")) ? client : null;
    }

    /**
     * post获取传参
     */
    public String getStringParameters(HttpServletRequest request) {
        String jo = null;
        try {
            StringBuilder requestBody = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                requestBody.append(line);
            }
            reader.close();

            // 现在可以使用requestBodyString变量来处理请求体内容
            jo = requestBody.toString();
        } catch (Exception var6) {
            var6.printStackTrace();
        }
        return jo;
    }


}
