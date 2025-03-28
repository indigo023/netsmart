//package wt.dzgjj.spmq;
//
//import basic.BasicFileUtil;
//import basic.BasicStringUtil;
//import com.alibaba.druid.support.json.JSONUtils;
//import com.tzwy.util.FileUtils;
//import com.tzwy.util.HttpClientUtilSsl;
//import database.DBExecuteTranMgr;
//import httpvardefine.RequestDefine;
//import net.sf.json.JSONObject;
//import org.apache.log4j.Logger;
//import rsmemory.RSMemoryMgr;
//import rsmemory.json.miniui.AjaxJsonActionItem;
//import rsmemory.json.miniui.AjaxJsonInterface;
//import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
//import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
//import systemconfig.systemConfigMgr;
//import util.CommonUtil;
//import wt.dzgjj.util.ImageUtil;
//
//import javax.imageio.ImageIO;
//import javax.servlet.http.HttpServletRequest;
//import java.awt.*;
//import java.awt.image.BufferedImage;
//import java.io.*;
//import java.nio.charset.StandardCharsets;
//import java.util.*;
//import java.util.List;
//
//public class SPMQUploadSignFileAction implements AjaxJsonInterface {
//
//    public static String url1 = systemConfigMgr.getConfigString("sign.url");
//    public static String caSignUrl = systemConfigMgr.getConfigString("ca.signUrl");
//    private static final Logger logger = Logger.getLogger(SPMQUploadSignFileAction.class.getName());
//    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
//    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
//    private String rootPath = "";
//    private String tempPath = "";
//    private String workPath = "";
//    private String code = "0";
//    private String message = "操作失败";
//
//    public static void saveText(String s, String path) throws IOException {
//        File textFile = new File(path);
//        if (!textFile.exists()) {
//            textFile.createNewFile();
//        }
//
//        try {
//            OutputStream outPutStream = new FileOutputStream(textFile);
//            StringBuilder stringBuilder = new StringBuilder();
//            stringBuilder.append(s).append("\n");
//            String context = stringBuilder.toString();
//            byte[] bytes = context.getBytes(StandardCharsets.UTF_8);
//            outPutStream.write(bytes);
//            outPutStream.close();
//        } catch (Exception var7) {
//            var7.printStackTrace();
//        }
//
//    }
//
//    private static Rectangle calculatorRotatedSize(Rectangle src, int angel) {
//        if (angel >= 90) {
//            if (angel / 90 % 2 == 1) {
//                int temp = src.height;
//                src.height = src.width;
//                src.width = temp;
//            }
//
//            angel %= 90;
//        }
//
//        double r = Math.sqrt(src.height * src.height + src.width * src.width) / 2.0D;
//        double len = 2.0D * Math.sin(Math.toRadians(angel) / 2.0D) * r;
//        double angel_alpha = (3.141592653589793D - Math.toRadians(angel)) / 2.0D;
//        double angel_dalta_width = Math.atan((double) src.height / (double) src.width);
//        double angel_dalta_height = Math.atan((double) src.width / (double) src.height);
//        int len_dalta_width = (int) (len * Math.cos(3.141592653589793D - angel_alpha - angel_dalta_width));
//        int len_dalta_height = (int) (len * Math.cos(3.141592653589793D - angel_alpha - angel_dalta_height));
//        int des_width = src.width + len_dalta_width * 2;
//        int des_height = src.height + len_dalta_height * 2;
//        return new Rectangle(new Dimension(des_width, des_height));
//    }
//
//    public static BufferedImage rotateImage(BufferedImage bufferedImage, int angel) {
//        if (bufferedImage == null) {
//            return null;
//        } else {
//            if (angel < 0) {
//                angel += 360;
//            }
//
//            int imageWidth = bufferedImage.getWidth(null);
//            int imageHeight = bufferedImage.getHeight(null);
//            Rectangle rectangle = calculatorRotatedSize(new Rectangle(new Dimension(imageWidth, imageHeight)), angel);
//            int type = bufferedImage.getColorModel().getTransparency();
//            BufferedImage newImage = null;
//            newImage = new BufferedImage(rectangle.width, rectangle.height, type);
//            Graphics2D graphics = newImage.createGraphics();
//            graphics.translate((rectangle.width - imageWidth) / 2, (rectangle.height - imageHeight) / 2);
//            graphics.rotate(Math.toRadians(angel), imageWidth / 2, imageHeight / 2);
//            graphics.drawImage(bufferedImage, null, null);
//            return newImage;
//        }
//    }
//
//    @Override
//    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
//        logger.info("进入---SPMQUploadSignFileAction");
//
//        // TODO Auto-generated method stub
//        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
//        rootPath = this.getClass().getResource("").getPath();
//        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
//        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
//        Map resultMap = new HashMap();
//        try {
//            String encodeData = arg1.getParameter("encodeData");
//            String filebase = arg1.getParameter("file_base");
//            String rotatebln = arg1.getParameter("rotatebln");
//            logger.info("encodeData:" + encodeData);
//            if (BasicStringUtil.isNullString(encodeData)) {
//                JSONObject reqJson = CommonUtil.getPostParameters(arg1);
//                Map reqMap = CommonUtil.getMapByJson(reqJson, true);
//                encodeData = (String) reqMap.get("ENCODEDATA");
//                filebase = (String) reqMap.get("FILE_BASE");
//            }
////			logger.info(filebase);
////			logger.info(systemConfigMgr.getConfigString("RSA.js.privateKey"));
////			WriteErrorLogUtil.writeErrLog("SPMQGetSignFileAction", "ajaxExecute", filebase, "SPMQParamLog",
////					"SPMQParamLogBase.txt");
//            Map reqMap = CommonUtil.getRSAdecodeData(encodeData, systemConfigMgr.getConfigString("RSA.js.privateKey"));
//            String field01 = (String) reqMap.get("FIELD01");
//            String businessCode = (String) reqMap.get("BUSINESS_CODE");
//            //String pdfType = (String) reqMap.get("FILE_TYPE");
//            String relationName = (String) reqMap.get("RELATION_NAME");
//            if (BasicStringUtil.isNotNullString(field01, businessCode, relationName)) {
//                Map dataMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "'");
//                String uuid = (String) dataMap.get("UUID");
//
//                String[] strings = new String[]{"GJJDKSQB", "MQBL", "DKHT_001"};
//                List pdfResultList = new ArrayList();
//
//                for (String pdfType : strings) {
//                    Map mlMap = new HashMap();
//                    List fileList = new ArrayList();
//                    if (BasicStringUtil.isNotNullString(uuid)) {
//                        reqMap.put("UUID", uuid);
//                        reqMap.put("AJ_CODE", dataMap.get("AJ_CODE"));
//                        reqMap.put("QM_AJ_CODE", dataMap.get("QM_AJ_CODE"));
//                        reqMap.put("PDF_TYPE", pdfType);
//                        reqMap.put("WORK_PATH", this.workPath);
//                        reqMap.put("RELATION_NAME", relationName);
//                        reqMap.put("OUT_PDF_NAME", uuid + ".pdf");
//                        workPath = BasicFileUtil.getMakeFilePath(tempPath, (String) reqMap.get("QM_AJ_CODE"));
//                        if (!BasicFileUtil.isExistFolder(workPath)) {
//                            BasicFileUtil.makeDirectory(workPath);
//                        }
//                        reqMap.put("WORK_PATH", workPath);
//                        logger.info("reqMap---" + reqMap);
//                        String outFileName = BasicFileUtil.getSingleFileName(".jpg");
//                        String outFilePath = BasicFileUtil.getMakeFilePath(workPath, outFileName);
//                        //1、把签名图片的base64落地成文件
//                        if (CommonUtil.base64ToFile(filebase, outFilePath)) {
//                            logger.info("签字图片是否旋转---" + rotatebln);
//                            if ("true".equals(rotatebln)) {
//                                outFilePath = rotateImage(outFilePath);
//                            }
//                            if (BasicFileUtil.isExistFile(outFilePath)) {
//                                String downloadPdfFilePath = downloadLastSignFile(reqMap);
//                                if (BasicFileUtil.isExistFile(downloadPdfFilePath)) {
//                                    reqMap.put("PDF_TEMPLATE_PATH", downloadPdfFilePath);
//                                    reqMap.put("IMAGE" + relationName, outFilePath);
//                                    Map appendQMConfigMap = dbTran.getSelectSQLFieldMap(
//                                            "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + reqMap.get("PDF_TYPE") + "-SIGN' AND RELATION_NAME = '" + relationName + "'");
//                                    logger.info("appendQMConfigMap:" + appendQMConfigMap);
//                                    mlMap.put("mlmc", appendQMConfigMap.get("JNXX_TITLE"));
//
//
//                                    //4、与签名图片合成一个新的文件
////
//                                    if (makPdf(reqMap)) {
//                                        String caPdfFilePath = (String) reqMap.get("outFile");
//
//                                        if (BasicStringUtil.isNotNullString(caPdfFilePath)) {
//                                            reqMap.put("PDF_FILENAME", BasicFileUtil.getFileName(caPdfFilePath));
//                                            String appendQMJnxxNo = (String) appendQMConfigMap.get("JNXX_NO");
//                                            String appendQMJnxxTitle = (String) appendQMConfigMap.get("JNXX_TITLE");
//                                            logger.info("SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + reqMap.get("PDF_TYPE") + "'");
//                                            Map appendConfigMap = dbTran.getSelectSQLFieldMap(
//                                                    "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + reqMap.get("PDF_TYPE") + "'");
//                                            String appendJnxxNo = (String) appendConfigMap.get("JNXX_NO");
//                                            String appendJnxxTitle = (String) appendConfigMap.get("JNXX_TITLE");
//                                            //5、归档合成好的合同文件
//                                            if (CommonUtil.appendFile((String) reqMap.get("QM_AJ_CODE"), appendQMJnxxNo, appendQMJnxxTitle, (String) reqMap.get("PDF_FILENAME"), workPath)
//                                                    //&& CommonUtil.appendFile((String) reqMap.get("QM_AJ_CODE"), appendJnxxNo, appendJnxxTitle, (String) reqMap.get("PDF_FILENAME"), workPath)
//                                                    && CommonUtil.appendFile((String) reqMap.get("AJ_CODE"), appendJnxxNo, appendJnxxTitle, (String) reqMap.get("PDF_FILENAME"), workPath)) {
//                                                logger.info("归档签字合同文件成功");
//                                                //6、修改签名表状态
//                                                if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE SIGN_PERSON_INFO SET SIGN_FLAG = '1' WHERE UUID = '" + uuid + "' AND RELATION_NAME = '" + relationName + "'")) {
//                                                    //7、返回新的文件
//                                                    //List pdfImageList = CommonUtil.pdfToImagePath((String) reqMap.get("QM_AJ_CODE"), BasicFileUtil.getMakeFilePath(workPath, (String) reqMap.get("PDF_FILENAME")), tempPath, (String) appendQMConfigMap.get("CA_INDEX"));
////                                                    List pdfImageList = CommonUtil.pdfToImagePath((String) reqMap.get("QM_AJ_CODE"), BasicFileUtil.getMakeFilePath(workPath, (String) reqMap.get("PDF_FILENAME")), tempPath, (String) appendQMConfigMap.get("SIGN_PAGENUM"), pdfType);
//                                                    List pdfImageList = CommonUtil.pdfToImagePath((String) reqMap.get("QM_AJ_CODE"), BasicFileUtil.getMakeFilePath(workPath, (String) reqMap.get("PDF_FILENAME")), tempPath, pdfType);
//                                                    String hostAddrTempStr = hostAddr + "/temp/";
//                                                    for (int i = 0; i < pdfImageList.size(); i++) {
//                                                        String fileUrl = pdfImageList.get(i).toString().replace(tempPath, hostAddrTempStr).replace("\\", "/");
//                                                        fileUrl = fileUrl + "?time=" + System.currentTimeMillis();
//                                                        logger.info("fileUrl:" + fileUrl);
//                                                        fileList.add(fileUrl);
//                                                    }
//                                                    if (fileList.size() > 0) {
//                                                        mlMap.put("fileUrl", fileList);
//                                                        pdfResultList.add(mlMap);
//                                                        code = "1";
//                                                        message = "下载成功";
//                                                    } else {
//                                                        message = "1008-该档案合同文件格式转换失败";
//                                                        logger.error(message);
//
//                                                    }
//                                                } else {
//                                                    message = "1007-修改签名表状态失败";
//                                                    logger.error(message);
//
//                                                }
//                                            } else {
//                                                message = "1006-归档合同文件失败";
//                                                logger.error(message);
//
//                                            }
//                                        } else {
//                                            message = "1005-固化文件失败";
//                                            logger.error(message);
//
//                                        }
//                                    } else {
//                                        message = "1009-生成新签字PDF文件失败";
//                                        logger.error(message);
//
//                                    }
//                                } else {
//                                    message = "1004-下载签名文件失败";
//                                    logger.error(message);
//
//                                }
//                            } else {
//                                message = "1003-文件旋转失败";
//                                logger.error(message);
//
//                            }
//                        } else {
//                            message = "1002-文件落地失败";
//                            logger.error(message);
//
//                        }
//                    } else {
//                        message = "1001-该档案不存在";
//                        logger.error(message);
//
//                    }
//                }
//                resultMap.put("file_base", pdfResultList);
//                logger.info("返回文件列表信息为：" + pdfResultList);
//            } else {
//                logger.error(message);
//                message = "1000-参数不全";
//            }
//        } catch (Exception e) {
//            logger.error("程序未知异常，异常信息为：", e);
//            message = "9999-程序未知异常";
//        }
//        resultMap.put("code", code);
//        resultMap.put("message", message);
//
//        arg0.setAjaxReturnMap(resultMap);
//
//        return false;
//    }
//
//    private boolean makPdf(Map reqMap) throws IOException {
//        boolean bRet = false;
//        String id = reqMap.get("PDF_TYPE") + "-SIGN";
//        String pdfFileName = (String) reqMap.get("OUT_PDF_NAME");
//        logger.info("reqJson:" + reqMap);
//        PdfTemplateField tmpField = null;
//        tmpField = PdfTemplateUtil.getTemplateField(id);
//        if (tmpField == null) {
//            tmpField = PdfTemplateUtil.getTemplateFieldByCode(id);
//        }
//
//        this.workPath = BasicFileUtil.getMakeFilePath(this.tempPath, (String) reqMap.get("QM_AJ_CODE"));
//        if (!BasicFileUtil.isExistFolder(this.workPath)) {
//            BasicFileUtil.makeDirectory(this.workPath);
//        }
//
//        logger.info("PDF_TEMPLATE_PATH:" + reqMap.get("PDF_TEMPLATE_PATH"));
//        logger.info("tmpField:" + tmpField);
//        tmpField.pdfTemplateFile = (String) reqMap.get("PDF_TEMPLATE_PATH");
//        if (tmpField != null) {
//            String oldPdfFilepath = BasicFileUtil.getMakeFilePath(this.workPath, pdfFileName);
//            File outFile = new File(oldPdfFilepath);
//            logger.info("outFile:" + outFile);
//            if (tmpField.writePdfTemplateFile(outFile, reqMap)) {
//                logger.info("创建pdf成功");
//                reqMap.put("PDF_FILENAME", pdfFileName);
//                reqMap.put("outFile", outFile.toString());
//                logger.info("---签字传参reqMap---");
//                logger.info(reqMap);
//                boolean b = this.caSign(reqMap);
//                if (b) {
//                    logger.info("签字成功");
//                } else {
//                    logger.info("签字失败");
//                }
//                if (b) {
//                    String upSql = "UPDATE SIGN_PERSON_INFO SET SIGN_FLAG = '-1' WHERE UUID = '" + reqMap.get("UUID") + "' AND RELATION_NAME = '" + reqMap.get("RELATION_NAME") + "'";
//                    this.dbTran.ExecuteUpdateOnlyoneSQL(upSql);
//                    bRet = true;
//                }
//            } else {
//                String message = tmpField.getMessage();
//                logger.info(message);
//            }
//        }
//
//        return bRet;
//    }
//
//    private boolean caSign(Map<String, String> reqMap) throws IOException {
//        String pdfType = reqMap.get("PDF_TYPE") + "-SIGN";
//        String uuid = reqMap.get("UUID");
//        String relationName = reqMap.get("RELATION_NAME");
//        String firstSQLFieldValue = this.dbTran.getFirstSQLFieldValue("select ca_flag from pdf_custom_jnxx where code = '" + pdfType + "' and RELATION_NAME = '" + relationName + "'");
//        if ("1".equals(firstSQLFieldValue)) {
//            String imagePath = reqMap.get("IMAGE" + relationName);
//
//            String picHeight;
//            try {
//                BufferedImage bufferedImage = ImageIO.read(new File(imagePath));
//                int height = bufferedImage.getHeight();
//                int width = bufferedImage.getWidth();
//                logger.info("getWidth: " + height);
//                logger.info("width: " + width);
//                BufferedImage image = rotateImage(bufferedImage, 270);
//                picHeight = imagePath.substring(imagePath.lastIndexOf(".") + 1);
//                logger.info("sdfsdfs");
//                ImageIO.write(image, picHeight, new File(imagePath));
//            } catch (IOException var26) {
//                throw new RuntimeException(var26);
//            }
//
//            Map<String, String> selectSQLFieldMap = this.dbTran.getSelectSQLFieldMap("select * from pdf_custom_jnxx where code = '" + pdfType + "' and relation_Name = '" + relationName + "'");
//            String signNameField = selectSQLFieldMap.get("SIGN_NAME_FIELD");
//            String signIdCardField = selectSQLFieldMap.get("ID_CARD_FIELD");
//            String picWidth = selectSQLFieldMap.get("SIGN_PICWIDTH");
//            picHeight = selectSQLFieldMap.get("SIGN_PICHEIGHT");
//            Map<String, String> fieldMap = this.dbTran.getSelectSQLFieldMap("select * from trans_pdf_data where UUID = '" + uuid + "'");
//            String personName = fieldMap.get(signNameField);
//            String personIdCard = fieldMap.get(signIdCardField);
//            String pdfFileName = reqMap.get("outFile");
//            String signType = selectSQLFieldMap.get("SIGN_TYPE");
//            logger.info("caType:" + signType);
//            LinkedHashMap<String, Object> content = new LinkedHashMap();
//            content.put("fileData", Base64.toBase64String(FileUtils.readFileTobytes(pdfFileName)));
//            List<JSONObject> signList = new ArrayList();
//            JSONObject map = new JSONObject();
//            map.put("userName", personName);
//            map.put("idCard", personIdCard);
//            map.put("phoneNumber", "1234567890");
//            map.put("pin", "123456");
//            map.put("picData", Base64.toBase64String(FileUtils.readFileTobytes(imagePath)));
//            map.put("picWidth", picWidth);
//            map.put("picHeight", picHeight);
//            if ("batchPosition".equals(signType)) {
//                Integer pageNum = Integer.valueOf(selectSQLFieldMap.get("SIGN_PAGENUM"));
//                logger.info("pageNum:" + pageNum);
//                map.put("pageNum", Integer.valueOf(selectSQLFieldMap.get("SIGN_PAGENUM")));
//                map.put("zx", Integer.valueOf(selectSQLFieldMap.get("SIGN_X")));
//                map.put("zy", Integer.valueOf(selectSQLFieldMap.get("SIGN_Y")));
//            }
//
//            if ("batchKeyword".equals(signType)) {
//                map.put("keyWordModel", selectSQLFieldMap.get("SIGN_KEYWORDMODEL"));
//                map.put("keyWord", selectSQLFieldMap.get("SIGN_KEYWORD"));
//            }
//
//            signList.add(map);
//            content.put("signList", signList);
//            String params = JSONUtils.toJSONString(content);
//            saveText(params, "C:\\Users\\Administrator\\Desktop\\12\\aa.txt");
//            String res = HttpClientUtilSsl.doPostOfJson(caSignUrl + signType, params);
//            Map<String, Object> re = (Map) JSONUtils.parse(res);
//            if (re.get("obj") != null) {
//                try {
//                    Map conMap = (Map) re.get("obj");
//                    String base64 = (String) conMap.get("signedData");
//                    base64 = base64.replace("&#43;", "+");
//                    byte[] fileData = Base64.decode(base64);
//                    FileUtils.write(fileData, pdfFileName);
//                    logger.info("签字成功");
//                    return true;
//                } catch (Exception var27) {
//                    logger.info("签字失败！！！！");
//                }
//            } else {
//                logger.info("res!!!" + re.get("msg"));
//            }
//
//            return false;
//        } else {
//            return true;
//        }
//    }
//
//    private String rotateImage(String imgFilePath) {
//        String outFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(imgFilePath), "rotate.png");
//        InputStream is;
//        BufferedImage bi;
//        BufferedImage bo2;
//        try {
//            is = new FileInputStream(imgFilePath);
//            bi = ImageIO.read(is);
//            bo2 = ImageUtil.rotateImage(bi, -90, "");
//            ImageIO.write(bo2, "png", new File(outFilePath));
//            is.close();
//        } catch (IOException e) {
//            // TODO Auto-generated catch block
//            e.printStackTrace();
//        }
//        return outFilePath;
//    }
//
//    private String downloadLastSignFile(Map decodeMap) {
//        String uuid = (String) decodeMap.get("UUID");
//        String pdfType = (String) decodeMap.get("PDF_TYPE");
//        String relationName = (String) decodeMap.get("RELATION_NAME");
//        String nowFlowSql = "SELECT ITEM_ORDER FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType
//                + "-SIGN' AND RELATION_NAME = '" + relationName + "'";
//        logger.info("nowFlowSql:" + nowFlowSql);
//        String itemOrder = dbTran.getFirstSQLFieldValue(nowFlowSql);
//        String lastItemOrder = "";
//        if (BasicStringUtil.isNotNullString(itemOrder)) {
//            lastItemOrder = String.valueOf(Integer.valueOf(itemOrder) - 1);
//        }
//        String downloadConfigSql = "";
//        if ("0".equals(lastItemOrder)) {
//            String lastRelationNameSql = "SELECT RELATION_NAME FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType
//                    + "' AND ITEM_ORDER = '" + lastItemOrder + "'";
//            logger.info("lastRelationNameSql:" + lastRelationNameSql);
//            String lastRelationName = dbTran.getFirstSQLFieldValue(lastRelationNameSql);
//            downloadConfigSql = "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType
//                    + "' AND RELATION_NAME = '" + lastRelationName + "'";
//        } else {
//            String lastRelationNameSql = "SELECT RELATION_NAME FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType
//                    + "-SIGN' AND ITEM_ORDER = '" + lastItemOrder + "'";
//            logger.info("lastRelationNameSql:" + lastRelationNameSql);
//            String lastRelationName = dbTran.getFirstSQLFieldValue(lastRelationNameSql);
//            downloadConfigSql = "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType
//                    + "-SIGN' AND RELATION_NAME = '" + lastRelationName + "'";
//        }
//        Map downloadConfigMap = dbTran.getSelectSQLFieldMap(downloadConfigSql);
//        String downloadJnxxNo = (String) downloadConfigMap.get("JNXX_NO");
//        Map downloadMap = new HashMap();
//        downloadMap.put("JNXX_NO", downloadJnxxNo);
//        downloadMap.put("AJ_CODE", decodeMap.get("QM_AJ_CODE"));
//        downloadMap.put("WORK_PATH", workPath);
//        logger.info("downloadMap:" + downloadMap);
//        return CommonUtil.downloadFileOnly(downloadMap);
//    }
//
//    private boolean makepdf(Map decodeMap) {
//        boolean bRet = false;
//        String id = decodeMap.get("PDF_TYPE") + "-SIGN";
//        String pdfFileName = decodeMap.get("UUID") + ".pdf";
//        PdfTemplateField tmpField = null;
//        tmpField = PdfTemplateUtil.getTemplateField(id);
//        if (tmpField == null) {
//            tmpField = PdfTemplateUtil.getTemplateFieldByCode(id);
//        }
//        if (BasicStringUtil.isNotNullString((String) decodeMap.get("PDF_TEMPLATE_PATH"))) {
//            tmpField.pdfTemplateFile = (String) decodeMap.get("PDF_TEMPLATE_PATH");
//        }
////		logger.info(decodeMap);
//        if (tmpField != null) {
//            String oldPdfFilepath = BasicFileUtil.getMakeFilePath(workPath, pdfFileName);
//            File outFile = new File(oldPdfFilepath);
//            logger.info("outFile:" + outFile);
//            if (tmpField.writePdfTemplateFile(outFile, decodeMap)) {
//                logger.info("创建pdf成功");
//                decodeMap.put("PDF_FILENAME", pdfFileName);
//                bRet = true;
//            }
//        }
//        return bRet;
//    }
//}
