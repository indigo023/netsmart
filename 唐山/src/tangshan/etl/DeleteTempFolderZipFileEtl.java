package tangshan.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import docftp.docServerConfig;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;

import java.io.File;

public class DeleteTempFolderZipFileEtl implements EtlCustomRunInterface {
    public int etlRun(EtlField arg0) {
        System.out.println("----进入etl跑批删除临时压缩包------开始---");
        String localPath = docServerConfig.getConfigString("debug.filepath");
        String batchPath = BasicFileUtil.getMakeFilePath(localPath, "guidangTempBatchZip");
        String singlePath = BasicFileUtil.getMakeFilePath(localPath, "guidangTempZip");
        String dateStr = BasicDateUtil.getDateBeforeDayDateString(BasicDateUtil.getCurrentDateString(), 7);
        getFile(batchPath, dateStr);
        getFile(singlePath, dateStr);
        System.out.println("----进入etl跑批删除临时压缩包------结束---");
        return 1;
    }

    public void getFile(String LocalPath, String result) {
        int Today = Integer.parseInt(result);
        if (LocalPath.contains("guidangTemp")) {
            File file = new File(LocalPath);
            if (file.isDirectory()) {
                File[] files = file.listFiles();
                System.out.println("一共有" + files.length + "个文件夹");
                for (int i = 0; i < files.length; i++) {
                    String folderName = files[i].getName();
                    String getFolderPath = files[i].getPath();
                    int fileDay = Integer.parseInt(folderName);
                    if (Today > fileDay)
                        BasicFileUtil.deleteFolder(getFolderPath);
                }
            }
        }
    }
}
