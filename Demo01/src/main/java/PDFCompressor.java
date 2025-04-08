import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;

import java.io.IOException;
public class PDFCompressor {
    public static void compressPDF(String inputPath, String outputPath) throws IOException {
        // 1. 读取 PDF
        PdfReader reader = new PdfReader(inputPath);

        // 2. 设置压缩选项
        WriterProperties props = new WriterProperties()
                .setFullCompressionMode(true)  // 启用完全压缩
                .setCompressionLevel(9);       // 0-9（9 最高压缩）

        // 3. 写入压缩后的 PDF
        PdfWriter writer = new PdfWriter(outputPath, props);
        PdfDocument pdfDoc = new PdfDocument(reader, writer);

        // 4. 关闭文档
        pdfDoc.close();

        System.out.println("PDF 压缩完成！");
    }

   /* public static void compressPDF(String inputPath, String outputPath) throws IOException {
        // 1. 加载 PDF 文件
        PDDocument document = PDDocument.load(new File(inputPath));

        // 2. 移除冗余数据（可选）
        document.setAllSecurityToBeRemoved(true); // 移除加密（如果有）

        // 3. 压缩 PDF（PDFBox 3.0+ 会自动优化）
        document.save(outputPath);

        // 4. 关闭文档
        document.close();

        System.out.println("PDF 压缩完成！");
    }*/

    public static void main(String[] args) {
        try {
            compressPDF("E:\\桌面\\20241104193900594A6KQ (1).pdf", "E:\\桌面\\合同.pdf");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }



}
