package czgjjww;

import UserMgr.LoginUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import sun.misc.BASE64Decoder;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

public class GetPdfFileAction implements AjaxJsonInterface {
    private static final Logger logger = Logger.getLogger(GetPdfFileAction.class.getName());

    private static String getRootPath() {
        String classpath = GetPdfFileAction.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static void decoderBase64File(String base64Code, String targetPath) throws Exception {
        byte[] buffer = (new BASE64Decoder()).decodeBuffer(base64Code);
        FileOutputStream out = new FileOutputStream(targetPath);
        out.write(buffer);
        out.close();
    }



    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {
        boolean flag = false;
        logger.info("进入GetPdfFileAction接口成功!");
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String FIELD03 = request.getParameter("FIELD03");
        String FIELD01 = request.getParameter("FIELD01");
        String FILE_CODE = request.getParameter("FILE_CODE");
        String nwip = systemConfigMgr.getConfigString("nwhostAddr");
        String wwip = systemConfigMgr.getConfigString("wwhostAddr");
        String pdfFilenName = "";
        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);
        logger.info("----------");
        logger.info("请求参数中BUSINESS_CODE:" + FIELD03 + "--FIELD01:" + FIELD01 + "FILE_CODE--:" + FILE_CODE);
        logger.info("----------");
        if (BasicStringUtil.isNotNullString(FIELD03) && BasicStringUtil.isNotNullString(FIELD01) && BasicStringUtil.isNotNullString(FILE_CODE)) {


            String url = nwip + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=DownloadPdfFielAction&vailduserlogin=false&field01=" + FIELD01 + "&field03=" + FIELD03 + "&file_code=" + FILE_CODE;
            logger.info("----url------");
            logger.info("----------" + url);
            String interfaceUtil = interfaceUtil(url);
            System.out.println("------------");
            System.out.println("interfaceUtil----" + interfaceUtil.length());
            if (BasicStringUtil.isNotNullString(interfaceUtil)) {
                Map mapFromJson = BasicJsonUtil.getMapFromJson(interfaceUtil);
                String code = (String)mapFromJson.get("code");
                String file = (String)mapFromJson.get("data");
                String message = (String)mapFromJson.get("message");
                System.out.println(code);
                System.out.println(file.length());
                System.out.println(message);
                if ("1".equals(code)) {
                    pdfFilenName = BasicStringUtil.getRandomTimeString(4) + ".pdf";
                    String filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", pdfFilenName);
                    logger.info("--filePath---filePath----filePath-----" + filePath);
                    try {
                        decoderBase64File(file, filePath);
                        logger.info("base64转文件成功！");
                        logger.info("内网文件获取成功！");
                        flag = true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    flag = false;

                    logger.info("执行失败！");
                }
            }


        } else {
            flag = false;
            logger.info("参数为空！执行失败！");
        }

        return actionItem.setAjaxReturnUrl(wwip + "/temp/" + pdfFilenName);
    }

    public String interfaceUtil(String path)
    {
        PrintWriter out = null;
        InputStream is = null;
        try
        {
            URL url = new URL(path);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestMethod("POST");

            out = new PrintWriter(conn.getOutputStream());
            out.flush();

            is = conn.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            String str = "";
            String retStr = "";
            while ((str = br.readLine()) != null)
            {
                retStr = retStr + new String(str.getBytes(), "UTF-8");
            }
            is.close();
            out.close();
            conn.disconnect();

            System.out.println("获取数据--完整结束");

            return retStr;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("程序未知异常");
        }

        finally
        {
            try
            {
                if (is != null)
                {
                    is.close();
                    is = null;
                }
                if (out != null)
                {
                    out.close();
                    out = null;
                }
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }

        return null;
    }


}

