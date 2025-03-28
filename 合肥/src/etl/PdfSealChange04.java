package etl;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import systemconfig.systemConfigMgr;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;


public class PdfSealChange04 implements EtlCustomRunInterface {
    private static Logger logger = Logger.getLogger(PdfSealChange04.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        if(BasicStringUtil.isNotNullString(etlField.etlRunDesc)){
            long startTime = System.currentTimeMillis();
            logger.info("开始将未签章PDF文件转换为图片。");
            byte[] pdfBty = new byte[0];//pdf 字节数组
            DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
            String address = systemConfigMgr.getConfigString("ca.pdfSignaddress");
            String port = systemConfigMgr.getConfigString("ca.pdfSignport");
            Map ajmap = new HashMap();
            Map femap = new HashMap();
            String ajCode;
            String jnxxNo;
            String pageNo;
            String fileName;
            String jpgFileName;
            String filePathName;
            String tempPath;
            String devicePath;
            BasicLoadDbFileUtil dbAjFileUtil = new BasicLoadDbFileUtil(dbTran, PdfSealChange04.class.getName());
            //String selSql = "select * from loan_main_file where to_char(create_time,'yyyymmdd')='"+etlField.etlRunDesc+"' and change_flag=0 and FILE_NAME like '%.pdf' order by jnxx_no,PAGE_NO";
            String selAjSql = "select aj_code,aj_name,aj_year,aj_date from loan_main_ajxx where aj_date like '"+etlField.etlRunDesc+"%' order by aj_code";

            logger.info("selAjSql:" + selAjSql);
            if (dbAjFileUtil.loadDbData(selAjSql, 500)) {
                while (dbAjFileUtil.hasNext()) {


                    SimpleDateFormat sdf= new SimpleDateFormat("HHmmss");
                    int time = Integer.parseInt(sdf.format(System.currentTimeMillis()));
                    if(time > 70000 || time < 190000){
                        return 0;
                    }
                    ajmap = dbAjFileUtil.next();
                    if (ajmap.size() > 0) {
                        ajCode = (String) ajmap.get("AJ_CODE");

                        String selFeSql = "select JNXX_NO,FILE_NAME,PAGE_NO from loan_main_file where aj_code='"+ajCode+"' and change_flag=0 and FILE_NAME like '%.pdf' order by jnxx_no,PAGE_NO";
                        logger.info("selFeSql:" + selFeSql);
                        Map allSQL = dbTran.ExecuteSelectAllSQL(selFeSql);
                        if(allSQL.size() > 0){
                            for (int i = 1; i < allSQL.keySet().size(); i++) {
                                femap = (Map<String, String>)allSQL.get(String.valueOf(i));
                                jnxxNo = (String) femap.get("JNXX_NO");
                                fileName = (String) femap.get("FILE_NAME");
                                pageNo = (String) femap.get("PAGE_NO");
                                filePathName = getAjxxJnxxPath(dbTran, ajCode, jnxxNo, fileName);
                                logger.info("filePathName+filePathName:" + filePathName);
                                if (BasicStringUtil.isNotNullString(filePathName) && BasicFileUtil.isExistFile(filePathName) && new File(filePathName).length() > 0) {
                                    try {
                                        AnySignClientTool anySignClientTool = new AnySignClientTool(address, Integer.valueOf(port).intValue());
                                        pdfBty = ClientUtil.readFileToByteArray(new File(filePathName));
                                        ChannelMessage message = anySignClientTool.pdfVerify(pdfBty);
                                        logger.info("状态码：" + message.getStatusCode());
                                        logger.info("状态信息：" + message.getStatusInfo());
                                        if (!"200".equals(message.getStatusCode())) {
                                            logger.info("验章不通过，开始转换为图片");
                                            jpgFileName = BasicStringUtil.cutRightString(fileName, ".pdf".length());
                                            if (pdf2png(getRootTempPath(), jpgFileName, filePathName, "jpg", ajCode, jnxxNo)) {
                                                logger.info("转换成功");
                                                //删除file表信息
                                                String deletesql = "delete from loan_main_file where aj_code = '"+ajCode+"' and jnxx_no = '"+jnxxNo+"' and page_no = '"+pageNo+"' and file_name = '"+fileName+"'";
                                                boolean b = dbTran.ExecuteUpdateOnlyoneSQL(deletesql);
                                                if(b){
                                                    logger.info("删除成功:"+deletesql);
                                                }else{
                                                    logger.error("删除错误,请检查,sql语句为"+deletesql);
                                                }
                                            }
                                        }else{
                                            String updateSql = "update loan_main_file set change_flag = 1 where aj_code = '"+ajCode+"' and jnxx_no = '"+jnxxNo+"' and page_no = '"+pageNo+"' and file_name = '"+fileName+"'";
                                            boolean b = dbTran.ExecuteUpdateOnlyoneSQL(updateSql);
                                            if(b){
                                                logger.info("修改成功："+updateSql);
                                            }else{
                                                logger.error("修改错误,请检查,sql语句为"+updateSql);
                                            }
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                        logger.error("验证pdf盖章失败！");
                                        logger.error(filePathName);
                                    }


                                } else {
                                    logger.error("文件不存在：" + filePathName);
                                }

                            }
                        }
                    }



                }
            logger.info("处理创建日期"+etlField.etlRunDesc+"的数据"+dbAjFileUtil.getRow()+"条案卷数据");
            }
            long endTime = System.currentTimeMillis();
            logger.info("将未签章PDF文件转换为图片。结束。耗时："+(endTime-startTime)+"ms");
        }else{
            logger.error("备注中未带参数，不能直接运行");
        }

        return 1;

    }

    public String getAjxxJnxxPath(DBExecuteTranMgr dbTran, String ajCode, String jnxxNo, String fileName) {
        docJnxxPathOperator docJnxxPathOperator = new docJnxxPathOperator(dbTran);
        //这个可以获取到目录所在的位置。
        String ajxxJnxxPath = docJnxxPathOperator.getAjxxJnxxPath(ajCode, jnxxNo);
        //这个再拼上文件名，就是完整路径。
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxJnxxPath, fileName);
        return fileNamePath;
    }


