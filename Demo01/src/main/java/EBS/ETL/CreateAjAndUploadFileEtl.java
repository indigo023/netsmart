package EBS.ETL;

import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.Map;

public class CreateAjAndUploadFileEtl implements EtlCustomRunInterface {
    //记录日志
    private static final Logger logger = Logger.getLogger(CreateAjAndUploadFileEtl.class.getName());
    //设置全局变量
    boolean isUploadFlag = false;
    private String dataTable = null;
    private String fileTable = null;


    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入etl  start。。。。。");
        //获取备注信息
        //获取etl执行备注信息
        String etlRunDesc = etlField.etlRunDesc;
        logger.info("备注信息:" + etlRunDesc);
        //根据实际参数拆分备注信息
        String[] split = etlRunDesc.split(",");
        dataTable = split[0];
        fileTable = split[1];
        //连接我们自己的数据库
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        //连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr("ywxt");
        //迁移数据
        if (syncAllAjxxData(tranMgr, cnfTranMgr)) {
            //迁移文件
            if (syncAllFile(tranMgr, cnfTranMgr)) {
                return 1;
            } else {
                logger.info("终止Etl  break。。。。。");
            }
        } else {
            logger.info("终止Etl  break。。。。。");
        }

        logger.info("结束Etl  end。。。。。");

