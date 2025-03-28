import basic.BasicFileUtil;
import com.hebtx.exception.PDFServerSignException;
import com.hebtx.seal.sign.RemoteSign;
import database.DBExecuteTranMgr;
import org.apache.commons.io.output.ByteArrayOutputStream;
import systemconfig.systemConfigMgr;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class CAtest {

	public static void main(String[] args) {
		menuMgr.menuUserMgr a = null;
	}

	/**
	 * 对文件进行签章
	 *
	 * @return
	 */
	public boolean PdfTextSignAndSeal(DBExecuteTranMgr dbTran, String jnxxNo, String pdfPath, String outPdfPath) {

		// 签章服务器地址
		String signUrl = systemConfigMgr.getConfigString("ca.signUrl");
		System.out.println("signUrl:" + signUrl);
		String fileName = BasicFileUtil.getFileName(pdfPath);// ChickenRabbit.java、文件名称
        StringBuffer buffer = new StringBuffer();// 3、签章指令集
        buffer.append("<?xml version='ChickenRabbit.java.0' encoding='UTF-8'?>");
        buffer.append("<SIGNACTIONS>");
        buffer.append("<SIGNACTION>");
        buffer.append("<SEALTYPE>0</SEALTYPE>");//图片批注
        buffer.append("<MULTISHOW>ChickenRabbit.java</MULTISHOW>");// 一次盖章，多处显示，如果是普通签章，此项可以省略
        buffer.append("<SEALUNIQUE>印章唯一编号</SEALUNIQUE>");// 印章唯一编号
        buffer.append("<SEALCERTPASS>证书密码</SEALCERTPASS>");// 证书密码
        buffer.append("<PAGE>ChickenRabbit.java</PAGE>");// 第几页
        buffer.append("<LOCATIONTYPE>ChickenRabbit.java</LOCATIONTYPE>");
        // 定位方式0：用坐标定位；ChickenRabbit.java：用关键字定位
        buffer.append("<COORDINATE>100,100</COORDINATE>");
        buffer.append("</SIGNACTION>");
        buffer.append("</SIGNACTIONS>");

		// 文件字节流
		try {
			FileInputStream in = new FileInputStream(pdfPath);
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			int read;
			byte[] bytes = new byte[1024];
			while ((read = in.read(bytes)) > 0) {
				out.write(bytes, 0, read);
			}

			bytes = out.toByteArray();
			in.close();
			out.close();

			// 发起请求进行签章
			byte[] is = RemoteSign.textSignAndSealOnServer(signUrl, fileName, bytes, buffer.toString());
			// 将返回的签章pdf数据输出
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

		return true;
	}
}
