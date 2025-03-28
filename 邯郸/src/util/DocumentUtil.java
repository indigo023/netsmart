package util;

import basic.*;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.util.Map;

/**
 * 此类用于适用于业务类型判断，相关文档服务方法的获取
 */
public class DocumentUtil {

    public DocumentUtil() {
    }

    //判断业务是否存在
    public static boolean  getAjType(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap) {
        boolean flag = false;

        String docId = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString("SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='{:BUSINESS_CODE}'", dataMap));
        if (BasicStringUtil.isNotNullString(docId)) {
            String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=" + docId);
            if (BasicStringUtil.isNotNullString(ajType)) {
                dataMap.put("AJ_TYPE", ajType);
                flag = true;
            } else {
                resultMap.put("code", String.valueOf(0));
                resultMap.put("msg", "该档案类型未配置！");
                System.out.println("2-该档案类型未配置！");
            }
        } else {
            resultMap.put("code", String.valueOf(0));
            resultMap.put("msg", "该业务代码未配置！");
            System.out.println("1-该业务代码未配置！");
        }
        return flag;
    }

    //连接文档服务
    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    //获取根路径
    public static String getRootPath() {
        System.out.println("getRootPath执行");
        String classpath = DocumentUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    // 固化
    public static String makePdfFile(Map flzlGdMap, String fileCode, String filePath) {
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode(fileCode);
        File outFile = new File(filePath);

        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);

        if (bRet) {
            return filePath;
        }

        return "";
    }

    // 上传签字文件
    public static boolean insertFile(DBExecuteTranMgr dbTran, String makePdfFile, String ajCode, String jnxxNo) {
        boolean bRet = false;

        docClient client = DocumentUtil.getDocClient();

        if (client == null) {
            System.out.println("文档服务器连接失败");
            return false;
        }

        String pdfName3 = "all-" + BasicDateUtil.getCurrentDateSeriesString() + "6.pdf";

        if (dbTran.isExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + jnxxNo + " AND FILE_NUM > 0")) {
            if (client.cleanDocument(ajCode, jnxxNo)) {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNo + "  成功！");
                bRet = true;
            } else {
                System.out.println("清空案卷：" + ajCode + "   目录：" + jnxxNo + "  失败！" + client.getMessage());
                bRet = false;
            }
        } else {
            bRet = true;
        }

        if ((bRet) && (client.openDocument(ajCode, jnxxNo, 1))) {
            client.setFileDesc(pdfName3);
            if (client.appendFile(makePdfFile)) {
                bRet = true;
                System.out.println("文件上传成功！");
            } else {
                System.out.println("文件上传失败！" + client.getMessage());
                bRet = false;
            }
        } else {
            System.out.println("打开文档失败！" + client.getMessage());
            bRet = false;
        }

        client.closeDocument();
        client.disConnectServer();

        return bRet;
    }
}
