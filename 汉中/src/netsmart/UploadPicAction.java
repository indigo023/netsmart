package netsmart;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import sun.misc.BASE64Decoder;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class UploadPicAction extends HttpServlet {
    Logger logger = Logger.getLogger(getClass());
    String message = "";
    String code = "";

    /**
     * 文件推送接口,业务系统将图片文件推送归档到档案系统中已存在的案卷目录下.
     * 参数
     * ywlsh 业务流水号
     * ywlxdm 业务类型代码
     * wjxx 推送文件的json字符串,每张图片以map的形式将目录编号,材料名称,文件后缀名,base64字符串保存,再放入list中,最后转为json传输.
     *
     * @return 返回是否成功信息及失败原因.
     */


    private static docClient getDocClient() {
        docClient client = new docClient();
        String upIp = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int updocPort = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(upIp, updocPort, "libo", "888888") ? client : null;
    }

    private static String getRootPath() {
        String classpath = UploadPicAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static void decoderBase64File(String base64Code, String targetPath) throws Exception {
        byte[] buffer = (new BASE64Decoder()).decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }


    public void doPost(HttpServletRequest request, HttpServletResponse response) {
        logger.info("进入文件推送接口");

        Map resMap = new HashMap();
        String field01 = "";
        String businessCode = "";
        JSONArray wjxx = new JSONArray();
        String fileName;
        String fileType = "";
        String filePath;
        String ajCode;
        String jnxxNo = "";
        String clmc = "";
        boolean flag;
        boolean uploadFlag = true;
        JSONObject reqJson = new JSONObject();
        Map reqMap;

        /*InputStream inputStream = null;
        try {
            //1.得到数据流
            inputStream = request.getInputStream();

            //2.找一个容器用来存储流
            byte[] bytes = new byte[request.getContentLength()];

            inputStream.read(bytes);
            //3.将数组转换成字符串或者是对象（这里是转成字符串）
            String s = new String(bytes, "utf-8");
            logger.info("s---" + s);
            // 5.字符串转换成对象（或字典）
            ObjectMapper objectMapper = new ObjectMapper();
            HashMap<String, String> map = objectMapper.readValue(s, HashMap.class);


            field01 = map.get("YWLSH");
            businessCode = map.get("YWLXDM");
            wjxx = JSONArray.fromObject(map.get("WJXX"));

            logger.info("map---" + map);
        } catch (Exception e) {
            logger.error("程序异常");
            e.printStackTrace();
        }*/


        try {
            reqJson = CommonUtil.getPostParameters(request);
            logger.info("---------------接收参数");
//            logger.info(reqJson.toString());
            reqMap = CommonUtil.getMapByJson(reqJson, true);
            field01 = (String) reqMap.get("YWLSH");
            businessCode = (String) reqMap.get("YWLXDM");
            wjxx = (JSONArray) reqMap.get("WJXX");

        } catch (Exception e) {
            e.printStackTrace();
            logger.error("传参格式有误: " + reqJson);
        }

        if (!(reqJson == null)) {
            if (!wjxx.isEmpty()) {
                DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
                logger.info("接收参数---YWLSH:" + field01 + ",YWLXDM:" + businessCode);
                if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                    String ajType = tranMgr.getFirstSQLFieldValue("select code from basic_doc_info where id = (select doc_id from basic_doc_business where business_code ='" + businessCode + "')");
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        String ajxxSql = "select aj_code from loan_main_ajxx where field01='" + field01 + "' and aj_type ='" + ajType + "'";
                        ajCode = tranMgr.getFirstSQLFieldValue(ajxxSql);
                        if (BasicStringUtil.isNotNullString(ajCode)) {
                            List<Map<String, String>> fileList = BasicJsonUtil.getListFromJson(wjxx);
                            String fileBase = "";
                            if (fileList.size() > 0) {
                                for (Map<String, String> map : fileList) {

                                    // Map wjMap = new HashMap();
                                    for (String key : map.keySet()) {
                                        //wjMap.put(key, map.get(key));
//                                        logger.info("文件参数map：   "+map);
                                        if ("attachType".equals(key)) {//文件后缀名
                                            fileType = map.get(key);
                                            logger.info("attachType：   " + fileType);
                                        }
                                        if ("mlbh".equals(key)) {//目录编号
                                            jnxxNo = map.get(key);
                                            logger.info("mlbh：   " + jnxxNo);
                                        }
                                        if ("clmc".equals(key)) {//材料名称
                                            clmc = map.get(key);
                                            logger.info("clmc：   " + clmc);
                                        }
                                        if ("attachBody".equals(key)) {//文件base64字符串
                                            fileBase = map.get(key);
                                        }
                                    }
                                    if (fileBase.length() > 0) {
                                        fileName = BasicStringUtil.getRandomTimeString(4) + fileType;
                                        filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", fileName);
                                        try {
                                            decoderBase64File(fileBase, filePath);
                                            logger.info("base64转文件成功！");
                                            flag = true;
                                        } catch (Exception e) {
                                            code = "0";
                                            message = "base64转文件失败！";
                                            logger.error("message:" + message);
                                            e.printStackTrace();
                                            break;
                                        }
                                    } else {
                                        code = "0";
                                        message = "文件base64字符串为空！";
                                        logger.error("message:" + message);
                                        break;
                                    }
                                    if (flag) {
                                        docClient client = getDocClient();
                                        if (client != null) {
                                            client.setLocalDirectory(BasicFileUtil.getMakeFilePath(getRootPath(), "temp"));
                                            logger.info("链接文档服务器成功！");
                                            if (client.openDocument(ajCode, jnxxNo, 1)) {
                                                client.setFileDescUTF(clmc);
                                                if (client.appendFile(fileName)) {
                                                    code = "1";
                                                    message = "文件上传成功！";
                                                    logger.info("message:" + message);
                                                } else {
                                                    code = "0";
                                                    message = "文件上传失败！";
                                                    logger.error("message:" + message);
                                                    logger.error(client.getMessage());
                                                    uploadFlag = false;
                                                    break;
                                                }
                                            } else {
                                                code = "0";
                                                message = "打开案卷失败！目录编号可能不存在，档案编号：" + ajCode + "，目录编号：" + jnxxNo;
                                                logger.error("message:" + message);
                                                logger.error(client.getMessage());
                                                uploadFlag = false;

                                                break;

                                            }
                                            client.closeDocument();
                                        } else {
                                            code = "0";
                                            message = "链接文档服务器失败！";
                                            logger.error("message:" + message);
                                            logger.error(client.getMessage());
                                            uploadFlag = false;

                                            break;

                                        }
                                        client.disConnectServer();
                                    }

                                    BasicFileUtil.deleteFile(filePath);

                                }
                            } else {
                                code = "0";
                                message = "解析文件信息失败！";
                                logger.error("message:" + message);
                                logger.error("wjxx:" + wjxx);
                                uploadFlag = false;

                            }

                        } else {
                            code = "0";
                            message = "档案不存在！业务流水号：" + field01;
                            logger.error("message:" + message);
                            uploadFlag = false;

                        }


                    } else {
                        code = "0";
                        message = "不存在此业务类型，请检查，业务类型代码：" + businessCode;
                        logger.error("message:" + message);
                        uploadFlag = false;

                    }


                } else {
                    code = "0";
                    message = "部分参数为空！YWLSH:" + field01 + ",YWLSDM:" + businessCode + ",WJXX:" + wjxx;
                    logger.error("message:" + message);
                    uploadFlag = false;
                }


            } else {
                code = "0";
                message = "WJXX为空";
                logger.error("message:" + message);
                uploadFlag = false;
            }
        } else {
            code = "0";
            message = "获取JSONObject为空";
            logger.error("message:" + message);
            uploadFlag = false;
        }

        if (uploadFlag) {
            code = "1";
            message = "文件推送成功！";
        }

        resMap.put("code", code);
        resMap.put("message", message);

        response.setCharacterEncoding("UTF-8");
        PrintWriter writer = null;
        try {
            writer = response.getWriter();
        } catch (IOException e) {
            e.printStackTrace();
        }
        writer.write(JSONObject.fromObject(resMap).toString());
        writer.flush();
        writer.close();

    }


}
