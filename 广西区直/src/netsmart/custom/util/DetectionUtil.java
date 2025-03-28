package netsmart.custom.util;


import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import cn.hutool.core.util.ObjectUtil;
import database.DBExecuteTranMgr;
import database.DbField;
import database.DbFieldSqlUtil;
import docftp.docServerConfig;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.apache.tools.zip.ZipEntry;
import org.apache.tools.zip.ZipFile;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class DetectionUtil {
    public static final Logger log = Logger.getLogger(DetectionUtil.class.getName());

    int bufferSize = 1024;



    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map = null;


        try {
            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");

            // 创建一个HashMap来存储键值对
            map = new HashMap<>();

            // 遍历键值对数组，将每个键值对添加到map中
            for (String pair : keyValuePairs) {
                // 按等号分割键值对
                String[] entry = pair.split("=");

                // 检查数组长度，处理空值情况
                if (entry.length == 2) {
                    // 将键值对添加到map中
                    map.put(entry[0], entry[1]);
                } else if (entry.length == 1) {
                    // 将没有值的键值对添加到map中，值为空字符串
                    map.put(entry[0], "");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return map;
    }


    public static String getFileName(String yewu, String batchNumber, String type, String uuid, String ywlsh) {
        String localPath = docServerConfig.getConfigString("debug.filepath");
        String zipTempLocalPath = BasicFileUtil.getMakeFilePath(localPath, type + yewu + "TempZip", BasicDateUtil.getCurrentDateString());
        String zipName;
        if ("single".equals(type)) {
            zipName = type + "-" + ywlsh + "-" + uuid + ".zip";
        } else {
            zipName = type + "-" + batchNumber + "-" + uuid + ".zip";
        }
        if (!BasicFileUtil.isExistFolder(zipTempLocalPath)) {
            if (!BasicFileUtil.makeDirectory(zipTempLocalPath)) {
                log.error("创建文件夹失败：" + zipTempLocalPath);
            }
        }
        return BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
    }


    public static String getTempFileName(String yewu, String batchNumber, String uuid) {
        String localPath = getRootTempPath();
        String zipTempLocalPath = BasicFileUtil.getMakeFilePath(localPath, yewu + "TempZip", BasicDateUtil.getCurrentDateString());
        String zipName;
        zipName = batchNumber + "-" + uuid + ".zip";
        if (!BasicFileUtil.isExistFolder(zipTempLocalPath)) {
            if (!BasicFileUtil.makeDirectory(zipTempLocalPath)) {
                log.error("创建文件夹失败：" + zipTempLocalPath);
                return null;
            }
        }
        return BasicFileUtil.getMakeFilePath(zipTempLocalPath, zipName);
    }

    /**
     * @return 返回系统ROOT下temp路径
     */
    public static String getRootTempPath() {
        String classpath = DetectionUtil.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");

    }


    public String ygdDdelection(Map<String, Object> delectionMap, String jcJd, String childZipPathName, String childLocalUnZipFolder,
                                String md5, Map<String, Object> xwMap, String jcbgId, DBExecuteTranMgr dbTran) {
        //先删除检测结果
        String ywlsh = String.valueOf(delectionMap.get("YWLSH"));
        String ywlxdm = String.valueOf(delectionMap.get("YWLXDM"));
        String fldm = "";

        try {
            if (ywlxdm.contains("KU")) {
                fldm = "KU";
            } else {
                String[] magic = ywlxdm.split("-", -1);
                fldm = magic.length > 1 ? magic[1] : "";
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        StringBuilder res_errMessage = new StringBuilder();

        if (BasicStringUtil.isNotNullString(fldm)) {
            fldm = "%" + fldm + "%";
//        log.info("====fldm====" + fldm);


            List<Map<String, Object>> list = dbTran.ExecuteSelectAllSQL2List("select * from CHECK_YJC_JCFA_INFO");
            String jcFlag;
            String jcCode;
            String jcxh;
            String errMessage;

            for (Map<String, Object> tmpMap : list) {
                jcFlag = String.valueOf(tmpMap.get("CHECK_FLAG"));
                //GD-1-10
                jcCode = String.valueOf(tmpMap.get("CHECK_CODE"));
                jcxh = jcCode.substring(3).replace("-", "_");
                String column = "SXJC_" + jcxh;
//            log.info("=====" + jcCode + "=====");
                if ("1".equals(jcFlag)) {
                    errMessage = "";
//                //log.info(tmpMap.get("CHECK_DESC"));
//                log.info(String.valueOf(tmpMap.get("CHECK_DESC")));
                    //进行检测
                    List<Map<String, String>> jcMxList = dbTran.ExecuteSelectAllSQL2List("SELECT * FROM CHECK_YJC_JCMX_CONFIG WHERE CHECK_CODE = '" + jcCode + "' AND LX LIKE '%" + fldm + "%' AND CHECK_FLAG='1'");

                    for (Map<String, String> tmpMxMap : jcMxList) {

                        try {
                            //GD-1-1
                            /*if ("GD-1-1".equals(jcCode)) {
                                errMessage = "";
                                //固化信息有效性检测
                                errMessage = delection1$1(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }
                            }*/
                            //GD-1-2
                            if ("GD-1-2".equals(jcCode)) {
                                //元数据项数据长度检测
                                errMessage = delection1$2(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }
                            }
                            if ("GD-1-3".equals(jcCode)) {
                                //元数据项数据类型、格式检测
                                errMessage = delection1$3(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-4".equals(jcCode)) {
                                //设定值域的元数据项值域符合度检测
                                errMessage = delection1$4(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-5".equals(jcCode)) {
                                //元数据项数据值合理性检测
                                errMessage = delection1$5(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-6".equals(jcCode)) {
                                //元数据项数据包含特殊字符检测
                                errMessage = delection1$6(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-7".equals(jcCode)) {
                                //档号规范性检测-不检测
                                errMessage = "";
                            }
                            if ("GD-1-8".equals(jcCode)) {
                                //元数据项数据重复性检测-不检测
                                errMessage = "";
                            }
                            if ("GD-1-9".equals(jcCode)) {
                                //元数据项（全宗号、目录号、分类号）与档案馆要求的一致性检测-不检测
                                errMessage = "";
                            }
                            if ("GD-1-10".equals(jcCode)) {
                                //内容数据的电子属性一致性检测
                                errMessage = delection1$10(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-11".equals(jcCode)) {
                                //元数据是否关联内容数据检测
                                errMessage = delection1$11(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                        /*
                          ???
                         */
                            if ("GD-1-12".equals(jcCode)) {
                                //说明文件和目录文件规范性检测
                                errMessage = delection1$12(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                        /*
                          ????
                         */
                            if ("GD-1-13".equals(jcCode)) {
                                //信息包目录结构规范性检测
                                errMessage = delection1$13(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-1-14".equals(jcCode)) {
                                //信息包一致性检测
                                errMessage = delection1$14(delectionMap, tmpMxMap, childLocalUnZipFolder, childZipPathName, md5);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }

                            if ("GD-1-15".equals(jcCode)) {
                                //电子档案封装包规范性检测
                                errMessage = "";
                            }

                            if ("GD-1-16".equals(jcCode)) {
                                errMessage = "";
                            }
                            if ("GD-2-1".equals(jcCode)) {
                                errMessage = "";
                            }
                            if ("GD-2-2".equals(jcCode)) {
                                errMessage = "";
                            }


                            if ("GD-2-3".equals(jcCode)) {
                                //元数据项完整性检测
                                errMessage = delection2$3(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            /*if ("GD-2-4".equals(jcCode)) {
                                //元数据必填著录项目检测
                                errMessage = delection2$4(tmpMxMap, reqMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }*/

                            if ("GD-2-5".equals(jcCode)) {
                                //过程信息完整性检测
                                errMessage = delection2$5(tmpMxMap, xwMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-2-6".equals(jcCode)) {
                                //连续性元数据项检测
                                errMessage = delection2$6(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-2-7".equals(jcCode)) {
                                //内容数据完整性检测,不检测
                                errMessage = "";

                            }
                            if ("GD-2-8".equals(jcCode)) {
                                //附件数据完整性检测,不检测
                                errMessage = "";
                            }
                            if ("GD-2-9".equals(jcCode)) {
                                //归档范围检测
                                errMessage = delection2$9(delectionMap, tmpMxMap, dbTran);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }


                            }
                            if ("GD-2-10".equals(jcCode)) {
                                //信息包元数据完整性检测
                                errMessage = delection2$10(delectionMap, tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }


                            }
                            if ("GD-2-11".equals(jcCode)) {
                                //信息包内容数据完整性检测
                                errMessage = delection2$11(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }

                            if ("GD-3-1".equals(jcCode)) {
                                //信息包中元数据的可读性检测
                                errMessage = delection3$1(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }

                            }
                            if ("GD-3-2".equals(jcCode)) {
                                //目标数据库中的元数据可访问性检测
                                errMessage = "";
                            }
                            if ("GD-3-3".equals(jcCode)) {
                                //内容数据格式检测
                                errMessage = delection3$3(tmpMxMap, childLocalUnZipFolder);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }
                            }
                            if ("GD-3-4".equals(jcCode)) {
                                //内容数据的可读性检测
                                errMessage = "";
                            }
                            if ("GD-3-5".equals(jcCode)) {
                                //内容数据格式长期可用性检测
                                errMessage = "";
                            }
                            if ("GD-3-6".equals(jcCode)) {
                                //软硬件环境合规性检测
                                errMessage = "";
                            }
                            if ("GD-3-6".equals(jcCode)) {
                                //软硬件环境合规性检测
                                errMessage = "";
                            }
                            if ("GD-3-7".equals(jcCode)) {
                                //保存环境变化情况检测
                                errMessage = delection3$7(tmpMxMap);
                                if (BasicStringUtil.isNotNullString(errMessage)) {
                                    res_errMessage.append(errMessage).append(System.lineSeparator());
                                    break;
                                }
                            }
                            if ("GD-3-8".equals(jcCode)) {
                                //信息包中包含的内容数据格式合规性检测
                                errMessage = "";
                            }
                            if ("GD-3-9".equals(jcCode)) {
                                //备份数据可恢复性检测
                                errMessage = "";
                            }
                            if ("GD-4-1".equals(jcCode)) {
                                //系统环境中是否安装杀毒软件检测
                                errMessage = "";
                            }
                            if ("GD-4-2".equals(jcCode)) {
                                //病毒感染检测
                                errMessage = "";
                            }
                            if ("GD-4-3".equals(jcCode)) {
                                //载体中多余文件检测
                                errMessage = "";
                            }
                            if ("GD-4-4".equals(jcCode)) {
                                //载体读取速度检测
                                errMessage = "";
                            }
                            if ("GD-4-5".equals(jcCode)) {
                                //载体外观检测
                                errMessage = "";
                            }
                            if ("GD-4-6".equals(jcCode)) {
                                //光盘合格性检测
                                errMessage = "";
                            }
                            if ("GD-4-7".equals(jcCode)) {
                                //操作过程安全性检测
                                errMessage = "";
                            }
                            if ("GD-4-8".equals(jcCode)) {
                                //软件系统安全漏洞检测
                                errMessage = "";
                            }
                            if ("GD-4-9".equals(jcCode)) {
                                //载体保管环境安全性检测
                                errMessage = "";
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            log.error("---检测异常---");
                        }
                    }

                    if ("".equals(errMessage)) {
//                    log.info((String) tmpMap.get("CHECK_CODE") + tmpMap.get("CHECK_DESC") + "结束==检测通过");
                        //更新检测报告结果
                        String sql = "UPDATE BASIC_YJC_JCBG_INFO SET " + column + " ='√' WHERE ID='" + jcbgId + "'";
                        dbTran.ExecuteUpdateOnlyoneSQL(sql);
                    } else {
//                    log.info((String) tmpMap.get("CHECK_CODE") + tmpMap.get("CHECK_DESC") + "结束==检测结果：" + errMessage);
                        //更新检测报告结果
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE BASIC_YJC_JCBG_INFO SET " + column + " ='×' WHERE ID='" + jcbgId + "'");

                        //插入错误检测的错误信息
                        String id = dbTran.getSequence("S_BASIC_YJC_MARK_DATA");

                        dbTran.ExecuteUpdateOnlyoneSQL("insert into basic_yjc_mark_data" +
                                "  (id, jcbg_id,sixing_code, ywlsh, jc_jd, create_time, check_flag, over_flag, check_desc) values ('" + id + "', '" + jcbgId + "', '" + jcCode + "', '" + ywlsh + "', '" + jcJd + "', CURRENT_TIMESTAMP, '0', '1', '" + errMessage + "')");
                    }

                } else {

                    //更新检测报告结果
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE BASIC_YJC_JCBG_INFO SET " + column + " ='\\' WHERE ID='" + jcbgId + "'");
                    //插入未检测的信息
                    String id = dbTran.getSequence("S_BASIC_YJC_MARK_DATA");
                    dbTran.ExecuteUpdateOnlyoneSQL("insert into basic_yjc_mark_data (id, jcbg_id,sixing_code, ywlsh, jc_jd, create_time, check_flag, over_flag, check_desc) values  ('" + id + "', '" + jcbgId + "', '" + jcCode + "', '" + ywlsh + "', '" + jcJd + "', sysdate, '3未检', '1', '" + "')");
                }
            }
        } else {
            res_errMessage.append("业务类型代码中二级门类代码为空");
        }


        return res_errMessage.toString();
    }

    //内容数据的电子属性一致性检测
/*
    public String delection1$1(Map<String, String> tmpMxMap, String zipDir) {
        String message;
        StringBuilder errMessage = new StringBuilder();
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;

        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            Map<String, String> wjCaMap = new LinkedHashMap<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            wjCaMap.put(filePath, wjElement.getElementsByTagName("wjcarz").item(0).getTextContent());

                        }
                    }
                }
            }
            String wjPath;
            String wjCa;
            for (Map.Entry<String, String> entry : wjCaMap.entrySet()) {
                wjPath = entry.getKey();
                wjCa = entry.getValue();

                if ("true".equals(wjCa)) {
                    //验签
                    // 读取文件内容为字节数组
                    byte[] fileContent;
                    String encodedString = null;
                    try {
                        fileContent = Files.readAllBytes(Paths.get(wjPath));
                        // 使用Base64类将字节数组编码为Base64字符串
                        encodedString = Base64.getEncoder().encodeToString(fileContent);
                        if (BasicStringUtil.isNotNullString(encodedString)) {
                            String json = "{\n" +
                                    "\"data\":{\n" +
                                    "\"common\":{\n" +
                                    "\"businessSeq\": \"ff1b7905076e4197b53103cb4da9d4eb\",\n" +
                                    "\"cityId\": \"07550\",\n" +
                                    "\"operChannel\": \"05\"\n" +
                                    "},\n" +
                                    "\"business\":{\n" +
                                    " \t\t \t\"base64File\": \"" + encodedString + "\",\n" +
                                    "\"fileName\": \"" + new File(wjPath).getName() + "\"\n" +
                                    "}\n" +
                                    "}\n" +
                                    "} ";
                            String USERID = systemConfigMgr.getConfigString("ywxt.USERID");
                            String prik = systemConfigMgr.getConfigString("ywxt.prik");
                            String key = systemConfigMgr.getConfigString("ywxt.key");
                            String gatewaypubk = systemConfigMgr.getConfigString("gatewaypubk");
                            String reqUrl = systemConfigMgr.getConfigString("ywxt.caUrl") + "/gateway/07550/91/electronicarchive/117037";
                            String res = null;
                            try {
                                res = PostDemo.sendPost(json, reqUrl, USERID, prik, key, gatewaypubk);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            Map<String, Object> getMap = new HashMap<>();
                            if (BasicStringUtil.isNotNullString(res)) {
                                getMap = BasicJsonUtil.getMapFromJson(res);
                                String code = String.valueOf(getMap.get("code"));
                                if ("000000".equals(code)) {
                                    Map<String, Object> dataMap = new HashMap<>();
                                    dataMap = (Map<String, Object>) getMap.get("data");
                                    if (!ObjectUtil.isEmpty()(dataMap)) {
                                        Map<String, Object> businessMap = (Map<String, Object>) dataMap.get("business");
                                        if (!ObjectUtil.isEmpty()(businessMap)) {
                                            if ("1".equals(businessMap.get("verifyStatus"))) {
                                                return "";
                                            } else {
                                                message = businessMap.toString();
                                                errMessage.append(message);
                                            }
                                        }
                                    }
                                } else {
                                    message = "业务系统验签请求返回失败";
                                    log.error(message);
                                }
                            } else {
                                message = "业务系统验签请求失败";
                                log.error(message);
                                errMessage.append(message);
                            }
                        }
                    } catch (Exception e) {
                        log.error("验签异常:" + e.getMessage());
                    }


                }
            }


        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            log.error("验签异常:" + e.getMessage());
        }

        String res = checkErrorDesc + errMessage;


        return res;
    }
*/

    public String delection3$7(Map<String, String> tmpMxMap) {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(getRootPath(), "temp");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String batchPath = docServerConfig.getConfigString("destPath");


        try {
            //temp
            File folder = new File(xmlPath);
            long freeSpace = folder.getFreeSpace();
            double freeSpaceGB = (double) freeSpace / (1024 * 1024 * 1024);
            System.out.println("系统temp临时存储剩余空间：" + freeSpaceGB + " GB");

            //存储
            File folder2 = new File(batchPath);
            long freeSpace2 = folder2.getFreeSpace();
            double freeSpaceGB2 = (double) freeSpace2 / (1024 * 1024 * 1024);
            System.out.println("系统存储路径剩余空间：" + freeSpaceGB2 + " GB");
            double space = 50.0;
            if (freeSpaceGB2 < space) {
                errMessage = checkErrorDesc + ",不足50G,系统temp临时存储路径剩余空间：" + freeSpaceGB + " GB,系统存储路径剩余空间：" + freeSpaceGB2 + " GB";
            }


        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    //内容数据格式检测
    public String delection3$3(Map<String, String> tmpMxMap, String zipDir) {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");

        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));


        String[] fileType = {"doc", "docx", "xls", "xlsx", "ppt", "pptx", "zip", "rar", "avi", "wav", "png", "jpg", "gif", "jpeg", "txt", "xml", "html", "pdf", "ofd", "mp4", "bmp", "mpg", "avi", "tif"};

        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            if (BasicStringUtil.isNotNullString(wjmcValue)) {
                                boolean flag = false;
                                for (String s : fileType) {
                                    if (wjmcValue.contains(s)) {
                                        flag = true;
                                    }
                                }
                                if (!flag) {
                                    errMessage = checkErrorDesc + ",文件名:" + wjmcValue;
                                }
                            } else {
                                errMessage = checkErrorDesc;

                            }
                        }
                    }
                }
            }


        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    public String delection3$1(Map<String, String> tmpMxMap, String zipDir) {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String xwlhXmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "xwlh.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        try {
            if (!(getAjxxMapFromXml(xmlPath).size() > 0)) {
                errMessage = checkErrorDesc + ",xml文件路径名:" + xmlPath;
            }
            if (BasicFileUtil.isExistFile(xwlhXmlPath)) {
                if (!(getXwlhMapFromXml(xwlhXmlPath).size() > 0)) {
                    errMessage = checkErrorDesc + ",xml文件路径名:" + xwlhXmlPath;
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    public String delection2$11(Map<String, String> tmpMxMap, String zipDir) {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;
        int fileCount = countFiles(zipDir);

        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            List<String> resultList = new ArrayList<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            resultList.add(filePath);
                        }
                    }
                }
            }

            try {
                if (!(resultList.size() == fileCount)) {
                    errMessage = checkErrorDesc;
                }
            } catch (Exception e) {
                e.printStackTrace();
                errMessage = checkErrorDesc;

            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    /**
     * 计算文件夹下文件个数,排除两个xml文件
     */
    public int countFiles(String folderPath) {
        File folder = new File(folderPath);
        File[] files = folder.listFiles();
        int count = 0;
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    if ((!"FLZLGD.xml".equals(file.getName())) && (!"xwlh.xml".equals(file.getName()))) {
                        count++;
                    }
                } else if (file.isDirectory()) {
                    count += countFiles(file.getAbsolutePath());
                }
            }
        }
        return count;
    }

    //信息包元数据完整性检测
    public String delection2$10(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {

        //        String errMessage = "";
//        String checkErrorDesc = String.valueOf( tmpMxMap.get("CHECK_ERROR_DESC"));
//
//        try {
//            String checkFiled = String.valueOf( delectionMap.get(tmpMxMap.get("FIELD_CODE")));
//            if (BasicStringUtil.isNullString(checkFiled)) {
//                errMessage = checkErrorDesc;
//            }
//        } catch (Exception e) {
//            errMessage = checkErrorDesc;
//        }
//
//        return errMessage;


        String errMessage = "";
        try {
            String checkFiled;
            String checkErrorDesc = tmpMxMap.get("CHECK_ERROR_DESC");
            ArrayList<String> fieldValueList = getDelectionValue(delectionMap, tmpMxMap);
            for (String s : fieldValueList) {
                checkFiled = s;

                if (BasicStringUtil.isNullString(checkFiled)) {
                    errMessage = checkErrorDesc;
                }
            }

        } catch (
                Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }

        return errMessage;


    }

    //校验档案的保管期限，与业务类对应的保管期限，是否一致。
    public String delection2$9(Map<String, Object> delectionMap, Map<String, String> tmpMxMap, DBExecuteTranMgr dbTran) {
        String errMessage = "";
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String checkFiled = String.valueOf(delectionMap.get(tmpMxMap.get("FIELD_CODE")));
        String ywlxdm = String.valueOf(delectionMap.get("YWLXDM"));

        try {
            String[] magic = ywlxdm.split("-", -1);

            String YJMLDM = magic[0];
            String EJMLDM = magic[1];
            String WTDM = magic[2];
            String XH = magic.length > 3 ? magic[3] : "";
            String BH = magic.length > 4 ? magic[4] : "";
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("BASIC_DANGAN_FENLEI", "BGQXDM");

            if (BasicStringUtil.isNotNullString(YJMLDM)) {
                dbField.addWhereField(new DbField("YJMLDM", YJMLDM));

            }

            if (BasicStringUtil.isNotNullString(EJMLDM)) {
                dbField.addWhereField(new DbField("EJMLDM", EJMLDM));

            }
            if (BasicStringUtil.isNotNullString(WTDM)) {
                dbField.addWhereField(new DbField("WTDM", WTDM));

            }
            if (BasicStringUtil.isNotNullString(XH)) {
                dbField.addWhereField(new DbField("XH", XH));

            }
            if (BasicStringUtil.isNotNullString(BH)) {
                dbField.addWhereField(new DbField("BH", BH));
            }

            if (!checkFiled.equals(dbTran.getFirstSQLFieldValue(dbField.getSelectSql()))) {
                errMessage = checkErrorDesc;

            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }


    //具有连续编号性质的元数据项，是否按顺序编号，是否从指定的起始号开始编号
    public String delection2$6(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String errMessage = "";
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        try {
            List<Integer> xhList = new ArrayList<>();

            List<Map<String, Object>> docList = (List<Map<String, Object>>) delectionMap.get("docList");
            for (Map<String, Object> map : docList) {
                xhList.add(Integer.parseInt(String.valueOf(map.get("MLXH"))));
            }
            if (!isConsecutive(xhList)) {
                errMessage = checkErrorDesc;
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    /**
     * 判断list中数字是否连续
     */
    public boolean isConsecutive(List<Integer> numbers) {
        int[] array = new int[numbers.size()];
        for (int i = 0; i < numbers.size(); i++) {
            array[i] = numbers.get(i);
        }

        Arrays.sort(array);

        for (int i = 1; i < array.length; i++) {
            if (array[i] - array[i - 1] != 1) {
                return false;
            }
        }
        return true;
    }

    //应检测单个档案文件描述信息xml中的过程记录。
    public String delection2$5(Map<String, String> tmpMxMap, Map<String, Object> xwMap) {
        String errMessage = "";
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        try {

            if (ObjectUtil.isEmpty(xwMap)) {
                errMessage = checkErrorDesc;

            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }


    //保证电子文件元数据必填项的完整性,检测接口必填基础字段是否完整
    public String delection2$4(Map<String, String> tmpMxMap, Map<String, Object> reqMap) {
        StringBuilder errMessage = new StringBuilder();
        String res = "";
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        String key;
        String value;
        try {
            for (Map.Entry<String, Object> entry : reqMap.entrySet()) {
                key = entry.getKey();
                value = String.valueOf(entry.getValue());

                if (!"code".equals(key) && !"message".equals(key)) {
                    if (BasicStringUtil.isNullString(value)) {
                        errMessage.append("字段名:").append(key).append("\n");
                    }
                }

            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage.append(checkErrorDesc);

        }
        if (errMessage.length() > 0) {
            res = checkErrorDesc + "," + errMessage;
        }

        return res;
    }

    //信息包一致性检测,检测归档包HASH/MD5等是否和文件一致。一致才通过。
    public String delection1$14(Map<String, Object> delectionMap, Map<String, String> tmpMxMap, String zipDir, String zipPathName, String md5) {
        String errMessage = "";
//        String checkErrorDesc = String.valueOf( tmpMxMap.get("CHECK_ERROR_DESC"));
//        try {
//            dzdaServices dz = new dzdaServices();
//            if (!md5.equalsIgnoreCase(dz.getFileMD5Checksum(new File(zipPathName)))) {
//                errMessage = checkErrorDesc + ",文件路径:" + zipPathName;
//            }
//        } catch (Exception e) {
//            // TODO: handle exception
//            e.printStackTrace();
//            errMessage = checkErrorDesc;
//        }

        return errMessage;
    }


    //保证电子文件元数据项的完整性，判断电子文件元数据项是否存在缺项情况。检测电子文件是否有：文件名、文件类型、文件大小信息
    public String delection2$3(Map<String, String> tmpMxMap, String zipDir) {
        String errMessage = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            Map<String, String> wjSizeMap = new LinkedHashMap<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    String filePath;

                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            wjSizeMap.put(filePath, wjElement.getElementsByTagName("wjdx").item(0).getTextContent());

                        }
                    }
                }
            }

            String key;
            String value;
            for (Map.Entry<String, String> entry : wjSizeMap.entrySet()) {
                key = entry.getKey();
                value = entry.getValue();

                try {
                    if (!key.contains(".") || BasicStringUtil.isNullString(value)) {
                        errMessage = checkErrorDesc + ",文件名:" + key;
                        break;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    errMessage = checkErrorDesc;
                }
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage = checkErrorDesc;

        }

        return errMessage;
    }

    //检测传过来的归档包包含的内容是否齐全
    public String delection1$13(Map<String, String> tmpMxMap, String zipDir) {
        StringBuilder errMessage = new StringBuilder();
        String res = "";
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;
        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            List<String> resultList = new ArrayList<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            resultList.add(filePath);
                        }
                    }
                }
            }

            try {
                // 输出结果
                for (String result : resultList) {
                    if (!BasicFileUtil.isExistFile(result)) {
                        errMessage.append("相对路径:").append(getString(result)).append("\n");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                errMessage.append(checkErrorDesc);
            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage.append(checkErrorDesc);
        }
        if (errMessage.length() > 0) {
            res = checkErrorDesc + "," + errMessage;
        }

        return res;
    }

    //检测归档包组织层级是否符合规范
    public String delection1$12(Map<String, String> tmpMxMap, String zipDir) {
        StringBuilder errMessage = new StringBuilder();
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;
        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            List<String> resultList = new ArrayList<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            resultList.add(filePath);
                        }
                    }
                }
            }

            try {
                // 输出结果
                for (String result : resultList) {
                    if (!BasicFileUtil.isExistFile(result)) {
                        errMessage.append("相对路径:").append(getString(result)).append("\n");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                errMessage.append(checkErrorDesc);

            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage.append(checkErrorDesc);

        }

        return errMessage.toString();
    }

    //元数据是否关联内容数据检测,检测文件是否都存在。
    public String delection1$11(Map<String, String> tmpMxMap, String zipDir) {
        StringBuilder errMessage = new StringBuilder();
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;
        String res = "";
        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            List<String> resultList = new ArrayList<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            resultList.add(filePath);
                        }
                    }
                }
            }

            try {
                // 输出结果
                for (String result : resultList) {
                    if (!BasicFileUtil.isExistFile(result)) {
                        errMessage.append("相对路径:").append(getString(result)).append("\n");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                errMessage.append(checkErrorDesc);

            }
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage.append(checkErrorDesc);

        }
        if (errMessage.length() > 0) {
            res = checkErrorDesc + "," + errMessage;
        }

        return res;
    }

    //内容数据的电子属性一致性检测
    public String delection1$10(Map<String, String> tmpMxMap, String zipDir) {
        StringBuilder errMessage = new StringBuilder();
        String xmlPath = BasicFileUtil.getMakeStandardFilePath(zipDir, "FLZLGD.xml");
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        String filePath;

        try {
            File inputFile = new File(xmlPath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            org.w3c.dom.Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();
            NodeList docNodeList = doc.getElementsByTagName("doc");
            Map<String, String> wjMd5Map = new LinkedHashMap<>();
            Map<String, String> wjSizeMap = new LinkedHashMap<>();

            for (int i = 0; i < docNodeList.getLength(); i++) {
                Node docNode = docNodeList.item(i);
                if (docNode.getNodeType() == Node.ELEMENT_NODE) {
                    org.w3c.dom.Element docElement = (org.w3c.dom.Element) docNode;
                    String mlbhValue = docElement.getElementsByTagName("mlbh").item(0).getTextContent();
                    NodeList wjNodeList = docElement.getElementsByTagName("wj");
                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            wjMd5Map.put(filePath, wjElement.getElementsByTagName("wjmd5").item(0).getTextContent());

                        }
                    }


                    for (int j = 0; j < wjNodeList.getLength(); j++) {
                        Node wjNode = wjNodeList.item(j);
                        if (wjNode.getNodeType() == Node.ELEMENT_NODE) {
                            org.w3c.dom.Element wjElement = (org.w3c.dom.Element) wjNode;
                            String wjmcValue = wjElement.getElementsByTagName("wjmc").item(0).getTextContent();
                            filePath = BasicFileUtil.getMakeStandardFilePath(zipDir, mlbhValue, wjmcValue);
                            wjSizeMap.put(filePath, wjElement.getElementsByTagName("wjdx").item(0).getTextContent());

                        }
                    }
                }
            }


            String wjPath;
            String wjMd5;
            String wjSize;
            for (Map.Entry<String, String> entry : wjMd5Map.entrySet()) {
                wjPath = entry.getKey();
                wjMd5 = entry.getValue();

                try {
                    if (!wjMd5.equalsIgnoreCase(getFileMD5Checksum(new File(wjPath)))) {
                        errMessage.append("相对路径:").append(getString(wjPath)).append("\n");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    errMessage.append(checkErrorDesc);
                }
            }

            for (Map.Entry<String, String> entry : wjSizeMap.entrySet()) {
                wjPath = entry.getKey();
                wjSize = entry.getValue();

                try {
                    if (!wjSize.equalsIgnoreCase(String.valueOf(BasicFileUtil.getFileSize(wjPath)))) {
                        errMessage.append("相对路径:").append(getString(wjPath)).append("\n");
                    }
                    if (!(Integer.parseInt(wjSize) > 0)) {
                        errMessage.append("文件大小为0,相对路径:").append(getString(wjPath)).append("\n");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    errMessage.append(checkErrorDesc);
                }
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            errMessage.append(checkErrorDesc);
        }

        String res = "";
        if (errMessage.length() > 0) {
            res = checkErrorDesc + "," + errMessage;
        }

        return res;
    }

    //元数据项数据包含特殊字符检测
    public String delection1$6(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String errMessage = "";
        String checkFiled = String.valueOf(delectionMap.get(tmpMxMap.get("FIELD_CODE")));
//        String checkMagic = String.valueOf(tmpMxMap.get("CHECK_MAGIC"));
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
        try {
//            Pattern pattern = Pattern.compile("[^\\u4e00-\\u9fa5a-zA-Z0-9ａ-ｚＡ-Ｚ０-９-():,.·&+—（）－：、 /\\\\]");
            Pattern pattern = Pattern.compile("[^\\u4e00-\\u9fa5a-zA-Z0-9ａ-ｚＡ-Ｚ０-９-():,.．·&+—（）－：、~#$%*=/?…^@!《》 \\\\]");
            Matcher my_match = pattern.matcher(checkFiled);
            boolean check = my_match.find();
            if (check) {
                errMessage = checkErrorDesc;
            }
        } catch (Exception e) {
            errMessage = checkErrorDesc;
        }

        return errMessage;
    }


    //元数据项数据值合理性检测
    public String delection1$5(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String errMessage = "";
        String checkFiled = String.valueOf(delectionMap.get(tmpMxMap.get("FIELD_CODE")));
        String checkMagic = String.valueOf(tmpMxMap.get("CHECK_MAGIC"));
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        if ("日期".equalsIgnoreCase(checkMagic)) {

            SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
            try {
                //增加强判断条件，否则 诸如20220229也可判断出去
                format.setLenient(false);
                Date date = format.parse(checkFiled);

                Date dt = new Date();
                Date date2 = format.parse(BasicDateUtil.getDateAfterDayDateString(format.format(dt), 1));
                if (!date.before(date2)) {
                    errMessage = checkErrorDesc;
                }
            } catch (Exception e) {
                errMessage = checkErrorDesc;
            }
        }
        return errMessage;
    }

    public String delection1$4(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String errMessage = "";
        String checkFiled = String.valueOf(delectionMap.get(tmpMxMap.get("FIELD_CODE")));
        String checkMagic = String.valueOf(tmpMxMap.get("CHECK_MAGIC"));
        String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));

        boolean jcflag = false;
        String[] str = checkMagic.split(",", -1);
        for (String s : str) {
            if (checkFiled.equals(s)) {
                //System.out.println("在域值范围，通过");
                jcflag = true;
                break;
            }
        }
        if (!jcflag) {
            errMessage = checkErrorDesc;
        }
        return errMessage;
    }

    public String delection1$3(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String errMessage = "";
        try {
            String checkFiled;
            String checkMagic = String.valueOf(tmpMxMap.get("CHECK_MAGIC"));
            String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
            ArrayList<String> fieldValueList = getDelectionValue(delectionMap, tmpMxMap);
            for (String s : fieldValueList) {
                checkFiled = String.valueOf(s);
                if ("日期".equalsIgnoreCase(checkMagic)) {

                    SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
                    try {
                        //增加强判断条件，否则 诸如20220229也可判断出去
                        format.setLenient(false);
                        format.parse(checkFiled);
                    } catch (Exception e) {
                        errMessage = checkErrorDesc;
                    }
                } else if ("金额".equalsIgnoreCase(checkMagic)) {
                    try {
                        Double.parseDouble(checkFiled);
                    } catch (Exception e) {
                        errMessage = checkErrorDesc;
                    }
                }
            }

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
        }

        return errMessage;
    }

    public String delection1$2(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        //元数据项数据长度检测
        String errMessage = "";
        try {
            String checkFiled;
            String checkMagic = String.valueOf(tmpMxMap.get("CHECK_MAGIC"));
            ArrayList<String> fieldValueList = getDelectionValue(delectionMap, tmpMxMap);
            for (String s : fieldValueList) {
                checkFiled = String.valueOf(s);
                int itemDbCodeValueLen = checkFiled.length();
                String checkErrorDesc = String.valueOf(tmpMxMap.get("CHECK_ERROR_DESC"));
                String[] magic = checkMagic.split("-", -1);
                String magicModel = magic[0];
                String magicValue = magic[1];
                if ("小于".equalsIgnoreCase(magicModel)) {
                    if (itemDbCodeValueLen >= Integer.parseInt(magicValue)) {
                        errMessage = checkErrorDesc;
                    }
                } else if ("大于".equalsIgnoreCase(magicModel)) {
                    if (itemDbCodeValueLen <= Integer.parseInt(magicValue)) {
                        errMessage = checkErrorDesc;
                        break;
                    }
                } else if ("等于".equalsIgnoreCase(magicModel)) {
                    if (itemDbCodeValueLen != Integer.parseInt(magicValue)) {
                        errMessage = checkErrorDesc;
                        break;
                    }
                } else if ("小于等于".equalsIgnoreCase(magicModel)) {
                    if (itemDbCodeValueLen > Integer.parseInt(magicValue)) {
                        errMessage = checkErrorDesc;
                        break;
                    }
                } else if ("大于等于".equalsIgnoreCase(magicModel)) {
                    if (itemDbCodeValueLen < Integer.parseInt(magicValue)) {
                        errMessage = checkErrorDesc;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return errMessage;
    }

    public ArrayList<String> getDelectionValue(Map<String, Object> delectionMap, Map<String, String> tmpMxMap) {
        String checkFiled;
        Map<String, Object> tmpMap;
        List<Map<String, Object>> tmpListMap;
        List<Map<String, Object>> docList;
        ArrayList<String> valueList = new ArrayList<>();
        try {
            //String str="DOCS-DOC-CLLB-WJMC";
            String str = tmpMxMap.get("FIELD_CODE");
            String[] values = str.split("-", -1);

            if (values.length == 1) {
                checkFiled = String.valueOf(delectionMap.get(values[0]));
                //System.out.println(checkFiled);
                valueList.add(checkFiled);
            } else if (values.length == 3) {
                docList = (List<Map<String, Object>>) delectionMap.get("docList");//222
                //System.out.println(docList);
                for (Map<String, Object> stringObjectMap : docList) {
                    tmpMap = stringObjectMap;
                    checkFiled = String.valueOf(tmpMap.get(values[2]));
                    //System.out.println(tmpMap.get(values[2]));
                    valueList.add(checkFiled);
                }
            } else if (values.length == 4) {

                docList = (List<Map<String, Object>>) delectionMap.get("docList");//222
                System.out.println(docList.size());
                for (Map<String, Object> stringObjectMap : docList) {
                    if (stringObjectMap.get("images") != null) {
                        //System.out.println(22);
                        tmpListMap = (List<Map<String, Object>>) stringObjectMap.get("images");
                        for (Map<String, Object> objectMap : tmpListMap) {
                            tmpMap = objectMap;
                            System.out.println(tmpMap.get(values[3]));
                            checkFiled = String.valueOf(tmpMap.get(values[3]));
                            valueList.add(checkFiled);
                        }
                    }
                }
            }


        } catch (Exception e) {
            e.printStackTrace();
            return valueList;
        }
        //System.out.println(checkFiled);
        return valueList;
    }


    /**
     * @return 返回das临时路径
     */
    public String getRootPath() {
        String classpath = DetectionUtil.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }


    /**
     * 校验文件MD5值
     *
     * @param file 文件file对象
     * @return 文件MD5值
     */
    public String getFileMD5Checksum(File file) {
        StringBuilder sb = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }

            fis.close();
            byte[] md5Bytes = md.digest();
            sb = new StringBuilder();
            for (byte md5Byte : md5Bytes) {
                sb.append(Integer.toString((md5Byte & 0xff) + 0x100, 16).substring(1));
            }
        } catch (NoSuchAlgorithmException | IOException e) {
            e.printStackTrace();
        }

        if (sb != null) {
            return sb.toString();
        }
        return null;
    }


    public static String findZipFile(File file) {
        if (file != null) {
            File[] f = file.listFiles();
            if (f != null) {
                for (File value : f) {
                    String retStr = findZipFile(value);
                    if (retStr != null) {
                        return retStr;
                    }
                }
            } else {
                if ((file.getName()).contains(".zip")) {
                    return file.getParent();
                }
            }
        }
        return null;
    }

    /**
     * @param zipFilename 压缩包完整路径
     * @param destFolder  解压目录完整路径
     * @param uniCode     字符集编码
     * @return
     */
    public boolean unZip(String zipFilename, String destFolder, String uniCode) {
        System.out.println("开始解压文件--");

        BufferedInputStream bis = null;
        BufferedOutputStream bos = null;
        ZipFile zipFile = null;

        try {
            zipFile = new ZipFile(zipFilename, uniCode);
            Enumeration<ZipEntry> e;
            e = zipFile.getEntries();
            while (e.hasMoreElements()) {
                ZipEntry zipEntry = e.nextElement();

                String outPutPath = FilenameUtils.concat(destFolder, zipEntry.getName());

                if (zipEntry.isDirectory()) {
                    File file = new File(outPutPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                } else {
                    String folderPath = FilenameUtils.getFullPath(outPutPath);
                    File file = new File(folderPath);
                    if (!file.exists()) {
                        file.mkdirs();
                    }

                    bis = new BufferedInputStream(zipFile.getInputStream(zipEntry));
                    bos = new BufferedOutputStream(new FileOutputStream(outPutPath), bufferSize);

                    int readCount = 0;
                    byte[] data = new byte[1024];
                    while ((readCount = bis.read(data, 0, 1024)) != -1) {
                        bos.write(data, 0, readCount);
                    }

                    bis.close();
                    bos.close();
                }
            }

            return true;
        } catch (Exception ex) {
            log.error(ex.getMessage());
            ex.printStackTrace();
            return false;
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
                if (bos != null) {
                    bos.close();
                }
                if (zipFile != null) {
                    ZipFile.closeQuietly(zipFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * FLZLGD.xml内数据
     */
    public Map<String, Object> getAjxxMapFromXml(String xmlPath) {
        HashMap<String, Object> zipDataMap = new HashMap<>();

        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new File(xmlPath));
        } catch (DocumentException e) {
            e.printStackTrace();
        }

        try {
            if (document != null) {
                Iterator<Element> it = document.getRootElement().elementIterator();
                List<Map<String, Object>> list = new ArrayList<>();

                while (it.hasNext()) {
                    Element docsElement = it.next();
                    if ("docs".equals(docsElement.getName())) {
                        Iterator<Element> itt = docsElement.elementIterator();
                        while (itt.hasNext()) {
                            Element docsChild = itt.next();
                            if ("doc".equals(docsChild.getName())) {
                                Map<String, Object> docMap = new TreeMap<>();

                                Iterator<Element> iterator = docsChild.elementIterator();
                                while (iterator.hasNext()) {
                                    Element docChild = iterator.next();
                                    if ("images".equals(docChild.getName())) {
                                        List<Map<String, Object>> imageList = new ArrayList<>();

                                        Iterator<Element> wjiterator = docChild.elementIterator();
                                        while (wjiterator.hasNext()) {
                                            Element wjdocChild = wjiterator.next();
                                            Map<String, Object> zwjMap = new TreeMap<>();
                                            if ("wj".equals(wjdocChild.getName())) {
                                                Iterator<Element> zwjiterator = wjdocChild.elementIterator();
                                                while (zwjiterator.hasNext()) {
                                                    Element zwjdocChild = zwjiterator.next();
                                                    zwjMap.put(zwjdocChild.getName().toUpperCase(), zwjdocChild.getStringValue());
                                                }


                                            }
                                            imageList.add(zwjMap);
                                        }
                                        docMap.put("images", imageList);
                                    } else {
                                        docMap.put(docChild.getName().toUpperCase(), docChild.getStringValue());
                                    }
                                }

                                list.add(docMap);
                            }
                        }
                    } else {
                        zipDataMap.put(docsElement.getName().toUpperCase(), docsElement.getStringValue());
                    }
                }

                zipDataMap.put("docList", list);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return zipDataMap;
    }


    //获取文件上一层
    private String getString(String filewzPath) {
        File file = new File(filewzPath);

//      String fileName = file.getName();  // 获取文件名

        String parentDirectory = new File(file.getParent()).getParent();  // 获取父级目录路径

        Path basePath = Paths.get(parentDirectory);  // 创建基础路径

        Path filePath = Paths.get(filewzPath);  // 创建完整路径

        Path relativePath = basePath.relativize(filePath);  // 获取相对路径

        return relativePath.toString();
    }


    /**
     * 获取xwlh.xml内数据
     */
    public Map<String, Object> getXwlhMapFromXml(String xmlPath) {
        Map<String, Object> zipDataMap = new LinkedHashMap<>();

        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new File(xmlPath));
        } catch (DocumentException e) {
            e.printStackTrace();
        }

        try {
            if (document != null) {
                Iterator<Element> it = document.getRootElement().elementIterator();
                List<Map<String, Object>> list = new ArrayList<>();


                while (it.hasNext()) {
                    Element docsChild = it.next();
                    if ("过程信息".equals(docsChild.getName())) {
                        Map<String, Object> docMap = new TreeMap<>();

                        Iterator<Element> iterator = docsChild.elementIterator();
                        while (iterator.hasNext()) {
                            Element docChild = iterator.next();

                            docMap.put(docChild.getName().toUpperCase(), docChild.getStringValue());

                        }

                        list.add(docMap);
                    }
                }

                zipDataMap.put("文件", list);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return zipDataMap;
    }
}
