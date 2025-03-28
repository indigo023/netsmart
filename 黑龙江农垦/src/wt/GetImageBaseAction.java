package wt;

import basic.BasicFileUtil;
import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import docftp.docServerConfig;
import httpvardefine.ApplicationDefine;
import httpvardefine.RequestDefine;
import httpvardefine.UploadFileField;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;

public class GetImageBaseAction implements AjaxJsonInterface {

    private static Logger logger = Logger.getLogger("wt.GetImageBaseAction");

    private String actionMessage = "";

    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        System.out.println("进入GetImageBaseAction接口");
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        boolean bRet = false;
        BasicSplitStringUtil baseSplit = new BasicSplitStringUtil();
        BasicSplitStringUtil typeSplit = new BasicSplitStringUtil();
        Map<Object, Object> rtmap = new HashMap<Object, Object>();
        String baseStr = null;
        String ajCode = null;
        String size = null;
        String type = null;
        try {
            baseStr = arg1.getParameter("base64");
            ajCode = arg1.getParameter("ajCode");
            System.out.println("ajCode:" + ajCode);
            size = arg1.getParameter("size");
            System.out.println("size:" + size);
            type = arg1.getParameter("type");
            System.out.println("type:" + type);
        } catch (Exception e) {
            logger.error("程序异常！");
            e.printStackTrace();
        }
        String fileName = "";
        logger.info(type);
        String docTempDir = BasicFileUtil.getMakeFilePath(docServerConfig.getConfigString("tempPath"),
                ajCode);
        String rootTempDir =
                BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(arg1, "temp"), ajCode);
        if (!BasicFileUtil.isExistFolder(rootTempDir))
            BasicFileUtil.makeDirectory(rootTempDir);
        if (!BasicFileUtil.isExistFolder(docTempDir))
            BasicFileUtil.makeDirectory(docTempDir);
        if (BasicStringUtil.isNotNullString(baseStr)) {
            if (baseSplit.splitString(baseStr, ",") && typeSplit.splitString(type, "/")) {
                System.out.println("size:" + size);
                System.out.println(baseStr.length());
                if (baseStr.length() == Integer.parseInt(size)) {
                    System.out.println("文件校验成功");
                    fileName = BasicFileUtil.getSingleFileName("." + typeSplit.getSplit2());
                    String docTempPath = BasicFileUtil.getMakeFilePath(docTempDir, fileName);
                    String rootTempPath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                    if (GenerateImage(baseSplit.getSplit2(), rootTempPath)) {
                        BasicFileUtil.CopyFile(rootTempPath, docTempPath);
                        bRet = true;
                        this.actionMessage = "文件解码成功";
                        rtmap.put("count", "1");
                        logger.info(this.actionMessage);
                    } else {
                        this.actionMessage = "文件解码失败";
                        logger.info(this.actionMessage);
                    }
                } else {
                    this.actionMessage = "文件校验失败";
                    logger.info(this.actionMessage);
                }
            } else {
                this.actionMessage = "网络超时，请重新上传";
                logger.info(this.actionMessage);
            }
        } else {
            System.out.println("上传文件");
            Vector<UploadFileField> vcFile = RequestDefine.getUploadFile(arg1);
            System.out.println("文件数量：" + vcFile.size());
            if (vcFile != null && vcFile.size() >= 1) {
                List<String> fileNameList = new ArrayList();
                for (int i = 0; i < vcFile.size(); i++) {
                    UploadFileField field00 = vcFile.get(i);
                    String serverFilePath = field00.getUploadFilePath();
                    System.out.println(serverFilePath);
                    File file = new File(serverFilePath);
                    fileName = BasicFileUtil.getSingleFileName("." + BasicFileUtil.getFileType(serverFilePath));
                    String docFile = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                    System.out.println(serverFilePath);
                    System.out.println(docFile);
                    if (BasicFileUtil.CopyFile(file, new File(docFile))) {
                        System.out.println("复制成功");
                    } else {
                        System.out.println("复制失败");
                    }
                    System.out.println(BasicFileUtil.getFileName(serverFilePath));
                    BasicFileUtil.renameFile(docFile, BasicFileUtil.getMakeFilePath(rootTempDir, BasicFileUtil.getFileName(serverFilePath)));
                    System.out.println(field00.getUploadFileName());
                    fileName = file.getName();
                    bRet = true;
                    this.actionMessage = "文件解码成功";
                    logger.info(this.actionMessage);
                    fileNameList.add(fileName);
                }
                rtmap.put("count", Integer.valueOf(vcFile.size()));
                rtmap.put("fileNameList", fileNameList);
            } else {
                this.actionMessage = "文件上传失败";
                logger.info(this.actionMessage);
            }
        }
        if (bRet) {
            rtmap.put("code", "1");
            rtmap.put("data", fileName);
        } else {
            rtmap.put("code", "0");
            rtmap.put("count", "0");
        }
        rtmap.put("message", this.actionMessage);
        outJson(arg0.response, rtmap);
        return false;
    }

    private void outJson(HttpServletResponse resp, Object data) {
        resp.setCharacterEncoding("gbk");
        PrintWriter out = null;
        try {
            out = resp.getWriter();
            JSONObject json = JSONObject.fromObject(data);
            out.write(json.toString());
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null)
                out.close();
        }
    }

    public static String GetImageStr() {
        String imgFile = "d://test.png";
        InputStream in = null;
        byte[] data = null;
        try {
            in = new FileInputStream(imgFile);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        BASE64Encoder encoder = new BASE64Encoder();
        return encoder.encode(data);
    }

    public static boolean GenerateImage(String imgStr, String imgFilePath) {
        if (imgStr == null)
            return false;
        BASE64Decoder decoder = new BASE64Decoder();
        try {
            byte[] b = decoder.decodeBuffer(imgStr);
            for (int i = 0; i < b.length; i++) {
                if (b[i] < 0)
                    b[i] = (byte)(b[i] + 256);
            }
            OutputStream out = new FileOutputStream(imgFilePath);
            out.write(b);
            out.flush();
            out.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
