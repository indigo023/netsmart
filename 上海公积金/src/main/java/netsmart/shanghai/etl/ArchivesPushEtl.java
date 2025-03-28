package netsmart.shanghai.etl;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import database.cnfConnection.cnfDBExecuteTranMgr;
import database.databaseIDMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.enums.ZhengJianLeiXingEnum;
import netsmart.shanghai.util.HttpPostUtil;
import netsmart.shanghai.util.SftpUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 档案馆推送ETL
 */
public class ArchivesPushEtl implements EtlCustomRunInterface {


    private static final Logger log = Logger.getLogger(ArchivesPushEtl.class.getName());

    /**
     * 主方法
     *
     * @param etlField
     * @return
     */
    @Override
    public int etlRun(EtlField etlField) {
        log.info("档案馆推送etl启动...");
        String etlDesc = etlField.getEtlRunDesc();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(ArchivesPushEtl.class.getName());
        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr(ArchivesPushEtl.class.getName(), "danganguan");
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, ArchivesPushEtl.class.getName());
        String sql;
        String ywlsh = "";
        String ajCode = "";
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("档案馆推送etl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ywlsh = paramMap.get("ywlsh");
            } else {
                log.error("档案馆推送etl运行备注信息转换Map失败 = " + etlDesc);
            }
            log.info("档案馆推送etl备注获取结构化数据  = " + paramMap);
        }
        String ywlxdm = "'TQ_YXZLLX_030102_WT','TQ_YXZLLX_030102','TQ_YXZLLX_030101_WT','TQ_YXZLLX_030101'";

        if (BasicStringUtil.isNotNullString(ywlsh)) {
            sql = "SELECT * FROM LOAN_MAIN_AJXX WHERE PUSH_FLAG = 0 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE ID IN (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE IN (" + ywlxdm + "))) AND FIELD01='" + ywlsh + "' ORDER BY AJ_CODE";
        } else {
            sql = "SELECT * FROM LOAN_MAIN_AJXX WHERE PUSH_FLAG = 0 AND AJ_TYPE IN (SELECT CODE FROM BASIC_DOC_INFO WHERE ID IN (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE IN (" + ywlxdm + "))) ORDER BY AJ_CODE";
        }

        log.info("sql:{}" + sql);
        if (util.loadDbData(sql)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("档案馆推送etl——————手动停止!");
                    break;
                }
                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                ajCode = nextMap.get("AJ_CODE");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET PUSH_FLAG = 5 WHERE PUSH_FLAG = 0 AND AJ_CODE='" + ajCode + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ajCode： " + ajCode);
                    continue;
                }
                log.info("开始推送档案ajCode： " + ajCode);
                List<Map<String, String>> list = dbTran.ExecuteSelectAllSQL2List("select * from loan_main_file where aj_code='" + ajCode + "' and jnxx_no!='900000' order by jnxx_no,page_no");
//                List<Map<String, String>> lcxxList = dbTran.ExecuteSelectAllSQL2List("select * from YEWU_DETAIL_LCXX where YWLSH='" + nextMap.get("FIELD01") + "' and YWLXDM ='" + nextMap.get("FIELD03") + "' AND HJMC='受理'");
                Map<String, String> lcxxSlMap = dbTran.getSelectSQLFieldMap("select * from YEWU_DETAIL_LCXX where YWLSH='" + nextMap.get("FIELD01") + "' and YWLXDM ='" + nextMap.get("FIELD03") + "' AND HJMC='受理'");
                Map<String, String> lcxxBjMap = dbTran.getSelectSQLFieldMap("select * from YEWU_DETAIL_LCXX where YWLSH='" + nextMap.get("FIELD01") + "' and YWLXDM ='" + nextMap.get("FIELD03") + "' AND HJMC='提交'");


                Map<String, String> detailMap = dbTran.getSelectSQLFieldMap("select * from YEWU_DETAIL where YWLSH='" + nextMap.get("FIELD01") + "' and YWLXDM ='" + nextMap.get("FIELD03") + "'");
                //获取保管期限代码
