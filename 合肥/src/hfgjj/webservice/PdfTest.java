package hfgjj.webservice;

import basic.BasicFileUtil;
import rsmemory.pdf.pdfoperator.MergeToPdf;

public class PdfTest {
    public static void main(String[] args) {


        String a = "";
        boolean b;
        boolean c;
        b=a==null;
        c=!(a!=null);
        System.out.println(b==c);
        MergeToPdf pdfUtil = new MergeToPdf();

        pdfUtil.addPdfPath(BasicFileUtil.getMakeFilePath("C:\\Users\\Administrator\\Desktop\\新建文件夹", "123.pdf"));
        pdfUtil.addPdfPath(BasicFileUtil.getMakeFilePath("C:\\Users\\Administrator\\Desktop\\新建文件夹", "321.pdf"));

        if ((pdfUtil.vcPdfFile.size() > 0) && (pdfUtil.mergePdfFile("C:\\Users\\Administrator\\Desktop\\新建文件夹\\111.pdf")))//生成PDF文件，路径：pdfAbsolutePath2
        {

        }
    }
}
