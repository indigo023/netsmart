package netsmart.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import docftp.docServerConfig;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.io.File;

public class DeleteTempFolderZipFileEtl implements EtlCustomRunInterface {
  /*  public static void main(String[] args) {
        System.out.println("----进入etl跑批删除临时压缩包------开始---");
        String localPath = "D:\\A-learning\\LNSZ\\hardcdl\\DocErrlog";
        System.out.println("要删除的文件夹的路径为:" + localPath);
        String result = BasicDateUtil.getDateBeforeDayDateString(BasicDateUtil.getCurrentDateString(), 7);
        getFile(localPath, result);
        System.out.println("----进入etl跑批删除临时压缩包------结束---");
    }*/
    public int etlRun(EtlField arg0) {
        System.out.println("----进入etl跑批删除临时压缩包------开始---");
        String localPath = docServerConfig.getConfigString("debug.filepath");
        System.out.println("要删除的文件夹的路径为:" + localPath);
        String result = BasicDateUtil.getDateBeforeDayDateString(BasicDateUtil.getCurrentDateString(), 7);
        getFile(localPath, result);
        System.out.println("----进入etl跑批删除临时压缩包------结束---");
        return 1;
    }

    public static void getFile(String LocalPath, String result) {
        int Today = Integer.parseInt(result);
        File file = new File(LocalPath);
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            System.out.println("一共有" + files.length + "个文件夹或者文件");
            for (File value : files) {
                String folderName = value.getName();
                String getFolderPath = value.getPath();
                if (folderName.length() > 8) {
                    folderName = folderName.replace("localhost.", "").replace("-", "").replace(".log", "");
                    int fileDay = Integer.parseInt(folderName);
                    if (Today > fileDay) {
                        BasicFileUtil.deleteFile(getFolderPath);
                    } else {
                        System.out.println("日期不是七天之前的，不用删除");
                    }
                } else {
                    int fileDay = Integer.parseInt(folderName);
                    if (Today > fileDay) {
                        BasicFileUtil.deleteFolder(getFolderPath);
                    } else {
                        System.out.println("日期不是七天之前的，不用删除");
                    }

                }

            }
        }
    }
}

