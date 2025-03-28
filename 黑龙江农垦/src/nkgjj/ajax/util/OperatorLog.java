package nkgjj.ajax.util;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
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

/*
 * 本类型用来处理档案操作日志并进行上传
 */
public class OperatorLog {
    private static final Logger log = Logger.getLogger(OperatorLog.class.getName());
    //操作日志固化代码
    static String operLogCode = "CZRZ";
    //操作日志固化数据表
    static String formTableName = "BS_OPER_LOG_MX";



    public boolean RecordsOperatorLog(String ajCode, String field01, String businessCode, String jnxxNo, String xmlBase) {
        Boolean flag = false;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(OperatorLog.class.getName());
        //将操作记录信息的xml文件的base64串转文件，获取xml内数据插入表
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
            if (decoderBase64File(xmlBase,fullPath)){
                if (BasicFileUtil.isExistFile(fullPath)) {
                    if (getDataFromXml(dbTran,fullPath)){
                        flag=true;
                    }else {
                        log.error("操作日志数据记录表失败");
                    }
                }else {
                    log.error("xml文件不存在，fullPath：" + fullPath + "");
                }
            }else {
                log.error("base64转文件失败，请检查base字符串，fullPath：" + fullPath + "");
            }

        } else {
            log.error("文件夹创建失败，filePath：" + filePath + "");
        }



        if (flag) {
            flag = false;
            log.info("---本档案操作留痕固化数据全部插入完毕，下面开始进行固化---");
            String fileName = UUID.randomUUID().toString() + ".pdf";
            String localPath = BasicFileUtil.getMakeFilePath(FuncUtil.getRootPath(), "temp", ajCode, field01 + "_czrz");
            Map xmlDataMap = new HashMap();
            xmlDataMap.put("FIELD01", field01);
            xmlDataMap.put("BUSINESS_CODE", businessCode);
            xmlDataMap.put("FILE_TYPE", operLogCode);
            if (FuncUtil.getPdfFile(dbTran, localPath, fileName, xmlDataMap)) {
                log.info("---生成pdf文件成功，下面进行签章");
                String newPdfFileName = "signStamp" + UUID.randomUUID() + ".pdf";
                String newPdfPath = BasicFileUtil.getMakeFilePath(localPath, newPdfFileName);
                //shoumian
                FuncUtil certPic = new FuncUtil();
                //暂时不签章，先测试生成操作记录留痕文件
//                if (certPic.certreocrd(dbTran, BasicFileUtil.getMakeFilePath(localPath, fileName), newPdfPath, jnxxNo)) {
                    log.info("---签章成功，下面上传文件---");
                    String fileDesc = "operLog";
//                    if (FuncUtil.appendAjxxFile(dbTran, ajCode, jnxxNo, newPdfFileName, fileDesc, localPath)) {
                        if (FuncUtil.appendAjxxFile(dbTran, ajCode, jnxxNo, fileName, fileDesc, localPath)) {

                            flag = true;
                        log.info("***文件上传成功，操作留痕记录完成***");
                    } else {
                        log.error("###文件上传失败！");
                    }
//                }else {
//                    log.info("---签章失败---");
//                }

            } else {
                log.error("生成pdf文件失败");
            }
        }

        return flag;
    }


    public static boolean getDataFromXml(DBExecuteTranMgr dbTran, String fullPath) {
        boolean flag = false;
        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(fullPath);
        } catch (DocumentException localDocumentException) {
            localDocumentException.printStackTrace();
        }
        String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
        String business_code = document.selectSingleNode("/flzlGD/business_code").getText().trim();
        List formList = document.selectNodes("/flzlGD/jilu");


        String selectFormSql = "SELECT ID FROM "+formTableName+" WHERE FIELD01='" + field01+ "'  AND BUSINESS_CODE ='" + business_code+ "'";
        String updateFormSql = "UPDATE "+formTableName+" SET FIELD01='" + field01 + "-BAK' WHERE FIELD01='" + field01+ "'  AND BUSINESS_CODE ='" + business_code+ "'";

        if (BasicStringUtil.isNotNullString(dbTran.getFirstSQLFieldValue(selectFormSql))) {
            if (dbTran.ExecuteUpdateSQL(updateFormSql)>0) {
                log.info("------历史数据作废");
            } else {
                log.info("-----进行数据库记录更新操作失败了，失败的sql为：" + updateFormSql);
            }
        }
        Element formElement;
        int formDataNum;
        DbFieldSqlUtil dbFieldForm;
        for (int j = 0;j < formList.size();j++){
            formElement = (Element) formList.get(j);
            formDataNum= formElement.elements().size();

            dbFieldForm = new DbFieldSqlUtil(formTableName, "ID");
            String idForm = dbTran.getSequence("S_" + formTableName);
            dbFieldForm.addInsertField(new DbField("ID", idForm));
            dbFieldForm.addInsertField(new DbField("FIELD01", field01));
            dbFieldForm.addInsertField(new DbField("BUSINESS_CODE", business_code));

            String formColName = "";
            String formColValue = "";

            for (int k = 1; k <= formDataNum; k++) {
                formColName = "jilu" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                formColValue = "jilu" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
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
