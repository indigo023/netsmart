package netsmart.dzda.DownloadFile;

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
import java.util.*;

@Controller
@RequestMapping(value = "/netsmart/dzda/DownloadFileController")
public class DownloadFileController extends HttpServlet {
    Logger logger = Logger.getLogger(getClass());
    String message = "";
    String code = "";
    String filepath ="";
    String ipAddress ="16.168.209.165";

    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    /**
     * 将文件压缩打包
     *
     * @param zipPath      待压缩的文件路径
     * @param filenamePath 压缩输出的文件路径
     * @return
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

    /*public static void main(String[] args) {


        try {

            Boolean flag = zipFile("E:\\123", "E:\\aa.zip");
            System.out.println(flag);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    @RequestMapping(value = "/downloadDzdaFile", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String downloadDzdaFile(HttpServletRequest request, HttpServletResponse response) {


        Map resMap = new HashMap();
        logger.info("进入档案包下载接口");
        DBExecuteTranMgr db = new DBExecuteTranMgr(DownloadFileController.class.getName());
        String ZJHM = request.getParameter("ZJHM");
        String DKHTH = request.getParameter("DKHTH");
        String field01 = request.getParameter("YWLSH");
        //Element root = DocumentHelper.createElement("flzlGD");
        String businessCode = request.getParameter("YWLXDM");
        String filePath = null;
        if (BasicStringUtil.isNullString(field01, businessCode)) {
            field01 = request.getParameter("ywlsh");
            businessCode = request.getParameter("ywlxdm");
        }
        System.out.println("接收参数---YWLSH:" + field01 + ",YWLXDM:" + businessCode);
        String ajCode = db.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' ORDER BY CREATE_TIME DESC");
        if (BasicStringUtil.isNotNullString(field01, businessCode)) {
            if (BasicStringUtil.isNotNullString(ajCode)) {
                filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", field01);

                String[] arr = new String[]{"3033", "3035", "3038", "2033", "2035", "2038"};
                String[] list = arr;
                String jnxxno;
                String fileName;
                String selFileSql;
                Map map;
                String pageNo;
                docClient client = getDocClient();
                for (String s : list) {
                    jnxxno = s;
                    logger.info("jnxxNo:" + jnxxno);
                    if (BasicStringUtil.isNotNullString(jnxxno)) {
                        selFileSql = "SELECT PAGE_NO,FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxno + "'";
                        map = db.ExecuteSelectAllSQL(selFileSql);

                        System.out.println("map" + map);
                        if (map.size() > 1) {
                            for (int j = 1; j < map.size(); j++) {
                                Map temp = (Map) map.get(String.valueOf(j));
                                pageNo = (String) temp.get("PAGE_NO");
                                fileName = ((String) temp.get("FILE_NAME"));

                                if (client != null) {
                                    logger.info("链接文档服务器成功--");
                                    if (client.openDocument(ajCode, jnxxno, 1)) {
                                        logger.info("打开案卷目录成功--" + ajCode + "---" + jnxxno);
                                        String rootPath = getRootPath();
                                        logger.info("rootPath:" + rootPath);
                                        if (client.loadFile(Integer.parseInt(pageNo), BasicFileUtil.getMakeFilePath(filePath, jnxxno + "-" + fileName))) {
                                            // System.out.println(root.asXML());

                                        } else {
                                            logger.info("文件下载失败！");
                                        }
                                    } else {
                                        logger.info("打开案卷目录失败--" + ajCode + "---" + jnxxno);
                                        logger.info("打开案卷目录失败！" + client.getMessage());
                                    }
                                    client.closeDocument();
                                } else {
                                    logger.info("链接文档服务器失败！" + client.getMessage());
                                }
                            }
                        }
                    } else {
                        logger.info("JNXX_NO为空！");
                    }
                }
                client.disConnectServer();

                boolean flag = zipFile(filePath, filePath + ".zip");
                if (flag) {
                    logger.info("文件下载打包成功！");
                    code = "1";
                    message = "获取成功!";
                    filepath="http://"+ipAddress+":8080/temp/" + field01 + ".zip";
                }

            } else {
                code = "0";
                message = "此流水号档案不存在!流水号为:" + field01;
                logger.error("message:" + message);

            }
        } else {
            code = "0";
            message = "部分参数为空！YWLSH:" + field01 + ",YWLSDM:" + businessCode;
            logger.error("message:" + message);

        }
        resMap.put("code", code);
        resMap.put("message", message);
        resMap.put("filepath", filepath);

        return BasicJsonUtil.getJsonFromMap(resMap);
        /*try {
            response.sendRedirect("http://10.10.1.165:8080/test/temp/" + field01 + ".zip" );
        } catch (IOException e) {
            e.printStackTrace();
        }*/
    }

    public String getRootPath() {
        String classpath = DownloadFileController.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }
}
