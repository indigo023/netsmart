package netsmart.dzda.UploadCmbFile;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.docServerConfig;
import netsmart.dzda.UploadCmbFile.service.UploadTempFileService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/dzda/UploadCmbTempFileController")
public class UploadCmbTempFileController extends HttpServlet {
    Logger logger = Logger.getLogger(getClass());
    String message = "";
    String code = "";


    @RequestMapping(value = "/uploadTempFile", produces = "text/plain;charset=UTF-8")
    @ResponseBody
    public String uploadFile(HttpServletRequest request, HttpServletResponse response, @RequestParam("ZIPFILE") MultipartFile file) {

        //这也是获取上传文件的一种方式
        /*try {
            MultipartHttpServletRequest mRequest = WebUtils.getNativeRequest(request, MultipartHttpServletRequest.class);
            MultipartFile file1 = mRequest.getFile("ZIPFILE");
            System.out.println(file1.getSize());
            System.out.println("111"+file1.getOriginalFilename());
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(file1.getInputStream()));
            String lineTxt;
            *//*while ((lineTxt=bufferedReader.readLine())!=null){
                System.out.println(lineTxt);
            }*//*
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
        }*/


        MultipartHttpServletRequest mRequest = (MultipartHttpServletRequest) request;
        //获取多个文件,放入list中
        //MultiValueMap<String, MultipartFile> FileMap = mRequest.getMultiFileMap();
        //List<MultipartFile> fileList = FileMap.get("ZIPFILE");
        //System.out.println(fileList.size());
        //for (MultipartFile file3:fileList){
        //    System.out.println("list---"+file3.getOriginalFilename());
        //}
        //Map map = mRequest.getFileMap();
        MultipartFile file2 = mRequest.getFile("ZIPFILE");

        Map resMap = new HashMap();
        logger.info("进入临时档案包归档接口");
        String field01 = request.getParameter("YWLSH");
        String businessCode = request.getParameter("YWLXDM");
        String SFLSWJ = request.getParameter("SFLSWJ");

        if (BasicStringUtil.isNullString(field01, businessCode,SFLSWJ)) {
            field01 = request.getParameter("ywlsh");
            businessCode = request.getParameter("ywlxdm");
            SFLSWJ = request.getParameter("sflswj");
        }
        System.out.println("接收参数---YWLSH:" + field01 + ",YWLXDM:" + businessCode+",SFLSWJ:"+SFLSWJ);
        if (BasicStringUtil.isNotNullString(field01, businessCode,SFLSWJ)) {
            if ("1".equals(SFLSWJ)) {
                String configString = docServerConfig.getConfigString("debug.filepath");
                //按日期生成接收压缩包的文件夹
                configString = BasicFileUtil.getMakeFilePath(configString, "dzda_duidangzip", BasicDateUtil.getCurrentDateString());
                if (BasicFileUtil.makeDirectory(configString)) {
                    logger.info("文件夹创建成功!" + configString);
                }
                boolean flag = false;
                //压缩包完整路径
                String zipName = field01 + "-" + businessCode + ".zip";
                String filePathName = BasicFileUtil.getMakeFilePath(configString, zipName);
                System.out.println("filePathName");
                System.out.println(filePathName);
                if (file2.getSize() > 0) {
                    InputStream in = null;
                    FileOutputStream fileOut = null;
                    try {
                        in = file2.getInputStream();
                        fileOut = new FileOutputStream(new File(filePathName));
                        byte[] buf = new byte[1024 * 8];
                        while (true) {
                            int read = 0;
                            if (in != null) {
                                read = in.read(buf);
                            }
                            if (read == -1) {
                                break;
                            }
                            fileOut.write(buf, 0, read);
                        }
                        // 查看文件获取是否成功
                        if (fileOut.getFD().valid() == true) {
                            System.out.println("获取文件保存成功");
                            flag = true;
                        } else {
                            System.out.println("获取文件失败");
                        }
                        in.close();
                        fileOut.flush();
                        fileOut.close();
                    } catch (IOException e) {
                        logger.error("程序异常!");
                        e.printStackTrace();
                    } finally {
                        try {
                            in.close();
                            fileOut.flush();
                            fileOut.close();
                        } catch (IOException e) {
                            logger.error("程序异常!");
                            e.printStackTrace();
                        }

                    }
                    if (flag) {
                        flag = false;
                        UploadTempFileService Webutil = new UploadTempFileService();
                        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(UploadCmbTempFileController.class.getName());
                        //按压缩包名称生产解压文件夹
                        String destDir = BasicStringUtil.cutRightString(filePathName, ".zip".length());
                        BasicFileUtil.makeDirectory(destDir);
                        if (Webutil.unZip(filePathName, destDir, "utf-8")) {
                            Map<String, Object> xmlMap = Webutil.getAjxxMapFromXml(BasicFileUtil.getMakeStandardFilePath(destDir, "FLZLGD.xml"));
                            logger.info(xmlMap);

                            if (dbTranMgr.beginTran(UploadCmbTempFileController.class.getName())) {
                                //同步用户机构业务类型
                                if (Webutil.addYwlxAndUserAndBranch(dbTranMgr, xmlMap)) {
                                    String ajType = Webutil.getAjTypeFromBusiness(dbTranMgr, (String) xmlMap.get("YWLXDM"));

                                    if (BasicStringUtil.isNotNullString(ajType)) {
                                        String ajDate = (String) xmlMap.get("YWRQ");
                                        String ajYear = ajDate.substring(0, 4);
                                        synchronized (ajYear + ajType) {
                                            String ajNo = databaseIDMgr.getFieldNextValue(dbTranMgr, "LOAN_MAIN_AJXX", "AJ_NO", "always", ajYear + "-000-" + ajType);
                                            ajNo = BasicStringUtil.fillLeftString(ajNo, 6, "0");
                                            xmlMap.put("AJ_NO", ajNo);
                                        }
                                        xmlMap.put("AJ_TYPE", ajType);

                                        //生成档案及目录
                                        if (Webutil.addAjxx(dbTranMgr, xmlMap)) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            code = "0";
                                            message = Webutil.getMessage();
                                            logger.info("message:" + message);
                                        }

                                    } else {
                                        code = "0";
                                        message = "该档案类型代码【" + xmlMap.get("YWLXDM") + "】未配置！";
                                        logger.error("message:" + message);
                                    }

                                } else {
                                    code = "0";
                                    message = Webutil.getMessage();
                                    logger.error("message:" + message);
                                }

                            }


                            //上传文件并固化
                            if (flag) {
                                dbTranMgr.commitTran();
                                logger.info("message:流水号为" + xmlMap.get("YWLSH") + "档案添加成功!");
                                field01 = (String) xmlMap.get("YWLSH");
                                businessCode = (String) xmlMap.get("YWLXDM");
                                if (Webutil.appendFile(dbTranMgr, xmlMap, destDir, field01, businessCode)) {
                                    code = "1";
                                    message = "文件归档成功！";
                                    logger.info("message:" + message);
                                } else {
                                    code = "0";
                                    message = Webutil.getMessage();
                                    logger.error("message:" + message);
                                }
                                //BasicFileUtil.deleteFolder(destDir);
                                //BasicFileUtil.deleteFile(filePathName);
                            } else {
                                code = "0";
                                message = Webutil.getMessage();
                                logger.error("message:" + message);
                                dbTranMgr.rollbackTran();
                            }

                        } else {
                            code = "0";
                            message = "归档文件压缩包解压失败！";
                            logger.error("message:" + message);

                        }
                    } else {
                        code = "0";
                        message = "归档文件压缩包接收失败！";
                        logger.error("message:" + message);

                    }
                } else {
                    code = "0";
                    message = "归档文件压缩包大小为0！";
                    logger.error("message:" + message);

                }
            }else {
                code = "0";
                message = "SFLSWJ不为1!";
                logger.error("message:" + message);
            }
        } else {
            code = "0";
            message = "部分参数为空！YWLSH:" + field01 + ",YWLSDM:" + businessCode+",SFLSWJ:"+SFLSWJ;
            logger.error("message:" + message);

        }


        resMap.put("code", code);
        resMap.put("message", message);

        return BasicJsonUtil.getJsonFromMap(resMap);
    }
}
