package nkgjj.ajax.util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import net.sf.json.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.BufferedOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class keyinfoLog {
    private static final Logger log = Logger.getLogger(keyinfoLog.class.getName());

    //关键信息固化代码
    public boolean RecordsOperatorLog(String ajCode, String field01, String businessCode, String jnxxNo, List uuidList) {
        Boolean flag = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(keyinfoLog.class.getName());

        for (int i = 0; i < uuidList.size(); i++) {
            String uuid = (String) uuidList.get(i);
            String requestData = "";
            if (BasicStringUtil.isNotNullString(uuid)) {
                //请求业务系统获取业务档案相关联uuid
                Map postMap = new HashMap();
                Map xmlDataMap = new HashMap();

                postMap.put("ywlsh", field01);
                postMap.put("ywlxdm", businessCode);
                postMap.put("yw_uuid", uuid);

                try {
                    requestData = SignBaowenUtil.doPost("http://10.51.11.40:9080/wldwfsp/0000/wl/gjjsysteminterfaceywbwgjxxgl", postMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (requestData != null) {
                    Map requestDataMap = JSONObject.fromObject(requestData);
                    String code = (String) requestDataMap.get("code");
                    String message = (String) requestDataMap.get("message");
                    String xmlBase64 = (String) requestDataMap.get("baowen_gjxx");

                    if ("1".equals(code)) {
                        String xmlName = field01 + BasicStringUtil.getRandomString(4) + ".xml";
                        String filePath = BasicFileUtil.getMakeFilePath(BusinessUtil.getRootTempPath(), BasicDateUtil.getCurrentDateString(), field01);
                        // 始新建目录
                        String fullPath = BasicFileUtil.getMakeFilePath(filePath, xmlName);
                        boolean pdfPathFlag = false;

                        if (BasicFileUtil.isExistFolder(filePath)) {
                            pdfPathFlag = true;
                        } else {
                            pdfPathFlag = BasicFileUtil.makeDirectory(filePath);
                        }
                        if (pdfPathFlag) {
                            if (decoderBase64File(xmlBase64, fullPath)) {
                                if (BasicFileUtil.isExistFile(fullPath)) {
                                    if (getDataFromXml(dbTran, fullPath, xmlDataMap)) {
                                        flag = true;
                                    } else {
                                        log.error("关键信息数据记录表失败");
                                    }
                                } else {
                                    log.error("xml文件不存在，fullPath：" + fullPath + "");
                                }
                            } else {
                                log.error("base64转文件失败，请检查base字符串，fullPath：" + fullPath + "");
                            }

                        } else {
                            log.error("文件夹创建失败，filePath：" + filePath + "");
                        }
                    }

                }

                if (flag) {
					flag=false;
                    String fileName = UUID.randomUUID().toString() + ".pdf";
                    String localPath = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", ajCode, field01 + "_keyinfo");

                    if (FuncUtil.getPdfFile(dbTran, localPath, fileName, xmlDataMap)) {
                        log.info("---生成pdf文件成功，下面进行签章");
                        String newPdfFileName = "signStamp" + UUID.randomUUID() + ".pdf";
                        String newPdfPath = BasicFileUtil.getMakeFilePath(localPath, newPdfFileName);
						String PdfPath = BasicFileUtil.getMakeFilePath(localPath, fileName);
                        FuncUtil certPic = new FuncUtil();
                        if (certPic.signPdf(dbTran, BasicFileUtil.getMakeFilePath(localPath, fileName), localPath,newPdfFileName, jnxxNo)) {
                            log.info("---签章成功，下面上传文件---");
                            String fileDesc = "keyInfoLog";
                            if (FuncUtil.appendAjxxFile(dbTran, ajCode, jnxxNo, newPdfFileName, fileDesc, localPath)) {
                                flag = true;
                                log.info("***文件上传成功，关键信息留痕记录完成***");
                            } else {
                                log.error("###文件上传失败！");
                            }
                            //}
                        }else {
                            log.info("---签章失败---");
                        }
                    } else {
                        log.error("生成pdf文件失败");
                    }
                }


            }

        }

        return flag;
    }

    public static boolean getDataFromXml(DBExecuteTranMgr dbTran, String fullPath, Map xmlDataMap) {
        boolean flag = false;


        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(fullPath);
        } catch (DocumentException localDocumentException) {
            localDocumentException.printStackTrace();
            log.error("读取xml配置文件失败");
        }


        String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
        String business_code = document.selectSingleNode("/flzlGD/business_code").getText().trim();
        String file_type = document.selectSingleNode("/flzlGD/file_type").getText().trim();
        List data_list = document.selectNodes("/flzlGD/data");
        List bs_data_list = document.selectNodes("/flzlGD/data/bs_data");

        String formTableName = file_type + "_form";


        xmlDataMap.put("FIELD01", field01);
        xmlDataMap.put("BUSINESS_CODE", business_code);
        xmlDataMap.put("FILE_TYPE", file_type);


        int dataNum = 0;
        Element flzlElement = (Element) data_list.get(0);
        dataNum = flzlElement.elements().size();
        DbFieldSqlUtil dbField = new DbFieldSqlUtil(file_type, "ID");
        dbField.addInsertField(new DbField("FIELD01", (String) xmlDataMap.get("FIELD01")));
        dbField.addInsertField(new DbField("BUSINESS_CODE", (String) xmlDataMap.get("BUSINESS_CODE")));
        dbField.addInsertField(new DbField("FILE_TYPE", (String) xmlDataMap.get("FILE_TYPE")));

        String id = dbTran.getSequence("S_" + file_type);
        log.info("------------------------插入ID-----------------------------" + id);
        dbField.addInsertField(new DbField("ID", id));

        String colName = "";
        String colValue = "";

        for (int i = 1; i <= dataNum; i++) {
            colName = "data_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            colValue = "data_" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");

            if (!(flzlElement.elementTextTrim(colValue)==null)){
                dbField.addInsertField(new DbField(colName, flzlElement.elementTextTrim(colValue)));
            }
        }

        String insertSql = dbField.getInsertSql();
        log.info("获取到的插入sql为:" + insertSql);
        String selectSql = "SELECT ID FROM " + file_type + " WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";
        String updateSql = "UPDATE " + file_type + " SET FIELD01='" + xmlDataMap.get("FIELD01") + "-BAK', BUSINESS_CODE='" + xmlDataMap.get("BUSINESS_CODE") + "-BAK' WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";

        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectSql))) {
            if (dbTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                log.info("------历史数据作废");
            } else {
                log.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateSql);
            }
        }
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            log.info("------记录签字固化数据成功了");
            xmlDataMap.put("ID", id);
            flag = true;
        } else {
            log.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertSql);
            flag = false;
        }


        //表格区数据
        if (bs_data_list.size() > 0) {

            Element formElement;
            int formDataNum;
            DbFieldSqlUtil dbFieldForm;

            String selectFormSql = "SELECT ID FROM " + formTableName + " WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";
            String updateFormSql = "UPDATE " + formTableName + " SET FIELD01='" + xmlDataMap.get("FIELD01") + "-BAK', BUSINESS_CODE='" + xmlDataMap.get("BUSINESS_CODE") + "-BAK' WHERE FIELD01='" + xmlDataMap.get("FIELD01") + "'  AND BUSINESS_CODE ='" + xmlDataMap.get("BUSINESS_CODE") + "' AND FILE_TYPE = '" + xmlDataMap.get("FILE_TYPE") + "'";


            if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectFormSql))) {
                if (dbTran.ExecuteUpdateSQL(updateFormSql) > 0) {
                    log.info("------历史数据作废");
                } else {
                    log.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateFormSql);
                }
            }
            for (int j = 0; j < bs_data_list.size(); j++) {
                formElement = (Element) bs_data_list.get(j);
                formDataNum = formElement.elements().size();

                dbFieldForm = new DbFieldSqlUtil(formTableName, "ID");
                String idForm = dbTran.getSequence("S_" + formTableName);
                dbFieldForm.addInsertField(new DbField("ID", idForm));
                dbFieldForm.addInsertField(new DbField("FIELD01", (String) xmlDataMap.get("FIELD01")));
                dbFieldForm.addInsertField(new DbField("BUSINESS_CODE", (String) xmlDataMap.get("BUSINESS_CODE")));
                dbFieldForm.addInsertField(new DbField("FILE_TYPE", (String) xmlDataMap.get("FILE_TYPE")));


                String formColName = "";
                String formColValue = "";

                for (int k = 1; k <= formDataNum; k++) {
                    formColName = "bs_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    formColValue = "bs_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                    dbFieldForm.addInsertField(new DbField(formColName, formElement.elementTextTrim(formColValue)));
                }

                String insertFormSql = dbFieldForm.getInsertSql();
                log.info("获取到的表格区插入sql为:" + insertFormSql);


                if (dbTran.ExecuteUpdateOnlyoneSQL(insertFormSql)) {
                    log.info("------记录签字固化数据成功了");
                    flag = true;
                } else {
                    log.info("-----进行数据库记录插入操作失败了，失败的sql为：" + insertFormSql);
                    flag = false;
                    break;
                }
            }

        }


        return flag;
    }


    public static boolean decoderBase64File(String base64String, String outFilePath) {
        BufferedOutputStream out = null;
        try {
            out = new BufferedOutputStream(new FileOutputStream(outFilePath));
            out.write(Base64.decodeBase64(base64String));
            out.flush();
            out.close();
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        return false;
    }
}