    /**
     * 转换全部的pdf
     *
     * @param fileAddress 文件地址
     * @param filename    PDF文件名
     * @param type        图片类型
     * @param ajCode
     * @param jnxxNo
     */
    public static boolean pdf2png(String fileAddress, String filename, String filePathname, String type, String ajCode, String jnxxNo) {
        boolean flag = false;
        // 将pdf装图片 并且自定义图片得格式大小
        File file = new File(filePathname);
        String jpgName;
        try {
            PDDocument doc = PDDocument.load(file);
            PDFRenderer renderer = new PDFRenderer(doc);
            int pageCount = doc.getNumberOfPages();
            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, 500); // Windows native DPI
                // BufferedImage srcImage = resize(image, 240, 240);//产生缩略图
                jpgName = fileAddress + "\\" + filename + "_" + (i + 1) + "." + type;
                if (ImageIO.write(image, type, new File(jpgName))) {
                    if (uploadJpg(fileAddress, jpgName, ajCode, jnxxNo)) {
                        if(BasicFileUtil.deleteFile(jpgName)){
                            logger.info("删除文件成功"+jpgName);
                        }
                        logger.info("pdf转换图片并上传至档案完成");
                        flag = true;
                    } else {
                        logger.error("上传图片失败");
                    }
                }else {
                    logger.error("pdf转换图片失败");
                }

            }

        } catch (IOException e) {
            e.printStackTrace();
            logger.error("pdf转换图片失败");
        }
        return flag;
    }


    public static String getRootTempPath() {
        String classpath = PdfSealChange04.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");
    }

    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        System.out.println("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private static boolean uploadJpg(String tempPath, String jpgPathName, String ajCode, String jnxxNo) {
        boolean bRet = false;
        docClient client = getDocClient();

        if (client == null) {
            logger.error("文档服务器连接失败");
            return false;
        }

        logger.info("ajCode" + ajCode + "---jnxxNo" + jnxxNo);
        if (client.openDocument(ajCode, jnxxNo, 1)) {
            logger.info("---jpgPathName---" + jpgPathName);
            if (BasicFileUtil.isExistFile(jpgPathName)) {

                if (client.appendFile(jpgPathName)) {
                    bRet = true;
                    logger.info("文件上传成功!");
                } else {
                    logger.error("文件上传失败!" + client.getMessage());
                    bRet = false;
                }
            } else {
                bRet = false;
                logger.error("文件不存在!" + jpgPathName);
            }
            client.closeDocument();

            //*******************关闭要放在这儿。
        } else {
            logger.error("打开文档失败!" + client.getMessage());
            bRet = false;
        }


        client.disConnectServer();
        return bRet;


    }

    public static void main(String[] args) {
        //pdf2png("G:\\桌面","123","G:\\桌面\\123.pdf","jpg");
        String name = "123.pdf";
        name = BasicStringUtil.cutRightString(name, ".pdf".length());
        System.out.println(name);
    }


}
