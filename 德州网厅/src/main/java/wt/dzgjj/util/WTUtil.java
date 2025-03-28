package wt.dzgjj.util;

import basic.BasicFileUtil;
import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;
import docftp.docServerConfig;
import httpvardefine.ApplicationDefine;
import net.coobird.thumbnailator.Thumbnails;
import net.sf.json.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.Logger;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;
import systemconfig.systemConfigMgr;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.Map;

public class WTUtil {
    private static final String clientId = "H2i0boLrfIej7MkGaG6VQG0F";
    private static final String clientSecret = "MyqM62iN2VdTfNe012CdXKV9Qnb0337N";
    private static final Logger logger = Logger.getLogger(WTUtil.class.getName());

    public static Map parseMapByEncodeData(String encodeData, HttpServletRequest request, String recField)
            throws UnsupportedEncodingException, NoSuchAlgorithmException, InvalidKeySpecException {
        Map parseMap = new HashMap();

        if (BasicStringUtil.isNullString(encodeData)) {
            try {
                String decode = URLDecoder.decode(request.getQueryString(), "UTF-8");
                parseMap = BasicStringUtil.getParseMapString(decode, "&");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        } else {
            String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");
            String decodeData = "";
            try {
                decodeData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
            } catch (RuntimeException e) {
                decodeData = RSAUtils.privateDecryptWX(encodeData, RSAUtils.getPrivateKey(privateKey));
                char[] ch = decodeData.toCharArray();
                StringBuffer newDecodeData = new StringBuffer();
                char[] newCH = new char[decodeData.length()];
                for (int i = 0; i < ch.length; i++) {
                    int iTmp = ch[i];
                    if (iTmp != 0) {
                        newDecodeData.append(ch[i]);
                    }
                }
                decodeData = new String(newDecodeData);
            }
            decodeData = decodeData.replace("%25", "%");

            if (decode(URLDecoder.decode(decodeData, "GBK"), parseMap, "GBK", "UTF-8", recField)) {
                System.out.println("GBK1解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "GBK"), parseMap, "GB2312", "GBK", recField)) {
                System.out.println("GBK2解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "UTF-8"), parseMap, "GB2312", "GBK", recField)) {
                System.out.println("UTF81解析成功");
            } else if (decode(URLDecoder.decode(decodeData, "UTF-8"), parseMap, "ISO8859-1", "GBK", recField)) {
                System.out.println("UTF82解析成功");
            } else {
                System.out.println("中文解析失败");
                decodeParam(URLDecoder.decode(decodeData, "UTF-8"), parseMap);
            }
        }
        return parseMap;
    }

    private static boolean decode(String decodeData, Map resultMap, String char1, String char2, String recField)
            throws UnsupportedEncodingException {
        boolean bRet = false;
        String str = new String(decodeData.getBytes(char1), char2);

        String[] strArr = str.split("&");
        BasicSplitStringUtil split = new BasicSplitStringUtil();
        Map parseMapString = new HashMap();
        for (int i = 1; i < strArr.length; i++) {
            if (split.splitString(strArr[i], "=")) {
                parseMapString.put(split.getSplit1().toUpperCase(), split.getSplit2());
            }
        }
        String ajName = (String) parseMapString.get(recField);
        if ((BasicStringUtil.isNotNullString(ajName)) && (isChinese(ajName))) {
            for (int i = 1; i < strArr.length; i++) {
                if (split.splitString(strArr[i], "=")) {
                    resultMap.put(split.getSplit1().toUpperCase(), split.getSplit2());
                }
            }
            bRet = true;
        }
        return bRet;
    }

    private static boolean isChinese(String str) {
        String regEx = "[一-龥]+";
        return str.matches(regEx);
    }

    private static boolean decodeParam(String decodeData, Map resultMap) throws UnsupportedEncodingException {
        boolean bRet = false;
        String str = new String(decodeData.getBytes("ISO8859-1"), "GBK");
        String[] strArr = str.split("&");
        BasicSplitStringUtil split = new BasicSplitStringUtil();
        for (int i = 1; i < strArr.length; i++) {
            if (split.splitString(strArr[i], "=")) {
                resultMap.put(split.getSplit1().toUpperCase(), split.getSplit2());
            }
        }
        resultMap.put("aj_name", "提取档案");
        resultMap.put("field07", "提取档案");
        bRet = true;
        return bRet;
    }

    public static String fileToBase64(File file) {
        System.out.println(file);
        Base64 encoder = new Base64();

        FileInputStream fin = null;
        BufferedInputStream bin = null;
        ByteArrayOutputStream baos = null;
        BufferedOutputStream bout = null;
        try {
            fin = new FileInputStream(file);
            bin = new BufferedInputStream(fin);
            baos = new ByteArrayOutputStream();
            bout = new BufferedOutputStream(baos);
            byte[] buffer = new byte[1024];
            int len = bin.read(buffer);
            while (len != -1) {
                bout.write(buffer, 0, len);
                len = bin.read(buffer);
            }

            bout.flush();
            byte[] bytes = baos.toByteArray();

            return encoder.encodeAsString(bytes);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                fin.close();
                bin.close();
                bout.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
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

    public static boolean GenerateImage(String imgStr, String imgFilePath, String rotate, String blankImgFilePath) {
        if (imgStr == null) {
            return false;
        }
        BASE64Decoder decoder = new BASE64Decoder();
        try {
            byte[] b = decoder.decodeBuffer(imgStr);
            for (int i = 0; i < b.length; i++) {
                if (b[i] < 0) {
                    int tmp46_44 = i;
                    byte[] tmp46_42 = b;
                    tmp46_42[tmp46_44] = ((byte) (tmp46_42[tmp46_44] + 256));
                }
            }

            OutputStream out = new FileOutputStream(imgFilePath);
            out.write(b);
            out.flush();
            out.close();
            if ("true".equals(rotate)) {
                Map imgMap = new HashMap();
                getImgInfo(new File(imgFilePath), imgMap);
                String rotateCount = "0";
                if (((Integer) imgMap.get("height")).intValue() > ((Integer) imgMap.get("width")).intValue()) {
                    System.out.println("图片高大于宽，需要旋转");
                    rotateCount = "-90";
                }
                InputStream is = new FileInputStream(imgFilePath);
                BufferedImage bi = ImageIO.read(is);
                BufferedImage bo1 = rotateImage(bi, Integer.valueOf(rotateCount).intValue(), blankImgFilePath);
                ImageIO.write(bo1, "png", new File(BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(imgFilePath), "rotate-blank.png")));
                BufferedImage bo2 = rotateImage(bi, Integer.valueOf(rotateCount).intValue(), "");
                ImageIO.write(bo2, "png", new File(BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(imgFilePath), "rotate.png")));
                is.close();
                return true;
            }

            return true;
        } catch (Exception e) {
        }
        return false;
    }

    public static BufferedImage rotateImage(BufferedImage bufferedImage, int angel, String blankImgFilePath)
            throws IOException {
        if (bufferedImage == null) {
            return null;
        }
        if (angel < 0) {
            angel += 360;
        }
        int imageWidth = bufferedImage.getWidth(null);
        int imageHeight = bufferedImage.getHeight(null);

        Rectangle rectangle = calculatorRotatedSize(new Rectangle(new Dimension(imageWidth, imageHeight)), angel);

        int type = bufferedImage.getColorModel().getTransparency();
        BufferedImage newImage = null;
        newImage = new BufferedImage(rectangle.width, rectangle.height, type);
        Graphics2D graphics = newImage.createGraphics();

        graphics.translate((rectangle.width - imageWidth) / 2, (rectangle.height - imageHeight) / 2);

        graphics.rotate(Math.toRadians(angel), imageWidth / 2, imageHeight / 2);
        if (BasicStringUtil.isNotNullString(blankImgFilePath)) {
            graphics.drawImage(ImageIO.read(new File(blankImgFilePath)), 0, 0, null);
        }

        graphics.drawImage(bufferedImage, null, null);
        return newImage;
    }

    public static byte[] compressPicForScale(byte[] imageBytes, long desFileSize, String imageId) {
        if ((imageBytes == null) || (imageBytes.length <= 0) || (imageBytes.length < desFileSize * 1024L)) {
            return imageBytes;
        }
        long srcSize = imageBytes.length;
        double accuracy = getAccuracy(srcSize / 1024L);
        try {
            while (imageBytes.length > desFileSize * 1024L) {
                ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream(imageBytes.length);
                Thumbnails.of(new InputStream[]{inputStream}).scale(accuracy).outputQuality(accuracy).toOutputStream(outputStream);
                imageBytes = outputStream.toByteArray();
            }
            System.out.println("【图片压缩】imageId={" + imageId + "} | 图片原大小={" + srcSize / 1024L + "}kb | 压缩后大小={" + imageBytes.length / 1024 + "}kb");
        } catch (Exception e) {
            logger.info("【图片压缩】msg=图片压缩失败!" + e);
        }
        return imageBytes;
    }

    private static double getAccuracy(long size) {
        double accuracy;
        if (size < 900L) {
            accuracy = 0.9D;
        } else {
            if (size < 2047L) {
                accuracy = 0.85D;
            } else {
                if (size < 3275L) {
                    accuracy = 0.82D;
                } else {
                    accuracy = 0.8D;

                }
            }
        }
        return accuracy;
    }

    private static void getImgInfo(File file, Map dataMap) {
        InputStream is = null;
        BufferedImage src = null;
        int width = -1;
        int height = -1;
        try {
            is = new FileInputStream(file);
            src = ImageIO.read(is);
            width = src.getWidth(null);
            height = src.getHeight(null);
            dataMap.put("width", Integer.valueOf(width));
            dataMap.put("height", Integer.valueOf(height));
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*public static boolean ocrBank(String ajCode, String imgStr, String ocrType, DBExecuteTranMgr dbTranMgr) {
        String url = "";
        String params = "";
        try {
            url = "https://aip.baidubce.com/rest/2.0/ocr/v1/bankcard";
            params = URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(imgStr, "UTF-8");

            String token = getAuth(clientId, clientSecret);
            String result = HttpUtil.post(url, token, params);

            JSONObject resultObj = JSONObject.fromObject(result);
            Map receiveMap = resultObj;
            System.out.println(resultObj);

            if (null == receiveMap.get("result")) {
                return false;
            }

            Map bankMap = (Map) receiveMap.get("result");
            String bankName = (String) bankMap.get("bank_name");
            String bankCardNumber = (String) bankMap.get("bank_card_number");
            bankMap.put("bank_card_number", bankCardNumber.replaceAll(" ", ""));
            if (("长沙银行".equals(bankName)) || ("长沙商行".equals(bankName))) {
                bankMap.put("curtype", "313006");
            } else if ("工商银行".equals(bankName)) {
                bankMap.put("curtype", "102000");
            } else if ("建设银行".equals(bankName)) {
                bankMap.put("curtype", "105000");
            } else if ("交通银行".equals(bankName)) {
                bankMap.put("curtype", "301000");
            } else if ("农业银行".equals(bankName)) {
                bankMap.put("curtype", "103000");
            } else {
                bankMap.put("curtype", "");
            }
            if (BasicStringUtil.isNullString((String) bankMap.get("curtype"), (String) bankMap.get("bank_card_number"), (String) bankMap.get("bank_name"))) {
                return false;
            }

            dbTranMgr.ExecuteUpdateOnlyoneSQL("DELETE WT_OCR_RESULT WHERE AJ_CODE = '" + ajCode + "' AND OCR_TYPE = '" + ocrType + "'");
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL("INSERT INTO WT_OCR_RESULT(ID,AJ_CODE,OCR_TYPE,RESULTS)VALUES(S_WT_OCR_RESULT.NEXTVAL,'" + ajCode + "','" + ocrType + "','" + bankMap.toString() + "')")) {
                System.out.println("插入结果表成功");
                return true;
            }

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }*/

    public static String getAuth(String ak, String sk) {
        String authHost = "https://aip.baidubce.com/oauth/2.0/token?";
        String getAccessTokenUrl = authHost + "grant_type=client_credentials" + "&client_id=" + ak + "&client_secret=" + sk;
        try {
            URL realUrl = new URL(getAccessTokenUrl);

            HttpURLConnection connection = (HttpURLConnection) realUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            Map map = connection.getHeaderFields();

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String result = "";
            String line;
            while ((line = in.readLine()) != null) {
                result = result + line;
            }

            JSONObject jsonObject = JSONObject.fromObject(result);
            return jsonObject.getString("access_token");
        } catch (Exception e) {
            System.err.printf("获取token失败！");
            e.printStackTrace(System.err);
        }
        return null;
    }

    public static void main(String[] args) {
        String recName = "李刚";
        String resultName = "李111冈";
        char[] chs = resultName.toCharArray();
        for (int i = 0; i < chs.length; i++) {
            char cell = chs[i];
            System.out.println(cell);
            System.out.println(recName.contains(String.valueOf(cell)));
        }
    }

    /*public static boolean ocrFinger(Map recMap, String ajCode, String imgStr, String ocrType, String recName) {
        String url = "";
        String params = "";
        try {
            url = "https://aip.baidubce.com/rest/2.0/ocr/v1/handwriting";
            params = URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(imgStr, "UTF-8") + "&probability=true";

            String token = getAuth(clientId, clientSecret);
            String result = HttpUtil.post(url, token, params);
            System.out.println(result);
            JSONObject resultObj = JSONObject.fromObject(result);
            Map receiveMap = resultObj;
            if (null == receiveMap.get("words_result")) {
                return false;
            }

            List resultList = (List) receiveMap.get("words_result");
            if (resultList.size() == 0) {
                recMap.put("words", "");
                recMap.put("average", "");
                recMap.put("min", "");
                return false;
            }

            Map wordsMap = (Map) resultList.get(0);
            String words = (String) wordsMap.get("words");
            Map probability = (Map) wordsMap.get("probability");
            System.out.println(probability);
            recMap.put("average", probability.get("average"));
            recMap.put("min", probability.get("min"));
            recMap.put("words", words);
            if (BasicStringUtil.isNotNullString(words)) {
                boolean recBln = false;
                char[] chs = words.toCharArray();
                for (int i = 0; i < chs.length; i++) {
                    recBln = false;
                    char cell = chs[i];
                    if (recName.contains(String.valueOf(cell))) {
                        recBln = true;
                        break;
                    }
                }
                if (recBln) {
                    return true;
                }

            }

        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }*/

    public static Rectangle calculatorRotatedSize(Rectangle src, int angel) {
        if (angel >= 90) {
            if (angel / 90 % 2 == 1) {
                int temp = src.height;
                src.height = src.width;
                src.width = temp;
            }
            angel %= 90;
        }
        double r = Math.sqrt(src.height * src.height + src.width * src.width) / 2.0D;
        double len = 2.0D * Math.sin(Math.toRadians(angel) / 2.0D) * r;
        double angel_alpha = (3.141592653589793D - Math.toRadians(angel)) / 2.0D;
        double angel_dalta_width = Math.atan(src.height / src.width);
        double angel_dalta_height = Math.atan(src.width / src.height);

        int len_dalta_width = (int) (len * Math.cos(3.141592653589793D - angel_alpha - angel_dalta_width));
        int len_dalta_height = (int) (len * Math.cos(3.141592653589793D - angel_alpha - angel_dalta_height));
        int des_width = src.width + len_dalta_width * 2;
        int des_height = src.height + len_dalta_height * 2;
        return new Rectangle(new Dimension(des_width, des_height));
    }

    public static String getRootPath() {
        String classpath = WTUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static void InitWTFunc(String strClassName, String strFunName, String strMsg, String strLogDir, String strFile) {
        String WTlogFlag = systemConfigMgr.getConfigString("wtLog");
        if ("true".equals(WTlogFlag)) {
            WriteErrorLogUtil.writeErrLog(strClassName, strFunName, strMsg, strLogDir, strFile);
        }
    }

    public static JSONObject postJson(String address, JSONObject json) {
        PrintWriter out = null;
        try {
            URL url = new URL(address);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setRequestMethod("POST");
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();

            OutputStreamWriter outWriter = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8);
            out = new PrintWriter(outWriter);
            out.print(json);

            out.flush();
            out.close();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));

            StringBuffer sb = new StringBuffer();
            String lines;
            while ((lines = reader.readLine()) != null) {
                lines = new String(lines.getBytes(), StandardCharsets.UTF_8);
                sb.append(lines);
            }
            JSONObject resultJson = JSONObject.fromObject(sb.toString());
            reader.close();
            connection.disconnect();
            return resultJson;
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 压缩图片
     *
     * @param rootTempPath 文件路径
     * @param fileType     文件类型
     * @return 压缩后文件地址
     */
    public static String compressPic(String rootTempPath, String fileType) {
        String newFileName = BasicFileUtil.getSingleFileName("." + fileType);
        String newFile = "";
        try {
            byte[] bytes = FileUtils.readFileToByteArray(new File(rootTempPath));
            newFile = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(rootTempPath), newFileName);
            System.out.println("新文件地址:" + newFile);
            bytes = WTUtil.compressPicForScale(bytes, 1024L, newFile);
            FileUtils.writeByteArrayToFile(new File(newFile), bytes);
        } catch (IOException e1) {
            System.out.println("文件压缩失败");
        }
        BasicFileUtil.deleteFile(rootTempPath);
        BasicFileUtil.renameFile(newFile, rootTempPath);
        return newFile;
    }

    /**
     * 将base64转为图片
     *
     * @param imgStr      图片的base64
     * @param imgFilePath 转换后图片地址
     * @return
     */
    public static boolean generateImage(String imgStr, String imgFilePath) {
        String imgFileTempPath = "";
        if (imgStr == null) {
            return false;
        }
        BASE64Decoder decoder = new BASE64Decoder();
        try {
            byte[] b = decoder.decodeBuffer(imgStr.replace("data:image/jpeg;base64,", ""));
            for (int i = 0; i < b.length; i++) {
                if (b[i] < 0) {
                    b[i] = ((byte) (b[i] + 256));
                }
            }
            OutputStream out = new FileOutputStream(imgFilePath);
            out.write(b);
            out.flush();
            out.close();
            return true;
        } catch (Exception e) {
        }
        return false;
    }

    public static String getDocTempPath(String ajCode, String fileName) {
        String docTempDir = BasicFileUtil.getMakeFilePath(docServerConfig.getConfigString("tempPath"), ajCode);
        if (!BasicFileUtil.isExistFolder(docTempDir)) {
            BasicFileUtil.makeDirectory(docTempDir);
        }
        return BasicFileUtil.getMakeFilePath(docTempDir, fileName);
    }

    public static String getRootTempPath(HttpServletRequest request, String ajCode, String fileName) {
        String rootTempDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
        if (!BasicFileUtil.isExistFolder(rootTempDir)) {
            BasicFileUtil.makeDirectory(rootTempDir);
        }
        String filePath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
        logger.info("文件路径：" + filePath);
        return filePath;
    }

    /**
     * 获取请求参数 如果小写取不到值，转为大写
     *
     * @param paramMap
     * @param field
     * @return
     */
    public static String getValueByUpperKey(Map paramMap, String field) {
        String str = "";
        if (paramMap.size() > 0 && BasicStringUtil.isNotNullString(field)) {
            if (BasicStringUtil.isNullString(str = (String) paramMap.get(field))) {
                str = (String) paramMap.get(field.toUpperCase());
            }
        }
        return str;
    }

    public static boolean deleteFile(String unZipPath) {
        boolean flag = false;
        File targetFile = new File(unZipPath);
        File[] files = targetFile.listFiles();
        if (targetFile.isDirectory()) {
            if (files.length == 0) {
                targetFile.delete();
                flag = true;
            } else {
                for (File file : files) {
                    if (file.isFile()) {
                        file.delete();
                    } else if (file.isDirectory()) {
                        deleteFile(file.getAbsolutePath());
                    }
                }
            }
        }
        return flag;
    }
}