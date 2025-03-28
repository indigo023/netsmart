package netsmart.sys.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * 文件与b64字符串互转
 * 
 * @author LiuXin 
 * Base64Util
 * 2020年5月28日
 */
public class Base64Util {

	/**
	 * 文件转成base64字符串
	 * 
	 * @param filePath 输入文件地址
	 * @return base64String 文件b64字符串
	 */
	public static String fileToBase64(String filePath) {
		try {
			return Base64.encodeBase64String(FileUtils.readFileToByteArray(new File(filePath)));
		} catch (IOException e1) {
			e1.printStackTrace();
			return null;
		}
	}

	/**
	 * Base64字符串转成文件
	 * 
	 * @param base64String 文件b64字符串
	 * @param outFilePath 输出文件地址
	 * @return
	 */
	public static boolean base64ToFile(String base64String, String outFilePath) {
		try {
			FileUtils.writeByteArrayToFile(new File(outFilePath), Base64.decodeBase64(base64String));
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}
}
