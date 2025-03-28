package getBankEtl.util;

import basic.BasicClass;
import org.apache.commons.io.FilenameUtils;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.taskdefs.Zip;
import org.apache.tools.ant.types.FileSet;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;

import java.io.*;
import java.util.Enumeration;

public class zipUtil
        extends BasicClass {
    private int bufferSize = 1024;

    public boolean unZip(String zipFilename, String destFolder, String uniCode) {
        System.out.println("开始解压文件");
        if (!IsFileExist(zipFilename)) {
            System.out.println(zipFilename + "不存在！");
            actionMessage(zipFilename + "不存在！");
            return false;
        }
        if (!IsFileExist(destFolder)) {
            System.out.println(destFolder + "不存在！");
            actionMessage(destFolder + "不存在！");
            return false;
        }
        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;
        try {
            zipFile = new ZipFile(zipFilename, uniCode);

            Enumeration e = zipFile.getEntries();
            while (e.hasMoreElements()) {
                ZipEntry zipEntry = (ZipEntry) e.nextElement();
                testCode(zipEntry);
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
                    bos = new BufferedOutputStream(new FileOutputStream(outPutPath), this.bufferSize);

                    writeToFile(bis, bos, outPutPath);

                    bos.flush();
                }
            }
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            actionMessage(ex.getMessage());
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

    private void testCode(ZipEntry zipEntry) {
        String code = zipEntry.getName();

        System.out.println("code:" + code);
        try {
            String code1 = new String(code.getBytes("ISO8859-1"), "GB2312");
            System.out.println("ios->gbk:" + code1);
            String code2 = new String(code.getBytes("GBK"), "ISO8859-1");
            System.out.println("ios<-gbk:" + code2);
            String code3 = new String(code.getBytes("GBK"), "UTF-8");
            System.out.println("utf<-gbk:" + code3);
            String code4 = new String(code.getBytes("UTF-8"), "GBK");
            System.out.println("utf->gbk:" + code4);
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    private void writeToFile(BufferedInputStream bis, BufferedOutputStream bos, String destFilePath)
            throws IOException {
        int readCount = 0;
        byte[] data = new byte[1024];
        while ((readCount = bis.read(data, 0, 1024)) != -1) {
            bos.write(data, 0, readCount);
        }
        bos.flush();
        bos.close();
    }

    public boolean zip(String srcFolder, String destZipFilePath) {
        if (!IsFileExist(srcFolder)) {
            actionMessage(srcFolder + " 不存在！");
            return false;
        }
        File srcdir = new File(srcFolder);

        Project prj = new Project();
        Zip zip = new Zip();

        zip.setProject(prj);
        zip.setDestFile(new File(destZipFilePath));

        FileSet fileSet = new FileSet();
        fileSet.setProject(prj);
        fileSet.setDir(srcdir);

        zip.addFileset(fileSet);
        try {
            zip.execute();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            actionMessage(ex.getMessage());
        }
        return false;
    }

    private boolean IsFileExist(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }

    public String getClassName() {
        return "ZipUtil";
    }

    public void setBufferSize(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    public zipUtil() {
    }

    public zipUtil(int buffsize) {
        this.bufferSize = buffsize;
    }
}
