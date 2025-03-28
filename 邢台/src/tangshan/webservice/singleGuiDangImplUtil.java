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
                    if (retStr != null) {
                        return retStr;
                    }
                }
            } else {
                if ("FLZLGD.xml".equals(file.getName())) {
                    String str = file.getParent();
                    return str;
                }
            }
        }
        return null;
    }

    public String getGuiDangResult(String ywlsh, String businessCode, DataHandler dataHandler) {
        Map resultMap = new HashMap();

        try {
            logger.info("single-0001---测试阶段，记录业务系统传递的参数。上线时，请删除该日志：ywlsh:" + ywlsh + ";businessCode:" + businessCode);

            // 判断空
            if (BasicStringUtil.isNotNullString(ywlsh, businessCode) && dataHandler != null) {
                // 接收zip包并解析处理
                if (getZipFileAndData(ywlsh, businessCode, dataHandler, resultMap)) {
                    resultMap.put("code", "1");
                    resultMap.put("message", "single-0002---接口处理成功！ywlsh:" + ywlsh);
                    logger.info("single-0002---接口处理成功！ywlsh:" + ywlsh);
                } else {
                    logger.error("single-0003---处理失败了！");
                    resultMap.put("code", "0");
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "single-0003---处理失败了！ywlsh:" + ywlsh);
                    }
                }

            } else {
                logger.error("single-0004---业务系统传递的参数，出现空值！ywlsh:" + ywlsh + ";businessCode:" + businessCode);
                resultMap.put("message", "single-0004---业务系统传递的参数，出现空值！ywlsh:" + ywlsh);
                resultMap.put("code", "0");
            }
        } catch (Exception e) {
            logger.error("single-0000----系统异常了！", e);
        }

        JSONObject jso = new JSONObject();
        jso.putAll(resultMap);
        return jso.toString();
    }

    private boolean getZipFileAndData(String ywlsh, String businessCode, DataHandler dataHandler, Map resultMap) {

        boolean retFlag = false;
        // 准备zip生成的路径及名称
        String localPath = docServerConfig.getConfigString("debug.filepath");
        String zipTempLocalPath = BasicFileUtil.getMakeFilePath(localPath, "guidangTempZip", BasicDateUtil.getCurrentDateString());
        String zipName = ywlsh + "-" + businessCode + "-" + System.currentTimeMillis() + ".zip";
        // 生成zip
        if (makeZipFile(zipTempLocalPath, zipName, dataHandler, resultMap)) {
            //
            if (doUnzipAndSaxXmlAndAppendFileUtil(zipTempLocalPath, zipName, resultMap)) {
                retFlag = true;
            } else {
                logger.error("single-0101---解压、解析、上传等相关操作失败了！");
                if (resultMap.isEmpty()) {
                    resultMap.put("message", "single-0101---解压、解析、上传等相关操作失败了！");
                }
            }

        } else {
            logger.error("single-0009---生成zip文件失败了！");
            if (resultMap.isEmpty()) {
                resultMap.put("message", "single-0009---生成zip文件失败了！");
            }
        }

        return retFlag;
    }

    public boolean doUnzipAndSaxXmlAndAppendFileUtil(String zipTempLocalPath, String zipName, Map resultMap) {
        boolean retFlag = false;

        // *--------------------------------------------------------------------------------------------------------------
        // 解压zip文件
        String zipPathName = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
        String localUnZipFolder = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName.replace(".zip", ""));
        if (unZipFile(zipPathName, localUnZipFolder, resultMap)) {

//			//解压以后，文件所在的位置，并不在根目录下，而是在内部的一层文件中，所以需要重新改动 文件指向路径。

//			System.out.println("-------11---------:"+localUnZipFolder);

            File file = new File(localUnZipFolder);
            String localUnzipDestPath = getFile(file);

//			System.out.println("-------22---------:"+localUnzipDestPath);

            // 解析xml
            Map xmlDataMap = getXmlData(localUnzipDestPath, resultMap);
//			System.out.println("-----------------33-------------------:"+xmlDataMap);
            if (xmlDataMap != null) {
                DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

                String ywlxdm = (String)xmlDataMap.get("ywlxdm");
                GuiDangToVerifyBusinessCode verifyBusinessCode = new GuiDangToVerifyBusinessCode();
                boolean businessCode = verifyBusinessCode.verifyBusinessCode(ywlxdm);
                if (!businessCode) {
                    logger.info("业务类型代码：" + xmlDataMap.get("ywlxdm") + "自动添加业务类型代码失败");
                    return false;
                }

                // 先删除档案。
                String ajCode = getAjCode(xmlDataMap, dbTran);
                if (BasicStringUtil.isNotNullString(ajCode)) {
                    if (!deleteExistAjxxFile(ajCode, dbTran)) {
                        logger.error("single-0065---二次调用时，注释原档案数据失败了！zipPathName:" + zipPathName);
                        resultMap.put("message", "single-0065---二次调用时，注释原档案数据失败了！zipPathName:" + zipPathName);
                        return retFlag;
                    }
                }

                logger.info("业务类型代码：" + xmlDataMap.get("ywlxdm"));
                // 再创建档案
                ajCode = createAjxxAjcode(xmlDataMap, dbTran);

                if (BasicStringUtil.isNotNullString(ajCode)) {
                    // 创建目录并处理文件
                    if (createJnxxAndAppendFile(xmlDataMap, ajCode, dbTran, localUnzipDestPath, resultMap)) {
                        retFlag = true;
                    } else {
                        logger.error("single-0005---创建目录并处理文件失败了！zipPathName:" + zipPathName);
                        if (resultMap.isEmpty()) {
                            resultMap.put("message", "single-0005---创建目录并处理文件失败了！zipPathName:" + zipPathName);
                        }
                    }
                } else {
                    logger.error("single-0006---创建档案失败了！zipPathName:" + zipPathName);
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "single-0006---创建档案失败了！zipPathName:" + zipPathName);
                    }
                }

            } else {
                logger.error("single-0007---解析zip文件中的xml文件失败了！zipPathName:" + zipPathName);
                if (resultMap.isEmpty()) {
                    resultMap.put("message", "single-0007---解析zip文件中的xml文件失败了！zipPathName:" + zipPathName);
                }
            }
        } else {
            logger.error("single-0008---解压zip文件失败了！zipPathName:" + zipPathName);
            if (resultMap.isEmpty()) {
                resultMap.put("message", "single-0008---解压zip文件失败了！zipPathName:" + zipPathName);
            }
        }
        // *--------------------------------------------------------------------------------------------------------------

        return retFlag;

    }

    public boolean deleteExistAjxxFile(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;


        String bakSql = "update loan_main_ajxx set field01=field01 || '_bak',aj_type =aj_type || '_bak' ,bar_code = bar_code || '_bak',aj_name = aj_name || '_作废',aj_branch = aj_branch || '_bak' ,aj_scanbranch = aj_scanbranch || '_bak' where aj_code ='" + ajCode + "' ";

        if (dbTran.ExecuteUpdateOnlyoneSQL(bakSql)) {
            retFlag = true;
        } else {
            logger.error("注释原档案数据失败了！" + bakSql);
        }

//		docClient docClient = FuncUtil.getDocClient();
//		if(docClient != null)
//		{
//			docClient.deleteMultDocument(arg0)
//		}

        return retFlag;
    }

    private boolean createJnxxAndAppendFile(Map xmlDataMap, String ajCode, DBExecuteTranMgr dbTran, String localUnZipFolder, Map resultMap) {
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
                // 获取到目录数据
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
                    // 可以开始创建目录了。
                    if (createJnxxData(ajCode, jnxxNo, jnxxName, itemOrder, defaultDocPages, jnxxDate, jnxxFileNum, isMust, jnxxUserCode, dbTran, fileType)) {
                        // 目录创建成功以后，可以开始处理文件数据了。找文件，并上传。
                        if (docClient.openDocument(ajCode, jnxxNo, 1)) {
                            String localFileUnZipFolder = BasicFileUtil.getMakeFilePath(localUnZipFolder, jnxxNo);
//							docClient.setLocalDirectory(localUnZipFolder);

                            String fileName = null;
                            int flzlFileSize = ((Integer) xmlDataMap.get(jnxxNo + ".fileSize")).intValue();

                            // 这是一个空目录。目录创建后，不需要上传图片也可以往后走。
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
                                        logger.error("single-0010---文件上传失败了！");
                                        if (resultMap.isEmpty()) {
                                            resultMap.put("message", "single-0011---文件上传失败了！");
                                        }
                                        retFlag = false;
                                        break;
                                    }
                                }
                            } else {
                                retFlag = true;
                            }

                            docClient.closeDocument();
                        } else {
                            logger.error("single-0011---文件上传前，打开文档失败了！aj_code:" + ajCode + ";jnxx_no:" + jnxxNo + ";message:" + docClient.getMessage());
                            resultMap.put("message", "single-0011---文件上传前，打开文档失败了！aj_code:" + ajCode + ";jnxx_no:" + jnxxNo + ";message:" + docClient.getMessage());
                        }

                    } else {
                        logger.error("single-0012---创建目录操作失败了，请检查sql。");
                        resultMap.put("message", "single-0012---创建目录操作失败了，请检查sql。");
                        retFlag = false;
                        break;
                    }
                } else {
                    logger.error("single-0013---xml中目录数据出现缺失，无法正常创建目录。xmlDataMap:" + xmlDataMap);
                    resultMap.put("message", "single-0013---xml中目录数据出现缺失，无法正常创建目录。");
                    retFlag = false;
                    break;
                }

                if (!retFlag) {
                    logger.error("single-0014---文件上传异常了！");
                    break;
                }

            }

            docClient.disConnectServer();
        } else {
            logger.error("single-0015---文档服务链接失败了！");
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
            logger.info("未找到ajCode:" + ajCode + ",jnxxNo:" + jnxxNo + "对应的JnxxFile");
        }

        return retFlag;
    }

    private boolean appendJnxxFile(String localUnZipFolder, String fileName, Map resultMap, docClient docClient, Map xmlDataMap) {
        boolean retFlag = false;
        docClient.setFileDescUTF(fileName);
        String filePathName = BasicFileUtil.getMakeFilePath(localUnZipFolder, fileName);
        if (docClient.appendFile(filePathName)) {
            retFlag = true;
        } else {
            retFlag = false;
            logger.info("single-0016---append文件失败:" + docClient.getMessage() + ";field01:" + (String) xmlDataMap.get("ywlsh") + ";fileNamePath:" + filePathName);
            resultMap.put("message", "single-0016---append文件失败:" + docClient.getMessage() + ";field01:" + (String) xmlDataMap.get("ywlsh") + ";fileNamePath:" + filePathName);
        }

        return retFlag;
    }

    private boolean createJnxxData(String ajCode, String jnxxNo, String jnxxName, String itemOrder, String defaultDocPages, String jnxxDate, String jnxxFileNum, String isMust, String jnxxUserCode, DBExecuteTranMgr dbTran, String fileType) {
        boolean retFlag = false;
        Map jnxxMap = dbTran.getSelectSQLFieldMap("select aj_code,aj_year,aj_type,aj_branch from loan_main_ajxx where aj_code ='" + ajCode + "'");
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
            String insertSql = "insert into  (AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,JNXX_NO,JNXX_TITLE,ITEM_ORDER,JNXX_DATE,JNXX_PAGES,JNXX_CUSTOM_ISNEED,MODIFY_MAN,FILE_TYPE) "
                    + " values ('{:AJ_CODE}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}','{:JNXX_NO}','{:JNXX_TITLE}','{:ITEM_ORDER}','{:JNXX_DATE}','{:JNXX_PAGES}','{:JNXX_CUSTOM_ISNEED}','{:MODIFY_MAN}','{:FILE_TYPE}')";
            insertSql = BasicParamString.getParseString(insertSql, jnxxMap);
            retFlag = dbTran.ExecuteUpdateOnlyoneSQL(insertSql);
            if (!retFlag) {
                logger.error("single-0017---添加目录失败了，请检查：" + insertSql);
            }
        }
        return retFlag;
    }

    /**
     * 警告：配置业务类的时候，不要在create接口配置里面添加目录。不要添加任何目录。所有目录来源于业务系统的zip。
     *
     * @param xmlDataMap
     * @return
     */
    private String createAjxxAjcode(Map xmlDataMap, DBExecuteTranMgr dbTran) {


        //getXmlData方法内也需要新增字段数据获取
        Map ajDataMap = new HashMap();
        ajDataMap.put("user", xmlDataMap.get("czgyzh"));
        ajDataMap.put("mode", "scan");
        ajDataMap.put("AJ_SCANMAN", xmlDataMap.get("czgyzh")); //扫描人
        ajDataMap.put("AJ_BRANCH", xmlDataMap.get("ywcsjgdm"));// 业务从属机构代码
        ajDataMap.put("AJ_SCANBRANCH", xmlDataMap.get("ywbljgdm")); // 业务办理了的机构代码
        ajDataMap.put("BUSINESS_CODE", xmlDataMap.get("ywlxdm")); //业务类型代码
        ajDataMap.put("FLOW_CODE", "0");
        ajDataMap.put("AJ_NAME", xmlDataMap.get("ajtm"));// 客户/案卷名称
        ajDataMap.put("AJ_DATE", (String) xmlDataMap.get("ywrq"));// 业务日期


        ajDataMap.put("BAR_CODE", xmlDataMap.get("datm"));// 档案条码
        ajDataMap.put("SOURCE_TYPE", xmlDataMap.get("blqd"));// 数据来源
        ajDataMap.put("IS_HAVEPAPER", xmlDataMap.get("sfclzz"));// 是否有纸质
        if ("000086".equals(ajDataMap.get("BUSINESS_CODE"))||"000343".equals(ajDataMap.get("BUSINESS_CODE"))){//部分提取（单位代办）和销户提取中提取原因是法院扣划(单位代办)和死亡有纸质档案，其他无纸质。
            if ((!"036".equals(xmlDataMap.get("tqyy")))&&(!"102".equals(xmlDataMap.get("tqyy")))){
                ajDataMap.put("IS_HAVEPAPER", "0");// 是否有纸质
            }
        }
        ajDataMap.put("FIELD01", xmlDataMap.get("ywlsh"));// 业务流水号
        ajDataMap.put("FIELD02", xmlDataMap.get("ywrq"));// 业务日期
        ajDataMap.put("FIELD03", xmlDataMap.get("ywlxdm"));//   业务类型代码
        ajDataMap.put("FIELD04", xmlDataMap.get("zjhm"));// 身份证号
        ajDataMap.put("FIELD05", xmlDataMap.get("dwzh"));// 单位账号
        ajDataMap.put("FIELD06", xmlDataMap.get("grzh"));// 公积金账号
        ajDataMap.put("FIELD07", xmlDataMap.get("xm"));// 姓名
        ajDataMap.put("FIELD08", xmlDataMap.get("dwmc"));// 单位名称
        ajDataMap.put("FIELD09", xmlDataMap.get("jkhtbh"));// 合同号
        ajDataMap.put("FIELD10", xmlDataMap.get("dkzh"));// 借款编号
        ajDataMap.put("FIELD11", xmlDataMap.get("je"));// 提取金额 贷款金额 缴存金额
        ajDataMap.put("FIELD14", xmlDataMap.get("blqd"));// 办理渠道
        ajDataMap.put("FIELD15", xmlDataMap.get("yhhb"));// 银行行别
        ajDataMap.put("FIELD16", xmlDataMap.get("lpbh"));// 楼盘编号
        ajDataMap.put("FIELD17", xmlDataMap.get("lpmc"));// 楼盘名称
        ajDataMap.put("FIELD18", xmlDataMap.get("xmbh"));// 项目编号
        ajDataMap.put("FIELD19", xmlDataMap.get("xmmc"));// 项目名称
        ajDataMap.put("FIELD20", xmlDataMap.get("kfsbh"));// 开发商编号
        ajDataMap.put("FIELD21", xmlDataMap.get("kfsmc"));// 开发商名称
        ajDataMap.put("FIELD22", xmlDataMap.get("ywlb"));// 业务类别
        ajDataMap.put("FIELD23", xmlDataMap.get("jkr"));// 借款人
        ajDataMap.put("FIELD24", xmlDataMap.get("dkqx"));// 贷款期限
        ajDataMap.put("FIELD25", xmlDataMap.get("dkksrq"));// 贷款开始日期
        ajDataMap.put("FIELD26", xmlDataMap.get("dksxh"));// 贷款顺序号
        ajDataMap.put("FIELD27", xmlDataMap.get("bgdd"));// 保管地点
        //ajDataMap.put("FIELD28", xmlDataMap.get("dkzh"));// 贷款账号
        ajDataMap.put("FIELD29", xmlDataMap.get("slh"));// 实例号

        //FIELD30已用于标注历史数据导入档案。
        ajDataMap.put("FIELD31", xmlDataMap.get("tqyy"));// 提取原因
        ajDataMap.put("FIELD32", xmlDataMap.get("fwlx"));// 房屋类型
        ajDataMap.put("FIELD33", xmlDataMap.get("kjnd"));// 会计年度
        ajDataMap.put("FIELD34", xmlDataMap.get("jzpzh"));// 记账凭证号
        ajDataMap.put("FIELD35", xmlDataMap.get("jzrq"));// 记账日期
        ajDataMap.put("FIELD36", xmlDataMap.get("ksrq"));// 开始日期
        ajDataMap.put("FIELD37", xmlDataMap.get("jsrq"));// 结束日期
        ajDataMap.put("FIELD38", xmlDataMap.get("kmbh"));// 科目编号
        ajDataMap.put("FIELD39", xmlDataMap.get("pzbm"));// 凭证编号
        ajDataMap.put("FIELD40", xmlDataMap.get("zhaiyao"));// 摘要
        ajDataMap.put("FIELD41", xmlDataMap.get("jgfl"));// 机构分类
        ajDataMap.put("FIELD42", xmlDataMap.get("dhdm"));// 大行代码
        ajDataMap.put("FIELD43", xmlDataMap.get("xhdm"));// 小行代码
        ajDataMap.put("FIELD44", xmlDataMap.get("bblb"));// 报表类别 季报月报年报
        ajDataMap.put("FIELD45", xmlDataMap.get("zhxz"));// 专户性质
        ajDataMap.put("FIELD46", xmlDataMap.get("tqyjhm"));// 提取依据号码



        ajDataMap.put("AJ_CUSTOM_ISNEED", "1");

        //同步业务类。没必要，只要我们保证，我们的同步业务类etl，每天早晚跑两遍，就不会出问题。
//		makeBusinessCode((String) xmlDataMap.get("businesscode"), dbTran);


        String ajDate = (String) xmlDataMap.get("ywrq");
        if (BasicStringUtil.isNullString(ajDate)) {
            logger.error("创建档案失败了！业务日期出现空值：" + xmlDataMap.get("ywrq"));
            return null;
        }
        ajDataMap.put("AJ_YEAR", ajDate.substring(0, 4));// 业务日期

        String ajCode = null;
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        if (ajxxJnxx.createDocument((String) xmlDataMap.get("ywlxdm"), ajDataMap, null)) {
            ajCode = ajxxJnxx.getAjCode();
            logger.info("single-0018----档案创建成功---aj_code:" + ajCode + ";field01:" + xmlDataMap.get("ywlsh"));
        } else {
            logger.error("single-0019---档案创建失败了：" + ajxxJnxx.getMessage());
        }
        return ajCode;
    }

