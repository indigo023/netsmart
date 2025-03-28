package ywgjj.etl;

import basic.BasicFileUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class CopyFileEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(CopyFileEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("etl -------------------beigin-----------------");

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbTran, CopyFileEtl.class.getName());

        Map map = new HashMap();
        String ajCode;
        String jnxxNo;
        String fileName;

        String filePathName;
        String devicePath;

        if (dbFileUtil.loadDbData("select * from loan_main_file_copy where flag=0 order by aj_code,jnxx_no", 1000)) {
            // if (dbFileUtil.loadDbData("select * from loan_main_file", 1000)) {

            while (dbFileUtil.hasNext()) {
                map = dbFileUtil.next();
                if (map.size() > 0) {
                    ajCode = (String) map.get("AJ_CODE");
                    jnxxNo = (String) map.get("JNXX_NO");
                    fileName = (String) map.get("FILE_NAME");
                    devicePath = (String) map.get("DEVICE_PATH");
                    filePathName = getAjxxJnxxPath(dbTran, ajCode, jnxxNo, fileName);
                    System.out.println("filePathName+filePathName:" + filePathName);
                    if (!"".equals(devicePath)) {
                        //filePathName = BasicFileUtil.getMakeFilePath((String) map.get("DEVICE_PATH"), filePathName);
                        if (BasicFileUtil.CopyFile(filePathName, filePathName.replace("D:\\", "D:\\dzda_copy"))) {
                            System.out.println("文件拷贝成功");
                            if (dbTran.ExecuteUpdateOnlyoneSQL("update loan_main_file_copy set flag=1 where aj_code='" + ajCode + "' and jnxx_no='" + jnxxNo + "' and file_name='" + fileName + "'")) {
                                System.out.println("数据库标记成功");
                            } else {
                                System.out.println("数据库标记失败,sql:" + "update loan_main_file_copy set flag=1 where aj_code='" + ajCode + "' and jnxx_no='" + jnxxNo + "' and file_name='" + fileName + "'");
                            }
                        } else {
                            System.out.println("文件拷贝失败");
                        }
                    } else {

                    }

                }
            }
        }
        return 0;
    }

    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        return BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
    }

}
