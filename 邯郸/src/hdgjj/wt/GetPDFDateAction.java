package hdgjj.wt;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import hdgjj.action.ReceiptLoanSignAction;
import net.sf.json.JSONObject;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import util.CATools;
import util.DocumentUtil;
import util.linkHelpUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Logger;

public class GetPDFDateAction implements AjaxJsonInterface {
    private static Logger logger = Logger.getLogger("hdwt.GetPDFDateAction");

    private DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetPDFDateAction.class.getName());
    private String code = "0";
    private String message = "固化文件失败";
    private String SignFlag = "1";
    private String CAFlag = "1";
    private String pdftype = "wtblxy";

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {

        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        Map resultMap = new HashMap();
        Map dataMap = new HashMap();
        JSONObject reqJson = null;
        String url = "";
        try {
            reqJson = linkHelpUtil.getParameters(request);
        } catch (UnsupportedEncodingException var28) {
            var28.printStackTrace();
        } catch (IOException var29) {
            var29.printStackTrace();
        }

        String encodeData = "";
        if (reqJson != null) {
            encodeData = (String) reqJson.get("encodeData");
        } else {
            encodeData = request.getParameter("encodeData");
        }

        System.out.println("获取到数据：" + encodeData);
        Map decodeMap = null;

        try {
            decodeMap = linkHelpUtil.parseMapByEncodeData(encodeData, request);
        } catch (UnsupportedEncodingException var25) {
            this.message = "不支持的编码格式";
            logger.info(this.message);
            resultMap.put("code", "0");
            resultMap.put("message", this.message);
            return false;
        } catch (NoSuchAlgorithmException var26) {
            this.message = "解密出错";
            logger.info(this.message);
            resultMap.put("code", "0");
            resultMap.put("message", this.message);
            return false;
        } catch (InvalidKeySpecException var27) {
            this.message = "未知的解码key";
            logger.info(this.message);
            resultMap.put("code", "0");
            resultMap.put("message", this.message);
        }

        System.out.println("解密后数据：" + decodeMap);
        System.out.println("解密后数据：" + decodeMap);

        if (decodeMap != null) {
            if (barePdfDate(decodeMap, dataMap)) {
                if (uploadFile(decodeMap, dataMap, resultMap)) {
                    if (SignFlag.equals(dataMap.get("SIGN_FLAG"))) {
                        url = "/hebca/Hebeca.jsp?business_code=" + dataMap.get("BUSINESS_CODE") + "&ajCode=" + dataMap.get("AJ_CODE") + "&jnxxNo=" + dataMap.get("JNXX_NO") + "&field01=" + dataMap.get("FIELD01");
                    } else {
                        String serverAddr = "http://" + request.getLocalAddr() + ":" + request.getLocalPort();//获取本机地址+端口
                        url = serverAddr + "/" + (String) dataMap.get("FILEPATH");
                    }

                    System.out.println("url:" + url);
                } else {
                    System.out.println("固化文件上传失败");
                }
            } else {
                this.message = "备份固化数据失败";
                resultMap.put("code", "0");
                resultMap.put("message", this.message);
            }

        }

        if (BasicStringUtil.isNotNullString(url)) {
            try {
                actionItem.response.sendRedirect(url);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        actionItem.response.setCharacterEncoding("UTF-8");
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    //备份固化数据
    private boolean barePdfDate(Map decodeMap, Map dataMap) {

        logger.info("流水号为  ：" + decodeMap.get("field01"));
        logger.info("业务代码为  ：" + decodeMap.get("business_code"));
        logger.info("文件类型为  ：" + decodeMap.get("pdf_type"));

        dataMap.put("BUSINESS_CODE", decodeMap.get("business_code"));
        dataMap.put("PDF_TYPE", decodeMap.get("pdf_type"));

        if (pdftype.equals(decodeMap.get("pdf_type"))) {

            logger.info("该类型固化文件数据无需备份");
            return true;
        } else {
            String tableName = "WZ_PDF_" + ((String) decodeMap.get("PDF_TYPE")).toUpperCase();

            String existSql = "SELECT ID FROM " + tableName + "  WHERE FIELD01 = '{:FIELD01}'";
            logger.info("是否存在数据sql:" + BasicParamString.getParseString(existSql, decodeMap));
            String seqId;
            //有数据作废打标记
            if (this.dbTran.isExistsData(BasicParamString.getParseString(existSql, decodeMap))) {
                seqId = "UPDATE " + tableName + " SET FIELD01 = '" + decodeMap.get("FIELD01") + "_bak' WHERE FIELD01 = '" + decodeMap.get("FIELD01") + "'";
                logger.info("upSql:" + seqId);
                this.dbTran.ExecuteUpdateOnlyoneSQL(seqId);
            }
            DbFieldSqlUtil dbField = new DbFieldSqlUtil(tableName);
            Iterator iter = decodeMap.keySet().iterator();
            while (iter.hasNext()) {
                String key = (String) iter.next();
                if (key.startsWith("FIELD")) {
                    dbField.addInsertField(new DbField(key, (String) decodeMap.get(key)));
                }
            }

            System.out.println("dbField.getInsertSql():" + dbField.getInsertSql());
            return this.dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }

    }


    //上传固化的文件
    public boolean uploadFile(Map decodeMap, Map dataMap, Map resultMap) {

        boolean bRet = false;
        String jnxxNo = "";
        String caFlag = "";
        String signFlag = "";

        if (DocumentUtil.getAjType(dbTran, dataMap, resultMap)) {
            String ajType = (String) dataMap.get("AJ_TYPE");

            Map jnxxMap = dbTran.getSelectSQLFieldMap("SELECT ID JNXX_NO,CA_FLAG, SIGN_FLAG FROM LOAN_MAIN_AJXXNAME WHERE FILE_TYPE='" + dataMap.get("FILE_TYPE") + "' AND AJ_TYPE='" + ajType + "'");
            jnxxNo = (String) jnxxMap.get("JNXX_NO");
            caFlag = (String) jnxxMap.get("CA_FLAG");
            signFlag = (String) jnxxMap.get("SIGN_FLAG");
            dataMap.put("CA_FLAG", caFlag);
            dataMap.put("SIGN_FLAG", signFlag);
            logger.info("是否盖章  ：" + decodeMap.get("ca_flag"));
            logger.info("是否签字  ：" + decodeMap.get("sign_flag"));

            if (BasicStringUtil.isNotNullString(jnxxNo)) {

                dataMap.put("JNXX_NO", jnxxNo);
                logger.info("获取的jnxxNo参数为-------------------jnxxno:" + jnxxNo);

                String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + (String) dataMap.get("FIELD01") + "' AND AJ_TYPE='" + ajType + "'");
                dataMap.put("AJ_CODE", ajCode);

                if (dbTran.beginTran(ReceiptLoanSignAction.class.getName())) {
                    if (addJnxxInfo(dbTran, dataMap, ajCode, jnxxNo)) {
                        bRet = true;
                        logger.info("添加固化目录成功!");
                    } else {
                        resultMap.put("code", "0");
                        resultMap.put("message", "添加固化目录失败!");
                        logger.info("添加固化目录失败!");
                        bRet = false;
                    }
                }

                if (bRet) {
                    dbTran.commitTran();

                    System.out.println("数据插入完成--提交");

                    String fileName = BasicDateUtil.getCurrentDateSeriesString() + ".pdf";
                    String filePath = BasicFileUtil.getMakeStandardFilePath(DocumentUtil.getRootPath(), "temp", ajCode, fileName);

                    if (!BasicFileUtil.isExistFolder(BasicFileUtil.getFileParent(filePath))) {
                        BasicFileUtil.makeDirectory(BasicFileUtil.getFileParent(filePath));
                    }

                    System.out.println("filePath:" + filePath);

                    filePath = DocumentUtil.makePdfFile(decodeMap, (String) dataMap.get("FILE_TYPE"), filePath);
                    String ajBranch = dbTran.getFirstSQLFieldValue("SELECT AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");

                    if (BasicStringUtil.isNotNullString(filePath) && BasicFileUtil.isExistFile(filePath) && BasicFileUtil.getFileSize(filePath) > 0) {
                        if (caFlag.equals(CAFlag)) {
                            String outPdfPath = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", BasicStringUtil.getRandomTimeString(4) + ".pdf");
                            if (CATools.PdfTextSignAndSeal(dbTran, (String) dataMap.get("JNXX_NO"), null, ajBranch, filePath, outPdfPath)) {
                                filePath = outPdfPath;
                            }
                        }

                        if (DocumentUtil.insertFile(dbTran, filePath, ajCode, jnxxNo)) {
                            bRet = true;
                            dataMap.put("FILEPATH", filePath);
                            resultMap.put("code", String.valueOf(1));
                            resultMap.put("message", "操作成功!");
                        }
                    } else {
                        System.out.println("签字文件获取失败！");
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "签字文件获取失败!");
                    }
                } else {
                    dbTran.roolbackTran();
                }
            } else {
                logger.info("没有配置归档的目录，请配置");
            }
        } else {
            bRet = false;
            logger.info("该业务类型未配置");
        }

        return bRet;
    }

    /**
     * 添加目录信息
     */
    private boolean addJnxxInfo(DBExecuteTranMgr dbTran, Map dataMap, String ajCode, String jnxxNo) {
        boolean bRet = false;

        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString("SELECT AJ_CODE,AJ_YEAR,AJ_DATE AS JNXX_DATE,AJ_TYPE,AJ_BRANCH FROM LOAN_MAIN_AJXX WHERE AJ_CODE='{:AJ_CODE}'", dataMap));
        Map fieldMap = dbTran.getSelectSQLFieldMap("SELECT ID JNXX_NO,NAME JNXX_TITLE,ITEM_ORDER FROM LOAN_MAIN_AJXXNAME WHERE ID=" + jnxxNo);

        // 按照配置目录添加数据
        if (dbTran.isExistsData(BasicParamString.getParseString("SELECT JNXX_NO FROM  WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO}", fieldMap, ajxxMap))) {
            bRet = true;
        } else {
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("");

            dbField.addInsertField(new DbField("AJ_CODE", (String) ajxxMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) ajxxMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) ajxxMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) ajxxMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajxxMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("JNXX_NO", (String) fieldMap.get("JNXX_NO")));
            dbField.addInsertField(new DbField("JNXX_TITLE", (String) fieldMap.get("JNXX_TITLE")));
            dbField.addInsertField(new DbField("ITEM_ORDER", (String) fieldMap.get("ITEM_ORDER")));

            if (dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                logger.info("案卷[" + ajCode + "]目录插入成功");
                bRet = true;
            } else {
                bRet = false;
                logger.info("添加回单目录失败");
                System.out.println("添加回单目录失败！" + dbField.getInsertSql());
            }
        }

        return bRet;
    }
}
