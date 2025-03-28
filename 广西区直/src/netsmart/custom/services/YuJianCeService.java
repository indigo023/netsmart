package netsmart.custom.services;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import docftp.docServerConfig;
import org.apache.log4j.Logger;
import rsmemory.pdf.pdfoperator.MergeToPdf;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateField;
import rsmemory.pdf.pdftemplateformxml.PdfTemplateUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static basic.BasicFileUtil.getRootPath;

public class YuJianCeService {
    public static final Logger log = Logger.getLogger(YuJianCeService.class.getName());

    /**
     * 预检测接口
     */

    public static String spaceCheck() {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(YuJianCeService.class.getName());
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp");
        String batchPath = docServerConfig.getConfigString("destPath");


        try {
            List<Map<String, String>> gdList = dbTran.ExecuteSelectAllSQL2List("SELECT FILEPATH FROM BASIC_GUIDANG_INFO WHERE CHULI_FLAG='0' AND FILEPATH like '%datafiles%' ");

            double gdTotal = 0.0;

            for (Map<String, String> map : gdList) {
                if (BasicFileUtil.isExistFile(map.get("FILEPATH"))) {
                    gdTotal += getFileSizeInGB(map.get("FILEPATH"));
                }
            }
            log.info("待处理预归档包共：" + gdTotal + " GB");

            // 使用DecimalFormat保留两位小数
            DecimalFormat df = new DecimalFormat("#.##");

            //temp
            File tempFolder = new File(xmlPath);
            long tempFreeSpace = tempFolder.getFreeSpace();
            double tempSpace = (double) tempFreeSpace / (1024 * 1024 * 1024);
            tempSpace = Double.parseDouble(df.format(tempSpace));
            log.info("系统temp临时存储剩余空间：" + tempSpace + " GB");

            //存储
            File batchFolder = new File(batchPath);
            long batchFreeSpace = batchFolder.getFreeSpace();
            double batchSpace = (double) batchFreeSpace / (1024 * 1024 * 1024);
            batchSpace = Double.parseDouble(df.format(batchSpace));
            log.info("系统存储路径剩余空间：" + batchSpace + " GB");

            String batchPathCheck = docServerConfig.getConfigString("destPathCheck");
            log.info("doc配置文件存储空间提醒阈值： " + batchPathCheck);
            double space = 10;
            if (BasicStringUtil.isNotNullString(batchPathCheck)) {
                space = Double.parseDouble(batchPathCheck);
            }
            double freeSpace = batchSpace - gdTotal;
            log.info("处理完归档包后预估系统存储路径剩余空间：" + freeSpace + " GB");

            if (freeSpace < space) {
                errMessage = "预计剩余存储空间不足" + space + "G,待拷贝共享磁盘中归档包共" + gdTotal + "GB,存储剩余空间：" + batchSpace + " GB,系统temp临时空间：" + tempSpace + " GB";
                log.error(errMessage);
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = "剩余存储空间检测异常: " + e.getMessage();
        }

        return errMessage;
    }

    public static String spaceCheckBeforeGuidang() {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp");
        String batchPath = docServerConfig.getConfigString("destPath");


        try {
            // 使用DecimalFormat保留两位小数
            DecimalFormat df = new DecimalFormat("#.##");

            //temp
            File tempFolder = new File(xmlPath);
            long tempFreeSpace = tempFolder.getFreeSpace();
            double tempSpace = (double) tempFreeSpace / (1024 * 1024 * 1024);
            tempSpace = Double.parseDouble(df.format(tempSpace));
            log.info("系统temp临时存储剩余空间：" + tempSpace + " GB");

            //存储
            File batchFolder = new File(batchPath);
            long batchFreeSpace = batchFolder.getFreeSpace();
            double batchSpace = (double) batchFreeSpace / (1024 * 1024 * 1024);
            batchSpace = Double.parseDouble(df.format(batchSpace));
            log.info("系统存储路径剩余空间：" + batchSpace + " GB");

            String batchPathCheck = docServerConfig.getConfigString("destPathCheck");
            log.info("doc配置文件存储空间提醒阈值： " + batchPathCheck);
            double space = 10;
            if (BasicStringUtil.isNotNullString(batchPathCheck)) {
                space = Double.parseDouble(batchPathCheck);
            }

            if (batchSpace < space || tempSpace < 1) {
                errMessage = "存储或应用temp剩余空间不足,存储剩余空间：" + batchSpace + " GB,应用temp剩余空间：" + tempSpace + " GB";
                log.error(errMessage);
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = "剩余存储空间检测异常: " + e.getMessage();
        }

        return errMessage;
    }


    /**
     * 计算给定文件路径的文件大小，并以GB为单位返回，结果保留两位小数。
     *
     * @param filePath 文件的完整路径
     * @return 文件大小，单位为GB，保留两位小数
     * @throws IOException 如果文件不存在或无法读取时抛出异常
     */
    public static double getFileSizeInGB(String filePath) throws IOException {
        // 获取文件大小，单位为字节
        long fileSizeInBytes = Files.size(Paths.get(filePath));

        // 转换为GB，1GB = 1024^3 B
        double fileSizeInGB = (double) fileSizeInBytes / Math.pow(1024, 3);

        // 使用DecimalFormat保留两位小数
        DecimalFormat df = new DecimalFormat("#.##");
        return Double.parseDouble(df.format(fileSizeInGB));
    }


    /**
     * 单笔预检测
     */
    public Map<String, String> detectionSingle(String childZipPathName, String batchNumber, Map<String, Object> xmlMap, DBExecuteTranMgr dbTran) {
        //解压文件
        String ywlsh = "";
        String ywlxdm = "";
        String ywlxmc;
        String datm;
        String code = "0";
        String message = "";
        //档案预检测
        ywlsh = String.valueOf(xmlMap.get("YWLSH"));
        ywlxdm = String.valueOf(xmlMap.get("YWLXDM"));
        ywlxmc = String.valueOf(xmlMap.get("YWLXMC"));
        datm = String.valueOf(xmlMap.get("DATM"));
        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh)) {
            DBTableField jieshouDetailTable = new DBTableField(dbTran, "ZAIXIAN_JIESHOU_DETAIL");
            jieshouDetailTable.setShowMessageFlag(true);
            //记录明细表
            if (dbTran.isExistsData("SELECT 1 FROM ZAIXIAN_JIESHOU WHERE BATCH_NUMBER = '" + batchNumber + "'")) {
                Map<String, String> jieshouDetailMap = new HashMap<>();
                jieshouDetailMap.put("BATCH_NUMBER", batchNumber);
                jieshouDetailMap.put("YWLSH", ywlsh);
                jieshouDetailMap.put("YWLXDM", ywlxdm);
                jieshouDetailMap.put("YWLXMC", ywlxmc);
                jieshouDetailMap.put("DATM", datm);
                jieshouDetailMap.put("DETECTION_RESULT", code);
                jieshouDetailMap.put("CHILD_ZIP_PATH", childZipPathName);
                String zaiXianId = dbTran.getFirstSQLFieldValue("SELECT ID FROM ZAIXIAN_JIESHOU_DETAIL  WHERE BATCH_NUMBER='" + batchNumber + "' AND YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "'");
                if (BasicStringUtil.isNullString(zaiXianId)) {
                    zaiXianId = dbTran.getSequence("S_ZAIXIAN_JIESHOU_DETAIL");
                    jieshouDetailMap.put("ID", zaiXianId);
                    if (!jieshouDetailTable.insert(jieshouDetailMap)) {
                        log.error("在线接收明细表新增数据失败===" + jieshouDetailTable.getRunSql());
                    }
                } else {
                    jieshouDetailMap.put("ID", zaiXianId);
                    if (!jieshouDetailTable.update(jieshouDetailMap)) {
                        log.error("在线接收明细表更新数据失败===" + jieshouDetailTable.getRunSql());
                    }
                }
            }
        } else {
            message = "业务流水号或业务类型代码为空值,ywlsh:" + ywlsh + ",ywlxdm:" + ywlxdm;
            log.error(message);
        }
        return null;
    }


    public String getJcbg(String jcbgId, String ywlsh, String lastPdf, String detectionType) {

        String filePathName;
        String localPath = BasicFileUtil.getMakeStandardFilePath("/datafiles/wz", BasicDateUtil.getCurrentDateString());
        String fileName = ywlsh + "-mx-" + UUID.randomUUID() + ".pdf";

        if (!BasicFileUtil.isExistFolder(localPath)) {
            if (!BasicFileUtil.makeDirectory(localPath)) {
                log.error("目录创建失败");
            }
        }
        //固化检测报告
        Map<String, String> flzlGdMap = new HashMap<>();
        flzlGdMap.put("YWLSH", ywlsh);
        flzlGdMap.put("ID", jcbgId);
        flzlGdMap.put("JCJD", detectionType);
        filePathName = BasicFileUtil.getMakeStandardFilePath(localPath, fileName);
        PdfTemplateField tmpField = PdfTemplateUtil.getTemplateFieldByCode("YJC_SXJC");
        File outFile = new File(filePathName);
        boolean bRet = tmpField.writePdfTemplateFile(outFile, flzlGdMap);
        if (bRet) {
            log.info("----PDF生成成功了，FIELD01:" + ywlsh + ";路径为：" + filePathName);
        } else {
            log.error("--------PDF生成失败了:" + tmpField.getMessage());
        }
        //固化检测报告错误清单
        String childFileName = ywlsh + "-err-" + UUID.randomUUID() + ".pdf";
        String childPdfName = BasicFileUtil.getMakeStandardFilePath(localPath, childFileName);
        PdfTemplateField childTmpField = PdfTemplateUtil.getTemplateFieldByCode("YJC_ERR_JCBGQD");
        File childOutFile = new File(childPdfName);
        boolean bRet1 = childTmpField.writePdfTemplateFile(childOutFile, flzlGdMap);
        if (bRet1) {
            log.info("----PDF生成成功了，FIELD01:" + ywlsh + ";路径为：" + childPdfName);
        } else {
            log.error("--------PDF生成失败了:" + childTmpField.getMessage());
        }

        if (bRet && bRet1) {
            log.info("---将检测明细和错误报告合成---");
            MergeToPdf pdfUtil = new MergeToPdf();
            pdfUtil.addPdfPath(filePathName);
            pdfUtil.addPdfPath(childPdfName);

            lastPdf = BasicFileUtil.getMakeStandardFilePath(localPath, ywlsh + "-" + UUID.randomUUID() + ".pdf");
            if (pdfUtil.vcPdfFile.size() > 0) {

                if (pdfUtil.mergePdfFile(lastPdf)) {
                    log.info("----PDF合成成功了--" + lastPdf);
//                    BasicFileUtil.deleteFile(filePathName);
//                    BasicFileUtil.deleteFile(childPdfName);
                } else {
                    log.error("--------PDF合成失败了");
                }
            }
        }
        return lastPdf;
    }
}
