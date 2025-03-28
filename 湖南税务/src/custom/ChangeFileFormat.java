package custom;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.pdf.pdfoperator.ImageToPdf;
import rsmemory.pdf.pdfoperator.MergeToPdf;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;


public class ChangeFileFormat implements customBasicSqlRunInterface {

    Logger logger = Logger.getLogger(getClass());

    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        logger.info("开始合并文件");
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        String AJ_CODE = rsMemoryMgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        logger.info("AJ_CODE:" + AJ_CODE);

        boolean imageFlag = false;
        boolean pdfFlag = false;
        Map newMap = null;
        String ajCode = "";
        String jnxxNo = "";
        String fileName = "";
        String fileDesc = "合并转换文件";
        String selectSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + AJ_CODE + "' and (FILE_DESC !='" + fileDesc + "' or file_desc is null) and (FILE_NAME like '%.jpg' or FILE_NAME like '%.png' or FILE_NAME like '%.pdf')order by JNXX_NO,PAGE_NO ";

        Map fieldMap = tranMgr.ExecuteSelectAllSQL(selectSql);
        String filePathName;
        MergeToPdf pdfUtil = new MergeToPdf();
        String imageToPdfFilepath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp", AJ_CODE);
        String imageToPdfFileFull = "";
        ;//输出pdf路径和名字
        BasicFileUtil.deleteFolder(imageToPdfFilepath);
        BasicFileUtil.makeDirectory(imageToPdfFilepath);

        imageToPdfFileFull = BasicFileUtil.getMakeStandardFilePath(imageToPdfFilepath, BasicStringUtil.getRandomTimeString(4) + "full.pdf");
        String imageToPdfFile = "";
        logger.info(imageToPdfFileFull);
        for (int i = 1; i < fieldMap.size(); i++) {
            logger.info("fieldMap:=====" + fieldMap.size());
            newMap = (Map) fieldMap.get(String.valueOf(i));
            ajCode = (String) newMap.get("AJ_CODE");
            jnxxNo = (String) newMap.get("JNXX_NO");
            fileName = (String) newMap.get("FILE_NAME");
            filePathName = getAjxxJnxxPath(tranMgr, ajCode, jnxxNo, fileName);
            logger.info("filePathName:=====" + filePathName);
            //获取规则参数
            ImageToPdf imageUtil = new ImageToPdf();
            if (BasicStringUtil.isNotNullString(filePathName)) {
                if (BasicFileUtil.isExistFile(filePathName)) {
                    if (filePathName.endsWith(".pdf")) {
                        if (pdfUtil.addPdfPath(filePathName)) {//把pdf放在里面
                            logger.info("第" + i + "条数据添加成功:PDF文件");
                            pdfFlag = true;
                        } else {
                            pdfFlag = false;
                            break;
                        }
                    } else {
                        if (imageUtil.addImagePath(filePathName)) { //把图片放在里面
                            imageToPdfFile = BasicFileUtil.getMakeStandardFilePath(imageToPdfFilepath, BasicStringUtil.getRandomTimeString(4) + "-" + i + ".pdf");
                            imageUtil.ImageToPdf(imageToPdfFile);
                            pdfUtil.addPdfPath(imageToPdfFile);
                            logger.info("第" + i + "条数据添加成功:图片文件");
                            imageFlag = true;
                        } else {
                            imageFlag = false;
                            break;
                        }
                    }
                } else {
                    rsMemoryMgr.actionMessage("该档案下有文件在存储路径中不存在！");
                    return 0;
                }
            }else {
                rsMemoryMgr.actionMessage("该档案下文件在存储路径中未找到！");
                return 0;
            }
        }



