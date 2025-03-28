package netsmart.picexif;

import basic.*;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class GetPicExifAction {
    private static final Logger log = Logger.getLogger("netsmart.picexif.GetPicExifAction");

    //获取文档服务
    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return client.connectServer(ip, port, "libo", "8080") ? client : null;
    }

    //获取root路径
    public static String getRootPath() {
        String classpath = GetPicExifEtl.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    public boolean getExifData(String ajCode) {
        boolean flag = false;
        log.info("----获取档案图片Exif信息开始运行----");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        if (getAjxxExif(ajCode, dbTran)) {
            flag = true;
        } else {
            flag = false;
        }

        return flag;
    }

    private boolean getAjxxExif(String ajCode, DBExecuteTranMgr dbTran) {
        boolean retflag = false;
        if (BasicStringUtil.isNotNullString(ajCode)) {
            Map jnxxDataMap = dbTran.ExecuteSelectAllSQL("select jnxx_no from  where aj_code = '" + ajCode + "'");
            if (jnxxDataMap.size() > 1) {
                Map dataMap = new HashMap();
                String jnxxNo = "";
                for (int i = 1; i < jnxxDataMap.size(); i++) {
                    dataMap = (Map) jnxxDataMap.get(String.valueOf(i));
                    jnxxNo = (String) dataMap.get("JNXX_NO");
                    if (getJnxxExif(ajCode, jnxxNo, dbTran)) {
                        retflag = true;
                    } else {
                        retflag = false;
                    }
                }
            } else {
                log.error("---档案下没有目录---aj_code：" + ajCode);
                //是否返回true
                retflag = true;
            }
        } else {
            log.error("----获取到参数不全----aj_code：" + ajCode);
        }
        return retflag;
    }

    private boolean getJnxxExif(String ajCode, String jnxxNo, DBExecuteTranMgr dbTran) {
        boolean retflag = false;
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
            Map fileDataMap = dbTran.ExecuteSelectAllSQL("select page_no from loan_main_file where aj_code = '" + ajCode + "' and jnxx_no = " + jnxxNo);
            if (fileDataMap.size() > 1) {
                Map dataMap = new HashMap();
                String pageNo = "";
                for (int i = 1; i < fileDataMap.size(); i++) {
                    dataMap = (Map) fileDataMap.get(String.valueOf(i));
                    pageNo = (String) dataMap.get("PAGE_NO");
                    if (getFileExif(ajCode, jnxxNo, pageNo, dbTran)) {
                        retflag = true;
                    } else {
                        retflag = false;
                    }
                }

            } else {
                log.error("---档案目录下没有文件---aj_code：" + ajCode + ",jnxx_no:" + jnxxNo);
                //是否返回true
                retflag = true;
            }

        } else {
            log.error("----获取到参数不全----aj_code：" + ajCode + ",jnxx_no:" + jnxxNo);
        }

        return retflag;
    }

    private boolean getFileExif(String ajCode, String jnxxNo, String pageNo, DBExecuteTranMgr dbTran) {
        boolean retflag = false;
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo, pageNo)) {
            String localPath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", ajCode);
            if (makeDir(localPath)) {
                String fileName = "";
                String filePathName = "";
                docClient client = getDocClient();
                if (client != null) {
                    client.setLocalDirectory(localPath);
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        fileName = client.loadFile(Integer.valueOf(pageNo));
                        if (BasicStringUtil.isNotNullString(fileName)) {
                            filePathName = BasicFileUtil.getMakeStandardFilePath(localPath, fileName);
                            log.info("---下载文件位置名称为：" + filePathName);
                            retflag = true;
                        } else {
                            log.info("---下载文件失败，" + client.getMessage());
                        }
                        client.closeDocument();
                    } else {
                        log.info("下载文件失败！，" + client.getMessage());
                    }
                } else {
                    log.info("文档服务连接失败了！，" + client.getMessage());
                }
                client.disConnectServer();
                if (retflag) {
                    //判断一下是为图片文件
                    if (fileName.endsWith("pdf") || fileName.endsWith("jpg") || fileName.endsWith("jpeg") || fileName.endsWith("png") || fileName.endsWith("bmp")) {
                        Map dataMap = exiftest.getExifData(filePathName);
                        String picHash = BasicFileSHA1.getSHA1(filePathName);
                        dataMap.put("PIC_HASH", picHash);
                        log.info("---获取到的map数据为：" + dataMap);
                        String inssql = "insert into loan_main_file_exif(PIC_HASH,DATE_TIME,COMPRESSION,IMAGE_WIDTH,IMAGE_HEIGHT,MAKE,GPS_ALTITUDE,ISO_SPEED_RATINGS,EXPOSURE_TIME,EXPOSURE_MODE,F_NUMBER,COLOR_SPACE,SCENE_TYPE,MAX_APERTURE_VALUE) "
                                + "values('{:PIC_HASH}','{:DATE_TIME}','{:COMPRESSION}','{:IMAGE_WIDTH}','{:IMAGE_HEIGHT}','{:MAKE}','{:GPS_ALTITUDE}','{:ISO_SPEED_RATINGS}','{:EXPOSURE_TIME}','{:EXPOSURE_MODE}','{:F_NUMBER}','{:COLOR_SPACE}','{:SCENE_TYPE}','{:MAX_APERTURE_VALUE}')";
                        inssql = BasicParamString.getParseString(inssql, dataMap);
                        if (dbTran.ExecuteUpdateOnlyoneSQL(inssql)) {
                            log.info("---插入图片exif数据成功！---");
                            if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_FILE SET FILE_SHA1 = '" + picHash + "' where aj_code = '" + ajCode + "' and jnxx_no = " + jnxxNo + " and page_no = '" + pageNo + "'")) {
                                log.info("---修改文件hash值成功！---");
                                retflag = true;
                            } else {
                                log.error("---修改文件hash值失败！---");
                                retflag = false;
                            }
                        } else {
                            log.error("---插入图片exif数据失败！---inssql：" + inssql);
                            retflag = false;
                        }
                    } else {
                        log.info("----此文件不是图片文件，直接跳过---");
                        retflag = false;
                    }
                } else {
                    log.error("---下载过程中遇到问题---");
                }
            } else {
                log.error("---文件存储路径创建失败----");
                ;
            }
        } else {
            log.error("----获取到参数不全----aj_code：" + ajCode + ",jnxx_no:" + jnxxNo + ",page_no:" + pageNo);
        }
        return retflag;
    }

    private boolean makeDir(String localPath) {
        boolean flag = false;
        if (BasicFileUtil.isExistFolder(localPath)) {
            flag = true;
        } else {
            if (BasicFileUtil.makeDirectory(localPath)) {
                flag = true;
            } else {
                log.info("创建存放下载文件的文件夹失败了，localPath:" + localPath);
            }
        }
        return flag;
    }

}