//	private boolean makeBusinessCode(String businessCode,  DBExecuteTranMgr dbTran)
//	{
//		boolean retFlag = false;
//
//		if (!dbTran.isExistsData("select * from basic_doc_business where business_code ='" + businessCode + "'"))
//		{
//
//			cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("huaian");
//
//			Map huaXinYwlxMap = cnfTran.getSelectSQLFieldMap("SELECT ID EXCEL_ID,PARENT_ID EXCEL_PARENT_ID,BUSINESS_CODE,BUSINESS_NAME FROM BASIC_YEWU_BUSINESS_INFO WHERE  BUSINESS_CODE ='"+businessCode+"'");
//
//
//			String newId = dbTran.getSequence("S_BASIC_DOC_INFO");
////			Map docMap = dbTran.getSelectSQLFieldMap(" select id,ownstring,LEVELS from basic_doc_info where mark_code = 'guidangService'");
//			if (huaXinYwlxMap.size() > 0)
//			{
//				String docParentId = dbTran.getFirstSQLFieldValue("select parent_id from basic_doc_info where excel_id = '"+ huaXinYwlxMap.get("EXCEL_PARENT_ID") +"'");
//				if(BasicStringUtil.isNotNullString(docParentId))
//				{
//
//				}
//				else
//				{
//					logger.error("档案系统的多个层级业务类缺失，无法完成同步。");
//				}
//
//				if (dbTran.beginTran())
//				{
//					String insertSql = " INSERT INTO BASIC_DOC_INFO (EXCEL_ID,EXCEL_PARENT_ID,BUSINESS_CODE,BUSINESS_NAME,ID,PARENT_ID,OWNSTRING,CODE,NAME,  LEVELS  ,DOC_CLASS,DOC_TYPE,DOC_TIME,DOC_SAVE)" + "VALUES "
//							+ "('{:EXCEL_ID}','{:EXCEL_PARENT_ID}','{:BUSINESS_CODE}','{:BUSINESS_NAME}' , '" + newId + "','" + docParentId
//							+ "','" + newOwnStr + "','"+newId+"','{:BUSINESS_NAME}',  '"+(i+1)+"',  'YW','02',2,0) ";
//
//
//
//
//					if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql))
//					{
//						// 业务类basic_doc_info 插入成功以后，我们可以开始处理 对应的业务类型代码等表。
//						if (sygnBusinessCodeData(dbTran, newId, businessCode, huaXinYwlxMap.get("BUSINESS_NAME")))
//						{
//							logger.info("成功插入一条业务类数据！");
//							retFlag = true;
//						} else
//						{
//							logger.error("同步业务类型代码相关数据失败了！");
//						}
//					} else
//					{
//						logger.error("插入数据失败了！sql:" + insertSql);
//					}
//
//					if (retFlag)
//					{
//						dbTran.commitTran();
//
//						// 看看当前业务类，下面总共有多少子集。然后好更新leverl 和 has_child
//						String hasChild = dbTran.getFirstSQLFieldValue("select count(1) from basic_doc_info where parent_id ='" + docMap.get("ID") + "'");
//						String updateHasChildSql = "update basic_doc_info set has_child ='" + hasChild + "' where id = '" + docMap.get("ID") + "'";
//						if (dbTran.ExecuteUpdateOnlyoneSQL(updateHasChildSql))
//						{
//							retFlag = true;
//						} else
//						{
//							logger.error("更新业务类的层级数失败了！" + updateHasChildSql);
//							return false;
//						}
//					} else
//					{
//						dbTran.roolbackTran();
//					}
//
//				} else
//				{
//					logger.error("开启事物失败了！");
//				}
//
//			} else
//			{
//
//				logger.error("档案系统类型定义名称失败！");
//			}
//
//		} else
//		{
//			retFlag = true;
//		}
//
//		return retFlag;
//	}
//
//	// sygnBusinessCodeData()
//	private boolean sygnBusinessCodeData(DBExecuteTranMgr dbTran, String docId, String businessCode, String businessName)
//	{
//		boolean retFlag = false;
//		String existSql = "select business_code from basic_doc_business where business_code ='" + businessCode + "'";
//		if (!dbTran.isExistsData(existSql))
//		{
//			String businessId = dbTran.getSequence("S_BASIC_DOC_BUSINESS");
//			String insertBusinessSql = "insert into basic_doc_business (DOC_ID,BUSINESS_ID,BUSINESS_CODE,BUSINESS_NAME) values (" + docId + "," + businessId + ",'" + businessCode + "','" + businessName + "'  ) ";
//			if (dbTran.ExecuteUpdateOnlyoneSQL(insertBusinessSql))
//			{
//				String processCreateId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
//				String insertCreateSql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processCreateId + ",'create','创建') ";
//				if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateSql))
//				{
//					String paramCreateId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
//					String createParamDesc = "OVER_DATE,BAR_CODE,SOURCE_TYPE,IS_HAVEPAPER,AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,MULTI_JNXX_FLAG,AJ_ONEEVENT,AJ_SAVETIME,AJ_SCANDATE,AJ_SCANMAN,AJ_SCANBRANCH,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30";
//					String insertCreateCenterSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramCreateId + "," + docId + "," + businessId + "," + processCreateId
//							+ ", 0 , 'AJXX_SQL_FIELD' ,'" + createParamDesc + "',null,0, 'PROCESS' ) ";
//					if (dbTran.ExecuteUpdateOnlyoneSQL(insertCreateCenterSql))
//					{
//						String processQueryId = dbTran.getSequence("S_BASIC_DOC_BUSINESS_PROCESS");
//						String insertQuerySql = "insert into BASIC_DOC_BUSINESS_PROCESS (DOC_ID,BUSINESS_ID,PROCESS_ID,PROCESS_CODE,PROCESS_NAME) values (" + docId + "," + businessId + "," + processQueryId + ",'query','查看') ";
//						if (dbTran.ExecuteUpdateOnlyoneSQL(insertQuerySql))
//						{
//							//
//							String paramQueryId = dbTran.getSequence("S_BASIC_DOC_PROCESS_PARAM");
//							String insertQueryBeforeSql = "insert into BASIC_DOC_PROCESS_PARAM ( PARAM_ID,DOC_ID,BUSINESS_ID,PROCESS_ID, PARAM_CODE, DOC_CODE ,PARAM_DESC, PARAM_CLASS,ITEM_ORDER ,PARAM_TYPE )" + " values (" + paramQueryId + "," + docId + "," + businessId + "," + processQueryId
//									+ ", 0 , 'AJXX_SQL_FIELD' ,'FIELD01',null,0, 'PROCESS' ) ";
//							if (dbTran.ExecuteUpdateOnlyoneSQL(insertQueryBeforeSql))
//							{
//								logger.info("插入business_code相关数据成功！");
//								retFlag = true;
//							} else
//							{
//								logger.error("插入create数据失败了！insertQueryBeforeSql： " + insertQueryBeforeSql);
//							}
//						} else
//						{
//							logger.error("插入query数据失败了insertQuerySql：" + insertQuerySql);
//						}
//
//					} else
//					{
//						logger.error("插入create执行中的数据失败了：" + insertCreateCenterSql);
//						return false;
//					}
//				} else
//				{
//					logger.error("插入craete数据失败了insertCreateSql：" + insertCreateSql);
//				}
//			} else
//			{
//				logger.error("插入business数据失败了！ssql:" + insertBusinessSql);
//			}
//
//		} else
//		{
//			logger.error("档案类型代码，在档案系统中已经存在了sql：" + existSql);
//		}
//
//		return retFlag;
//	}

    private String getAjCode(Map xmlDataMap, DBExecuteTranMgr dbTran) {
        String getAjCodesql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + xmlDataMap.get("ywlsh") + "'  AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + xmlDataMap.get("ywlxdm") + "'))  ";
        return dbTran.getFirstSQLFieldValue(getAjCodesql);
    }

    private Map getXmlData(String localUnZipFolder, Map resultMap) {
        String xmlName = "FLZLGD.xml";
        String xmlPathName = BasicFileUtil.getMakeFilePath(localUnZipFolder, xmlName);

        Map xmlDataMap = new HashMap();
        try {
            if (BasicFileUtil.isExistFile(xmlPathName)) {
                SAXReader reader = new SAXReader();
                Document document = reader.read(new File(xmlPathName));
                if (document != null) {
                    if (document.selectSingleNode("/root/ywlsh") == null || document.selectSingleNode("/root/ywlxdm") == null || document.selectSingleNode("/root/datm") == null || document.selectSingleNode("/root/ywlxmc") == null || document.selectSingleNode("/root/ywrq") == null
                            || document.selectSingleNode("/root/czgyzh") == null || document.selectSingleNode("/root/ywbljgdm") == null || document.selectSingleNode("/root/ywcsjgdm") == null || document.selectSingleNode("/root/ajtm") == null
                            || document.selectSingleNode("/root/blqd") == null || document.selectSingleNode("/root/sfclzz") == null || document.selectSingleNode("/root/grzh") == null || document.selectSingleNode("/root/dwmc") == null
                            || document.selectSingleNode("/root/dwzh") == null || document.selectSingleNode("/root/xm") == null || document.selectSingleNode("/root/zjhm") == null || document.selectSingleNode("/root/jkhtbh") == null
                            || document.selectSingleNode("/root/je") == null || document.selectSingleNode("/root/yhhb") == null || document.selectSingleNode("/root/yhhbdm") == null || document.selectSingleNode("/root/lpbh") == null || document.selectSingleNode("/root/lpmc") == null
                            || document.selectSingleNode("/root/xmbh") == null || document.selectSingleNode("/root/xmmc") == null || document.selectSingleNode("/root/kfsbh") == null || document.selectSingleNode("/root/kfsmc") == null || document.selectSingleNode("/root/ywlb") == null
                            || document.selectSingleNode("/root/jkr") == null || document.selectSingleNode("/root/dkqx") == null || document.selectSingleNode("/root/dkksrq") == null || document.selectSingleNode("/root/dksxh") == null || document.selectSingleNode("/root/bgdd") == null
                            || document.selectSingleNode("/root/dkzh") == null || document.selectSingleNode("/root/slh") == null) {

                        logger.error("single-0020---文件路径：" + localUnZipFolder
                                + "; 业务系统传递的zip包中的xml缺失标签：root下的标签缺失一个或多个ywlsh/ywlxdm/datm/ywlxmc/ywrq/czgyzh/ywbljgdm/ywcsjgdm/ajtm/blqd/sfclzz/grzh/dwmc/dwzh/xm/zjhm/jkhtbh/dkzh/je/yhhb/yhhbdm/lpbh/lpmc/xmbh/xmmc/kfsbh/kfsmc/ywlb/jkr/dkqx/dkksrq/dksxh/bgdd/slh");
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


                    List flzlList = document.selectNodes("/root/docs/doc");

                    List fileList = null;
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
                        flzlElement = (Element) flzlList.get(i);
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
                            logger.info("该目录为空目录！ywlsh：" + ywlsh + ";mlbh：" + mlbh);
                            xmlDataMap.put(mlbh + ".fileSize", 0);
                        } else {
                            xmlDataMap.put(mlbh + ".fileSize", Integer.valueOf(fileList.size()));

                            for (int j = 0; j < fileList.size(); j++) {
                                fileElement = (Element) fileList.get(j);
                                fileName = fileElement.getTextTrim();
                                xmlDataMap.put(mlbh + ".fileName" + j, fileName);
                            }
                        }

                    }
                } else {
                    logger.error("single-0021---该xml文件异常，无法解析xmlPathName：" + xmlPathName);
                }
            } else {
                logger.error("single-0022---未找到正确的xml文件，xmlPathName：" + xmlPathName);
                resultMap.put("message", "single-0022---未找到正确的xml文件，xmlPathName：" + xmlPathName);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("single-0023--------解析txt文件失败-----", e);
            return null;
        }

        return xmlDataMap;
    }

    /**
     * zip文件解压 zipPathName 解压的压缩文件完整路径。 zipFolder 解压存放路径
     */
    private boolean unZipFile(String zipPathName, String localUnZipFolder, Map resultMap) {
        boolean retFlag = false;
        try {
            // 获取当前压缩文件
            File srcFile = new File(zipPathName);
            // 判断源文件是否存在
            if (srcFile.exists()) {
                // 开始解压
                // 构建解压输入流
                ZipInputStream zIn = new ZipInputStream(new FileInputStream(srcFile));
                ZipEntry entry = null;
                File file = null;
                while ((entry = zIn.getNextEntry()) != null) {
                    if (!entry.isDirectory()) {
                        file = new File(localUnZipFolder, entry.getName());
                        if (!file.exists()) {
                            new File(file.getParent()).mkdirs();// 创建此文件的上级目录
                        }
                        OutputStream out = new FileOutputStream(file);
                        BufferedOutputStream bos = new BufferedOutputStream(out);
                        int len = -1;
                        byte[] buf = new byte[1024];
                        while ((len = zIn.read(buf)) != -1) {
                            bos.write(buf, 0, len);
                        }
                        // 关流顺序，先打开的后关闭
                        bos.close();
                        out.close();
                        retFlag = true;
                    }
                }
            } else {
                logger.error("single-0024---待解压文件并不存在，filePathName:" + zipPathName);
                resultMap.put("message", "single-0024---待解压文件并不存在！");
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("single-0025---解压文件异常了！路径：" + zipPathName + "!!!", e);
            resultMap.put("message", "single-0025---解压文件异常了！");
        }
        return retFlag;

    }

    private boolean makeZipFile(String zipTempLocalPath, String zipName, DataHandler dataHandler, Map resultMap) {
        if (!BasicFileUtil.isExistFolder(zipTempLocalPath)) {
            if (!BasicFileUtil.makeDirectory(zipTempLocalPath)) {
                logger.error("single-0026---将dataHandler转zip包前，生成临时存放路径失败了！");
                resultMap.put("message", "single-0026---将dataHandler转zip包前，生成临时存放路径失败了！");
                return false;
            }
        }

        String destZipFilePath = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
        getZipFromHandle(destZipFilePath, dataHandler);
        if (BasicFileUtil.isExistFile(destZipFilePath)) {
            return true;
        } else {
            logger.error("生成zip文件失败了！");
            resultMap.put("message", "生成zip文件失败了！");
            return false;
        }

//		OutputStream out = null;
//		try
//		{
//			BASE64Decoder decoder = new BASE64Decoder();
//			// Base64解码,对字节数组字符串进行Base64解码并生成文件
//			byte[] byt = decoder.decodeBuffer(zipByteBase);
//			for (int i = 0, len = byt.length; i < len; ++i)
//			{
//				// 调整异常数据
//				if (byt[i] < 0)
//				{
//					byt[i] += 256;
//				}
//			}
//
//			InputStream input = new ByteArrayInputStream(byt);
//			// 生成指定格式的文件
//			out = new FileOutputStream(BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName));
//			byte[] buff = new byte[1024];
//			int len = 0;
//
//			while ((len = input.read(buff)) != -1)
//			{
//				out.write(buff, 0, len);
//			}
//
//		} catch (IOException e)
//		{
//			e.printStackTrace();
//			logger.error("single-0027---生成zip异常001", e);
//		} finally
//		{
//			try
//			{
//				if (out != null)
//				{
//					out.flush();
//					out.close();
//				}
//			} catch (IOException e)
//			{
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//				logger.error("single-0028---生成zip异常002", e);
//			}
//		}

//		return true;
    }

    public String getZipFromHandle(String destZipFilePath, DataHandler dataHandler) {
        // datahandler形成文件
        // 落地文件所处绝对路径
        InputStream in = null;
        FileOutputStream out = null;
        try {
            File fileSave = new File(destZipFilePath);
            in = dataHandler.getInputStream();
            out = new FileOutputStream(fileSave);
            int len;
            byte[] buf = new byte[1024];
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("batch---0017---dataHandler 路径错误!!,生成zip异常001", e);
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
                logger.error("batch---0017---文件流关闭异常,生成zip异常002", e);
                return null;
            }
        }
        return destZipFilePath;
    }

}
