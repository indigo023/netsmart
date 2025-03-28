package util;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PDFWaterMarkUtil
{
	// 水印文字大小
	public static final int FONT_SIZE = 20;
	// 水印之间的间隔
	private static final int XMOVE = 40;
	// 水印之间的间隔
	private static final int YMOVE = 80;
	  public static void main(String[] args) throws DocumentException, IOException {
	        // 要输出的pdf文件
	        BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(new File("D:/test1.pdf")));
	        // 将pdf文件先加水印然后输出
	        setWatermark(bos, "C:/Users/yuzq/Desktop/333.pdf", "德州市住房公积金管理中心");
	    }

	    /**
	     * 
	     * @param bos 输出文件的位置
	     * @param input
	     *            原PDF位置
	     * @param waterMarkName
	     *            页脚添加水印
	     * @throws DocumentException
	     * @throws IOException
	     */
	    public static void setWatermark(BufferedOutputStream bos, String input, String waterMarkName)
	            throws DocumentException, IOException {

	        PdfReader reader = new PdfReader(input);
	        PdfStamper stamper = new PdfStamper(reader, bos);

	        // 获取总页数 +1, 下面从1开始遍历
	        int total = reader.getNumberOfPages() + 1;
	        // 使用classpath下面的字体库
	        BaseFont base = null;
	        try {
	        	base = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H",BaseFont.NOT_EMBEDDED);
//	        	String fontPath = "";
//	        	if(System.getProperty("os.name").toLowerCase().contains("windows"))
//	        	{
//	        		fontPath = "C:/Windows/Fonts/simfang.ttf";
//	        	}
//	        	else
//	        	{
//	        		fontPath = "/usr/share/fonts/msyh.ttf";
//	        	}
//	            base = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.NOT_EMBEDDED);
	        } catch (Exception e) {
	            // 日志处理
	            e.printStackTrace();
	        }

	        // 间隔
	        int interval = -10;
	        // 获取水印文字的高度和宽度
	        int textH = 0, textW = 0;
	        JLabel label = new JLabel();
	        label.setText(waterMarkName);
	        FontMetrics metrics = label.getFontMetrics(label.getFont());
	        textH = metrics.getHeight();
	        textW = metrics.stringWidth(label.getText());

	        // 设置水印透明度
	        PdfGState gs = new PdfGState();
	        gs.setFillOpacity(0.2f);
	        gs.setStrokeOpacity(0.4f);

	        Rectangle pageSizeWithRotation = null;
	        PdfContentByte content = null;
	        for (int i = 1; i < total; i++) {
	            // 在内容上方加水印
//	            content = stamper.getOverContent(i);
	            // 在内容下方加水印
	             content = stamper.getUnderContent(i);
	            content.saveState();
	            content.setGState(gs);

	            // 设置字体和字体大小
	            content.beginText();
	            content.setFontAndSize(base, 20);

	            // 获取每一页的高度、宽度
	            pageSizeWithRotation = reader.getPageSizeWithRotation(i);
	            float pageHeight = pageSizeWithRotation.getHeight();
	            float pageWidth = pageSizeWithRotation.getWidth();

	            // 根据纸张大小多次添加， 水印文字成30度角倾斜

				int markWidth = FONT_SIZE * getTextLength(waterMarkName);// 字体长度
				int markHeight = FONT_SIZE;// 字体高度

				int x = -(int) (pageWidth / 2);
				int y = -(int) (pageHeight / 2);
				while (x < pageWidth *1.5)
				{
					y = (int) (-pageHeight / 2);
					while (y < pageHeight *1.5)
					{
						content.showTextAligned(Element.ALIGN_LEFT, waterMarkName,  x, y, 30);
						y += markHeight + YMOVE;
					}
					x += markWidth + XMOVE;
				}
	            content.endText();
	        }

	        // 关流
	        stamper.close();
	        reader.close();
	    }
		/**
		 * 获取文本长度。汉字为1:1，英文和数字为2:1
		 */
		private static int getTextLength(String text)
		{
			int length = text.length();
			for (int i = 0; i < text.length(); i++)
			{
				String s = String.valueOf(text.charAt(i));
				if (s.getBytes().length > 1)
				{
					length++;
				}
			}
			length = length % 2 == 0 ? length / 2 : length / 2 + 1;
			return length;
		}
}