        return 0;
    }

    private boolean syncAllFile(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean upLoadFile = false;
        String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06 FROM " + fileTable + "";
        logger.info("cnfSelectSql:" + cnfSelectSql);
        Map fileTempMap = null;
        //连接数据库工具类
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfTranMgr, "");
        //对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                fileTempMap = dbFileUtil.next();
                //获取文件上传
                if (docServerAppendData(tranMgr, fileTempMap)) {
                    logger.info("上传文件成功。。。。FIELD01:" + (String) fileTempMap.get("FIELD01"));
                    //判断案卷是否已经创建成功或者已经存在
                } else {
                    logger.info("流水号为：" + (String) fileTempMap.get("FIELD01") + "文件上传失败！");
                }

            }
        }
        return upLoadFile;
    }

    private boolean syncAllAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean syncFlag = false;
        String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10 FROM " + dataTable + "";
        logger.info("cnfSelectSql:" + cnfSelectSql);
        Map ywTempMap = null;
        //连接数据库工具类
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfTranMgr, "");
        //对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();
                isUploadFlag = false;
                //获取数据进行创建案卷
                if (syncAjxxData(tranMgr, cnfTranMgr, ywTempMap)) {
                    logger.info("同步业务案卷数据成功。。。。FIELD01:" + (String) ywTempMap.get("FIELD01"));
                    //判断案卷是否已经创建成功或者已经存在
                } else {
                    logger.info("流水号为：" + (String) ywTempMap.get("FIELD01") + "业务数据同步失败！");
                }

            }
        }

        return syncFlag;

    }

    //根据路径上传文件到档案系统
    private boolean docServerAppendData(DBExecuteTranMgr tranMgr, Map fileMap) {
        boolean appendFlag = false;
        String ajCode = null;
        String BusinessCode = null;
        String jnxxNo = null;
        Map fileDataMap = null;
        Map tmpMap = null;
        String selectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + (String) fileMap.get("FIELD01") + "'";
        String selectBusinessCodeSql = "SELECT AJ_TYPE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + (String) fileMap.get("FIELD01") + "'";
        fileDataMap = tranMgr.ExecuteSelectAllSQL("SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06 FROM " + fileTable + " WHERE FIELD01 = '" + (String) fileMap.get("FIELD01") + "'");
        ajCode = tranMgr.getFirstSQLFieldValue(selectSql);
        BusinessCode = tranMgr.getFirstSQLFieldValue(selectBusinessCodeSql);

        //判断档案是否存在
        if (BasicStringUtil.isNotNullString(ajCode)) {
            //获取业务类型
            String selectAjType = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + BusinessCode + " ')";
            String ajType = tranMgr.getFirstSQLFieldValue(selectAjType);
            //判断业务类型是否存在
            if (BasicStringUtil.isNotNullString(ajType)) {
                //根据目录名称和AJ_TYPE获取目录id  jnno
                String selectAjxxName = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' ";
                jnxxNo = tranMgr.getFirstSQLFieldValue(selectAjxxName);

            }
        }
        for (int i = 1; i < fileDataMap.size(); i++) {
            tmpMap = (Map) fileDataMap.get(String.valueOf(i));
            logger.info("案卷：" + ajCode + ",目录：" + jnxxNo);
            //判断案卷目录是否存在
            if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
                logger.info("案卷：" + ajCode + ",目录：" + jnxxNo + ",filename: " + (String) tmpMap.get("FIELD04") + ",开始上传");
                docClient client = new docClient();
                String ip = docServerConfig.getConfigString("svrAddr");
                int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
                boolean connectServer = client.connectServer(ip, port, "libo", "888888");
                if (connectServer) {
                    logger.info("连接文档服务器成功！");
                    //文件路径
                    if (client.setLocalDirectory((String) tmpMap.get("FIELD05"))) {
                        File localFile = new File((String) tmpMap.get("FIELD04"));
                        if (localFile.exists()) {
                            if (localFile.length() > 0) {
                                if (client.openDocument(ajCode, jnxxNo, 1)) {
                                    //文件名称
                                    appendFlag = client.appendFile((String) tmpMap.get("FIELD04"));
                                    logger.info("文件创建成功！！！！！！");
                                    if (!appendFlag) {
                                        logger.info("文档服务器上传文件失败。。。。");
                                        break;
                                    }
                                } else {
                                    logger.info("打开案卷失败:" + client.getMessage());
                                    break;
                                }
                            }
                        } else {
                            logger.info("文件不存在。。。。");
                        }
                    }
                    client.closeDocument();

                } else {
                    logger.info("文档服务器连接失败！");
                    break;
                }
                client.disConnectServer();
            }
        }


        return appendFlag;
    }


    //获取数据进行创建案卷
    private boolean syncAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map dataMap) {
        boolean syncFlag = false;

        String field01 = (String) dataMap.get("FIELD01");//流水号
        String field02 = (String) dataMap.get("FIELD02");//业务类型代码
        String field03 = (String) dataMap.get("FIELD03");//客户名称
        String field04 = (String) dataMap.get("FIELD04");//业务日期
        String field05 = (String) dataMap.get("FIELD05");//身份证号
        String field06 = (String) dataMap.get("FIELD06");//姓名
        String field07 = (String) dataMap.get("FIELD07");//单位账号
        String field08 = (String) dataMap.get("FIELD08");//单位名称
        String field09 = (String) dataMap.get("FIELD09");//操作柜员
        String branchCode = (String) dataMap.get("FIELD10");//业务办理机构代码
        if (BasicStringUtil.isNullString(field02)) {
            return false;
        }
        String user = "libo";
        dataMap.put("AJ_BRANCH", branchCode);
        dataMap.put("AJ_SCANBRANCH", branchCode);
        dataMap.put("AJ_SCANMAN", user);
        String businessCode = field02;
        String ajType = tranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + field02 + "')");
        String ajName = field03;
        String ajDate = field04;
        dataMap.put("AJ_NAME", ajName);
        dataMap.put("AJ_DATE", ajDate);
        String existSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'";
        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
        if (BasicStringUtil.isNotNullString(field01, businessCode, ajType, ajDate)) {
            if (!tranMgr.isExistsData(existSql)) {
                syncFlag = createUtil.createDocument(businessCode, dataMap, null);
                if (syncFlag) {
                    logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                    isUploadFlag = true;
                }
            } else {
                logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
                isUploadFlag = true;
                syncFlag = true;
            }


        }
        return syncFlag;
    }
}
