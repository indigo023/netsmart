package netsmart.etl;

import basic.BasicFileUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class HistoryDataBefore2017Etl implements EtlCustomRunInterface {
    private static final Logger log = Logger.getLogger(HistoryDataBefore2017Etl.class.getName());
    private static String etlDesc;
    private static Map<String, String> glbMap = new HashMap<>();

    static {
        glbMap.put("01", "10035398");
        glbMap.put("02", "10035399");
        glbMap.put("03", "10035400");
        glbMap.put("04", "10035401");
        glbMap.put("05", "10035402");
        glbMap.put("06", "10035403");
        glbMap.put("07", "10035404");
        glbMap.put("08", "10035405");
        glbMap.put("09", "10035406");
        glbMap.put("10", "10035407");
        glbMap.put("11", "10035408");
        glbMap.put("12", "10035409");
        glbMap.put("13", "10035410");
        glbMap.put("14", "10035411");
        glbMap.put("15", "10035412");
        glbMap.put("16", "10035413");
        glbMap.put("17", "10035414");

    }

    @Override
    public int etlRun(EtlField etlField) {
        log.info("2017年前文件数据记录开始>>>>>");
        etlDesc = etlField.getEtlRunDesc();
        File file;
        try {
            file = new File(etlDesc);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("备注路径有误！");
            return 0;
        }


        // 获取数据库连接
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(HistoryDataBefore2017Etl.class.getName());
        if (file.isDirectory()) {
            scanDirectory(file, dbTranMgr);
        } else {
            log.error("备注不是文件夹路径！");
            return 0;
        }

        log.info("<<<<<2017年前文件数据记录结束");
        return 1;
    }

    private static void scanDirectory(File directory, DBExecuteTranMgr dbTranMgr) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        scanDirectory(file, dbTranMgr);
                    } else {
                        if (!processFile(file, dbTranMgr)) {
                            log.error("文件迁移失败！退出");
                            return;
                        }
                    }
                }
            }
        }
    }

    private static boolean processFile(File file, DBExecuteTranMgr dbTranMgr) {
        String filePath = file.getAbsolutePath();
        String[] pathParts = filePath.split(String.valueOf(File.separatorChar));
        try {
            String glbdm = pathParts[6];
            String ywlx = pathParts[7];
            String dwdm = pathParts[8];
            String dabm = pathParts[9];
            String fileName = file.getName();
            //5678错误迁移到3456
            String mvFilePath = BasicFileUtil.getMakeFilePath(etlDesc + "已记录迁移", glbdm, ywlx, dwdm, dabm);
            mvFilePath = BasicFileUtil.getMakeFilePath(mvFilePath, fileName);
            System.out.println("源文件路径：" + filePath);
            System.out.println("文件移动路径：" + mvFilePath);
            final boolean b = BasicFileUtil.MoveFile(filePath, mvFilePath);
            if (!b) {
                log.error("原文件移动失败！");
            } else {
                if (!insertIntoDatabase(dbTranMgr, glbdm, ywlx, dwdm, dabm, fileName, mvFilePath)) {
                    return false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("文件路径格式不正确，无法解析路径。");
        }
        return true;
    }

    private static boolean insertIntoDatabase(DBExecuteTranMgr dbTranMgr, String glbdm, String ywlx, String dwdm, String dabm, String fileName, String filePath) {
        if (!dbTranMgr.isExistsData("select 1 from ARCHIVE_FILES_2017 where file_path='" + filePath + "'")) {
            String id = databaseIDMgr.getFieldNextValue(dbTranMgr, "archive_files_2017", "ID", "always", "PK");
            String field01 = glbdm + ywlx + dwdm + dabm;
            String sql = "INSERT INTO ARCHIVE_FILES_2017 (id, glbdm, ywlx, dwdm, dabm, file_name, file_path,FIELD01) VALUES ('" + id + "', '" + glbdm + "', '" + ywlx + "', '" + dwdm + "', '" + dabm + "', '" + fileName + "','" + filePath + "','" + field01 + "')";
            final boolean b = dbTranMgr.ExecuteUpdateOnlyoneSQL(sql);
            if (b) {
                System.out.println("数据写入成功");
                return true;
            } else {
                return false;
            }
        }
        return true;
    }




}
