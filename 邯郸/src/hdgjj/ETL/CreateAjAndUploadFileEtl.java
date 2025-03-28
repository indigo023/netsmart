package hdgjj.ETL;

import basic.BasicStringUtil;
import database.*;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.util.Map;

public class CreateAjAndUploadFileEtl implements EtlCustomRunInterface {
    //记录日志
    private static final Logger logger = Logger.getLogger(CreateAjAndUploadFileEtl.class.getName());
    //设置全局变量
    private String dataTable = null;
    private String fileTable = null;


    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入etl  start。。。。。");
        //获取备注信息
        //获取etl执行备注信息
        Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);
        dataTable = (String) descMap.get("dataTable");
        fileTable = (String) descMap.get("fileTable");
        if (BasicStringUtil.isNullString(dataTable) || BasicStringUtil.isNullString(fileTable)) {
            logger.info("备注信息表名为空!");
            return 0;
        }
        //连接我们自己的数据库
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        //连接业务系统的数据库
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr("ywxt");
        //迁移数据加文件
        if (syncAllAjxxData(tranMgr, cnfTranMgr)) {
            logger.info("---迁移完成---");
            return 1;
        } else {
            logger.info("终止Etl  break。。。。。");
        }
        logger.info("结束Etl  end。。。。。");
        return 0;
    }

    private boolean syncAllAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean syncFlag = false;
        String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10 FROM " + dataTable + " WHERE FLAG = 0 ORDER BY FIELD04";
        logger.info("cnfSelectSql:" + cnfSelectSql);
        Map ywTempMap = null;
        //连接数据库工具类,用动态查询
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(cnfTranMgr, CreateAjAndUploadFileEtl.class.getName());
        //对获取的数据进行分页查询
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000)) {
            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();
                syncFlag = false;
                //获取数据进行创建案卷
                if (syncAjxxData(tranMgr, cnfTranMgr, ywTempMap)) {

                    logger.info("同步业务案卷数据成功。。。。FIELD01:" + (String) ywTempMap.get("FIELD01"));

                    syncFlag = true;

                } else {
                    logger.info("流水号为：" + (String) ywTempMap.get("FIELD01") + "业务数据同步失败！");
                }

            }
        }

        return syncFlag;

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
        logger.info("businessCode---" + businessCode);
        String ajType = tranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + field02 + "')");
        String ajName = field03;
        String ajDate = field04;
        dataMap.put("AJ_NAME", ajName);
        dataMap.put("AJ_DATE", ajDate);

        String existSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'";
        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
        if (BasicStringUtil.isNotNullString(field01, businessCode, ajType, ajDate)) {
            if (!tranMgr.isExistsData(existSql)) {
                //开启事务
                String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06 FROM " + fileTable + " WHERE FIELD01 = '" + field01 + "' AND FLAG = 0";
                Map fileDataMap;
                fileDataMap = cnfTranMgr.ExecuteSelectAllSQL(cnfSelectSql);//得到当前流水号所有文件信息


                if (tranMgr.beginTran(CreateAjAndUploadFileEtl.class.getName())) {
                    if (createUtil.createDocument(businessCode, dataMap, null)) {//创建案卷
                        logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                        logger.info("cnfSelectSql:" + cnfSelectSql);
                        String ajCode = createUtil.getAjCode();
                        dataMap.put("AJ_CODE", ajCode);
                        if (syncJnxxData(tranMgr, dataMap, fileDataMap)) {//创建目录
                            syncFlag = true;

                        } else {
                            logger.info("目录创建失败!");
                            syncFlag = false;
                        }
                    } else {
                        logger.info("案卷创建失败!");
                        syncFlag = false;
                    }
                }
                //案卷目录创建完成后提交事务再上传文件
                if (syncFlag) {
                    tranMgr.commitTran();
                    //获取文件上传
                    if (docServerAppendData(tranMgr, cnfTranMgr, dataMap, fileDataMap)) {
                        boolean flag = cnfTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE " + dataTable + " SET FLAG = 1 WHERE FIELD01='" + field01 + "'");
                        System.out.println("更新状态" + flag);//文件上传成功则对状态进行更新
                        logger.info("上传文件成功。。。。");
                    } else {
                        logger.info("流水号为：" + field01 + "文件上传失败！");
                        syncFlag = false;
                    }
                } else {
                    tranMgr.rollbackTran();
                }

            } else {
                logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
                syncFlag = true;
            }


        }

        return syncFlag;
    }


    //查询目录信息创建目录
    private boolean syncJnxxData(DBExecuteTranMgr tranMgr, Map dataMap, Map fileDataMap) {
        boolean syncJnxxFlag = false;
        Map tmpMap;

        for (int i = 1; i < fileDataMap.size(); i++) {
            tmpMap = (Map) fileDataMap.get(String.valueOf(i));
            String ajCode = (String) dataMap.get("AJ_CODE");
            String jnxxNo = (String) tmpMap.get("FIELD02");
            String jnName = (String) tmpMap.get("FIELD03");
            logger.info("AJ_CODE---" + ajCode + "---JNXX_NO---" + jnxxNo + "---jnName---" + jnName);
            if (BasicStringUtil.isNotNullString(ajCode, jnxxNo, jnName)) {
                if (addJnxxRecord(tranMgr, ajCode, jnxxNo, jnName)) {
                    logger.info("目录创建成功!");
                    syncJnxxFlag = true;
                } else {
                    logger.info("目录创建失败!");
                    syncJnxxFlag = false;
                    break;
                }
            }
        }


        return syncJnxxFlag;

    }


    //根据路径上传文件到档案系统
    private boolean docServerAppendData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map dataMap, Map fileMap) {
        boolean appendFlag = false;
        String ajCode = (String) dataMap.get("AJ_CODE");
        String jnxxNo;
        Map tmpMap;
        //连接文档服务,放在循环外,连接断开一次即可.
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        boolean connectServer = client.connectServer(ip, port, "libo", "888888");
        if (connectServer) {
            logger.info("连接文档服务器成功！");
            for (int i = 1; i < fileMap.size(); i++) {
                tmpMap = (Map) fileMap.get(String.valueOf(i));
                jnxxNo = (String) tmpMap.get("FIELD02");
                //判断案卷目录是否存在
                if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
                    logger.info("案卷：" + ajCode + ",目录：" + jnxxNo + ",filename: " + tmpMap.get("FIELD04") + ",开始上传");

                    //文件路径
                    if (client.setLocalDirectory((String) tmpMap.get("FIELD05"))) {
                        if (client.openDocument(ajCode, jnxxNo, 1)) {
                            //文件名称
                            appendFlag = client.appendFile((String) tmpMap.get("FIELD04"));
                            if (appendFlag) {
                                logger.info("文件上传成功！！！！！！");
                                boolean flag = cnfTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE " + fileTable + " SET FLAG = 1 WHERE FIELD01='" + tmpMap.get("FIELD01") + "' AND FIELD02='" + jnxxNo + "' ");
                                System.out.println("文件更新状态" + flag);//文件上传成功则对状态进行更新
                            } else {
                                logger.info("上传文件失败。。。。。。" + client.getMessage());
                                client.closeDocument();
                                break;
                            }
                        } else {
                            logger.info("打开案卷失败:" + client.getMessage());
                            client.closeDocument();
                            break;
                        }
                        client.closeDocument();
                    } else {
                        logger.info("文件路径获取失败:" + client.getMessage());
                        client.closeDocument();
                        break;
                    }


                } else {
                    logger.info("案卷或目录不存在!" + "案卷：" + ajCode + ",目录：" + jnxxNo);
                    break;
                }
            }
            client.disConnectServer();

        } else {
            logger.info("文档服务器连接失败！" + client.getMessage());

        }


        return appendFlag;
    }

    //创建目录
    private boolean addJnxxRecord(DBExecuteTranInterface dbTran, String ajCode, String flzlNo, String flzlMc) {
        boolean bRet;

        String selSql = "SELECT AJ_CODE FROM  WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + flzlNo;

        if (dbTran.isExistsData(selSql)) {
            System.out.println("目录已存在!AJ_CODE：" + ajCode + "   JNXX_NO:" + flzlNo);
            bRet = true;
        } else {
            String itemOrder = dbTran.getFirstSQLFieldValue(
                    "SELECT NVL(MAX(ITEM_ORDER),0)+1 FROM  WHERE AJ_CODE='" + ajCode + "'");

            if (BasicStringUtil.isNullString(itemOrder)) {
                itemOrder = "1";
            }

            Map fieldMap = dbTran.getSelectSQLFieldMap(
                    "SELECT AJ_CODE,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,AJ_DATE AS JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE='"
                            + ajCode + "'");

            System.out.println("-----------------------------------fieldMap:" + fieldMap);
            DbFieldSqlUtil dbField = new DbFieldSqlUtil("", "AJ_CODE,JNXX_NO");
            dbField.addInsertField(new DbField("AJ_CODE", (String) fieldMap.get("AJ_CODE")));
            dbField.addInsertField(new DbField("AJ_YEAR", (String) fieldMap.get("AJ_YEAR")));
            dbField.addInsertField(new DbField("AJ_TYPE", (String) fieldMap.get("AJ_TYPE")));
            dbField.addInsertField(new DbField("AJ_BRANCH", (String) fieldMap.get("AJ_BRANCH")));
            dbField.addInsertField(new DbField("AJ_ONEEVENT", (String) fieldMap.get("AJ_ONEEVENT")));
            dbField.addInsertField(new DbField("JNXX_DATE", (String) fieldMap.get("JNXX_DATE")));
            dbField.addInsertField(new DbField("JNXX_NO", flzlNo));
            dbField.addInsertField(new DbField("JNXX_TITLE", flzlMc));
            dbField.addInsertField(new DbField("ITEM_ORDER", itemOrder));

            bRet = dbTran.ExecuteUpdateOnlyoneSQL(dbField.getInsertSql());
        }

        return bRet;
    }


}
