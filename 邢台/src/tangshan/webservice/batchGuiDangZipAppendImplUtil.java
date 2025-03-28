package tangshan.webservice;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import org.apache.log4j.Logger;

import javax.activation.DataHandler;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class batchGuiDangZipAppendImplUtil {
    private final Logger logger = Logger.getLogger(batchGuiDangZipAppendImplUtil.class.getName());

    public boolean getGuiDangRequestResult(String ywdataCount, DataHandler dataHandler, Map resultMap, DBExecuteTranMgr dbTran) {
        boolean retFlag = false;
        try {
            // 我们双方约定好，压缩包中最多放多少笔业务包。
            // 这个参数，后期可以进行约定，并做成可配置。
            if (Integer.valueOf(ywdataCount) < 50) {
                // 将字符串bytebase转zip。
                // 准备zip生成的路径及名称
                String localPath = docServerConfig.getConfigString("debug.filepath");
                String zipTempBatchLocalPath = BasicFileUtil.getMakeFilePath(localPath, "guidangTempBatchZip", BasicDateUtil.getCurrentDateString());
                String zipBatchName = ywdataCount + "-Batch-" + System.currentTimeMillis() + ".zip";
                // 生成zip
                if (makeBatchZipFile(zipTempBatchLocalPath, zipBatchName, dataHandler, resultMap)) {
                    // 解压zip文件
                    String zipBatchPathName = BasicFileUtil.getMakeFilePath(zipTempBatchLocalPath, zipBatchName);
                    String localUnBatchZipFolder = BasicFileUtil.getMakeFilePath(zipTempBatchLocalPath, zipBatchName.replace(".zip", ""));
                    if (unBatchZipFile(zipBatchPathName, localUnBatchZipFolder, resultMap)) {
                        // 解压好了以后，我们就开始循环处理解压后文件夹下的所有压缩包文件了。
                        logger.info("batch---0001-----------------------------进行压缩包处理程序！--------------------------------");


                        File fileFolder = new File(localUnBatchZipFolder);
                        String parentUnzipDestPath = getFile(fileFolder);

                        String zipName = null;
                        File file = new File(parentUnzipDestPath).getAbsoluteFile();
                        String[] dir = file.list();
                        int zipFileSize = dir.length;
                        logger.info("batch---0002-------压缩包解压后内部文件集---fileList:" + dir);
                        logger.info("batch---0003-------压缩包解压后内部文件集---zipFileSize:" + zipFileSize);

                        List resultList = new ArrayList();
                        boolean errFlag = true;
                        for (int i = 0; i < zipFileSize; i++) {
                            Map errorMap = new HashMap();

                            logger.info("batch---0004循环次数：" + (i + 1) + ";--------list.length:" + file.list().length + ";dir[i]为：" + dir[i]);
                            if (dir[i].endsWith(".zip")) {
                                // 得到的压缩包的名称为：
                                zipName = dir[i];

                                /**
                                 * 在这里in如
                                 */
                                singleGuiDangImplUtil sgdUtil = new singleGuiDangImplUtil();
                                if (sgdUtil.doUnzipAndSaxXmlAndAppendFileUtil(parentUnzipDestPath, zipName, resultMap)) {
                                    retFlag = true;
//									errorMap.put("ywlsh-code", "1");
//									errorMap.put("ywlsh-zipname", zipName);
                                } else {
                                    logger.error("batch---0005---解压、解析、上传等相关操作失败了,退出循环！");
                                    if (resultMap.isEmpty()) {
                                        resultMap.put("message", "single-0102---解压、解析、上传等相关操作失败了,退出循环！");
                                    }
                                    retFlag = false;
                                    errFlag = false;


//									String fileName ="20210607-043116-f161654255724dd59d09531557db99ba.zip";
//							        String ywlsh = fileName.split(".zip")[0].split("-")[2];
//							        System.out.println(ywlsh);

//									String fileName ="20210607-043116-f161654255724dd59d09531557db99ba.zip";
                                    String ywlsh = zipName.split(".zip")[0].split("-")[2];
                                    logger.info("截取zipname后的业务流水号为：" + ywlsh);

//									errorMap.put("ywlsh-code", "0");
                                    errorMap.put("ywlsh", ywlsh);
                                    errorMap.put("message", resultMap.get("message"));

                                    resultList.add(errorMap);
                                }


                            } else {
                                logger.info("batch---0006------发现压缩包内部出现了非zip的文件。：" + parentUnzipDestPath);
                            }

                        }

                        if (retFlag && errFlag) {
                            resultMap.put("code", "1");
                            resultMap.put("message", "归档成功！");
                        } else {
                            resultMap.put("code", "0");
                            resultMap.put("message", "归档失败了！");
                        }

                        resultMap.put("fhqd", resultList);

                        logger.info("batch---0007-----------------------------进行压缩包处理程序！--------------------------------");

                    } else {
                        logger.error("batch---0008----解压zip文件失败了！");
                        if (resultMap.isEmpty()) {
                            resultMap.put("message", "batch----解压zip文件失败了！");
                        }
                    }

                } else {
                    logger.error("batch---0009----生成zip文件失败了！");
                    if (resultMap.isEmpty()) {
                        resultMap.put("message", "batch---0010----生成zip文件失败了！");
                    }
                }

            } else {
                resultMap.put("message", "batch---0011--业务系统传递的压缩包中的业务包过多，不予处理！当前传递数量为：" + ywdataCount);
                logger.error("batch---0011-----业务系统传递的压缩包中的业务包过多，不予处理！当前传递数量为：" + ywdataCount);
            }

        } catch (Exception e) {
            logger.error("batch---0012----系统异常了！", e);
        }


        if (BasicStringUtil.isNullString((String) resultMap.get("code"))) {
            resultMap.put("code", "0");
        }

        logger.info("批量压缩包归档接口调用，返回结果为：" + resultMap);

        return retFlag;
    }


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
                if ((file.getName()).contains(".zip")) {
                    String str = file.getParent();
                    return str;
                }
            }
        }
        return null;
    }


    /**
     * zip文件解压 zipPathName 解压的压缩文件完整路径。 zipFolder 解压存放路径
     */
    private boolean unBatchZipFile(String zipPathName, String localUnZipFolder, Map resultMap) {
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
                logger.error("batch---0013---待解压文件并不存在，filePathName:" + zipPathName);
                resultMap.put("message", "batch---0013---待解压文件并不存在！");
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("batch---0014---解压文件异常了！路径：" + zipPathName + "!!!", e);
            resultMap.put("message", "batch---0014---解压文件异常了！");
        }
        return retFlag;

    }

    private boolean makeBatchZipFile(String zipTempLocalPath, String zipName, DataHandler dataHandler, Map resultMap) {
        if (!BasicFileUtil.isExistFolder(zipTempLocalPath)) {
            if (!BasicFileUtil.makeDirectory(zipTempLocalPath)) {
                logger.error("batch---0015---将base64转zip包前，生成临时存放路径失败了！");
                resultMap.put("message", "batch---0015---将base64转zip包前，生成临时存放路径失败了！");
                return false;
            }
        }

        String destZipFilePath = BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
        getZipFromHandle(destZipFilePath, dataHandler);
        if (BasicFileUtil.isExistFile(destZipFilePath)) {
            return true;
        } else {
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
//			logger.error("batch---0016---生成zip异常001", e);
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
//				logger.error("batch---0017---生成zip异常002", e);
//			}
//		}

//		return true;
    }


    public String getZipFromHandle(String destZipFilePath, DataHandler dataHandler) {
        //datahandler形成文件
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


    public boolean markStartRequestFlag(DBExecuteTranMgr dbTran, String ywdataCount) {
        String insertSql = "insert into basic_batch_guidangmark_info (create_time,req_man,mark_flag,ywdata_Count) values (sysdate,'huaxin','0','" + ywdataCount + "')";
        if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
            logger.info("batch---0018---设置拦截标志成功！等待后续操作。。。");
            return true;
        } else {
            logger.error("batch---0019----设置拦截标志失败！");
            return false;
        }
    }

    public boolean markEndRequestFlag(DBExecuteTranMgr dbTran) {

        if (dbTran.isExistsData("select mark_flag from basic_batch_guidangmark_info where mark_flag ='0'  ")) {
            String insertSql = "update basic_batch_guidangmark_info set mark_flag ='1' where mark_flag ='0' ";
            if (dbTran.ExecuteUpdateSQL(insertSql) > 0) {
                logger.info("batch---0020----关停拦截标志成功！程序结束");
                return true;
            } else {
                logger.error("batch---0021----关停拦截标志失败！");
                return false;
            }
        } else {
            return true;
        }


    }


}
