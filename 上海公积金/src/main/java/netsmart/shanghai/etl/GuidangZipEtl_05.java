package netsmart.shanghai.etl;

import basic.*;
import com.itextpdf.text.pdf.PdfReader;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.lijuan.util.CreateDangHaoUtil;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.HttpUtil;
import netsmart.shanghai.util.JwtUtil;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author liszt
 * * @date 2024/6/30
 */
public class GuidangZipEtl_05 implements EtlCustomRunInterface {
    public static final Logger logger = Logger.getLogger(GuidangZipEtl_05.class.getName());
    DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    public int etlRun(EtlField etlField) {
        String etlDesc = etlField.getEtlRunDesc();
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(this.dbTran, GetDetailEtl_02.class.getName());
        String secretKey = systemConfigMgr.getConfigString("archives.secretKey");
        String apiKey = systemConfigMgr.getConfigString("archives.apiKey");
        String apiUrl = systemConfigMgr.getConfigString("archives.apiUrl");
        String ywlsh = "";
        String metaPath = BasicFileUtil.getMakeFilePath(getRootTempPath(), "metadata");
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            logger.info("业务对接测试etl运行备注信息===" + etlDesc);
            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);
            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
                secretKey = BasicStringUtil.isNull(paramMap.get("secretKey"), secretKey);
                apiKey = BasicStringUtil.isNull(paramMap.get("apiKey"), apiKey);
                apiUrl = BasicStringUtil.isNull(paramMap.get("apiUrl"), apiUrl);
            } else {
                logger.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }

            logger.info("备注获取结构化数据  = " + paramMap);
        }

        String sql;
        if (BasicStringUtil.isNotNullString(ywlsh)) {
            sql = "SELECT * FROM YEWU_DETAIL WHERE FLAG = '1' AND GD_FLAG = 0 AND YWLSH='" + ywlsh + "' ORDER BY YWRQ";
        } else {
            sql = "SELECT * FROM YEWU_DETAIL WHERE FLAG = '1' AND GD_FLAG = 0 ORDER BY YWRQ";
        }
        logger.info("sql:{}" + sql);

        if (util.loadDbData(sql, 100)) {
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    return 0;
                }
                Map<String, String> nextMap = util.next();
                ywlsh = String.valueOf(nextMap.get("YWLSH"));
                String ywlxdm = String.valueOf(nextMap.get("YWLXDM"));
                if (BasicStringUtil.isNotNullString(ywlsh, ywlxdm)) {
                    String ajSelectSql = "SELECT A.AJ_CODE,A.DANG_HAO,A.AJ_YEAR,B.NAME AS SAVETIME,A.AJ_FILE,A.CREATE_TIME FROM LOAN_MAIN_AJXX A LEFT JOIN CNF_DOC_SAVETIME B ON B.CODE = A.AJ_SAVETIME WHERE A.FIELD01 = '" + ywlsh + "' AND A.FIELD03 = '" + ywlxdm + "'";
                    Map ajDataMap = this.dbTran.getSelectSQLFieldMap(ajSelectSql);
                    String ajCode = (String) ajDataMap.get("AJ_CODE");
                    if (BasicStringUtil.isNotNullString(ajCode)) {
                        String dangHao = (String) ajDataMap.get("DANG_HAO");
                        logger.info("获取到业务流水号为" + ywlsh + "的档案号：" + dangHao);
                        if (BasicStringUtil.isNullString(dangHao)) {
                            CreateDangHaoUtil createDangHaoUtil = new CreateDangHaoUtil();
                            dangHao = createDangHaoUtil.getDangHaoData(ajCode, this.dbTran);
                            logger.info("业务流水号为" + ywlsh + "的档案生成档案号：" + dangHao);
                        }
                        if (BasicStringUtil.isNullString(dangHao)) {
                            dangHao = ajCode;
                        }

                        String ajMetaPath = BasicFileUtil.getMakeFilePath(metaPath, dangHao);
                        if (!BasicFileUtil.isExistFile(ajMetaPath)) {
                            BasicFileUtil.makeDirectory(ajMetaPath);
                        }

                        String gdysjZipPath = getGdysjZip(nextMap, ajDataMap, metaPath, ajMetaPath, ajCode, dangHao);
                        if (BasicStringUtil.isNotNullString(gdysjZipPath)) {
                            if (uploadGw(gdysjZipPath, apiKey, secretKey, apiUrl)) {
                                if (recordYw(nextMap)) {
                                    logger.info("业务流水号为" + ywlsh + "的档案上传归档信息包成功！");
                                } else {
                                    logger.error("业务流水号为" + ywlsh + "的档案记录归档状态失败！");
                                }
                            } else {
                                logger.error("业务流水号为" + ywlsh + "的档案上传归档信息包失败！");
                            }
                        } else {
                            logger.error("业务流水号为" + ywlsh + "的档案生成归档信息包失败！");
                        }
                    } else {
                        logger.error("业务流水号为" + ywlsh + "的档案不存在！");
                    }
                } else {
                    logger.error("业务流水号或业务类型代码为空值,ywlsh:" + ywlsh + ",ywlxdm:" + ywlxdm);
                }
            }
        }
        return 1;
    }

    private String getGdysjZip(Map<String, String> nextMap, Map<String, String> ajDataMap, String metaPath, String ajMetaPath, String ajCode, String dangHao) {
        if (!buildXmlAndLoadFile(ajCode, dangHao, ajMetaPath, ajDataMap)) {
            return null;
        }
        String gdysjZip = null;
        String ywlsh = String.valueOf(nextMap.get("YWLSH"));
        String ywlxdm = String.valueOf(nextMap.get("YWLXDM"));
        String gdsxbm = nextMap.get("GDSXBM");
        if (BasicStringUtil.isNullString(gdsxbm)) {
            System.out.println("业务流水号为" + ywlsh + "的档案没有归档事项编码！");
            return null;
        }
        String gdsxMetaXmlPath = BasicFileUtil.getMakeFilePath(ajMetaPath, "归档事项基本信息.xml");
        Document document = DocumentHelper.createDocument();
        Element metaRoot = document.addElement("电子档案元数据");
        Element metaChild = metaRoot.addElement("归档事项基本信息");
        metaChild.addElement("电子档案号").setText(BasicStringUtil.isNull(dangHao, ""));
        metaChild.addElement("事项类型").setText(BasicStringUtil.isNull(nextMap.get("GDSXLX"), ""));
        metaChild.addElement("事项编码").setText(BasicStringUtil.isNull(nextMap.get("GDSXBM"), ""));
        metaChild.addElement("统一审批编码").setText(BasicStringUtil.isNull(nextMap.get("GDSXTYSPBM"), ""));
        metaChild.addElement("事项名称").setText(BasicStringUtil.isNull(nextMap.get("GDSXMC"), ""));
        metaChild.addElement("办理对象类型").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLDXLX"), ""));
        metaChild.addElement("办理对象名称").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLDXMC"), ""));
        metaChild.addElement("办理对象证件类型").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLDXZJLX"), ""));
        metaChild.addElement("办理对象编号").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLDXBH"), ""));
        metaChild.addElement("申请经办人用户ID").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQJBRID"), ""));
        metaChild.addElement("申请经办人姓名").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQJBRXM"), ""));
        metaChild.addElement("申请经办人证件类型").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQJBRZJLX"), ""));
        metaChild.addElement("申请经办人证件编号").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQJBRZJBH"), ""));
        metaChild.addElement("申请经办人手机号").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQJBRSJH"), ""));
        metaChild.addElement("申请时间").setText(BasicStringUtil.isNull(nextMap.get("GDSXSQSJ"), ""));
        metaChild.addElement("受理时间").setText(BasicStringUtil.isNull(nextMap.get("GDSXSLSJ"), ""));
        metaChild.addElement("办理部门编号").setText("SHJSSH");
        metaChild.addElement("办理部门名称").setText("上海市住房和城乡建设管理委员会");
        metaChild.addElement("办理人用户编号").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLRBH"), ""));
        metaChild.addElement("办理人用户姓名").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLRXM"), ""));
        metaChild.addElement("办理结果").setText(BasicStringUtil.isNull(nextMap.get("GDSXBLJG"), ""));
        metaChild.addElement("办结时间").setText(BasicStringUtil.isNull(nextMap.get("GDSXBJSJ"), ""));
        metaChild.addElement("归档时间").setText(BasicStringUtil.isNull(ajDataMap.get("CREATE_TIME"), ""));
        metaChild.addElement("保管期限").setText(BasicStringUtil.isNull(ajDataMap.get("SAVETIME"), ""));
        metaChild.addElement("文件数量").setText(BasicStringUtil.isNull(ajDataMap.get("AJ_FILE"), ""));
        metaChild.addElement("归档状态").setText("1");
        metaChild.addElement("归档年度").setText(BasicStringUtil.isNull(ajDataMap.get("AJ_YEAR"), ""));
        metaChild.addElement("开始时间").setText(BasicStringUtil.isNull(ajDataMap.get("CREATE_TIME"), ""));
        metaChild.addElement("文档总页数").setText(BasicStringUtil.isNull(ajDataMap.get("FILE_PAGE_COUNT"), ""));
        metaChild.addElement("业务事项编码").setText(ywlxdm);
        metaChild.addElement("归档人ID").setText("SYSTEM");
        metaChild.addElement("归档人姓名").setText("系统自动归档");
        metaChild.addElement("密级").setText("无密级");
        metaChild.addElement("归档处室ID").setText("SYSTEM");
        metaChild.addElement("归档处室").setText("系统自动归档");
        metaChild.addElement("是否有效").setText("Y");
        metaChild.addElement("流程状态").setText("办结");
        metaChild.addElement("事项ID").setText("");

        if (saveXml(document, gdsxMetaXmlPath)) {
            System.out.println("流水号为：" + ywlsh + ",业务代码：" + ywlxdm + "--归档事项基本信息.xml文件生成成功");
            if (!buildLcxxXml(ywlsh, ywlxdm, ajMetaPath)) {
                return null;
            }
            gdysjZip = buildGdysjZip(metaPath, ajMetaPath, dangHao);
        } else {
            System.out.println("流水号为：" + ywlsh + ",业务代码：" + ywlxdm + "--归档事项基本信息.xml文件生成失败!");
        }
        return gdysjZip;
    }

    private boolean buildXmlAndLoadFile(String ajCode, String ajDangHao, String ajMetaPath, Map<String, String> ajDataMap) {
        boolean buildFlag = false;
        String selectSql = "select b.jnxx_title,a.jnxx_no,a.page_no,a.file_name,a.file_size,a.create_time from LOAN_MAIN_FILE a left join loan_main_jnxx b on a.aj_code=b.aj_code and a.jnxx_no=b.jnxx_no where a.AJ_CODE = '" + ajCode + "' order by a.jnxx_no,a.page_no";
        Map fileListMap = this.dbTran.ExecuteSelectAllSQL(selectSql);
        Map<Object, Object> fileTempMap = new HashMap<>();
        if (fileListMap.size() > 1) {
            String ajFileMetaXmlPath = BasicFileUtil.getMakeFilePath(ajMetaPath, "电子文件基本信息.xml");
            Document document = DocumentHelper.createDocument();
            Element metaRoot = document.addElement("电子档案元数据");
            int pageCount = 0;
            for (int i = 1; i < fileListMap.size(); i++) {
                fileTempMap.clear();
                fileTempMap.putAll((Map<?, ?>) fileListMap.get(String.valueOf(i)));
                String fileOrder = BasicStringUtil.fillLeftStringTruncate(String.valueOf(i), 3, "0");
                String fileNo = BasicStringUtil.concatString(ajDangHao, fileOrder, "·");
                String jnxxNo = String.valueOf(fileTempMap.get("JNXX_NO"));
                String jnxxTitle = String.valueOf(fileTempMap.get("JNXX_TITLE"));
                String fileType = BasicFileUtil.getFileType((String) fileTempMap.get("FILE_NAME")).toUpperCase();
                String pageNo = String.valueOf(fileTempMap.get("PAGE_NO"));
                String newFileName = BasicStringUtil.concatString(BasicStringUtil.fillLeftString(pageNo, 2, "0"), fileType, ".");
                String fileDestPath = BasicFileUtil.getMakeFilePath(jnxxTitle, newFileName);
                String newFilePath = BasicFileUtil.getMakeFilePath(ajMetaPath, jnxxTitle, newFileName);
                docClient client = getDocClient();
                if (client != null) {
                    client.setLocalDirectory(BasicFileUtil.getMakeFilePath(ajMetaPath, jnxxTitle));
                    if (client.openDocument(ajCode, jnxxNo, docClient.DOC_WRITE_MODE)) {
                        System.out.println("aj_code:" + ajCode + "---jnxx_no:" + jnxxNo + "---page_no:" + pageNo);
                        Boolean loadFile = client.loadFile(Integer.parseInt(pageNo), newFileName);
                        if (!loadFile) {
                            System.out.println("加载文件失败：" + client.getMessage());
                            return false;
                        }
                        if (fileType.equals("PDF")) {
                            int pdfPageCount = getPdfPageCount(newFilePath);
                            if (pdfPageCount > 0) {
                                pageCount += pdfPageCount;
                            } else {
                                System.out.println("PDF文件页数获取失败!");
                                return false;
                            }
                        } else {
                            pageCount += 1;
                        }
                        client.closeDocument();
                    } else {
                        System.out.println("打开案卷失败：" + client.getMessage());
                        return false;
                    }
                } else {
                    System.out.println("文档服务器连接失败！");
                    return false;
                }
                client.disConnectServer();
                Element metaChild = metaRoot.addElement("电子文件基本信息");
                metaChild.addElement("电子文件号").setText(fileNo);
                metaChild.addElement("电子文件名称").setText(jnxxTitle);
                metaChild.addElement("格式信息").setText(fileType);
                metaChild.addElement("计算机文件大小").setText(BasicFileUtil.formatFileSize(Long.parseLong((String) fileTempMap.get("FILE_SIZE"))));
                metaChild.addElement("计算机文件存储路径").setText(fileDestPath);
                metaChild.addElement("文件来源").setText("上海市公积金中心");
                metaChild.addElement("最后更新时间").setText((String) fileTempMap.get("CREATE_TIME"));
                metaChild.addElement("文档创建程序").setText("");
                metaChild.addElement("责任人").setText("上海市住房和城乡建设管理委员会");
                metaChild.addElement("成文日期").setText((String) fileTempMap.get("CREATE_TIME"));
                metaChild.addElement("哈希值").setText(BasicFileMD5.getMD5(newFilePath));
            }
            if (saveXml(document, ajFileMetaXmlPath)) {
                System.out.println("电子文件基本信息.xml文件生成成功:AJ_CODE:" + ajCode);
                System.out.println("电子文件总页数:" + pageCount);
                ajDataMap.put("FILE_PAGE_COUNT", String.valueOf(pageCount));
                buildFlag = true;
            } else {
                System.out.println("电子文件基本信息.xml文件生成失败:AJ_CODE:" + ajCode);
            }
        } else {
            System.out.println("该笔档案没有文件:AJ_CODE:" + ajCode);
        }
        return buildFlag;
    }

    private boolean buildLcxxXml(String ywlsh, String ywlxdm, String ajMetaPath) {
        boolean buildFlag = false;
        String selectSql = "SELECT * FROM YEWU_DETAIL_LCXX WHERE YWLSH='" + ywlsh + "' AND YWLXDM='" + ywlxdm + "' ORDER BY LCID";
        Map lcxxListMap = this.dbTran.ExecuteSelectAllSQL(selectSql);
        Map<Object, Object> lcxxTempMap = new HashMap<>();
        if (lcxxListMap.size() > 1) {
            String lcxxMetaXmlPath = BasicFileUtil.getMakeFilePath(ajMetaPath, "办理流程基本信息.xml");
            Document document = DocumentHelper.createDocument();
            Element metaRoot = document.addElement("电子档案元数据");
            for (int i = 1; i < lcxxListMap.size(); i++) {
                lcxxTempMap.clear();
                lcxxTempMap.putAll((Map<?, ?>) lcxxListMap.get(String.valueOf(i)));
                Element metaChild = metaRoot.addElement("办理流程基本信息");
                metaChild.addElement("环节名称").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("HJMC"), ""));
                metaChild.addElement("处理意见").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("CLYJ"), ""));
                metaChild.addElement("操作部门编号").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("CZBMBH"), ""));
                metaChild.addElement("操作部门名称").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("CZBMMC"), ""));
                metaChild.addElement("经办人用户姓名").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("JBRYHXM"), ""));
                metaChild.addElement("经办人用户编号").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("JBRYHBH"), ""));
                metaChild.addElement("处理时间").setText(BasicStringUtil.isNull((String) lcxxTempMap.get("CLSJ"), ""));
            }
            if (saveXml(document, lcxxMetaXmlPath)) {
                System.out.println("流水号为：" + ywlsh + ",业务代码：" + ywlxdm + "--办理流程基本信息.xml文件生成成功");
                buildFlag = true;
            } else {
                System.out.println("流水号为：" + ywlsh + ",业务代码：" + ywlxdm + "--办理流程基本信息.xml文件生成失败!");
            }
        } else {
            System.out.println("流水号为：" + ywlsh + ",业务代码：" + ywlxdm + "的档案没有流程信息");
        }
        return buildFlag;
    }

    private boolean saveXml(Document document, String xmlFile) {
        boolean retFlag = false;

        OutputFormat of = OutputFormat.createPrettyPrint();
        of.setNewLineAfterDeclaration(false);
        of.setExpandEmptyElements(true);
        of.setIndent(true);
        of.setIndent("\t");
        of.setEncoding("UTF-8");

        if (document != null) {
            File file = new File(xmlFile);
            XMLWriter writer = null;
            try {
                if (file.exists()) {
                    file.delete();
                }
                writer = new XMLWriter(new FileOutputStream(xmlFile), of);
                writer.write(document);
                writer.close();
                retFlag = true;
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (writer != null) {
                        writer.close();
                        writer = null;
                    }
                } catch (Exception e) {
                }
                writer = null;
            }
        }
        return retFlag;
    }

    private String buildGdysjZip(String metaPath, String ajMetaPath, String dangHao) {
        BasicZip basicZip = new BasicZip();
        String zipFile = BasicFileUtil.getMakeFilePath(metaPath, dangHao + ".zip");
        boolean zipped = basicZip.zipAll(ajMetaPath, zipFile);
        if (zipped) {
            System.out.println("归档信息包生成成功--档案号:" + dangHao);
            return zipFile;
        } else {
            System.out.println("归档信息包生成失败--档案号:" + dangHao);
            return null;
        }
    }

    private boolean uploadGw(String zipPath, String secretKey, String apiKey, String apiUrl) {
        boolean uploadFlag = false;
        if (BasicStringUtil.isNotNullString(secretKey, apiKey, apiUrl)) {
            String jwtToken = JwtUtil.generateJwtToken(apiKey, secretKey);
            Map<String, Object> params = new HashMap<>();
            params.put("organization", "上海公积金中心");
            try {
                String res = HttpUtil.postFormData(apiUrl, jwtToken, params, new File(zipPath));
                if (BasicStringUtil.isNotNullString(res)) {
                    return true;
                }
            } catch (IOException e) {
                System.out.println("上传归档信息包失败--发送请求失败！" + e.getMessage());
            }
        } else {
            logger.error("上传归档信息包失败--apiKey/secretKey/apiUrl参数为空");
        }
        return uploadFlag;
    }

    private boolean recordYw(Map ywMap) {
        String updatsql = "update YEWU_DETAIL set gd_flag = 1 where YWLSH='{:YWLSH}' and YWLXDM = '{:YWLXDM}'";
        return this.dbTran.ExecuteUpdateSQL(BasicParamString.getParseString(updatsql, ywMap)) > 0;
    }

    /*public String convertBytesToSize(long bytes) {
        if (bytes <= 0) return "0";

        final String[] units = new String[] { "B", "KB", "MB", "GB", "TB" };
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));

        return new DecimalFormat("#,##0.##").format(bytes / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }*/

    public int getPdfPageCount(String filePath) {
        try {
            PdfReader reader = new PdfReader(filePath);
            int pageCount = reader.getNumberOfPages();
            reader.close();
            return pageCount;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    public static String getRootTempPath() {
        String classpath = GuidangZipEtl_05.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }
}
