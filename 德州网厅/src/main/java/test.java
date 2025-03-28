import basic.BasicStringUtil;
import com.eseals.itextpdf.text.Document;
import com.eseals.itextpdf.text.DocumentException;
import com.eseals.itextpdf.text.Element;
import com.eseals.itextpdf.text.pdf.PdfWriter;
import com.lowagie.text.Paragraph;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;

public class test {
    public static void main(String[] args) {


        String a = "fileUrl=[https://gjjwt.dezhou.gov.cn/temp/2023000234100087/" +
                "2023000234100087_sign_view_DKHT_001_0.jpg?time=1686052449791, https://gjjwt.dezhou.gov.cn/temp/20230" +
                "00234100087/2023000234100087_sign_view_DKHT_001_1.jpg?time=1686052449793, https://gjjwt.dezhou.gov.c" +
                "n/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_2.jpg?time=1686052449794, https://gjjwt." +
                "dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_3.jpg?time=1686052449795, ht" +
                "tps://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_4.jpg?time=16860" +
                "52449795, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_5.jp" +
                "g?time=1686052449796, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_D" +
                "KHT_001_6.jpg?time=1686052449796, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087" +
                "_sign_view_DKHT_001_7.jpg?time=1686052449796, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023" +
                "000234100087_sign_view_DKHT_001_8.jpg?time=1686052449796, https://gjjwt.dezhou.gov.cn/temp/202300023" +
                "4100087/2023000234100087_sign_view_DKHT_001_9.jpg?time=1686052449797, https://gjjwt.dezhou.gov.cn/te" +
                "mp/2023000234100087/2023000234100087_sign_view_DKHT_001_10.jpg?time=1686052449797, https://gjjwt.dez" +
                "hou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_11.jpg?time=1686052449797, http" +
                "s://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_12.jpg?time=168605" +
                "2449797, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_DKHT_001_13.jp" +
                "g?time=1686052449798, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/2023000234100087_sign_view_D" +
                "KHT_001_14.jpg?time=1686052449798, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/202300023410008" +
                "7_sign_view_DKHT_001_15.jpg?time=1686052449798, https://gjjwt.dezhou.gov.cn/temp/2023000234100087/20" +
                "23000234100087_sign_view_DKHT_001_16.jpg?time=1686052449798]";
        System.out.println(a);
        HttpServletResponse response = new HttpServletResponse() {
            @Override
            public void addCookie(Cookie cookie) {

            }

            @Override
            public boolean containsHeader(String s) {
                return false;
            }

            @Override
            public String encodeURL(String s) {
                return null;
            }

            @Override
            public String encodeRedirectURL(String s) {
                return null;
            }

            @Override
            public String encodeUrl(String s) {
                return null;
            }

            @Override
            public String encodeRedirectUrl(String s) {
                return null;
            }

            @Override
            public void sendError(int i, String s) throws IOException {

            }

            @Override
            public void sendError(int i) throws IOException {

            }

            @Override
            public void sendRedirect(String s) throws IOException {

            }

            @Override
            public void setDateHeader(String s, long l) {

            }

            @Override
            public void addDateHeader(String s, long l) {

            }

            @Override
            public void setHeader(String s, String s1) {

            }

            @Override
            public void addHeader(String s, String s1) {

            }

            @Override
            public void setIntHeader(String s, int i) {

            }

            @Override
            public void addIntHeader(String s, int i) {

            }

            @Override
            public void setStatus(int i, String s) {

            }

            @Override
            public int getStatus() {
                return 0;
            }

            @Override
            public void setStatus(int i) {

            }

            @Override
            public String getHeader(String s) {
                return null;
            }

            @Override
            public Collection<String> getHeaders(String s) {
                return null;
            }

            @Override
            public Collection<String> getHeaderNames() {
                return null;
            }

            @Override
            public String getCharacterEncoding() {
                return null;
            }

            @Override
            public void setCharacterEncoding(String s) {

            }

            @Override
            public String getContentType() {
                return null;
            }

            @Override
            public void setContentType(String s) {

            }

            @Override
            public ServletOutputStream getOutputStream() throws IOException {
                return null;
            }

            @Override
            public PrintWriter getWriter() throws IOException {
                return null;
            }

            @Override
            public void setContentLength(int i) {

            }

            @Override
            public void setContentLengthLong(long l) {

            }

            @Override
            public int getBufferSize() {
                return 0;
            }

            @Override
            public void setBufferSize(int i) {

            }

            @Override
            public void flushBuffer() throws IOException {

            }

            @Override
            public void resetBuffer() {

            }

            @Override
            public boolean isCommitted() {
                return false;
            }

            @Override
            public void reset() {

            }

            @Override
            public Locale getLocale() {
                return null;
            }

            @Override
            public void setLocale(Locale locale) {

            }
        };
        Document document = new Document();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, baos);
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        document.open();
        // 添加PDF内容
        try {
            document.add((Element) new Paragraph("Hello, World!"));
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        // 关闭PDF文档
        document.close();
        // 输出PDF文件到浏览器
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=\"file.pdf\"");
        response.setContentLength(baos.size());
        try {
            response.getOutputStream().write(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        }


        String encode = "%5B%7B%22GF_QYMC%22:%22%E8%B5%B5%E6%9C%8B%20%E8%8B%97%E7%94%B0%22,%22FPDM%22:%22037002200105%22,%22GF_NS" +
                "RSBH%22:%22371422199111087715%22,%22WP_MC%22:%22*%E6%88%BF%E5%9C%B0%E4%BA%A7%E9%A2%84%E6%94%B6%E6%AC%BE*%E4%BD%8F%E5%AE%85%22,%22K" +
                "PRQ%22:%222023-02-22%22,%22XF_NSRSBH%22:%2291371403MABUXXFK32%22,%22XF_QYMC%22:%22%E5%B1%B1%E4%B8%9C%E7%BE%8E%E8%BE%B0%E7%BD%AE%E4" +
                "%B8%9A%E6%9C%89%E9%99%90%E5%85%AC%E5%8F%B8%E6%99%B6%E5%8D%8E%E5%88%86%E5%85%AC%E5%8F%B8%22,%22BZ%22:%22%E9%A2%84%E6%94%B6%E6%AC%BE" +
                "%5Cn%E5%A4%A9%E8%A1%A2%E6%96%B0%E5%8C%BA%E5%A4%A9%E8%A1%A2%E4%B8%9C%E8%B7%AF1700%E5%8F%B7%5Cn%E4%BA%91%E5%B3%B0%E5%B0%8F%E5%8C%BA1" +
                "%E5%8F%B7%E6%A5%BC1%E5%8D%95%E5%85%8323%E5%B1%822301%E5%8F%B7%5Cn%E4%BD%8F%E5%AE%85128.10%E5%B9%B3%E6%96%B9%E7%B1%B3%EF%BC%8C%E6%8" +
                "0%BB%E6%88%BF%E6%AC%BE1096239%E5%85%83%22,%22SL%22:%22128.1%22,%22JE%22:%22596239.00%22,%22FPHM%22:%2201934798%22,%22_id%22:2,%22_" +
                "uid%22:2%7D%5D0";
        try {
            encode = URLDecoder.decode(encode, "UTF-8");
            System.out.println(encode);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        String shitQTStr = "";
        String qlqtzd = "";
        Map map = null;


        try {
            shitQTStr = qlqtzd.substring(qlqtzd.indexOf("QLQTDJ=") + 7, qlqtzd.indexOf(",", qlqtzd.indexOf("QLQTDJ=") + 7) + 2);
            System.out.println("2222");

        } catch (Exception e) {


            System.out.println("1111");
        }
        shitQTStr.replaceAll(" ", "");
        if (shitQTStr.startsWith("[")) {

        }

        shitQTStr.trim();
        System.out.println("hah");
        if (BasicStringUtil.isNullString(shitQTStr)) {
            try {
                System.out.println("3333");

                map.put("321", 321);
            } catch (Exception e) {
                System.out.println("2222");

            }

        }
    }
}
