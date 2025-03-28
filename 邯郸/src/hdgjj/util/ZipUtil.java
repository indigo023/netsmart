package hdgjj.util;

import basic.BasicClass;
import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;

import java.io.*;
import java.util.Enumeration;

public class ZipUtil extends BasicClass
{
    private int bufferSize = 1024;

    public static String getRootPath()
    {
        String classpath = ZipUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public static String uploadFile(byte[] fileSource)
    {
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;

        String timeStamp = BasicDateUtil.getCurrentDateTimeString() + BasicStringUtil.getRandomString(4);

        String srcFolder = BasicFileUtil.getMakeFilePath(getRootPath(), "temp");

        System.out.println("系统配置的路径:" + srcFolder);

        String destZipFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.removeLastSplit(srcFolder), timeStamp + ".zip");
        System.out.println("压缩文件临时路径:" + destZipFilePath);
        try
        {
            new File(destZipFilePath);
            fos = new FileOutputStream(destZipFilePath);
            bos = new BufferedOutputStream(fos);
            bos.write(fileSource);
            bos.flush();
        }
        catch (IOException e) {
            e.printStackTrace();
            System.out.println("路径错误!!");
            return null;
        }
        finally
        {
            try {
                if (bos != null)
                {
                    bos.close();
                    bos = null;
                }
                if (fos != null)
                {
                    fos.close();
                    fos = null;
                }
            }
            catch (IOException e)
            {
                e.printStackTrace();
                System.out.println("文件流关闭异常,上传文件失败!");
                return null;
            }
        }

        return destZipFilePath;
    }

    public String getClassName()
    {
        return "ZipUtil";
    }

    private boolean IsFileExist(String filePath)
    {
        File file = new File(filePath);
        return file.exists();
    }

    public void setBufferSize(int bufferSize)
    {
        this.bufferSize = bufferSize;
    }

    public boolean unZip(String zipFilename, String destFolder, String uniCode)
    {
        if (!IsFileExist(zipFilename))
        {
            actionMessage(zipFilename + "不存在！");
            return false;
        }

        if (!IsFileExist(destFolder))
        {
            actionMessage(destFolder + "不存在！");
            return false;
        }

        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;
        try
        {
            zipFile = new ZipFile(zipFilename, uniCode);

            Enumeration e = zipFile.getEntries();
            while (e.hasMoreElements())
            {
                ZipEntry zipEntry = (ZipEntry)e.nextElement();

                String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());

                if (zipEntry.isDirectory())
                {
                    File file = new File(outPutPath);
                    if (!file.exists())
                    {
                        file.mkdirs();
                    }
                }
                else {
                    String folderPath = FilenameUtils.getFullPath(outPutPath);
                    File file = new File(folderPath);
                    if (!file.exists())
                    {
                        file.mkdirs();
                    }

                    bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
                    bos = new BufferedOutputStream(new FileOutputStream(outPutPath), this.bufferSize);

                    writeToFile(bis, bos, outPutPath);

                    bos.flush();
                }

            }

            return true;
        }
        catch (Exception ex) {
            ex.printStackTrace();
            actionMessage(ex.getMessage());
            return false;
        }
        finally
        {
            try {
                if (bis != null)
                {
                    bis.close();
                }
                if (bos != null)
                {
                    bos.close();
                }
                if (zipFile != null)
                {
                    ZipFile.closeQuietly(zipFile);
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void writeToFile(BufferedInputStream bis, BufferedOutputStream bos, String destFilePath)
            throws IOException
    {
        int readCount = 0;
        byte[] data = new byte[1024];

        while ((readCount = bis.read(data, 0, 1024)) != -1)
        {
            bos.write(data, 0, readCount);
        }

        bos.flush();
        bos.close();
    }
}