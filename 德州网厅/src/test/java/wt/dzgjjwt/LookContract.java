package wt.dzgjjwt;

import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 查看借款合同接口
 * 注意！测试与生产环境此接口逻辑不一样，生产环境内外网之间有中转服务器，测试环境没有。
 *
 * @author Administrator
 */
public class LookContract implements AjaxJsonInterface {
    private final String urlStr = systemConfigMgr.getConfigString("nwhostAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=NWLookContract&JsFrame=miniui&vailduserlogin=false";
    String serverStr = systemConfigMgr.getConfigString("hostAddr");
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
    private String rootPath = "";
    private String tempPath = "";
    private final String workPath = "";
    private final String code = "0";
    private String message = "操作失败";

    /**
     * 将PDF按页数每页转换成一个jpg图片
     *
     * @param filePath
     * @return
     */
    public static List<String> pdfToImagePath(String ajCode, String filePath, String tempPath) {
        List<String> list = new ArrayList<String>();
        String fileDirectory = BasicFileUtil.getMakeFilePath(tempPath, ajCode);
        // String fileDirectory =
        // filePath.substring(0,filePath.lastIndexOf("."));//获取去除后缀的文件路径

        String imagePath;
        File file = new File(filePath);
        try {
            File f = new File(fileDirectory);
            if (!f.exists()) {
                f.mkdir();
            }
            PDDocument doc = PDDocument.load(file);
            PDFRenderer renderer = new PDFRenderer(doc);
            int pageCount = doc.getNumberOfPages();
            for (int i = 0; i < pageCount; i++) {
                // 方式1,第二个参数是设置缩放比(即像素)
                BufferedImage image = renderer.renderImageWithDPI(i, 296);
                // 方式2,第二个参数是设置缩放比(即像素)
                //BufferedImage image = renderer.renderImage(i, 1.25f); // 第二个参数越大生成图片分辨率越高，转换时间也就越长
                imagePath = BasicFileUtil.getMakeFilePath(fileDirectory, ajCode + "_sign_view_" + i + ".jpg");
                // imagePath = fileDirectory + "/"+i + ".jpg";
                ImageIO.write(image, "PNG", new File(imagePath));
                list.add(imagePath);
            }
            doc.close(); // 关闭文件,不然该pdf文件会一直被占用。
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        arg0.response.setHeader("Content-type", "text/html;charset=UTF-8");
        rootPath = getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        HashMap resultMap = new HashMap<>();
        JSONObject reqJson = CommonUtil.getPostParameters(arg1);
        System.out.println("reqJson:" + reqJson);
        String encodeData = "";
        String field01;
        String business_code;
        String pdf_type;
        if (reqJson == null) {
            encodeData = arg1.getParameter("encodeData");
        } else {
            Map reqMap = JSONObject.fromObject(reqJson);
            encodeData = (String) reqMap.get("encodeData");
        }
        System.out.println("encodeData:" + encodeData);
        Map decodeMap = CommonUtil.getRSAdecodeData(encodeData);
        System.out.println("decodeMap:" + decodeMap);
        field01 = (String) decodeMap.get("FIELD01");
        business_code = (String) decodeMap.get("BUSINESS_CODE");
        pdf_type = (String) decodeMap.get("PDF_TYPE");

        if (field01 != null && business_code != null && pdf_type != null) {
            String contractJnxx = dbTran.getFirstSQLFieldValue("select JNXX_NO from PDF_CUSTOM_JNXX where code = '" + pdf_type + "'");
            JSONObject object = new JSONObject();
            object.put("businessCode", business_code);
            object.put("field01", field01);
            object.put("JnxxNo", contractJnxx);
            JSONObject returnJson = CommonUtil.postJson(urlStr, object);
            String reqCode = String.valueOf(returnJson.get("code"));
            if ("0".equals(reqCode)) {
                resultMap.put("code", code);
                resultMap.put("message", "调用失败");
                System.out.println(resultMap);
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
            if ("-1".equals(reqCode)) {
                resultMap.put("code", code);
                resultMap.put("message", "未查询到内网文件");
                System.out.println(resultMap);
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
            if ("-2".equals(reqCode)) {
                resultMap.put("code", code);
                resultMap.put("message", "未查询到这笔档案");
                System.out.println(resultMap);
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
            if ("-3".equals(reqCode)) {
                resultMap.put("code", code);
                resultMap.put("message", "该目录没有查询到文件");
                System.out.println(resultMap);
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
            //生成文件全路径
            String fileName = System.currentTimeMillis() + ".pdf";
            String makeFilePath = BasicFileUtil.getMakeFilePath(tempPath, fileName);
            boolean base64ToFile = CommonUtil.base64ToFile((String) returnJson.get("Base"), makeFilePath);
            if (!base64ToFile) {
                resultMap.put("code", code);
                resultMap.put("message", "文件转换失败");
                System.out.println(resultMap);
                arg0.setAjaxReturnMap(resultMap);
                return false;
            }
            //下载地址
            List fileList = new ArrayList();
            List pdfImageList = wt.dzgjj.util.CommonUtil.pdfToImagePath(field01, makeFilePath, tempPath, pdf_type);
            String hostAddrTempStr = serverStr + "/temp/";
            for (int i = 0; i < pdfImageList.size(); i++) {
                String fileUrl = pdfImageList.get(i).toString().replace(tempPath, hostAddrTempStr).replace("\\", "/");
                fileUrl = fileUrl + "?time=" + System.currentTimeMillis();
                System.out.println("预览接口,fileUrl:" + fileUrl);
                fileList.add(fileUrl);
            }
            String url = this.serverStr + "/temp/" + fileName;
            resultMap.put("url", url);
            resultMap.put("fileUrl", fileList);
        } else {
            message = "传入字符存在空值：field01-->" + field01 + "  business_code---->" + business_code + "   pdf_type--->" + pdf_type;
        }
        resultMap.put("code", code);
        resultMap.put("message", message);
        System.out.println(resultMap);
        arg0.setAjaxReturnMap(resultMap);
        return false;
    }
}
