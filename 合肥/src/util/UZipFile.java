package util;

import java.io.*;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.springframework.util.FileCopyUtils.BUFFER_SIZE;

/**
 * Created by wzj on 2016/9/9.
 */
public class UZipFile
{
    /**
     * 解压到指定目录
     */
    public static void unZipFiles(String zipPath,String descDir)throws IOException
    {
        unZipFiles(new File(zipPath), descDir);
    }
    /**
     * 解压文件到指定目录
     */
    @SuppressWarnings("rawtypes")
    public static void unZipFiles(File zipFile,String descDir)throws IOException
    {
        File pathFile = new File(descDir);
        if(!pathFile.exists())
        {
            pathFile.mkdirs();
        }
        //解决zip文件中有中文目录或者中文文件
        ZipFile zip = new ZipFile(zipFile, Charset.forName("GBK"));
        for(Enumeration entries = zip.entries(); entries.hasMoreElements();)
        {
            ZipEntry entry = (ZipEntry)entries.nextElement();
            String zipEntryName = entry.getName();
            InputStream in = zip.getInputStream(entry);
            String outPath = (descDir+zipEntryName).replaceAll("\\*", "/");;
            //判断路径是否存在,不存在则创建文件路径
            File file = new File(outPath.substring(0, outPath.lastIndexOf('/')));
            if(!file.exists())
            {
                file.mkdirs();
            }
            //判断文件全路径是否为文件夹,如果是上面已经上传,不需要解压
            if(new File(outPath).isDirectory())
            {
                continue;
            }
            //输出文件路径信息
            System.out.println(outPath);
            OutputStream out = new FileOutputStream(outPath);
            byte[] buf1 = new byte[1024];
            int len;
            while((len=in.read(buf1))>0)
            {
                out.write(buf1,0,len);
            }
            in.close();
            out.close();
        }
        System.out.println("******************解压完毕********************");
    }
    public static void main(String[] args) throws IOException {
        /**
         * 解压文件
         */
//        File zipFile = new File("D:/测试数据/图片.zip");
//        String path = "D:/测试数据/图片04.22/";
//        unZipFiles(zipFile, path);
        FileOutputStream fos1 = new FileOutputStream(new File(""));
        toZip("",fos1,true);
    }

    public static void toZip(String srcDir,OutputStream out,boolean KeepDi){
        try {
            long start = System.currentTimeMillis();
            ZipOutputStream zos = null;
            try {
                zos = new ZipOutputStream(out);
                File sourceFile = new File(srcDir);
                compress(sourceFile,zos,sourceFile.getName(),KeepDi);
                long end = System.currentTimeMillis();
                System.out.println("压缩完成，耗时："+(end-start)+"ms");
            }catch (Exception e){
                e.printStackTrace();
            }finally {
                if (zos != null){
                    try {
                        zos.close();
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private static void compress(File sourceFile,ZipOutputStream zos,String name,boolean KeepDi){
        try {
            byte[] buf = new byte[BUFFER_SIZE];
            if (sourceFile.isFile()){
                zos.putNextEntry(new ZipEntry(name));
                int len;
                FileInputStream in = new FileInputStream(sourceFile);
                while ((len = in.read(buf)) != -1){
                    zos.write(buf,0,len);
                }
                zos.closeEntry();
                in.close();
            }else {
                File[] listFiles = sourceFile.listFiles();
                if (listFiles == null || listFiles.length == 0){
                    if (KeepDi){
                        zos.putNextEntry(new ZipEntry(name + "/"));
                        zos.closeEntry();
                    }
                }else {
                    for (File file:listFiles){
                        if (KeepDi){
                            compress(file,zos,name+"/"+file.getName(),KeepDi);
                        }else {
                            compress(file,zos,file.getName(),KeepDi);
                        }
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}