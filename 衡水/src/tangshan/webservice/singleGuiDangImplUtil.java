package tangshan.webservice;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import tangshan.utils.FuncUtil;

import javax.activation.DataHandler;
import java.io.*;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;


public class singleGuiDangImplUtil {
    private Logger logger = Logger.getLogger(singleGuiDangImplUtil.class.getName());

    public static String getFile(File file) {
        if (file != null) {
            File[] f = file.listFiles();
            if (f != null) {
                for (int i = 0; i < f.length; i++) {
                    String retStr = getFile(f[i]);
                    if (retStr != null)
                        return retStr;
                }
            } else if ("FLZLGD.xml".equals(file.getName())) {
                String str = file.getParent();
                return str;
            }
        }
        return null;
    }

    public String getGuiDangResult(String ywlsh, String businessCode, DataHandler dataHandler) {
        Map<String, String> resultMap = new HashMap<>();
        try {
            this.logger.info("single-0001---测试阶段，记录业务系统传递的参数。上线时，请删除该日志：ywlsh:" + ywlsh + ";businessCode:" + businessCode);
            if (BasicStringUtil.isNotNullString(ywlsh, businessCode) && dataHandler != null) {
                if (getZipFileAndData(ywlsh, businessCode, dataHandler, resultMap)) {
                    resultMap.put("code", "1");
                    resultMap.put("message", "single-0002---接口处理成功！ywlsh:" + ywlsh);
                    this.logger.info("single-0002---接口处理成功！ywlsh:" + ywlsh);
                } else {
                    this.logger.error("single-0003---处理失败了！");
                    resultMap.put("code", "0");
                    if (resultMap.isEmpty())
                        resultMap.put("message", "single-0003---处理失败了！ywlsh:" + ywlsh);
                }
            } else {
                this.logger.error("single-0004---业务系统传递的参数，出现空值！ywlsh:" + ywlsh + ";businessCode:" + businessCode);
                resultMap.put("message", "single-0004---业务系统传递的参数，出现空值！ywlsh:" + ywlsh);
                resultMap.put("code", "0");
            }
        } catch (Exception e) {
            this.logger.error("single-0000----系统异常了！", e);
        }
        JSONObject jso = new JSONObject();
        jso.putAll(resultMap);
        return jso.toString();
    }

    private boolean getZipFileAndData(String ywlsh, String businessCode, DataHandler dataHandler, Map<String, String> resultMap) {
        boolean retFlag = false;
        String localPath = docServerConfig.getConfigString("debug.filepath");
        String zipTempLocalPath = BasicFileUtil.getMakeFilePath(localPath, "guidangTempZip", BasicDateUtil.getCurrentDateString());
        String zipName = ywlsh + "-" + businessCode + "-" + System.currentTimeMillis() + ".zip";
        if (makeZipFile(zipTempLocalPath, zipName, dataHandler, resultMap)) {
            if (doUnzipAndSaxXmlAndAppendFileUtil(zipTempLocalPath, zipName, resultMap)) {
                retFlag = true;
            } else {
                this.logger.error("single-0101---解压、解析、上传等相关操作失败了！");
                if (resultMap.isEmpty())
                    resultMap.put("message", "single-0101---解压、解析、上传等相关操作失败了！");
            }
        } else {
            this.logger.error("single-0009---生成zip文件失败了！");
            if (resultMap.isEmpty())
                resultMap.put("message", "single-0009---生成zip文件失败了！");
        }
        return retFlag;
    }

