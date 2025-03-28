package hdwt;

import UserMgr.LoginUtil;
import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.RSAUtils;
import util.createQRImg;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.logging.Logger;

/**
 * 网厅合同固化接口，备份签字人信息以及固化信息
 */
public class GetDZHTPDFFileAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(GetDZHTPDFFileAction.class.getName());
    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {

        boolean flag = false;

        logger.info("网厅合同固化接口开始");
        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("hdwt.GetDKSQBPDFFileAction");

        Map dateMap = new HashMap();
        Map resultMap = new HashMap();

        //获取访问请求链接
        String queryString = request.getQueryString();

        LoginUtil util = new LoginUtil();
        util.AutoLogin(request, "libo", true);

        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(queryString, "&");

        String encodeData = (String) parseMapString.get("encodeData");
        logger.info("加密的参数********** ：" + encodeData);
        if (BasicStringUtil.isNullString(encodeData)){
            encodeData = request.getParameter("encodeData");
        }

        String privateKey = systemConfigMgr.getConfigString("RSA.privateKey");
        String decodedData = null;
        String url = "";

        try {
            decodedData = RSAUtils.privateDecrypt(encodeData, RSAUtils.getPrivateKey(privateKey));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        }
        System.out.println("解密后，**************************************明文：");
        System.out.println(decodedData);

        String message = "";
        if (uploadSignFile(dbTranMgr, decodedData, dateMap, resultMap)) {
            try {
                url = "/hebca/caSignView.jsp?business_code=" + dateMap.get("BUSINESSCODE") + "&ajCode=" + dateMap.get("AJ_CODE") + "&jnxxNo=" + dateMap.get("JNXX_NO") + "&field01=" + dateMap.get("FIELD01");
                System.out.println("url:" + url);
                actionItem.response.sendRedirect(url);
                flag = true;
            } catch (IOException e) {
                e.printStackTrace();
            }

        } else {
            logger.info("合同固化失败");
        }

        if (flag) {
            resultMap.put("code", "1");
            resultMap.put("message", "固化成功！");
        }

        System.out.println("resultMap:" + resultMap);

        actionItem.setAjaxContentType("text/html;charset=utf-8");
        actionItem.setAjaxReturnMap(resultMap);
        return true;
    }

    public boolean uploadSignFile(DBExecuteTranMgr dbTranMgr, String decodedData, Map dateMap, Map resultMap) {

        boolean bRet = false;
        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(decodedData, "&");
        //将key 转为大写
        Map pdfdateMap = linkHelpUtil.toUpperKey(parseMapString);
        logger.info("--------pdfdateMap----------" + pdfdateMap);

        String businessCode = (String) parseMapString.get("businessCode");
        logger.info("业务代码为 ：" + businessCode);
        String field01 = (String) parseMapString.get("field01");
        logger.info("实例号为  ：" + field01);
        String pdfType = (String) parseMapString.get("pdf_type");
        logger.info("pdf类型为    ：" + pdfType);

        String ajCode = "";
        String ajType = "";
        String ajTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')";
        ajType = dbTranMgr.getFirstSQLFieldValue(ajTypeSql);
        logger.info("ajType                    :" + ajType);
        ajCode = dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE ='" + ajType + "'AND FIELD01='" + field01 + "'");
        logger.info("ajCode                    :" + ajCode);
        dateMap.put("FIELD01", field01);
        dateMap.put("AJ_CODE", ajCode);
        dateMap.put("BUSINESSCODE", businessCode);
        dateMap.put("AJ_TYPE", ajType);
        dateMap.put("VNAME", pdfType);

        String qrcodePath=makeqrcode(dateMap,pdfdateMap);
        dateMap.put("QRCODEPATH",qrcodePath);

        if (BasicStringUtil.isNotNullString(ajType)) {
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (backUpPdfdate(dbTranMgr, pdfdateMap, dateMap)) {
                    String PdfFile = makePdfFile(dateMap, "dzht");
                    if (BasicStringUtil.isNotNullString(PdfFile) && BasicFileUtil.isExistFile(PdfFile)) {
                        logger.info("合同固化成功");
                        if (appendFile(dbTranMgr, dateMap, resultMap, PdfFile, pdfdateMap)) {
                            logger.info("文件上传成功");
                            bRet = true;
                        } else {
                            bRet = false;
                            resultMap.put("code", "0");
                            resultMap.put("message", (String)resultMap.get("message"));
                            logger.info("归档失败！");
                        }
                    } else {
                        bRet = false;
                        resultMap.put("code", "0");
                        resultMap.put("message", "固化失败！");
                        logger.info("固化失败！");
                    }
                } else {
                    bRet = false;
                    System.out.println("备份固化数据失败");
                }
            } else {
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "该档案未创建");
                logger.info("该档案未创建");
            }
        } else {
            bRet = false;
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "该业务类型未配置");
            logger.info("该业务类型未配置");
        }

        return bRet;
    }

    private String makeqrcode(Map dateMap, Map pdfdateMap) {
        String pdfPath=BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", (String) pdfdateMap.get("FIELD01")+".jpg");

        try {
            String text = (String) pdfdateMap.get("FIELD03")+"-"+(String)pdfdateMap.get("FIELD04"); // 二维码内容
            int width = 200; // 二维码图片宽度
            int height = 200; // 二维码图片高度
            String format = "jpg";// 二维码的图片格式

            Hashtable<EncodeHintType, String> hints = new Hashtable<EncodeHintType, String>();
            hints.put(EncodeHintType.CHARACTER_SET, "utf-8"); // 内容所使用字符集编码

            BitMatrix bitMatrix = new MultiFormatWriter().encode(text,
                    BarcodeFormat.QR_CODE, width, height, hints);
            // 生成二维码
            File outputFile = new File(pdfPath);
            createQRImg.writeToFile(bitMatrix, format, outputFile);
        } catch (WriterException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (BasicFileUtil.isExistFile(pdfPath)){
            return pdfPath;
        }

        return null;
    }
  //
    private boolean backUpPdfdate(DBExecuteTranMgr dbTranMgr, Map pdfdateMap, Map dataMap) {

        boolean bRet = false;

        //数据插入表
        String instsql = "insert into DZHT (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,FIELD31,FIELD32,FIELD33,FIELD34,FIELD35,FIELD36,FIELD37,FIELD38,FIELD39,FIELD40,FIELD41,FIELD42,FIELD43,FIELD44,FIELD45,FIELD46,FIELD47) "
                + "values('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}',"
                + "'{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}',"
                + "'{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:FIELD31}',"
                + "'{:FIELD32}','{:FIELD33}','{:FIELD34}','{:FIELD35}','{:FIELD36}','{:FIELD37}','{:FIELD38}','{:FIELD39}','{:FIELD40}','{:FIELD41}','{:FIELD42}','{:FIELD43}','{:FIELD44}','{:FIELD45}','{:FIELD46}','{:FIELD47}')";

        String exitSql = "SELECT * FROM DZHT WHERE FIELD01='{:FIELD01}'";
        String updateSql = "UPDATE DZHT SET FIELD02='{:FIELD02}',FIELD03='{:FIELD03}',FIELD04='{:FIELD04}',FIELD05='{:FIELD05}',FIELD06='{:FIELD06}',FIELD07='{:FIELD07}',FIELD08='{:FIELD08}',FIELD09='{:FIELD09}',FIELD10='{:FIELD10}'," +
                "FIELD11='{:FIELD11}',FIELD12='{:FIELD12}',FIELD13='{:FIELD13}',FIELD14='{:FIELD14}',FIELD15='{:FIELD15}',FIELD16='{:FIELD16}',FIELD17='{:FIELD17}',FIELD18='{:FIELD18}',FIELD19='{:FIELD19}',FIELD20='{:FIELD20}',FIELD21='{:FIELD21}'," +
                "FIELD22='{:FIELD22}',FIELD23='{:FIELD23}',FIELD24='{:FIELD24}',FIELD25='{:FIELD25}',FIELD26='{:FIELD26}',FIELD27='{:FIELD27}',FIELD28='{:FIELD28}',FIELD29='{:FIELD29}',FIELD30='{:FIELD30}',FIELD31='{:FIELD31}',FIELD32='{:FIELD32}'," +
                "FIELD33='{:FIELD33}',FIELD34='{:FIELD34}',FIELD35='{:FIELD35}',FIELD36='{:FIELD36}',FIELD37='{:FIELD37}',FIELD38='{:FIELD38}',FIELD39='{:FIELD39}',FIELD40='{:FIELD40}',FIELD41='{:FIELD41}',FIELD42='{:FIELD42}',FIELD43='{:FIELD43}',FIELD44='{:FIELD44}',FIELD45='{:FIELD45}',FIELD46='{:FIELD46}' ,FIELD47='{:FIELD47}' " +
                "WHERE FIELD01='{:FIELD01}'";

        if (dbTranMgr.isExistsData(BasicParamString.getParseString(exitSql, pdfdateMap))) {
            System.out.println("存在该数据，更新这笔固化数据");
            bRet = dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, pdfdateMap));

        } else {
            if (dbTranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(instsql, pdfdateMap))) {
                bRet = true;
                logger.info("成功插入一条数据！");
            } else {
                logger.info("解析链接失败后，插入数据失败了，sql:" + BasicParamString.getParseString(instsql, pdfdateMap));

                return false;
            }
        }
        return bRet;
    }

    //上传文件
    private boolean appendFile(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap, String PdfFile, Map pdfdateMap) {
        boolean bRet = false;

        String ghJnxxSql = "SELECT ID,NAME,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND VNAME='" + (String) dataMap.get("VNAME") + "'";
        Map ghjnxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(ghJnxxSql, dataMap));
        if (ghjnxxMap.size() > 1) {

            dataMap.put("JNXX_NO", ghjnxxMap.get("ID"));
            dataMap.put("ITEM_ORDER", ghjnxxMap.get("ITEM_ORDER"));
            dataMap.put("JNXX_TITLE", ghjnxxMap.get("NAME"));
            dataMap.put("VNAME", ghjnxxMap.get("VNAME"));

            if (updateSignPerson(dbTran, dataMap, pdfdateMap)) {
                if (insertFile(dbTran, dataMap, resultMap, PdfFile)) {
                    bRet = true;
                } else {
                    bRet = false;
                }
            } else {
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("message", "个人固化信息不全！");
            }
        } else {
            bRet = false;
            resultMap.put("code", String.valueOf(0));
            resultMap.put("message", "固化目录未配置！");
            System.out.println("固化目录未配置！" + BasicParamString.getParseString(ghJnxxSql, dataMap));
        }

        return bRet;
    }

    /**
     *  备份签字人信息
     * @param dbTran
     * @param dataMap
     * @param pdfdateMap
     * @return
     */
    private boolean updateSignPerson(DBExecuteTranInterface dbTran, Map dataMap, Map pdfdateMap) {

        boolean bRet = false;

        String insertSQl1 = " INSERT INTO COMBINE_PERSON_INFO(AJ_CODE,ID_STATUS,SIGN_NAME,RELATION_NAME,JNXX_NO,ID_CARD) VALUES('{:AJ_CODE}','借款人','{:FIELD03}','{:FIELD03}',{:JNXX_NO},'{:FIELD04}')";
        String exitSql = "SELECT * FROM COMBINE_PERSON_INFO WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}";

        if (dbTran.isNotExistsData(BasicParamString.getParseString(exitSql, dataMap, pdfdateMap))) {

            logger.info("*****insertSQl :******"+BasicParamString.getParseString(insertSQl1, pdfdateMap,dataMap));
            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertSQl1, pdfdateMap,dataMap))) {
                bRet = true;
            } else {
                logger.info("****************签字人备份数据失败，请检查参数****************************");
            }
        } else {
            bRet = true;
        }
        return bRet;
    }

    private boolean insertFile(DBExecuteTranInterface dbTran, Map dataMap, Map resultMap, String makePdfFile) {
        boolean bRet = false;

        docClient client = DocumentUtil.getDocClient();

        String jnxxNum = (String) dataMap.get("JNXX_NO");
        if (client == null) {
            System.out.println("文档服务器连接失败");
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "文档服务连接失败！");
            return false;
        }
        String ajCode = (String) dataMap.get("AJ_CODE");

        String pdfName3 = "dzht-" + BasicDateUtil.getCurrentDateSeriesString() + ".pdf";
        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNum + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNum)) {
                bRet = true;
            } else {
                bRet = false;
                System.err.println("清空案卷失败！");
            }
        } else {
            bRet = true;
        }
        if (bRet) {
            if (client.openDocument(ajCode, jnxxNum, 1)) {
                if (BasicFileUtil.isExistFile(makePdfFile)) {
                    client.setFileDesc(pdfName3);
                    if (client.appendFile(makePdfFile)) {
                        bRet = true;
                        System.out.println("文件上传成功！");
                    } else {
                        System.err.println("文件上传失败！" + client.getMessage());
                        bRet = false;
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("msg", "文件上传失败！");
                    }
                } else {
                    bRet = false;
                    System.err.println("文件不存在！" + makePdfFile);
                    resultMap.put("code", String.valueOf(0));
                    resultMap.put("msg", "文件不存在！");
                }
                client.closeDocument();
            } else {
                System.err.println("打开文档失败！" + client.getMessage());
                bRet = false;
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "打开文档失败！");
            }
            client.disConnectServer();
        } else {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "签字文件上传失败！");
        }
        return bRet;
    }


    //固化pdf
    private String makePdfFile(Map dateMap, String Vname) {
        System.out.println(dateMap);
        logger.info("dateMap ********    +    " + dateMap);
        logger.info("Vname   ************     :" + Vname);

        String filenName = BasicStringUtil.getRandomTimeString(4) + ".pdf";

        String filePath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", filenName);
        logger.info("----------------------+" + filePath);

        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(Vname);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, dateMap);

        if (bRet) {
            System.out.println("bRet:" + bRet);

            return filePath;
        }

        return "";
    }
}
