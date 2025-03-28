package util;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import com.hebtx.exception.PDFServerSignException;
import com.hebtx.seal.sign.RemoteSign;
import database.DBExecuteTranMgr;
import org.apache.commons.io.output.ByteArrayOutputStream;
import systemconfig.systemConfigMgr;

import java.io.*;
import java.net.URLDecoder;
import java.util.Map;

public class CATools {



    /**
     * 河北ca将要输入文字 以印章形式  印章到pdf 方法
     *
     * @param interUrl     服务器地址
     * @param CertUnique   印章唯一标识
     * @param pwd          印章密码
     * @param page         签章页数
     * @param locationType 签章或者文字定位方式
     * @param coordinate   坐标定位
     * @param input        要签字的文件地址
     * @param output       输出的文件地址
     * @param date         签字日期
     * @return
     */
    public static boolean insertCaDate(String interUrl, String CertUnique, String pwd, String page, String locationType, String coordinate, String input, String output, String date) {

        System.out.println(" 服务器地址 -------------" + interUrl);
        System.out.println(" 印章唯一标识 -------------" + CertUnique);
        System.out.println(" 印章密码 -------------" + pwd);
        System.out.println(" 签章页数 -------------" + page);
        System.out.println(" 签章或者文字定位方式 -------------" + locationType);
        System.out.println(" 定位坐标 -------------" + coordinate);
        System.out.println("插入时间签字的文件路径为 =========" + input);
        System.out.println("输出文件地址 -------------" + output);

        String fileName = null;
        byte is[] = null;
        byte[] pdfBytes = null;
        FileInputStream fi = null;
        FileOutputStream fos = null;
        try {
            File file = new File(input);
            fileName = file.getName();
            long fileSize = file.length();
            if (fileSize > Integer.MAX_VALUE) {
                System.out.println("file too big...");
            }
            fi = new FileInputStream(file);
            pdfBytes = new byte[(int) fileSize];
            int offset = 0;
            int numRead = 0;
            while (offset < pdfBytes.length && (numRead = fi.read(pdfBytes, offset, pdfBytes.length - offset)) >= 0) {
                offset += numRead;
            }
            //确保所有数据均被读取
            if (offset != pdfBytes.length) {
                throw new IOException("Could not completely read file " + file.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (fi != null) {
                try {
                    fi.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        System.out.println("读取文件信息完毕");

        System.out.println("开始服务器端盖章===========================");
        try {
            StringBuffer buffer = new StringBuffer();
            buffer.append("<?xml version=\'1.0\' encoding=\'UTF-8\'?>");
            //签章指令集
            buffer.append("<SIGNACTIONS>");
            buffer.append("<SIGNACTION>");
            buffer.append("<SEALTYPE>1</SEALTYPE>");//签章类型0：签章；1：文字签批；2：图片签批；3：签章结果与pdf合并
            buffer.append("<TEXTSIGNTEXT>" + date + "</TEXTSIGNTEXT>");//<!—SEALTYPE=1：文字签批的字符串-->
            buffer.append("<TEXTSIGNCERTUNIQUE>" + CertUnique + "</TEXTSIGNCERTUNIQUE>");//<!文字签批签名证书唯一项-->
            buffer.append("<TEXTSIGNCERTPASS>" + pwd + "</TEXTSIGNCERTPASS>");//<!—文字签批签名证书口令-->
            //buffer.append("<TEXTSIGNFONTNAME>楷体</TEXTSIGNFONTNAME>");//显示的字体，可忽略，默认楷体，
            //buffer.append("<TEXTSIGNFONTSIZE>25</TEXTSIGNFONTSIZE>");//显示的字号，可忽略，默认11号字
            //buffer.append("<TEXTSIGNFONTCOLOR>255,0,0</TEXTSIGNFONTCOLOR>");//显示的颜色，RGB格式，可忽略，默认0,0,0黑色字体，
            buffer.append("<PAGE>" + page + "</PAGE>");//需签章或者批注页码，例如1,2,3等，0代表所有页，n代表最后一页，页码从1开始
            buffer.append("<LOCATIONTYPE>" + locationType + "</LOCATIONTYPE>");//签章或者文字定位方式0：坐标定位；1：关键字定位
            buffer.append("<COORDINATE>" + coordinate + "</COORDINATE>");//如果是坐标定位方式，则需要设置此处定位坐标x与y，要求整数
            buffer.append("</SIGNACTION>");

            buffer.append("</SIGNACTIONS>");

            is = RemoteSign.textSignAndSealOnServer(interUrl, fileName, pdfBytes, buffer.toString());
            System.out.println("输出的字节是------" + is);
        } catch (PDFServerSignException | IOException e) {
            try {
                System.out.println("catch" + URLDecoder.decode(e.getMessage(), "UTF-8"));
            } catch (UnsupportedEncodingException unsupportedEncodingException) {
                unsupportedEncodingException.printStackTrace();
            }
        }
        System.out.println("服务器端盖章完毕===========================");

        System.out.println("开始保存pdf文档================================");
        try {
            fos = new FileOutputStream(output);
            fos.write(is);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                fos.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        System.out.println("保存pdf文档完毕================================");

        if ((BasicFileUtil.isExistFile(output)) && (BasicFileUtil.getFileSize(output) > 0L)){
            return true;
        }
        return false;
    }


    /**
     * pdf签字和签章
     *
     * @param dbTran     数据路
     * @param jnxxno     目录号
     * @param flowcode   是否签章
     * @param pdfPath    pdf路径
     * @param outPdfPath 输出pdf路径
     * @return
     */
    public static boolean PdfTextSignAndSeal(DBExecuteTranMgr dbTran, String jnxxno, String flowcode, String ajBranch, String pdfPath, String outPdfPath) {

        System.out.println("SELECT * FROM COMBINE_SIGN_POSITION WHERE SIGN_PDF_ID=" + jnxxno);
        Map fieldMap = dbTran.ExecuteSelectAllSQL("SELECT * FROM COMBINE_SIGN_POSITION WHERE SIGN_PDF_ID=" + jnxxno);
        if (fieldMap.size() > 1) {
            String signUrl = systemConfigMgr.getConfigString("ca.signUrl");//获取签章服务地址
            System.out.println("signUrl:" + signUrl);
            Map tmpMap = null;
            for (int i = 1; i < fieldMap.size(); i++) {
                tmpMap = (Map) fieldMap.get(String.valueOf(i));


                String fileName = BasicFileUtil.getFileName(pdfPath);// 1、文件名称

                StringBuffer buffer = new StringBuffer();// 3、签章指令集
                buffer.append("<?xml version='1.0' encoding='UTF-8'?>");
                buffer.append("<SIGNACTIONS>");
                buffer.append("<SIGNACTION>");
                buffer.append("<SEALTYPE>0</SEALTYPE>");//图片批注
                buffer.append("<MULTISHOW>1</MULTISHOW>");// 一次盖章，多处显示，如果是普通签章，此项可以省略
                buffer.append("<SEALUNIQUE>" + tmpMap.get("SEALUNIQUE") + "</SEALUNIQUE>");// 印章唯一编号
                buffer.append("<SEALCERTPASS>" + tmpMap.get("SEALCERTPASS") + "</SEALCERTPASS>");// 证书密码
                buffer.append("<PAGE>" + tmpMap.get("PAGE") + "</PAGE>");// 第几页
                buffer.append("<LOCATIONTYPE>" + tmpMap.get("LOCATIONTYPE") + "</LOCATIONTYPE>");
                // 定位方式0：用坐标定位；1：用关键字定位
                if ("0".equals(tmpMap.get("LOCATIONTYPE"))) {
                    buffer.append("<COORDINATE>" + tmpMap.get("COORDINATE") + "</COORDINATE>");
                } else if ("1".equals(tmpMap.get("LOCATIONTYPE"))) {
                    buffer.append("<KEYWORD>" + tmpMap.get("KEYWORD") + "</KEYWORD>");// 关键字
                    buffer.append("<KEYWORDOFFSET>" + tmpMap.get("KEYWORDOFFSET") + "</KEYWORDOFFSET>");// 偏移
                }
                buffer.append("</SIGNACTION>");
                buffer.append("</SIGNACTIONS>");

                System.out.println(buffer.toString());
                try {
                    FileInputStream in = new FileInputStream(pdfPath);
                    org.apache.commons.io.output.ByteArrayOutputStream out = new ByteArrayOutputStream();

                    byte[] bytes = new byte[1024];
                    int read;
                    while ((read = in.read(bytes)) > 0) {
                        out.write(bytes, 0, read);
                    }
                    bytes = out.toByteArray();
                    in.close();
                    out.close();

                    //服务端PDF文字批注与签章,执行成功，则可返回PDF文件的byte[]
                    byte[] is = RemoteSign.textSignAndSealOnServer(signUrl, fileName, bytes, buffer.toString());

                    FileOutputStream fos = new FileOutputStream(outPdfPath);
                    fos.write(is);
                    fos.flush();
                    fos.close();

                    pdfPath = outPdfPath;
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    return false;
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                } catch (PDFServerSignException e) {
                    e.printStackTrace();
                    return false;
                }
            }
        }
        return true;
    }

    //获取签章的个数
    public static int getPdfSealNum(String pdfPath) {
        String signUrl = systemConfigMgr.getConfigString("ca.signUrl");//获取签章服务地址
        try {
            FileInputStream in = new FileInputStream(pdfPath);
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            byte[] bytes = new byte[1024];
            int read;
            while ((read = in.read(bytes)) > 0) {
                out.write(bytes, 0, read);
            }
            bytes = out.toByteArray();
            //获取文件中签章的个数
            String pdfSealNum = RemoteSign.pdfSealNum(signUrl, bytes);

            out.close();
            in.close();

            System.out.println("------pdfSealNum:" + pdfSealNum);
            Map mapFromJson = BasicJsonUtil.getMapFromJson(pdfSealNum);

            return Integer.valueOf((String) mapFromJson.get("total")).intValue();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (PDFServerSignException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