    public boolean doUnzipAndSaxXmlAndAppendFileUtil(String zipTempLocalPath, String zipName, Map<String, String> resultMap) {
        boolean retFlag = false;
        String zipPathName = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
        String localUnZipFolder = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName.replace(".zip", ""));
        if (unZipFile(zipPathName, localUnZipFolder, resultMap)) {
            File file = new File(localUnZipFolder);
            String localUnzipDestPath = getFile(file);
            Map xmlDataMap = getXmlData(localUnzipDestPath, resultMap);
            if (xmlDataMap != null) {
                DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
                String ywlxdm = (String) xmlDataMap.get("ywlxdm");
                GuiDangToVerifyBusinessCode verifyBusinessCode = new GuiDangToVerifyBusinessCode();
                boolean businessCode = verifyBusinessCode.verifyBusinessCode(ywlxdm);
                if (!businessCode) {
                    this.logger.info("业务类型代码：" + xmlDataMap.get("ywlxdm") + "自动添加业务类型代码失败");
                    return false;
                }
                String ajCode = getAjCode(xmlDataMap, dbTran);
                if (BasicStringUtil.isNotNullString(ajCode) &&
                        !deleteExistAjxxFile(ajCode, dbTran)) {
                    this.logger.error("single-0065---二次调用时，注释原档案数据失败了！zipPathName:" + zipPathName);
                    resultMap.put("message", "single-0065---二次调用时，注释原档案数据失败了！zipPathName:" + zipPathName);
                    return retFlag;
                }
                this.logger.info("业务类型代码：" + xmlDataMap.get("ywlxdm"));
                ajCode = createAjxxAjcode(xmlDataMap, dbTran);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    if (createJnxxAndAppendFile(xmlDataMap, ajCode, dbTran, localUnzipDestPath, resultMap)) {
                        retFlag = true;
                    } else {
                        this.logger.error("single-0005---创建目录并处理文件失败了！zipPathName:" + zipPathName);
                        if (resultMap.isEmpty())
                            resultMap.put("message", "single-0005---创建目录并处理文件失败了！zipPathName:" + zipPathName);
                    }
                } else {
                    this.logger.error("single-0006---创建档案失败了！zipPathName:" + zipPathName);
                    if (resultMap.isEmpty())
                        resultMap.put("message", "single-0006---创建档案失败了！zipPathName:" + zipPathName);
                }
            } else {
                this.logger.error("single-0007---解析zip文件中的xml文件失败了！zipPathName:" + zipPathName);
                if (resultMap.isEmpty())
                    resultMap.put("message", "single-0007---解析zip文件中的xml文件失败了！zipPathName:" + zipPathName);
            }
        } else {
            this.logger.error("single-0008---解压zip文件失败了！zipPathName:" + zipPathName);
            if (resultMap.isEmpty())
                resultMap.put("message", "single-0008---解压zip文件失败了！zipPathName:" + zipPathName);
        }
        return retFlag;
    }

    public boolean deleteExistAjxxFile(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        String bakSql = "update loan_main_ajxx set field01=field01 || '_bak',aj_type =aj_type || '_bak' ,bar_code = bar_code || '_bak',aj_name = aj_name || '_作废',aj_branch = aj_branch || '_bak' ,aj_scanbranch = aj_scanbranch || '_bak' where aj_code ='" + ajCode + "' ";
        if (dbTran.ExecuteUpdateOnlyoneSQL(bakSql)) {
            retFlag = true;
        } else {
            this.logger.error("注释原档案数据失败了！" + bakSql);
        }
        return retFlag;
    }

    private boolean createJnxxAndAppendFile(Map xmlDataMap, String ajCode, DBExecuteTranMgr dbTran, String localUnZipFolder, Map<String, String> resultMap) {
        boolean retFlag = false;
        docClient docClient = FuncUtil.getDocClient();
        if (docClient != null) {
            int flzlSize = ((Integer) xmlDataMap.get("flzlSize")).intValue();
            String jnxxNo = null;
            String jnxxName = null;
            String itemOrder = null;
            String defaultDocPages = null;
            String jnxxDate = null;
            String jnxxFileNum = null;
            String isMust = null;
            String jnxxUserCode = null;
            String fileType = null;
            for (int i = 0; i < flzlSize; i++) {
                jnxxNo = (String) xmlDataMap.get("mlbh-" + i);
                jnxxName = (String) xmlDataMap.get("mlmc-" + i);
                fileType = (String) xmlDataMap.get("cllb-" + i);
                itemOrder = (String) xmlDataMap.get("mlxh-" + i);
                defaultDocPages = (String) xmlDataMap.get("ycjys-" + i);
                jnxxDate = (String) xmlDataMap.get("cjrq-" + i);
                jnxxFileNum = (String) xmlDataMap.get("cjys-" + i);
                isMust = (String) xmlDataMap.get("sfbs-" + i);
                jnxxUserCode = (String) xmlDataMap.get("cjrygyh-" + i);
                if (BasicStringUtil.isNotNullString(jnxxNo, jnxxName, itemOrder, jnxxFileNum, isMust)) {
                    if (createJnxxData(ajCode, jnxxNo, jnxxName, itemOrder, defaultDocPages, jnxxDate, jnxxFileNum, isMust, jnxxUserCode, dbTran, fileType)) {
                        if (docClient.openDocument(ajCode, jnxxNo, 1)) {
                            String localFileUnZipFolder = BasicFileUtil.getMakeFilePath(localUnZipFolder, jnxxNo);
                            String fileName = null;
                            int flzlFileSize = ((Integer) xmlDataMap.get(jnxxNo + ".fileSize")).intValue();
                            if (flzlFileSize > 0) {
                                for (int k = 0; k < flzlFileSize; k++) {
                                    String tmpfileName = (String) xmlDataMap.get(jnxxNo + ".fileName" + k);
                                    String singData = "";
                                    if (tmpfileName.contains("||||")) {
                                        String[] names = tmpfileName.split("\\|\\|\\|\\|");
                                        fileName = names[0];
                                        singData = names[1];
                                    } else {
                                        fileName = tmpfileName;
                                    }
                                    System.out.println("fileName-------" + fileName + "---singData------" + singData);
                                    if (appendJnxxFile(localFileUnZipFolder, fileName, resultMap, docClient, xmlDataMap)) {
                                        if (updateJnxxFile(ajCode, jnxxNo, singData, dbTran)) {
                                            retFlag = true;
                                        } else {
                                            resultMap.put("message", "single-0011---更新加密串到文件中失败了！");
                                        }
                                    } else {
                                        this.logger.error("single-0010---文件上传失败了！");
                                        if (resultMap.isEmpty())
                                            resultMap.put("message", "single-0011---文件上传失败了！");
                                        retFlag = false;
                                        break;
                                    }
                                }
                            } else {
                                retFlag = true;
                            }
                            docClient.closeDocument();
                        } else {
                            this.logger.error("single-0011---文件上传前，打开文档失败了！aj_code:" + ajCode + ";jnxx_no:" + jnxxNo + ";message:" + docClient.getMessage());
                            resultMap.put("message", "single-0011---文件上传前，打开文档失败了！aj_code:" + ajCode + ";jnxx_no:" + jnxxNo + ";message:" + docClient.getMessage());
                        }
                    } else {
                        this.logger.error("single-0012---创建目录操作失败了，请检查sql。");
                        resultMap.put("message", "single-0012---创建目录操作失败了，请检查sql。");
                        retFlag = false;
                        break;
                    }
                } else {
                    this.logger.error("single-0013---xml中目录数据出现缺失，无法正常创建目录。xmlDataMap:" + xmlDataMap);
                    resultMap.put("message", "single-0013---xml中目录数据出现缺失，无法正常创建目录。");
                    retFlag = false;
                    break;
                }
                if (!retFlag) {
                    this.logger.error("single-0014---文件上传异常了！");
                    break;
                }
            }
            docClient.disConnectServer();
        } else {
            this.logger.error("single-0015---文档服务链接失败了！");
            resultMap.put("message", "single-0015---文档服务链接失败了！");
        }
        return retFlag;
    }

    private boolean updateJnxxFile(String ajCode, String jnxxNo, String signData, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        String pageNo = dbTran.getFirstSQLFieldValue("SELECT  MAX(PAGE_NO) FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' ");
        if (BasicStringUtil.isNotNullString(pageNo)) {
            dbTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_FILE SET SIGN_DATA='" + signData + "' WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "' AND PAGE_NO='" + pageNo + "'");
            retFlag = true;
        } else {
            this.logger.info("未找到ajCode:" + ajCode + ",jnxxNo:" + jnxxNo + "对应的JnxxFile");
        }
        return retFlag;
    }

    private boolean appendJnxxFile(String localUnZipFolder, String fileName, Map<String, String> resultMap, docClient docClient1, Map xmlDataMap) {
        boolean retFlag = false;
        docClient1.setFileDescUTF(fileName);
        String filePathName = BasicFileUtil.getMakeFilePath(localUnZipFolder, fileName);
        if (docClient1.appendFile(filePathName)) {
            retFlag = true;
        } else {
            retFlag = false;
            this.logger.info("single-0016---append文件失败:" + docClient1.getMessage() + ";field01:" + (String) xmlDataMap.get("ywlsh") + ";fileNamePath:" + filePathName);
            resultMap.put("message", "single-0016---append文件失败:" + docClient1.getMessage() + ";field01:" + (String) xmlDataMap.get("ywlsh") + ";fileNamePath:" + filePathName);
        }
        return retFlag;
    }

    private boolean createJnxxData(String ajCode, String jnxxNo, String jnxxName, String itemOrder, String defaultDocPages, String jnxxDate, String jnxxFileNum, String isMust, String jnxxUserCode, DBExecuteTranMgr dbTran, String fileType) {
        boolean retFlag = false;
        Map<String, String> jnxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_type,aj_branch from loan_main_ajxx where aj_code ='" + ajCode + "'");
        jnxxMap.put("JNXX_NO", jnxxNo);
        jnxxMap.put("JNXX_TITLE", jnxxName);
        jnxxMap.put("ITEM_ORDER", itemOrder);
        jnxxMap.put("JNXX_DATE", jnxxDate);
        jnxxMap.put("JNXX_PAGES", defaultDocPages);
        jnxxMap.put("JNXX_CUSTOM_ISNEED", isMust);
        jnxxMap.put("MODIFY_MAN", jnxxUserCode);
        jnxxMap.put("FILE_TYPE", fileType);
        if (dbTran.isExistsData("select aj_code from  where aj_code ='" + ajCode + "' and jnxx_no = " + jnxxNo + " ")) {
            retFlag = true;
        } else {
            String insertSql = "insert into  (AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_NO,JNXX_TITLE,ITEM_ORDER,JNXX_DATE,JNXX_PAGES,JNXX_CUSTOM_ISNEED,MODIFY_MAN,FILE_TYPE)  values ('{:AJ_CODE}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_NO}','{:JNXX_TITLE}','{:ITEM_ORDER}','{:JNXX_DATE}','{:JNXX_PAGES}','{:JNXX_CUSTOM_ISNEED}','{:MODIFY_MAN}','{:FILE_TYPE}')";
            insertSql = BasicParamString.getParseString(insertSql, jnxxMap);
            retFlag = dbTran.ExecuteUpdateOnlyoneSQL(insertSql);
            if (!retFlag)
                this.logger.error("single-0017---添加目录失败了，请检查：" + insertSql);
        }
        return retFlag;
    }

    private String createAjxxAjcode(Map xmlDataMap, DBExecuteTranMgr dbTran) {
        Map<Object, Object> ajDataMap = new HashMap<>();
        ajDataMap.put("user", xmlDataMap.get("czgyzh"));
        ajDataMap.put("mode", "scan");
        ajDataMap.put("AJ_SCANMAN", xmlDataMap.get("czgyzh"));
        ajDataMap.put("AJ_BRANCH", xmlDataMap.get("ywcsjgdm"));
        ajDataMap.put("AJ_SCANBRANCH", xmlDataMap.get("ywbljgdm"));
        ajDataMap.put("BUSINESS_CODE", xmlDataMap.get("ywlxdm"));
        ajDataMap.put("FLOW_CODE", "0");
        if ("000446".equals(xmlDataMap.get("ywlxdm"))) {
            xmlDataMap.put("ajtm", unsignedCharStringToByteArrayToString((String) xmlDataMap.get("ajtm")));
        }
        ajDataMap.put("AJ_NAME", xmlDataMap.get("ajtm"));
        ajDataMap.put("AJ_DATE", xmlDataMap.get("ywrq"));
        ajDataMap.put("BAR_CODE", xmlDataMap.get("datm"));
        ajDataMap.put("SOURCE_TYPE", xmlDataMap.get("blqd"));
        ajDataMap.put("IS_HAVEPAPER", xmlDataMap.get("sfclzz"));
        if (("000086".equals(ajDataMap.get("BUSINESS_CODE")) || "000343".equals(ajDataMap.get("BUSINESS_CODE"))) &&
                !"036".equals(xmlDataMap.get("tqyy")) && !"102".equals(xmlDataMap.get("tqyy")))
            ajDataMap.put("IS_HAVEPAPER", "0");
        ajDataMap.put("FIELD01", xmlDataMap.get("ywlsh"));
        ajDataMap.put("FIELD02", xmlDataMap.get("ywrq"));
        ajDataMap.put("FIELD03", xmlDataMap.get("ywlxdm"));
        ajDataMap.put("FIELD04", xmlDataMap.get("zjhm"));
        ajDataMap.put("FIELD05", xmlDataMap.get("dwzh"));
        ajDataMap.put("FIELD06", xmlDataMap.get("grzh"));
        ajDataMap.put("FIELD07", xmlDataMap.get("xm"));
        ajDataMap.put("FIELD08", xmlDataMap.get("dwmc"));
        ajDataMap.put("FIELD09", xmlDataMap.get("jkhtbh"));
        ajDataMap.put("FIELD10", xmlDataMap.get("dkzh"));
        ajDataMap.put("FIELD11", xmlDataMap.get("je"));
        ajDataMap.put("FIELD14", xmlDataMap.get("blqd"));
        ajDataMap.put("FIELD15", xmlDataMap.get("yhhb"));
        ajDataMap.put("FIELD16", xmlDataMap.get("lpbh"));
        ajDataMap.put("FIELD17", xmlDataMap.get("lpmc"));
        ajDataMap.put("FIELD18", xmlDataMap.get("xmbh"));
        ajDataMap.put("FIELD19", xmlDataMap.get("xmmc"));
        ajDataMap.put("FIELD20", xmlDataMap.get("kfsbh"));
        ajDataMap.put("FIELD21", xmlDataMap.get("kfsmc"));
        ajDataMap.put("FIELD22", xmlDataMap.get("ywlb"));
        ajDataMap.put("FIELD23", xmlDataMap.get("jkr"));
        ajDataMap.put("FIELD24", xmlDataMap.get("dkqx"));
        ajDataMap.put("FIELD25", xmlDataMap.get("dkksrq"));
        ajDataMap.put("FIELD26", xmlDataMap.get("dksxh"));
        ajDataMap.put("FIELD27", xmlDataMap.get("bgdd"));
        ajDataMap.put("FIELD29", xmlDataMap.get("slh"));
        ajDataMap.put("FIELD31", xmlDataMap.get("tqyy"));
        ajDataMap.put("FIELD32", xmlDataMap.get("fwlx"));
        ajDataMap.put("FIELD33", xmlDataMap.get("kjnd"));
        ajDataMap.put("FIELD34", xmlDataMap.get("jzpzh"));
        ajDataMap.put("FIELD35", xmlDataMap.get("jzrq"));
        ajDataMap.put("FIELD36", xmlDataMap.get("ksrq"));
        ajDataMap.put("FIELD37", xmlDataMap.get("jsrq"));
        ajDataMap.put("FIELD38", xmlDataMap.get("kmbh"));
        ajDataMap.put("FIELD39", xmlDataMap.get("pzbm"));
        ajDataMap.put("FIELD40", xmlDataMap.get("zhaiyao"));
        ajDataMap.put("FIELD41", xmlDataMap.get("jgfl"));
        ajDataMap.put("FIELD42", xmlDataMap.get("dhdm"));
        ajDataMap.put("FIELD43", xmlDataMap.get("xhdm"));
        ajDataMap.put("FIELD44", xmlDataMap.get("bblb"));
        ajDataMap.put("FIELD45", xmlDataMap.get("zhxz"));
        ajDataMap.put("FIELD46", xmlDataMap.get("tqyjhm"));
        ajDataMap.put("AJ_CUSTOM_ISNEED", "1");
        String ajDate = (String) xmlDataMap.get("ywrq");
        if (BasicStringUtil.isNullString(ajDate)) {
            this.logger.error("创建档案失败了！业务日期出现空值：" + xmlDataMap.get("ywrq"));
            return null;
        }
        ajDataMap.put("AJ_YEAR", ajDate.substring(0, 4));
        String ajCode = null;
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (ajxxJnxx.createDocument((String) xmlDataMap.get("ywlxdm"), ajDataMap, null)) {
            ajCode = ajxxJnxx.getAjCode();
            this.logger.info("single-0018----档案创建成功---aj_code:" + ajCode + ";field01:" + xmlDataMap.get("ywlsh"));
        } else {
            this.logger.error("single-0019---档案创建失败了：" + ajxxJnxx.getMessage());
        }
        return ajCode;
    }

    private String getAjCode(Map xmlDataMap, DBExecuteTranMgr dbTran) {
        String getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + xmlDataMap.get("ywlsh") + "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + xmlDataMap.get("ywlxdm") + "'))  ";
        return dbTran.getFirstSQLFieldValue(getAjCodesql);
    }

    private Map getXmlData(String localUnZipFolder, Map<String, String> resultMap) {
        String xmlName = "FLZLGD.xml";
        String xmlPathName = BasicFileUtil.getMakeFilePath(localUnZipFolder, xmlName);
        Map<Object, Object> xmlDataMap = new HashMap<>();
        try {
            if (BasicFileUtil.isExistFile(xmlPathName)) {
                SAXReader reader = new SAXReader();
                Document document = reader.read(new File(xmlPathName));
                if (document != null) {
                    if (document.selectSingleNode("/root/ywlsh") == null || document.selectSingleNode("/root/ywlxdm") == null || document.selectSingleNode("/root/datm") == null || document.selectSingleNode("/root/ywlxmc") == null || document.selectSingleNode("/root/ywrq") == null || document
                            .selectSingleNode("/root/czgyzh") == null || document.selectSingleNode("/root/ywbljgdm") == null || document.selectSingleNode("/root/ywcsjgdm") == null || document.selectSingleNode("/root/ajtm") == null || document
                            .selectSingleNode("/root/blqd") == null || document.selectSingleNode("/root/sfclzz") == null || document.selectSingleNode("/root/grzh") == null || document.selectSingleNode("/root/dwmc") == null || document
                            .selectSingleNode("/root/dwzh") == null || document.selectSingleNode("/root/xm") == null || document.selectSingleNode("/root/zjhm") == null || document.selectSingleNode("/root/jkhtbh") == null || document
                            .selectSingleNode("/root/je") == null || document.selectSingleNode("/root/yhhb") == null || document.selectSingleNode("/root/yhhbdm") == null || document.selectSingleNode("/root/lpbh") == null || document.selectSingleNode("/root/lpmc") == null || document
                            .selectSingleNode("/root/xmbh") == null || document.selectSingleNode("/root/xmmc") == null || document.selectSingleNode("/root/kfsbh") == null || document.selectSingleNode("/root/kfsmc") == null || document.selectSingleNode("/root/ywlb") == null || document
                            .selectSingleNode("/root/jkr") == null || document.selectSingleNode("/root/dkqx") == null || document.selectSingleNode("/root/dkksrq") == null || document.selectSingleNode("/root/dksxh") == null || document.selectSingleNode("/root/bgdd") == null || document
                            .selectSingleNode("/root/dkzh") == null || document.selectSingleNode("/root/slh") == null) {
                        this.logger.error("single-0020---文件路径：" + localUnZipFolder + "; 业务系统传递的zip包中的xml缺失标签：root下的标签缺失一个或多个ywlsh/ywlxdm/datm/ywlxmc/ywrq/czgyzh/ywbljgdm/ywcsjgdm/ajtm/blqd/sfclzz/grzh/dwmc/dwzh/xm/zjhm/jkhtbh/dkzh/je/yhhb/yhhbdm/lpbh/lpmc/xmbh/xmmc/kfsbh/kfsmc/ywlb/jkr/dkqx/dkksrq/dksxh/bgdd/slh");
                        return null;
                    }
                    String ywlsh = document.selectSingleNode("/root/ywlsh").getText().trim();
                    String ywlxdm = document.selectSingleNode("/root/ywlxdm").getText().trim();
                    String datm = document.selectSingleNode("/root/datm").getText().trim();
                    String ywlxmc = document.selectSingleNode("/root/ywlxmc").getText().trim();
                    String ywrq = document.selectSingleNode("/root/ywrq").getText().trim();
                    String czgyzh = document.selectSingleNode("/root/czgyzh").getText().trim();
                    String ywbljgdm = document.selectSingleNode("/root/ywbljgdm").getText().trim();
                    String ywcsjgdm = document.selectSingleNode("/root/ywcsjgdm").getText().trim();
                    String ajtm = document.selectSingleNode("/root/ajtm").getText().trim();
                    String blqd = document.selectSingleNode("/root/blqd").getText().trim();
                    String sfclzz = document.selectSingleNode("/root/sfclzz").getText().trim();
                    String grzh = document.selectSingleNode("/root/grzh").getText().trim();
                    String dwmc = document.selectSingleNode("/root/dwmc").getText().trim();
                    String dwzh = document.selectSingleNode("/root/dwzh").getText().trim();
                    String xm = document.selectSingleNode("/root/xm").getText().trim();
                    String zjhm = document.selectSingleNode("/root/zjhm").getText().trim();
                    String jkhtbh = document.selectSingleNode("/root/jkhtbh").getText().trim();
                    String dkzh = document.selectSingleNode("/root/dkzh").getText().trim();
                    String je = document.selectSingleNode("/root/je").getText().trim();
                    String yhhb = document.selectSingleNode("/root/yhhb").getText().trim();
                    String yhhbdm = document.selectSingleNode("/root/yhhbdm").getText().trim();
                    String lpbh = document.selectSingleNode("/root/lpbh").getText().trim();
                    String lpmc = document.selectSingleNode("/root/lpmc").getText().trim();
                    String xmbh = document.selectSingleNode("/root/xmbh").getText().trim();
                    String xmmc = document.selectSingleNode("/root/xmmc").getText().trim();
                    String kfsbh = document.selectSingleNode("/root/kfsbh").getText().trim();
                    String kfsmc = document.selectSingleNode("/root/kfsmc").getText().trim();
                    String ywlb = document.selectSingleNode("/root/ywlb").getText().trim();
                    String jkr = document.selectSingleNode("/root/jkr").getText().trim();
                    String dkqx = document.selectSingleNode("/root/dkqx").getText().trim();
                    String dkksrq = document.selectSingleNode("/root/dkksrq").getText().trim();
                    String dksxh = document.selectSingleNode("/root/dksxh").getText().trim();
                    String bgdd = document.selectSingleNode("/root/bgdd").getText().trim();
                    String slh = document.selectSingleNode("/root/slh").getText().trim();
                    String tqyy = document.selectSingleNode("/root/tqyy").getText().trim();
                    String fwlx = document.selectSingleNode("/root/fwlx").getText().trim();
                    String kjnd = document.selectSingleNode("/root/kjnd").getText().trim();
                    String jzpzh = document.selectSingleNode("/root/jzpzh").getText().trim();
                    String jzrq = document.selectSingleNode("/root/jzrq").getText().trim();
                    String ksrq = document.selectSingleNode("/root/ksrq").getText().trim();
                    String jsrq = document.selectSingleNode("/root/jsrq").getText().trim();
                    String kmbh = document.selectSingleNode("/root/kmbh").getText().trim();
                    String pzbm = document.selectSingleNode("/root/pzbm").getText().trim();
                    String zhaiyao = document.selectSingleNode("/root/zhaiyao").getText().trim();
                    String jgfl = document.selectSingleNode("/root/jgfl").getText().trim();
                    String dhdm = document.selectSingleNode("/root/dhdm").getText().trim();
                    String xhdm = document.selectSingleNode("/root/xhdm").getText().trim();
                    String bblb = document.selectSingleNode("/root/bblb").getText().trim();
                    String zhxz = document.selectSingleNode("/root/zhxz").getText().trim();
                    String tqyjhm = document.selectSingleNode("/root/tqyjhm").getText().trim();
                    xmlDataMap.put("ywlsh", ywlsh);
                    xmlDataMap.put("ywlxdm", ywlxdm);
                    xmlDataMap.put("datm", datm);
                    xmlDataMap.put("ywlxmc", ywlxmc);
                    xmlDataMap.put("ywrq", ywrq);
                    xmlDataMap.put("czgyzh", czgyzh);
                    xmlDataMap.put("ywbljgdm", ywbljgdm);
                    xmlDataMap.put("ywcsjgdm", ywcsjgdm);
                    xmlDataMap.put("ajtm", ajtm);
                    xmlDataMap.put("blqd", blqd);
                    xmlDataMap.put("sfclzz", sfclzz);
                    xmlDataMap.put("grzh", grzh);
                    xmlDataMap.put("dwmc", dwmc);
                    xmlDataMap.put("dwzh", dwzh);
                    xmlDataMap.put("xm", xm);
                    xmlDataMap.put("zjhm", zjhm);
                    xmlDataMap.put("jkhtbh", jkhtbh);
                    xmlDataMap.put("dkzh", dkzh);
                    xmlDataMap.put("je", je);
                    xmlDataMap.put("yhhb", yhhb);
                    xmlDataMap.put("yhhbdm", yhhbdm);
                    xmlDataMap.put("lpbh", lpbh);
                    xmlDataMap.put("lpmc", lpmc);
                    xmlDataMap.put("xmbh", xmbh);
                    xmlDataMap.put("xmmc", xmmc);
                    xmlDataMap.put("kfsbh", kfsbh);
                    xmlDataMap.put("kfsmc", kfsmc);
                    xmlDataMap.put("ywlb", ywlb);
                    xmlDataMap.put("jkr", jkr);
                    xmlDataMap.put("dkqx", dkqx);
                    xmlDataMap.put("dkksrq", dkksrq);
                    xmlDataMap.put("dksxh", dksxh);
                    xmlDataMap.put("bgdd", bgdd);
                    xmlDataMap.put("slh", slh);
                    xmlDataMap.put("tqyy", tqyy);
                    xmlDataMap.put("fwlx", fwlx);
                    xmlDataMap.put("kjnd", kjnd);
                    xmlDataMap.put("jzpzh", jzpzh);
                    xmlDataMap.put("jzrq", jzrq);
                    xmlDataMap.put("ksrq", ksrq);
                    xmlDataMap.put("jsrq", jsrq);
                    xmlDataMap.put("kmbh", kmbh);
                    xmlDataMap.put("pzbm", pzbm);
                    xmlDataMap.put("zhaiyao", zhaiyao);
                    xmlDataMap.put("jgfl", jgfl);
                    xmlDataMap.put("dhdm", dhdm);
                    xmlDataMap.put("xhdm", xhdm);
                    xmlDataMap.put("bblb", bblb);
                    xmlDataMap.put("zhxz", zhxz);
                    xmlDataMap.put("tqyjhm", tqyjhm);
                    List<Element> flzlList = document.selectNodes("/root/docs/doc");
                    List<Element> fileList = null;
                    Element flzlElement = null;
                    Element fileElement = null;
                    String mlxh = null;
                    String ycjys = null;
                    String cllb = null;
                    String mlmc = null;
                    String mlbh = null;
                    String cjrq = null;
                    String cjys = null;
                    String sfbs = null;
                    String cjrygyh = null;
                    String fileName = null;
                    xmlDataMap.put("flzlSize", Integer.valueOf(flzlList.size()));
                    for (int i = 0; i < flzlList.size(); i++) {
                        flzlElement = flzlList.get(i);
                        mlxh = flzlElement.elementTextTrim("mlxh");
                        ycjys = flzlElement.elementTextTrim("ycjys");
                        cllb = flzlElement.elementTextTrim("cllb");
                        mlmc = flzlElement.elementTextTrim("mlmc");
                        mlbh = flzlElement.elementTextTrim("mlbh");
                        cjrq = flzlElement.elementTextTrim("cjrq");
                        cjys = flzlElement.elementTextTrim("cjys");
                        sfbs = flzlElement.elementTextTrim("sfbs");
                        cjrygyh = flzlElement.elementTextTrim("cjrygyh");
                        xmlDataMap.put("mlxh-" + i, mlxh);
                        xmlDataMap.put("ycjys-" + i, ycjys);
                        xmlDataMap.put("cllb-" + i, cllb);
                        xmlDataMap.put("mlmc-" + i, mlmc);
                        xmlDataMap.put("mlbh-" + i, mlbh);
                        xmlDataMap.put("cjrq-" + i, cjrq);
                        xmlDataMap.put("cjys-" + i, cjys);
                        xmlDataMap.put("sfbs-" + i, sfbs);
                        xmlDataMap.put("cjrygyh-" + i, cjrygyh);
                        fileList = flzlElement.selectNodes("images/wjmc");
                        if (fileList == null || fileList.isEmpty()) {
                            this.logger.info("该目录为空目录！ywlsh：" + ywlsh + ";mlbh：" + mlbh);
                            xmlDataMap.put(mlbh + ".fileSize", Integer.valueOf(0));
                        } else {
                            xmlDataMap.put(mlbh + ".fileSize", Integer.valueOf(fileList.size()));
                            for (int j = 0; j < fileList.size(); j++) {
                                fileElement = fileList.get(j);
                                fileName = fileElement.getTextTrim();
                                xmlDataMap.put(mlbh + ".fileName" + j, fileName);
                            }
                        }
                    }
                } else {
                    this.logger.error("single-0021---该xml文件异常，无法解析xmlPathName：" + xmlPathName);
                }
            } else {
                this.logger.error("single-0022---未找到正确的xml文件，xmlPathName：" + xmlPathName);
                resultMap.put("message", "single-0022---未找到正确的xml文件，xmlPathName：" + xmlPathName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("single-0023--------解析txt文件失败-----", e);
            return null;
        }
        return xmlDataMap;
    }

    private boolean unZipFile(String zipPathName, String localUnZipFolder, Map<String, String> resultMap) {
        boolean retFlag = false;
        try {
            File srcFile = new File(zipPathName);
            if (srcFile.exists()) {
                ZipInputStream zIn = new ZipInputStream(new FileInputStream(srcFile));
                ZipEntry entry = null;
                File file = null;
                while ((entry = zIn.getNextEntry()) != null) {
                    if (!entry.isDirectory()) {
                        file = new File(localUnZipFolder, entry.getName());
                        if (!file.exists())
                            (new File(file.getParent())).mkdirs();
                        OutputStream out = new FileOutputStream(file);
                        BufferedOutputStream bos = new BufferedOutputStream(out);
                        int len = -1;
                        byte[] buf = new byte[1024];
                        while ((len = zIn.read(buf)) != -1)
                            bos.write(buf, 0, len);
                        bos.close();
                        out.close();
                        retFlag = true;
                    }
                }
            } else {
                this.logger.error("single-0024---待解压文件并不存在，filePathName:" + zipPathName);
                resultMap.put("message", "single-0024---待解压文件并不存在！");
            }
        } catch (Exception e) {
            e.printStackTrace();
            this.logger.error("single-0025---解压文件异常了！路径：" + zipPathName + "!!!", e);
            resultMap.put("message", "single-0025---解压文件异常了！");
        }
        return retFlag;
    }

    private boolean makeZipFile(String zipTempLocalPath, String zipName, DataHandler dataHandler, Map<String, String> resultMap) {
        if (!BasicFileUtil.isExistFolder(zipTempLocalPath) &&
                !BasicFileUtil.makeDirectory(zipTempLocalPath)) {
            this.logger.error("single-0026---将dataHandler转zip包前，生成临时存放路径失败了！");
            resultMap.put("message", "single-0026---将dataHandler转zip包前，生成临时存放路径失败了！");
            return false;
        }
        String destZipFilePath = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
        getZipFromHandle(destZipFilePath, dataHandler);
        if (BasicFileUtil.isExistFile(destZipFilePath))
            return true;
        this.logger.error("生成zip文件失败了！");
        resultMap.put("message", "生成zip文件失败了！");
        return false;
    }

    public String getZipFromHandle(String destZipFilePath, DataHandler dataHandler) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            File fileSave = new File(destZipFilePath);
            in = dataHandler.getInputStream();
            out = new FileOutputStream(fileSave);
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
            this.logger.error("batch---0017---dataHandler 路径错误!!,生成zip异常001", e);
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                    in = null;
                }
                if (out != null) {
                    out.close();
                    out = null;
                }
            } catch (IOException e) {
                e.printStackTrace();
                this.logger.error("batch---0017---文件流关闭异常,生成zip异常002", e);
                return null;
            }
        }
        return destZipFilePath;
    }


    public static String unsignedCharStringToByteArrayToString(String hexString) {
        byte[] bytes = new byte[hexString.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int index = i * 2;
            bytes[i] = (byte) ((Character.digit(hexString.charAt(index), 16) << 4)
                    + Character.digit(hexString.charAt(index + 1), 16));
        }
        return new String(bytes, Charset.forName("GBK"));
    }
}