        if (imageFlag || pdfFlag) {
            logger.info("开始合并文件");

            //if (imageUtil.ImageToPdf(imageToPdfFile)) {//输出图片pdf
            //if (pdfUtil.addPdfPath(imageToPdfFile)) { //把上面图片转换成功的pdf塞进去
            if ((pdfUtil.vcPdfFile.size() > 0)) {
                logger.info("最后输出文件。");
                if (pdfUtil.mergePdfFile(imageToPdfFileFull)) {//输出pdf路径和名字
                    String mlbh = tranMgr.getFirstSQLFieldValue("select max(jnxx_no)+1000 from  where aj_code='" + AJ_CODE + "'");
                    String mlmc = "合并转换文件";

                    if (addJnxx(tranMgr, AJ_CODE, mlbh, mlmc)) {
                        docClient client = getDocClient();
                        if (client != null) {
                            mlbh = tranMgr.getFirstSQLFieldValue("SELECT jnxx_no FROM  WHERE AJ_CODE='" + AJ_CODE + "' AND JNXX_TITLE='" + mlmc + "'");
                            client.cleanDocument(AJ_CODE, mlbh);
                            logger.info("清空目录下历史文件。");
                            if (client.openDocument(AJ_CODE, mlbh, docClient.DOC_WRITE_MODE)) {
                                client.setFileDescUTF(fileDesc);
                                if (client.appendFile(imageToPdfFileFull)) {
                                    logger.info("转换并上传成功！");
                                    client.closeDocument();
                                    logger.info("关闭文档");
                                    return 1;

                                } else {
                                    logger.info("上传失败！" + client.getMessage());
                                }
                                client.closeDocument();
                                logger.info("关闭文档");
                            }
                            client.disConnectServer();
                            logger.info("断开文档");

                        }
                    }
                }
            }
            //}
            //}
        }

        return 0;

    }

    /**
     * 链接文档服务
     *
     * @return
     */
    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }

    /**
     * 获取文件存储路径
     *
     * @param dbTran
     * @param ajCode
     * @param jnxxNo
     * @param fileName
     * @return
     */
    public static String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }

    /**
     * 添加目录信息
     *
     * @param tranMgr
     * @param AJ_CODE
     * @param mlbh
     * @param mlmc
     * @return
     */
    public boolean addJnxx(DBExecuteTranMgr tranMgr, String AJ_CODE, String mlbh, String mlmc) {
        boolean flag = false;

        Map ajMap = new HashMap();
        ajMap = tranMgr.getSelectSQLFieldMap("select * from loan_main_ajxx where aj_code='" + AJ_CODE + "'");
        String itemOder = "";
        String ajDate = (String) ajMap.get("AJ_DATE");
        DbFieldSqlUtil dbField = null;
        itemOder = tranMgr.getFirstSQLFieldValue("select max(ITEM_ORDER)+1 from  where aj_code='" + AJ_CODE + "'");

        if (BasicStringUtil.isNotNullString(mlbh, mlmc)) {
            if (tranMgr.isNotExistsData("SELECT AJ_CODE FROM  WHERE AJ_CODE='" + AJ_CODE + "' AND JNXX_TITLE='" + mlmc + "'")) {
                dbField = new DbFieldSqlUtil("");
                dbField.addInsertField(new DbField("AJ_CODE", AJ_CODE));
                dbField.addInsertField(new DbField("JNXX_NO", mlbh, "NUMBER"));
                dbField.addInsertField(new DbField("ITEM_ORDER", itemOder, "NUMBER"));
                dbField.addInsertField(new DbField("AJ_YEAR", ajDate.substring(0, 4)));
                dbField.addInsertField(new DbField("AJ_TYPE", (String) ajMap.get("AJ_TYPE")));
                dbField.addInsertField(new DbField("AJ_BRANCH", (String) ajMap.get("AJ_BRANCH")));
                dbField.addInsertField(new DbField("JNXX_DATE", ajDate));
                dbField.addInsertField(new DbField("JNXX_TITLE", mlmc));
                if (tranMgr.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql())) {
                    flag = true;
                } else {

                    flag = false;
                }
            } else {
                flag = true;
            }
        }
        return flag;
    }

    /**
     * 获取ROOT路径
     *
     * @return
     */
    public static String getRootPath() {
        String classpath = ChangeFileFormat.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }


}
