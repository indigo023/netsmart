package netsmart.DownloadFile;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/DownloadFileController")
public class DownloadFileController extends HttpServlet {
    static final Logger logger = Logger.getLogger(DownloadFileController.class);

    static final String ipPortAddress = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr") + ":8080";

    private static final Map<String, String> map = new HashMap<>();

    static {
        map.put("BDC", "('D1','D2','D3','D4','D5','D6','D7','D8','D9','D28')");//不动产获取目录
        map.put("SW", "('D3','D6','D9','D14','D15','D16')");//税务获取目录
    }

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    public static void main(String[] args) {
        String a = "%E8%AF%B7%E5%85%88%E7%99%BB%E5%BD%95%EF%BC%81";
        try {
            a = URLDecoder.decode(a, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        System.out.println("a = " + a);
    }

    /**
     * 将文件压缩打包
     *
     * @param zipPath      待压缩的文件路径
     * @param filenamePath 压缩输出的文件路径
     * @return 布尔值
     */

    public static boolean zipFile(String zipPath, String filenamePath) {
        boolean flag = false;

        System.out.println("待压缩的文件路径：" + zipPath);
        System.out.println("压缩输出的文件路径：" + filenamePath);
        List<File> fileList = new ArrayList<>();
        try {
            File file = new File(zipPath);
            File[] tempList = file.listFiles();
            ZipCompressor zc = new ZipCompressor(filenamePath);

            if (tempList != null) {
                for (File value : tempList) {
                    //文件路径
                    String fileName = value.getAbsolutePath();
                    fileList.add(new File(fileName));
                }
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


    @RequestMapping(value = "/downloadZip", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String downloadDzdaFile(HttpServletRequest request, HttpServletResponse response) {

        String message = "";
        String code = "";
        String filepath = "";
        Map<String, String> resMap = new HashMap<>();
        logger.info("进入档案包下载接口");
        DBExecuteTranMgr db = new DBExecuteTranMgr(DownloadFileController.class.getName());

        String field01 = request.getParameter("YWLSH");
        String businessCode = request.getParameter("YWLXDM");
        String qd = request.getParameter("QD");
        String filePath;
        if (BasicStringUtil.isNullString(field01, businessCode)) {
            field01 = request.getParameter("ywlsh");
            businessCode = request.getParameter("ywlxdm");
        }
        logger.info("接收参数---YWLSH:" + field01 + ",YWLXDM:" + businessCode + ",QD:" + qd);
        String ajCode = db.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' ORDER BY CREATE_TIME DESC");
        if (BasicStringUtil.isNotNullString(field01, businessCode, qd)) {
            if (BasicStringUtil.isNotNullString(ajCode)) {
                filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", field01);
                String ajType = db.getFirstSQLFieldValue("select aj_type from loan_main_ajxx where aj_code='" + ajCode + "'");
                List<Map<String, String>> mlList = db.ExecuteSelectAllSQL2List("SELECT ID,NAME,YWLX FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND YWLX IN" + map.get(qd));
                String jnxxno;
                String fileName;
                String selFileSql;
                Map map;
                String pageNo;
                docClient client = getDocClient();
                if (client != null) {
                    for (Map<String, String> stringMap : mlList) {
                        jnxxno = stringMap.get("ID");
                        logger.info("jnxxNo:" + jnxxno);
                        if (BasicStringUtil.isNotNullString(jnxxno)) {
                            selFileSql = "SELECT PAGE_NO,FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxno + "'";
                            map = db.ExecuteSelectAllSQL(selFileSql);
                            if (map.size() > 1) {
                                for (int j = 1; j < map.size(); j++) {
                                    Map temp = (Map) map.get(String.valueOf(j));
                                    pageNo = (String) temp.get("PAGE_NO");
                                    fileName = ((String) temp.get("FILE_NAME"));
                                    logger.info("链接文档服务器成功--");
                                    if (client.openDocument(ajCode, jnxxno, 1)) {
                                        if (!client.loadFile(Integer.parseInt(pageNo), BasicFileUtil.getMakeFilePath(filePath, stringMap.get("YWLX") + "-" + pageNo + "-" + fileName))) {
                                            logger.error("文件下载失败！");
                                            logger.error("文件下载失败！" + client.getMessage());
                                        }
                                        client.closeDocument();
                                    } else {
                                        logger.error("打开案卷目录失败--" + ajCode + "---" + jnxxno);
                                        logger.error("打开案卷目录失败！" + client.getMessage());
                                    }

                                }
                            }
                        } else {
                            logger.error("JNXX_NO为空！");
                        }
                    }
                    client.disConnectServer();
                } else {
                    logger.error("链接文档服务器失败！");
                }


                boolean flag = zipFile(filePath, filePath + ".zip");
                if (flag) {
                    logger.info("文件下载打包成功！");
                    code = "1";
                    message = "获取成功!";
                    filepath = "http://" + ipPortAddress + "/temp/" + field01 + ".zip";
                } else {
                    code = "0";
                    message = "打包失败请检查日志!";
                    logger.error("message:" + message);
                }
                BasicFileUtil.deleteFolder(filePath);
            } else {
                code = "0";
                message = "此流水号档案不存在!流水号为:" + field01;
                logger.error("message:" + message);

            }
        } else {
            code = "0";
            message = "部分参数为空！YWLSH:" + field01 + ",YWLXDM:" + businessCode + ",QD:" + qd;
            logger.error("message:" + message);

        }
        resMap.put("code", code);
        resMap.put("message", message);
        resMap.put("filepath", filepath);

        return BasicJsonUtil.getJsonFromMap(resMap);

    }

    public String getRootPath() {
        String classpath = DownloadFileController.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }
}
