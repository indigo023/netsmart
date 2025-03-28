package netsmart.sys.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

public class Base64Util {
    public static String fileToBase64(String filePath) {
        try {
            return Base64.encodeBase64String(FileUtils.readFileToByteArray(new File(filePath)));
        } catch (IOException e1) {
            e1.printStackTrace();
            return null;
        }
    }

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
