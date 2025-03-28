package dygjj.webservice;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import dygjj.webservice.util.WebserviceUtil;
import org.apache.log4j.Logger;

import javax.activation.DataHandler;
import java.util.HashMap;
import java.util.Map;

public class docAjxxJnxxUploadServiceUtil {
    Logger logger = Logger.getLogger(getClass());
    String message = "";

    public String docUpload(DataHandler gdsj) {
        logger.info("进入德阳公积金归档zip接收接口...");

        boolean flag = false;

        if (gdsj != null) {
            WebserviceUtil util = new WebserviceUtil();
            DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(docAjxxJnxxUploadServiceUtil.class.getName());

            String zipFilePath = util.getZipFile(gdsj);
            if (BasicStringUtil.isNotNullString(zipFilePath) && BasicFileUtil.isExistFile(zipFilePath) && BasicFileUtil.getFileSize(zipFilePath) > 0) {
                String destDir = BasicStringUtil.cutRightString(zipFilePath, ".zip".length());
                BasicFileUtil.makeDirectory(destDir);

                logger.info("zipFilePath:" + zipFilePath + "    destDir:" + destDir);

                if (util.unZip(zipFilePath, destDir, "utf-8")) {
                    Map<String, Object> xmlMap = util.getAjxxMapFromXml(BasicFileUtil.getMakeStandardFilePath(destDir, "FLZLGD.xml"));
                    logger.info(xmlMap);

                    String ajType = util.getAjTypeFromBusiness(dbTranMgr, (String) xmlMap.get("YWLXDM"));
                    if (BasicStringUtil.isNotNullString(ajType)) {
                        String ajDate = (String) xmlMap.get("YWRQ");
                        String ajYear = ajDate.substring(0, 4);

                        synchronized (ajYear + ajType) {
                            String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
                            ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");

                            xmlMap.put("AJ_NO", ajNo);
                        }

                        xmlMap.put("AJ_TYPE", ajType);

                        if (dbTranMgr.beginTran(docAjxxJnxxUploadServiceUtil.class.getName())) {
                            if (util.addAjxx(dbTranMgr, xmlMap)) {
                                flag = true;
                            } else {
                                flag = false;
                                message = util.getMessage();
                                logger.info("message:" + message);
                            }
                        }

                        if (flag) {
                            dbTranMgr.commitTran();

                            if (util.appendFile(dbTranMgr, xmlMap, destDir)) {
                                flag = true;
                                message = "文件归档成功！";
                            } else {
                                message = "文件上传失败！";
                                flag = false;
                            }

                            //BasicFileUtil.deleteFolder(destDir);
                            //BasicFileUtil.deleteFile(zipFilePath);
                        } else {
                            dbTranMgr.rollbackTran();
                        }
                    } else {
                        message = "该档案类型代码【" + xmlMap.get("YWLXDM") + "】未配置！";
                    }
                } else {
                    message = "归档文件压缩包解压失败！";
                }
            } else {
                message = "归档文件转压缩包失败！";
            }

        } else if (gdsj == null) {
            message = "归档数据为空！";
        }

        Map resultMap = new HashMap();
        resultMap.put("message", message);
        if (flag) {
            resultMap.put("code", "1");
        } else {
            resultMap.put("code", "0");
        }

        return BasicJsonUtil.getJsonFromMap(resultMap);
    }
}