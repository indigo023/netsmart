package wt.dzgjj.dkwt;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import sun.misc.BASE64Decoder;
import wt.dzgjj.util.ParameterUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class NWAppendSingleFileAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(NWAppendSingleFileAction.class.getName());
    private static String rootPath = "";
    private static String tempPath = "";
    private String code = "0";
    private String message = "fail";
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    public static void base64StringToFile(String base64Content, String filePath) {
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        BASE64Decoder decoder = new BASE64Decoder();
        try {
            byte[] bytes = decoder.decodeBuffer(base64Content);// base64编码内容转换为字节数组
            ByteArrayInputStream byteInputStream = new ByteArrayInputStream(bytes);
            bis = new BufferedInputStream(byteInputStream);
            File file = new File(filePath);
            File path = file.getParentFile();
            if (!path.exists()) {
                path.mkdirs();
            }
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);

            byte[] buffer = new byte[1024];
            int length = bis.read(buffer);
            while (length != -1) {
                bos.write(buffer, 0, length);
                length = bis.read(buffer);
            }
            bos.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                bos.close();
                bis.close();
                fos.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    public static boolean appendSignFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                         String pdfTempDirPath, boolean delFlag) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");

        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            if (createJnxx(ajCode, jnxxNo, jnxxTitle))
//			System.out.println(ajCode);
//			System.out.println(jnxxNo);
//			System.out.println(jnxxTitle);
//			if(client.insertDocJnxx(ajCode, jnxxNo, jnxxTitle))
            {
                client.setLocalDirectory(pdfTempDirPath);
                boolean delBln = true;
                if (delFlag) {
                    delBln = client.cleanDocument(ajCode, jnxxNo);
                }
                if (delBln) {
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        if (client.appendFile(fileName)) {
                            logger.info("文件上传成功:" + ajCode + "," + jnxxNo + "," + jnxxTitle + "," + fileName);
                            appendFlag = true;
                        } else {
                            logger.info("文件上传失败:" + client.getMessage());
                        }
                    } else {
                        logger.info("打开案卷失败:" + client.getMessage());
                    }
                } else
                    logger.info("清空目录失败:" + client.getMessage());
            } else {
                logger.info("创建目录失败:" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.info("文档服务连接失败:" + client.getMessage());
        }
        client.disConnectServer();
        return appendFlag;
    }

    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = DBExecuteMgr.getFirstSQLFieldValue(
                "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map tmpMap = DBExecuteMgr.getSelectSQLFieldMap(
                    "select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='"
                            + ajCode + "'");
            String item_order = DBExecuteMgr
                    .getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");

            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);

            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
                logger.info("插入" + jnxxTitle + "目录数据成功");
                retFlag = true;
            } else {
                System.out.println("插入" + jnxxTitle + "目录数据成功");
            }
        } else {
            retFlag = true;
        }
        return retFlag;
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = NWAppendSingleFileAction.class.getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = BasicFileUtil.getMakeFilePath(rootPath, "temp");

        JSONObject reqJson = null;
        Map resultMap = new HashMap();
        try {
            reqJson = ParameterUtil.getParameters(arg1);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String field01 = (String) reqJson.get("FIELD01");
        String fileType = (String) reqJson.get("FILE_TYPE");
        String pdfType = (String) reqJson.get("PDF_TYPE");
        String base64 = (String) reqJson.get("BASE64");
        if (BasicStringUtil.isNotNullString(field01, base64)) {
            String fileName = BasicFileUtil.getSingleFileName("." + fileType);
            String filePath = BasicFileUtil.getMakeFilePath(tempPath, fileName);
            base64StringToFile(base64, filePath);
            if (BasicFileUtil.isExistFile(filePath)) {
                String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = '" + field01 + "'");
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    System.out.println(pdfType);
                    Map pdfJnxxMap = dbTran.getSelectSQLFieldMap("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE ='" + pdfType + "' AND SIGN_FLAG = '0'");
                    String jnxxNo = (String) pdfJnxxMap.get("JNXX_NO");
                    String jnxxTitle = (String) pdfJnxxMap.get("JNXX_TITLE");
                    if (appendSignFile(ajCode, jnxxNo, jnxxTitle, fileName, tempPath, false)) {
                        code = "1";
                        message = "添加文件成功";
                    } else {
                        message = "1003-添加电子合同文件失败:" + field01;
                    }
                } else {
                    message = "1002-未查询到该流水号的档案:" + field01;
                }
            } else {
                message = "1001-文件生成失败:" + field01;
            }
        } else {
            message = "1000-参数不全";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }
}
