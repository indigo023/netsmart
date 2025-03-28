package etl;

import sun.misc.BASE64Encoder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * 文件校验和使用例子
 * 创建时间：2018-02-28
 * 修改时间：2018-03-02
 * @author Jason
 *
 */
public class CheckSumExample {

	public static void main(String[] args) {
		
		// 需要校验的目录或文件地址
		String filepath = "D://桌面壁纸";
		filepath="G:\\桌面\\新建文件夹\\6B48D58A4873852578D8449A6510E270.pdf";
		String filepathb ="G:\\桌面\\新建文件夹\\6B48D58A4873852578D8449A6510E270123.pdf";
		String filepathc ="G:\\桌面\\新建文件夹\\C72967443C5CB25D4429E84BB706BF57.pdf";
		// 创建file对象
		File file = new File(filepath);
		File fileb = new File(filepathb);
		File filec = new File(filepathc);
		System.out.println(file.length());
		System.out.println(fileb.length());
		System.out.println(filec.length());
		// 实例化CheckSystemFilderSum对象
		CheckSystemFolderSum checkSum = new CheckSystemFolderSum();
		// 遍历目录 以.no结尾的目录不遍历不算文件md5值   得到最终md5值
		//String string = checkSum.traverseFolder(file,".no");
		String string = checkSum.checkMd5(file);
		String stringb=checkSum.checkMd5(fileb);
		String stringc=checkSum.checkMd5(filec);
		System.out.println(string);
		System.out.println(stringb);
		System.out.println(stringc);

		try {
			String base64a = encodeBase64File(filepath);
			String base64b = encodeBase64File(filepathb);
			String base64c = encodeBase64File(filepathc);
			if (base64a.equals(base64b)){

				System.out.println("1111");
			}if (base64a.equals(base64c)){

				System.out.println("2222");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}


//		FileInputStream fileInputStream = null;
//		try {
//			fileInputStream = new FileInputStream(filepath);
//			int readData;
//			while ((readData = fileInputStream.read())!= -1) {
//				System.out.print((char)readData);
//			}
//		} catch (FileNotFoundException e) {
//			e.printStackTrace();
//		} catch (IOException e) {
//			e.printStackTrace();
//		} finally {
//			try {
//				fileInputStream.close();
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//		}


		//2.读取文件内容的第一种方法 多个字节进行读取
//
//
//		byte[] bytes = new byte[6];//一次读取四个字节
//		FileInputStream fileInputStream = null;
//		fileInputStream = new FileInputStream(filePath);
//		int readLen = fileInputStream.read(bytes);
//		System.out.println(readLen);//第一次读取到了6个字节
//		readLen = fileInputStream.read(bytes);
//		System.out.println(readLen);//第二次读取到了2个字节



		//3.读取文件内容的最终版
		FileInputStream fileInputStream = null;
		StringBuffer aaa = new StringBuffer();
		StringBuffer bbb = new StringBuffer();
		try {
			 fileInputStream = new FileInputStream(filepath);
			byte[] bytes = new byte[4];//每一次读取四个字节
			int readCount = 0;
			while ((readCount = fileInputStream.read(bytes)) != -1) {
				aaa.append(new String(bytes,0,readCount));
			}

			System.out.println(aaa.length());

			fileInputStream = new FileInputStream(filepathb);
			byte[] bytesb = new byte[4];//每一次读取四个字节
			int readCountb = 0;
			while ((readCountb = fileInputStream.read(bytesb)) != -1) {
				bbb.append(new String(bytesb,0,readCountb));
			}
			System.out.println(bbb.length());

			System.out.println(aaa==(bbb));


		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				fileInputStream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

	}









	private static String encodeBase64File(String path) throws Exception {
		File file = new File(path);
		FileInputStream inputFile = new FileInputStream(file);
		byte[] buffer = new byte[(int) file.length()];
		inputFile.read(buffer);
		inputFile.close();
		return (new BASE64Encoder()).encode(buffer);
	}
}
