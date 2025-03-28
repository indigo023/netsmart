package util;

import java.io.*;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.CheckedOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ZipCompressor {
    static final int BUFFER = 8192;

    private File zipFile;

    public ZipCompressor(String pathName) {
        this.zipFile = new File(pathName);
    }

    public void compress(List<File> srcFiles) {
        ZipOutputStream out = null;
        FileOutputStream fileOutputStream = null;
        CheckedOutputStream cos = null;
        try {
            fileOutputStream = new FileOutputStream(this.zipFile);
            cos = new CheckedOutputStream(fileOutputStream, new CRC32());
            out = new ZipOutputStream(cos);
            String basedir = "";
            for (File srcFile : srcFiles)
                compress(srcFile, out, basedir);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (out != null)
                    out.close();
                if (cos != null)
                    cos.close();
                if (fileOutputStream != null)
                    fileOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void compress(String srcPathName) {
        File file = new File(srcPathName);
        FileOutputStream fileOutputStream = null;
        CheckedOutputStream cos = null;
        ZipOutputStream out = null;
        if (!file.exists())
            throw new RuntimeException(srcPathName + "不存在！");
        try {
            fileOutputStream = new FileOutputStream(this.zipFile);
            cos = new CheckedOutputStream(fileOutputStream, new CRC32());
            out = new ZipOutputStream(cos);
            String basedir = "";
            compress(file, out, basedir);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (out != null)
                    out.close();
                if (cos != null)
                    cos.close();
                if (fileOutputStream != null)
                    fileOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void compress(File file, ZipOutputStream out, String basedir) {
        if (file.isDirectory()) {
            System.out.println("压缩：" + basedir + file.getName());
            compressDirectory(file, out, basedir);
        } else {
            System.out.println("压缩：" + basedir + file.getName());
            compressFile(file, out, basedir);
        }
    }

    private void compressDirectory(File dir, ZipOutputStream out, String basedir) {
        if (!dir.exists())
            return;
        File[] files = dir.listFiles();
        for (int i = 0; i < files.length; i++)
            compress(files[i], out, basedir + dir.getName() + "/");
    }

    private void compressFile(File file, ZipOutputStream out, String basedir) {
        BufferedInputStream bis = null;
        if (!file.exists())
            return;
        try {
            bis = new BufferedInputStream(new FileInputStream(file));
            ZipEntry entry = new ZipEntry(basedir + file.getName());
            out.putNextEntry(entry);
            byte[] data = new byte[8192];
            int count;
            while ((count = bis.read(data, 0, 8192)) != -1)
                out.write(data, 0, count);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (bis != null)
                try {
                    bis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
        }
    }
}
