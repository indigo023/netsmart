package wt.dzgjj.spmq;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;


public class SPMQUploadVideoFileAction implements AjaxJsonInterface {

    private static final Logger logger = Logger.getLogger(SPMQUploadVideoFileAction.class.getName());
    private static final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private final String urlstr = systemConfigMgr.getConfigString("nwhostAddr")
            + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=TransDataToNWAction&JsFrame=miniui&vailduserlogin=false";

    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
    private String rootPath = "";
    private String tempPath = "";
    private String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    public static boolean createJnxx(String ajCode, String jnxxNo, String jnxxTitle) {
        boolean retFlag = false;
        String existJnxx = dbTran.getFirstSQLFieldValue(
                "SELECT AJ_CODE FROM  WHERE AJ_CODE ='" + ajCode + "' AND JNXX_NO ='" + jnxxNo + "'");
        if (BasicStringUtil.isNullString(existJnxx)) {
            Map tmpMap = dbTran.getSelectSQLFieldMap(
                    "select aj_code,aj_type,aj_year,aj_branch,AJ_DATE JNXX_DATE from loan_main_ajxx where aj_code ='"
                            + ajCode + "'");
            String item_order = dbTran
                    .getFirstSQLFieldValue("select (count(*)+1) from  where aj_code ='" + ajCode + "' ");

            tmpMap.put("ITEM_ORDER", item_order);
            tmpMap.put("JNXX_TITLE", jnxxTitle);
            tmpMap.put("JNXX_NO", jnxxNo);

            String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}'  ) ";
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSql, tmpMap))) {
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

    public static boolean appendFile(String ajCode, String jnxxNo, String jnxxTitle, String fileName,
                                     String pdfTempDirPath) {
        boolean appendFlag = false;
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(pdfTempDirPath);
            if (createJnxx(ajCode, jnxxNo, jnxxTitle)) {
                if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                    if (client.appendFile(fileName)) {
                        // BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(pdfTempDirPath,
                        // fileName));
                        appendFlag = true;
                    } else {
                        logger.info("文件上传失败:" + client.getMessage());
                    }
                } else {
                    logger.info("打开案卷失败:" + client.getMessage());
                }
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

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("进入---SPMQUploadVideoFileAction");

        // TODO Auto-generated method stub
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();
        try {
            String encodeData = arg1.getParameter("encodeData");
            String filebase = arg1.getParameter("file_base");
            if (BasicStringUtil.isNullString(encodeData)) {
                JSONObject reqJson = CommonUtil.getPostParameters(arg1);
                Map reqMap = CommonUtil.getMapByJson(reqJson, true);
                encodeData = (String) reqMap.get("ENCODEDATA");
                filebase = (String) reqMap.get("FILE_BASE");
            }
            Map reqMap = CommonUtil.getRSAdecodeData(encodeData, systemConfigMgr.getConfigString("RSA.js.privateKey"));
            String field01 = (String) reqMap.get("FIELD01");
            String businessCode = (String) reqMap.get("BUSINESS_CODE");
            String pdfType = (String) reqMap.get("FILE_TYPE");
            String relationName = (String) reqMap.get("RELATION_NAME");
            if (BasicStringUtil.isNotNullString(field01, businessCode, pdfType)) {
                Map dataMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "'");
                String uuid = (String) dataMap.get("UUID");
                if (BasicStringUtil.isNotNullString(uuid)) {
                    reqMap.put("UUID", uuid);
                    reqMap.put("AJ_CODE", dataMap.get("AJ_CODE"));
                    reqMap.put("QM_AJ_CODE", dataMap.get("QM_AJ_CODE"));
                    reqMap.put("PDF_TYPE", pdfType);
                    workPath = BasicFileUtil.getMakeFilePath(tempPath, (String) reqMap.get("QM_AJ_CODE"));
                    if (!BasicFileUtil.isExistFolder(workPath)) {
                        BasicFileUtil.makeDirectory(workPath);
                    }
                    reqMap.put("WORK_PATH", workPath);
                    String outFileName = BasicFileUtil.getSingleFileName(".mp4");
                    String outFilePath = BasicFileUtil.getMakeFilePath(workPath, outFileName);
                    //1、把签名图片的base64落地成文件
                    if (CommonUtil.base64ToFile(filebase, outFilePath)) {
                        Map appendConfigMap = dbTran.getSelectSQLFieldMap(
                                "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = 'FACEVIDEO'");
                        String appendJnxxNo = (String) appendConfigMap.get("JNXX_NO");

                        String appendJnxxTitle = (String) appendConfigMap.get("JNXX_TITLE");
                        if (BasicStringUtil.isNullString(appendJnxxNo)) {
                            appendJnxxNo = "200013";
                        }
                        if (BasicStringUtil.isNullString(appendJnxxTitle)) {
                            appendJnxxTitle = "面签视频";
                        }
                        //5、归档视频文件和刷脸图片
                        if (appendFile((String) reqMap.get("AJ_CODE"), appendJnxxNo, appendJnxxTitle, outFileName, workPath)) {

                            if ("WT_DK_QFZH0128".equals(reqMap.get("FIELD01"))) {
                                System.out.println("如果是这份测试档案，还需要把该视频文件传到132测试服务器演示系统上");
                                JSONObject testJson = new JSONObject();
                                testJson.put("filebase", filebase);
                                testJson.put("filetype", "mp4");
                                String address = "https://scan.netsmart.cn/RSMemoryAction.do?action=AjaxAction&user=wt&ajaxactioncode=TestAppendDZHTFileAction&vailduserlogin=false";
                                System.out.println(CommonUtil.postJson(address, testJson));
                            }

                            //6、往内网归档视频文件
//                            Map transMap = new HashMap();
//                            transMap.put("FIELD01", field01);
//                            transMap.put("BASE64", filebase);
//                            transMap.put("FILE_TYPE", "mp4");
//                            transMap.put("PDF_TYPE", "FACEVIDEO");
//                            transMap.put("USER", "nwhostAddr");
//                            transMap.put("ACTION_NAME", "NWAppendSingleFileAction");
//                            JSONObject dataJson = JSONObject.fromObject(transMap);
//                            JSONObject jsonText = WTUtil.postJson(urlstr, dataJson);
//                            if ("1".equals((String) jsonText.get("code").toString())) {
                            //getFaceImage(uuid, (String) reqMap.get("AJ_CODE"), field01);
                            code = "1";
                            message = "归档成功";
                            //}
                        } else {
                            message = "1003-归档视频文件失败";
                        }
                    } else {
                        message = "1002-文件落地失败";
                    }
                } else {
                    message = "1001-该档案不存在";
                }
            } else {
                message = "1000-参数不全";
            }
        } catch (Exception e) {
            logger.error("程序未知异常，异常信息为：", e);
            message = "9999-程序未知异常";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);

        arg0.setAjaxReturnMap(resultMap);

        return false;
    }


}
