package netsmart.dzda.DownloadFile;

import netsmart.util.ZipUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;

import java.io.*;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;

public class test {
    static int bufferSize = 1024;

    public static void main(String[] args) {
        String[] arr = new String[]{"3033", "3035", "3038", "2033", "2035", "2038"};
        List<String> list = Arrays.asList(arr);

        ZipUtil zipUtil = new ZipUtil();
        System.out.println("你  好");
    }

    /**
     * 压缩包解压
     *
     * @param zipFilename 压缩包路径
     * @param destFolder  解压存放路径
     * @param uniCode     编码方式
     * @return
     */
    public static boolean unZip(String zipFilename, String destFolder, String uniCode) {

        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(zipFilename, uniCode);

            Enumeration e = zipFile.getEntries();
            while (e.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) e.nextElement();

                String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());

                if (zipEntry.isDirectory()) {
                    File file = new File(outPutPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                } else {
                    String folderPath = FilenameUtils.getFullPath(outPutPath);
                    File file = new File(folderPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }

                    bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
                    bos = new BufferedOutputStream(new FileOutputStream(outPutPath), bufferSize);

                    int readCount = 0;
                    byte[] data = new byte[1024];
                    while ((readCount = bis.read(data, 0, 1024)) != -1) {
                        bos.write(data, 0, readCount);
                    }

                    bis.close();
                    bos.close();
                }
            }

            return true;
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            return false;
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
                if (bos != null) {
                    bos.close();
                }
                if (zipFile != null) {
                    ZipFile.closeQuietly(zipFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


}