//                String saveCode = dbTran.getFirstSQLFieldValue("SELECT SAVE_CODE FROM CNF_DOC_SAVETIME WHERE CODE = '" + nextMap.get("AJ_SAVETIME") + "'");
                String saveCode = "Y";
                //组装电子档案号
                String rule = "001·" + nextMap.get("AJ_YEAR") + "-" + saveCode;
                String No = databaseIDMgr.getFieldNextValue(dbTran, "GJJ_DAGGD", "ELECTRONIC_RECORD_CODE", "always", rule);
                No = BasicStringUtil.fillLeftString(No, 8, "0");
                No = "00·SHJSSH-20·17096·" + rule + "-" + No;
                log.info("电子档案号： " + No);
                detailMap.put("ELECTRONIC_RECORD_CODE", No);//00•SHJSSH-20•17096•001•2024-Y-00000001


                //组装办件编码
                String bjbmRule = detailMap.get("GDSXBM") + detailMap.get("YWRQ");
                String bjbmNo = databaseIDMgr.getFieldNextValue(dbTran, "GJJ_DAGGD", "CASE_NUMBER", "always", bjbmRule);
                bjbmNo = BasicStringUtil.fillLeftString(bjbmNo, 4, "0");
                bjbmNo = bjbmRule + bjbmNo;
                log.info("办件编码(未加处理环节)： " + bjbmNo);
                detailMap.put("CASE_NUMBER", bjbmNo);//办件编码


                DBTableField guidangTable = new DBTableField(cnfDbTran, "GJJ_DAGGD");
                guidangTable.setShowMessageFlag(true);

                boolean flag = false;
                if (list.isEmpty()) {
                    //没文件默认受理+办结两条数据
                    log.info("没文件,默认受理+办结两条数据");
                    detailMap.putAll(lcxxSlMap);
                    if (insertDAG(ajCode, guidangTable, 1, "", detailMap, cnfDbTran)) {
                        detailMap.putAll(lcxxBjMap);
                        if (insertDAG(ajCode, guidangTable, 2, "", detailMap, cnfDbTran)) {
                            flag = true;
                        }
                    }
                } else {
                    log.info("该笔档案有文件，开始下载推送");
                    docClient client = GuidangEtl_04.getDocClient();
                    if (client != null) {
                        // 使用迭代器遍历列表
                        Iterator<Map<String, String>> iterator = list.iterator();
                        Map<String, String> fileMap = new TreeMap<>();
                        int n = 0;
                        while (iterator.hasNext()) {
                            fileMap = iterator.next();
                            if ("900000".equalsIgnoreCase(fileMap.get("JNXX_NO"))) {
                                log.info("该目录为四性检测报告，跳过fileMap：  " + fileMap);
                                continue;
                            }
                            n++;
                            log.info(n + "    fileMap：  " + fileMap);
                            // 处理其他元素的逻辑
                            detailMap.putAll(fileMap);
                            detailMap.putAll(lcxxSlMap);
                            String filePath = BasicFileUtil.getMakeFilePath("/FTP", "upload", "GJJ_DAGGD", ajCode);//文件路径，下载文件存储路径
                            log.info("filePath：  " + filePath);
                            if (!BasicFileUtil.isExistFolder(filePath)) {
                                BasicFileUtil.makeDirectory(filePath);
                            }
//                            String loadFile;
                            client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

                            detailMap.put("ELECTRONIC_DOCUMENT_NUMBER", detailMap.get("CASE_NUMBER") + BasicStringUtil.fillLeftString(String.valueOf(n), 3, "0"));
                            log.info("电子文件号 = " + detailMap.get("ELECTRONIC_DOCUMENT_NUMBER"));
                            detailMap.put("ELECTRONIC_DOCUMENT_NAME", detailMap.get("ELECTRONIC_DOCUMENT_NUMBER") + "." + FilenameUtils.getExtension(detailMap.get("FILE_NAME")));
                            detailMap.put("NEW_ELECTRONIC_DOCUMENT_NAME", dbTran.getFirstSQLFieldValue("SELECT JNXX_TITLE FROM LOAN_MAIN_JNXX WHERE AJ_CODE ='" + fileMap.get("AJ_CODE") + "' AND JNXX_NO='" + fileMap.get("JNXX_NO") + "'"));
                            log.info("文件名称 = " + detailMap.get("ELECTRONIC_DOCUMENT_NAME"));
                            log.info("电子文件名称 = " + detailMap.get("NEW_ELECTRONIC_DOCUMENT_NAME"));
                            if (client.openDocument(ajCode, fileMap.get("JNXX_NO"), 1)) {
                                int i = Integer.parseInt(fileMap.get("PAGE_NO"));//该案卷目录下文件表中文件顺序
//                                loadFile = client.loadFile(i);//下载ajCode档案，jnxxNo目录下第 i个文件，返回文件名
                                if (client.loadFile(i, detailMap.get("ELECTRONIC_DOCUMENT_NAME"))) {
                                    filePath = BasicFileUtil.getMakeFilePath(filePath, detailMap.get("ELECTRONIC_DOCUMENT_NAME"));
                                    log.info("下载文件后文件完整存放路径：  " + filePath);
                                    if (BasicFileUtil.isExistFile(filePath)) {
                                        client.closeDocument();
                                        SftpUtil sftpUtil = new SftpUtil("10.90.11.139", 14991, "user-ftp-gjjzx", "Asdf0816@Gjjzx");
                                        String localSftpPath = "/data/ftp/fileCollection/gjjzx";
                                        String sftpFilePath = "upload/GJJ_DAGGD";//文件路径，下载文件存储路径
                                        localSftpPath = localSftpPath + "/" + sftpFilePath;
                                        //创建文件夹
                                        if (sftpUtil.createDirectory(localSftpPath)) {
                                            // 上传文件
                                            localSftpPath = BasicFileUtil.getMakeFilePath(localSftpPath, detailMap.get("ELECTRONIC_DOCUMENT_NAME"));
                                            log.info("SFTP服务器上传后文件完整路径：  " + localSftpPath);
                                            if (sftpUtil.uploadFile(filePath, localSftpPath)) {
                                                log.info("SFTP服务器文件上传成功！");
                                                BasicFileUtil.deleteFile(filePath);
                                                if (!insertDAG(ajCode, guidangTable, n, sftpFilePath + "/" + detailMap.get("ELECTRONIC_DOCUMENT_NAME"), detailMap, cnfDbTran)) {
                                                    flag = false;
                                                    break;
                                                } else {
                                                    flag = true;
                                                }
                                            }
                                        }
                                        // 关闭连接
                                        sftpUtil.disconnect();

                                    } else {
                                        log.error("文件下载失败：  " + client.getMessage());
                                        client.closeDocument();
                                        break;
                                    }
                                } else {
                                    log.error("文件下载失败：  " + client.getMessage());
                                    client.closeDocument();
                                    break;
                                }


                            } else {
                                log.error("打开案卷失败！" + client.getMessage());
                                break;
                            }


                        }
                        client.disConnectServer();
                        if (flag) {
                            // 增加办结数据
                            // 获取 fileMap 的所有键
                            for (String key : fileMap.keySet()) {
                                // 在 detailMap 中删除这些键,最后一条办结的数据不包含文件数据
                                detailMap.remove(key);
                            }
                            n++;
                            detailMap.putAll(lcxxBjMap);
                            flag = insertDAG(ajCode, guidangTable, n, "", detailMap, cnfDbTran);
                        }

                    } else {
                        log.error("文档服务器连接失败！");
                    }

                }
                if (flag) {
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET PUSH_FLAG = 1 WHERE PUSH_FLAG = 5 AND AJ_CODE='" + ajCode + "'");
                    log.info("写入档案馆前置数据库成功。");
                } else {
                    log.error("写入档案馆前置数据库失败。");
                }
            }
        }
        return 1;
    }

    private boolean insertDAG(String ajCode, DBTableField guidangTable, int n, String filePath, Map<String, String> dataMap, cnfDBExecuteTranMgr cnfDbTran) {
        Map<String, String> pushMap = new TreeMap<>();
        String id;
        boolean code = false;
        String NODE_NAME = "";
        if ("受理".equalsIgnoreCase(dataMap.get("HJMC"))) {
            NODE_NAME = "1";
        }
        if ("提交".equalsIgnoreCase(dataMap.get("HJMC"))) {
            NODE_NAME = "2";
        }
        pushMap.put("AJ_CODE", ajCode);
        pushMap.put("XH", String.valueOf(n));

        //组装办件编码
//        1、1 | 113100003589258689231201709600002 | 20231211 | 0001
//        2、1（办理流程编号，1 代表受理）+业务办理项编码 + 档案办理日期 + 序号 "

        pushMap.put("CASE_NUMBER", NODE_NAME + dataMap.get("CASE_NUMBER"));//办件编码
        pushMap.put("ELECTRONIC_RECORD_CODE", dataMap.get("ELECTRONIC_RECORD_CODE"));//电子档案号
        pushMap.put("ITEM_TYPE", "20");
        pushMap.put("ITEM_CODE", BasicStringUtil.cutRightString(dataMap.get("GDSXBM"), 2));//实施编码
        pushMap.put("SITUATION_CODE", dataMap.get("GDSXBM"));//业务办理项编码
        pushMap.put("APPLY_NUMBER", dataMap.get("GDSXTYSPBM"));
        pushMap.put("ITEM_NAME", dataMap.get("GDSXMC"));
        pushMap.put("TARGET_TYPE", "自然人");
        pushMap.put("TARGET_NAME", dataMap.get("GDSXBLDXMC"));
        pushMap.put("TARGET_LICENSE_TYPE", ZhengJianLeiXingEnum.getZhengJianLeiXing(dataMap.get("GDSXBLDXZJLX")));
        pushMap.put("TARGET_LICENSE_NUMBER", dataMap.get("GDSXBLDXBH"));
//        pushMap.put("USER_ID", dataMap.get("GDSXSQJBRID"));//说不填  为空
        pushMap.put("USER_ID", "");
        pushMap.put("USER_NAME", dataMap.get("GDSXSQJBRXM"));
        pushMap.put("LICENSE_TYPE", ZhengJianLeiXingEnum.getZhengJianLeiXing(dataMap.get("GDSXSQJBRZJLX")));
        pushMap.put("LICENSE_NUMBER", dataMap.get("GDSXSQJBRZJBH"));
        pushMap.put("MOBILE_NUMBER", dataMap.get("GDSXSQJBRSJH"));

        //流程信息
        pushMap.put("NODE_NAME", NODE_NAME);
        pushMap.put("SUGGESTION", BasicStringUtil.isNotNullString(dataMap.get("CLYJ")) ? dataMap.get("CLYJ") : "通过");
        pushMap.put("OPERATION_DEPARTMENT_CODE", dataMap.get("CZBMBH"));
        pushMap.put("OPERATION_DEPARTMENT_NAME", dataMap.get("CZBMMC"));
        pushMap.put("OPERATION_USER_NAME", dataMap.get("JBRYHXM"));
        pushMap.put("OPERATION_USER_ID", dataMap.get("JBRYHBH"));
        pushMap.put("OPERATION_TIME", dataMap.get("CLSJ"));

        //文件信息
        if ("1".equalsIgnoreCase(NODE_NAME) && BasicStringUtil.isNotNullString(filePath)) {
            pushMap.put("ELECTRONIC_DOCUMENT_NUMBER", dataMap.get("ELECTRONIC_DOCUMENT_NUMBER"));
            pushMap.put("ELECTRONIC_DOCUMENT_NAME", dataMap.get("NEW_ELECTRONIC_DOCUMENT_NAME"));
            pushMap.put("ELECTRONIC_DOCUMENT_SOURCE", "申请人上传或者电子证照库共享");
            pushMap.put("FORMAT_INFORMATION", FilenameUtils.getExtension(dataMap.get("FILE_NAME")));
            pushMap.put("COMPUTER_FILE_STORAGE", convertFileSize(Long.parseLong(BasicStringUtil.isNotNullString(dataMap.get("FILE_SIZE")) ? dataMap.get("FILE_SIZE") : "0")));
            pushMap.put("AREA_CODE", "00");
            pushMap.put("DATA_SOURCE", "上海市住房和城乡建设管理委员会");
            pushMap.put("FILE_PATH", filePath);
        }

        id = cnfDbTran.getFirstSQLFieldValue("SELECT ID FROM GJJ_DAGGD WHERE AJ_CODE='" + ajCode + "' AND XH='" + n + "'");
        String message;
        if (BasicStringUtil.isNotNullString(id)) {
            pushMap.put("ID", id);
            if (guidangTable.update(pushMap)) {
                code = true;
                message = "更新GJJ_DAGGD表成功";
                log.info(message);
            } else {
                message = "更新表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        } else {
            id = cnfDbTran.getFirstSQLFieldValue("SELECT MAX(ID)+1 FROM GJJ_DAGGD");
            if (BasicStringUtil.isNullString(id)) {
                id = "1";
            }
            pushMap.put("ID", id);
            if (guidangTable.insert(pushMap)) {
                code = true;
                message = "插入GJJ_DAGGD表成功";
                log.info(message);
            } else {
                message = "插入表失败,sql:" + guidangTable.getRunSql();
                log.error(message);
            }
        }
        return code;
    }


    //根据文件字节数大小自动转换单位
    public static String convertFileSize(long size) {
        if (size <= 0) return "0 B";

        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));

        DecimalFormat df = new DecimalFormat("0.##");
        double formattedSize = size / Math.pow(1024, digitGroups);
        String formattedString = df.format(formattedSize);

        return formattedString + " " + units[digitGroups];
    }

}
