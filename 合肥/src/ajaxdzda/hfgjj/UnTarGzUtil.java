package ajaxdzda.hfgjj;

import org.apache.tools.tar.TarEntry;
import org.apache.tools.tar.TarInputStream;

import java.io.*;
import java.util.zip.GZIPInputStream;

public class UnTarGzUtil
{
    public static void unTarGz(File file, String outputDir)
            throws IOException
    {
        TarInputStream tarIn = null;
        try {
            tarIn = new TarInputStream(new GZIPInputStream(new FileInputStream(file)), 2048);
            new GZIPInputStream(new FileInputStream(file));
            createDirectory(outputDir, null);

            TarEntry entry = null;
            while ((entry = tarIn.getNextEntry()) != null)
            {
                if (entry.isDirectory()) {
                    entry.getName();
                    createDirectory(outputDir, entry.getName());
                } else {
                    File tmpFile = new File(outputDir + "/" + entry.getName());
                    createDirectory(tmpFile.getParent() + "/", null);
                    OutputStream out = null;
                    try {
                        out = new FileOutputStream(tmpFile);
                        int length = 0;

                        byte[] b = new byte[2048];

                        while ((length = tarIn.read(b)) != -1)
                            out.write(b, 0, length);
                    }
                    catch (IOException ex)
                    {
                        throw ex;
                    }
                    finally {
                        if (out != null)
                            out.close();
                    }
                }
            }
        } catch (IOException ex) {
            throw new IOException("解压归档文件出现异常", ex);
        } finally {
            try {
                if (tarIn != null)
                    tarIn.close();
            }
            catch (IOException ex) {
                throw new IOException("关闭tarFile出现异常", ex);
            }
        }
    }

    public static void createDirectory(String outputDir, String subDir) { File file = new File(outputDir);
        if ((subDir != null) && (!subDir.trim().equals(""))) {
            file = new File(outputDir + "/" + subDir);
        }
        if (!file.exists()) {
            if (!file.getParentFile().exists())
                file.getParentFile().mkdirs();
            file.mkdirs();
        }
    }

    public static void main(String[] args)
    {
        try
        {
            unTarGz(new File("C:\\Users\\Administrator\\Desktop\\晏杰的文件\\newFile\\imageinf_6201000000_620100000018102500966702.tar.gz"), "C:\\Users\\Administrator\\Desktop\\晏杰的文件\\newFile");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}