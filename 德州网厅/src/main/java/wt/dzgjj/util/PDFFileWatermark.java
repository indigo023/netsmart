package wt.dzgjj.util;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PDFFileWatermark {
    public static final int FONT_SIZE = 20;

    private static final int XMOVE = 40;

    private static final int YMOVE = 80;

    public static void main(String[] args) throws DocumentException, IOException {
        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(new File("D:/test1.pdf")));
        setWatermark(bos, "C:/Users/yuzq/Desktop/333.pdf", "德州市住房公积金管理中心");
    }

    public static void setWatermark(BufferedOutputStream bos, String input, String waterMarkName) throws DocumentException, IOException {
        PdfReader reader = new PdfReader(input);
        PdfStamper stamper = new PdfStamper(reader, bos);
        int total = reader.getNumberOfPages() + 1;
        BaseFont base = null;
        try {
            base = BaseFont.createFont("C:/Windows/Fonts/simfang.ttf", "Identity-H", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
        int interval = -10;
        int textH = 0, textW = 0;
        JLabel label = new JLabel();
        label.setText(waterMarkName);
        FontMetrics metrics = label.getFontMetrics(label.getFont());
        textH = metrics.getHeight();
        textW = metrics.stringWidth(label.getText());
        PdfGState gs = new PdfGState();
        gs.setFillOpacity(0.2F);
        gs.setStrokeOpacity(0.4F);
        Rectangle pageSizeWithRotation = null;
        PdfContentByte content = null;
        for (int i = 1; i < total; i++) {
            content = stamper.getUnderContent(i);
            content.saveState();
            content.setGState(gs);
            content.beginText();
            content.setFontAndSize(base, 20.0F);
            pageSizeWithRotation = reader.getPageSizeWithRotation(i);
            float pageHeight = pageSizeWithRotation.getHeight();
            float pageWidth = pageSizeWithRotation.getWidth();
            int markWidth = 20 * getTextLength(waterMarkName);
            int markHeight = 20;
            int x = -((int) (pageWidth / 2.0F));
            int y = -((int) (pageHeight / 2.0F));
            while (x < pageWidth * 1.5D) {
                y = (int) (-pageHeight / 2.0F);
                while (y < pageHeight * 1.5D) {
                    content.showTextAligned(0, waterMarkName, x, y, 30.0F);
                    y += markHeight + 80;
                }
                x += markWidth + 40;
            }
            content.endText();
        }
        stamper.close();
        reader.close();
    }

    private static int getTextLength(String text) {
        int length = text.length();
        for (int i = 0; i < text.length(); i++) {
            String s = String.valueOf(text.charAt(i));
            if ((s.getBytes()).length > 1)
                length++;
        }
        length = (length % 2 == 0) ? (length / 2) : (length / 2 + 1);
        return length;
    }
}

