package etl;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docCtaisMgr.docJnxxPathOperator;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class DataArchivingEtl09 implements EtlCustomRunInterface {
    private String jnxxNoTemp = "";

    public static void main(String[] args) {
        for (int i = 2; i <= 15; i++) {
            String field = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
            System.out.println("field = " + field);
        }
    }

    private final Logger logger = Logger.getLogger(DataArchivingEtl09.class.getName());

    public int etlRun(EtlField etlField) {
        String desc = etlField.etlRunDesc;
        Map map = BasicStringUtil.getParseMapString(desc);
        String fileid = (String) map.get("FILEID");
        String businessCodeData = (String) map.get("business_code");
        System.out.println("查询条件：" + fileid);
        if (BasicStringUtil.isNotNullString(businessCodeData)) {
            businessCodeData = businessCodeData.replaceAll(",", "','");
            businessCodeData = "'" + businessCodeData + "'";
        }
        if (synDzdaAjxxData(fileid, businessCodeData, etlField))
            logger.info("flag为0 的档案数据，处理完成！");
        if (syncDzdaFileData(fileid, businessCodeData, etlField)) {
            logger.info("文件状态为 20修改、30补扫的档案数据，处理完成！");
            return 1;
        }
        return 0;
    }

    public boolean syncDzdaFileData(String query, String businessCodeData, EtlField etlField) {
        logger.info("进入syncDzdaFileData方法,进行数据迁移！");
        Map<String, String> ywdataMap = null;
        boolean syncInfoTbFlag = false;
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDBTranMgr = new cnfDBExecuteTranMgr("ywxt");
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDBTranMgr, DataArchivingEtl09.class.getName());
        String selectAllSql = "SELECT  FILEID, USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25 ,FIELD25 AS BAR_CODE FROM  ARC_DZDA_INFO_S05 WHERE  FLAG in ('20','21') order by aj_date desc,FILEID,FIELD01, BUSINESS_CODE";
        if (BasicStringUtil.isNotNullString(query))
            selectAllSql = "SELECT  FILEID, USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25,FIELD25 AS BAR_CODE   FROM ARC_DZDA_INFO_S05 WHERE  FLAG in ('20','21')   and FILEID = '" + query + "'   order by aj_date desc,FILEID,FIELD01, BUSINESS_CODE";
        if (BasicStringUtil.isNotNullString(businessCodeData))
            selectAllSql = "SELECT  FILEID, USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25,FIELD25 AS BAR_CODE   FROM ARC_DZDA_INFO_S05 WHERE  FLAG in ('20','21')  and BUSINESS_CODE in (" + businessCodeData + ")  order by aj_date desc,FILEID,FIELD01, BUSINESS_CODE";
        logger.info("查询语句-----" + selectAllSql);
        if (dbFileUtil.loadDbData(selectAllSql)) {
            while (dbFileUtil.hasNext()) {
                if (etlField != null) {
                    if (etlField.IsStopRunFlag()) {
                        logger.info("档案同步ETL...手动停止!");
                        break;
                    }
                }
                syncInfoTbFlag = false;
                logger.info("开始迁移。。。。。。。。。。");
                ywdataMap = dbFileUtil.next();
                if (syncAjxxData(tranMgr, cnfDBTranMgr, ywdataMap)) {
                    if (syncJnxxData(tranMgr, cnfDBTranMgr, ywdataMap)) {
                        if (uploadAjxxUpdateFiles(tranMgr, cnfDBTranMgr, ywdataMap)) {
                            String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '11' where fileid = '" + ywdataMap.get("FILEID") + "'";
                            if (cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                syncInfoTbFlag = true;
                                logger.info("该笔档案所有文件上传成功，并回写状态成功！");
                                continue;
                            }
                            logger.error("文件上传完后，回写状态失败了！sql:" + updateSql);
                            continue;
                        }
                        logger.info("归档新增文件上传失败！");
                        String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '-2' where fileid = '" + ywdataMap.get("FILEID") + "'";
                        cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
                        continue;
                    }
                    logger.error("目录信息同步失败了！ywdataMap：" + ywdataMap);
                    String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '-1' where fileid = '" + ywdataMap.get("FILEID") + "'";
                    cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
                    continue;
                }
                logger.error("档案创建失败了！ywdataMap：" + ywdataMap);
            }
        } else {
            syncInfoTbFlag = true;
            logger.info("未扫描到需要归档的数据，可能已全部同步完成！");
        }
        return syncInfoTbFlag;
    }

    public boolean synDzdaAjxxData(String query, String businessCodeData, EtlField etlField) {
        logger.info("进入synDzdaAjxxData方法,进行数据迁移！");
        Map<String, String> ywdataMap = null;
        boolean syncInfoTbFlag = false;
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfDBTranMgr = new cnfDBExecuteTranMgr("ywxt");
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(cnfDBTranMgr, DataArchivingEtl09.class.getName());
        String selectAllSql = "SELECT  FILEID , USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25 ,FIELD25 AS BAR_CODE FROM  ARC_DZDA_INFO_S05 WHERE FLAG =01 order by aj_date desc,FILEID,FIELD01,BUSINESS_CODE";
        if (BasicStringUtil.isNotNullString(query))
            selectAllSql = "SELECT  FILEID , USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25,FIELD25 AS BAR_CODE   FROM ARC_DZDA_INFO_S05 WHERE  FLAG =01  and FILEID = '" + query + "'  order by aj_date desc,FILEID, BUSINESS_CODE";
        if (BasicStringUtil.isNotNullString(businessCodeData))
            selectAllSql = "SELECT  FILEID, USERID AJ_SCANMAN,USERID user_code_code, FIELD01, BUSINESS_CODE, AJ_BRANCH, AJ_NAME, AJ_SCANBRANCH, AJ_DATE, YWGDZT, YWXGSJ, FLAG, DAXGSJ, FIELD02, FIELD03, FIELD04, FIELD05, FIELD06, FIELD07, FIELD08, FIELD09, FIELD10, FIELD11, FIELD12, FIELD13, FIELD14, FIELD15, FIELD25,FIELD25 AS BAR_CODE   FROM ARC_DZDA_INFO_S05 WHERE  FLAG =01  and BUSINESS_CODE in (" + businessCodeData + ")  order by aj_date desc,FILEID, BUSINESS_CODE";
        System.out.println("本次需要迁移的数据查询语句为----" + selectAllSql);
        if (dbFileUtil.loadDbData(selectAllSql)) {
            while (dbFileUtil.hasNext()) {
                if (etlField != null) {
                    if (etlField.IsStopRunFlag()) {
                        logger.info("档案同步ETL...手动停止!");
                        break;
                    }
                }
                syncInfoTbFlag = false;
                logger.info("开始迁移。。。。。。。。。。");
                ywdataMap = dbFileUtil.next();
                System.out.println("业务查出的数据为-----" + ywdataMap);
                if (syncAjxxData(tranMgr, cnfDBTranMgr, ywdataMap)) {
                    if ("1".equalsIgnoreCase(ywdataMap.get("exist"))) {
                        StringBuilder sql = new StringBuilder("UPDATE LOAN_MAIN_AJXX SET ");
                        for (int i = 2; i <= 15; i++) {
                            String field = "FIELD" + BasicStringUtil.fillLeftString(String.valueOf(i), 2, "0");
                            sql.append(field).append("='").append(ywdataMap.get(field)).append("',");
                        }
                        sql.deleteCharAt(sql.length() - 1);
                        sql.append(" WHERE AJ_CODE='").append(ywdataMap.get("AJ_CODE")).append("'");
                        if (tranMgr.ExecuteUpdateOnlyoneSQL(sql.toString())) {
                            String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '12' where fileid = '" + ywdataMap.get("FILEID") + "'";
                            if (cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                syncInfoTbFlag = true;
                                logger.info("该笔档案元数据补充成功，并回写状态成功！");
                                continue;
                            }
                        } else {
                            logger.error("元数据补充失败了！sql:" + sql);
                            continue;
                        }

                    } else {
                        if (syncJnxxData(tranMgr, cnfDBTranMgr, ywdataMap)) {
                            if (uploadAjxxFiles(tranMgr, cnfDBTranMgr, ywdataMap)) {
                                String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '11' where fileid = '" + ywdataMap.get("FILEID") + "'";
                                if (cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql)) {
                                    syncInfoTbFlag = true;
                                    logger.info("该笔档案所有文件上传成功，并回写状态成功！");
                                    continue;
                                }
                                logger.error("文件上传完后，回写状态失败了！sql:" + updateSql);
                                continue;
                            }
                            logger.info("归档新增文件上传失败！");
                            String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '-2' where fileid = '" + ywdataMap.get("FILEID") + "'";
                            cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
                            continue;
                        }
                        logger.error("目录信息同步失败了！ywdataMap：" + ywdataMap);
                        String updateSql = "update ARC_DZDA_INFO_S05 set FLAG = '-1' where fileid = '" + ywdataMap.get("FILEID") + "'";
                        cnfDBTranMgr.ExecuteUpdateOnlyoneSQL(updateSql);
                        continue;
                    }
                }
                logger.error("档案创建失败了！ywdataMap：" + ywdataMap);
            }
        } else {
            syncInfoTbFlag = true;
            logger.info("未扫描到需要归档的数据，可能已全部同步完成！");
        }
        return syncInfoTbFlag;
    }

    public boolean syncAjxxData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDBTranMgr, Map<String, String> ywdataMap) {
        String resultMessage = "";
        boolean dataFlag = false;
        String businessCode = ywdataMap.get("BUSINESS_CODE");
        if (BasicStringUtil.isNotNullString(businessCode)) {
            String getAjTypeSql = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + ywdataMap.get("BUSINESS_CODE") + "')";
            String ajType = dbTran.getFirstSQLFieldValue(getAjTypeSql);
            if (BasicStringUtil.isNullString(ajType))
                ajType = "开始同步业务类型代码------------------------------------------------------------------------------";
            if (BasicStringUtil.isNotNullString(ajType)) {
                String ajCode = dbTran.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX  WHERE FIELD01='" + ywdataMap.get("FIELD01") + "'  AND AJ_TYPE = '" + ajType + "' ");
                if (BasicStringUtil.isNullString(ajCode)) {
                    if (BasicStringUtil.isNotNullString(ywdataMap.get("AJ_SCANBRANCH"), ywdataMap.get("AJ_SCANMAN"), ywdataMap.get("AJ_NAME"), ywdataMap.get("AJ_DATE"), ywdataMap.get("AJ_BRANCH")) && BasicStringUtil.isNotNullString(ywdataMap.get("AJ_BRANCH"))) {
                        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(null);
                        ywdataMap.put("GD_FLAG", "1");
                        ywdataMap.put("AJ_YEAR", BasicStringUtil.subString(ywdataMap.get("AJ_DATE"), 0, 4));
                        if (createUtil.createDocument(businessCode, ywdataMap, null)) {
                            logger.info("流水号FIELD01：" + ywdataMap.get("FIELD01") + "*******创建成功!");
                            ywdataMap.put("AJ_CODE", createUtil.getAjCode());
                            dataFlag = true;
                            ywdataMap.put("exist", "0");
                        } else {
                            resultMessage = "错误：流水号FIELD01：" + ywdataMap.get("FIELD01") + "---创建案卷失败!" + createUtil.getMessage();
                            logger.error(resultMessage);
                        }
                    } else {
                        resultMessage = "创建人、创建机构、业务机构、业务日期、案卷题名、条码 其中有参数出现空值：" + ywdataMap;
                        logger.error(resultMessage);
                    }
                } else {
                    ywdataMap.put("AJ_CODE", ajCode);
                    dataFlag = true;
                    ywdataMap.put("exist", "1");
                }
                ywdataMap.put("AJ_TYPE", ajType);
            } else {
                resultMessage = "业务类型代码同步失败了，中断同步操作！ywdataMap:" + ywdataMap;
                logger.error(resultMessage);
            }
        } else {
            resultMessage = "中间表中当前数据业务类型代码为空，ywdataMap：" + ywdataMap;
            logger.error(resultMessage);
        }
        if (!dataFlag)
            backupAjxxOpLog(dbTran, cnfDBTranMgr, ywdataMap.get("FILEID"), null, resultMessage);
        return dataFlag;
    }

    public boolean syncJnxxData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfTran, Map ywdataMap) {
        boolean flag = false;
        logger.info("将ARC_DZDA_INFO_FILES_S05表中存在,而LOAN_MAIN_JNXXNAME表中不存在的目录标题，增加到LOAN_MAIN_JNXX表中");
        String msg = "";
        String jnxxNo = "";
        String insertJnxxSql = "";
        String sLoanMainAjxxname = "";
        Map ajxxContentMap = dbTran.getSelectSQLFieldMap("SELECT AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,AJ_DATE JNXX_DATE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ywdataMap.get("AJ_CODE") + "'");
        System.out.println("查出的目录信息为-----" + ajxxContentMap);
        String jnxxDataSql = "select  distinct JNXX_TITLE , ITEM_ORDER from ARC_DZDA_INFO_FILES_S05 where fileid = '" + ywdataMap.get("FILEID") + "' order by ITEM_ORDER ";
        Map dataAllMap = cnfTran.ExecuteSelectAllSQL(jnxxDataSql);
        System.out.println("业务查出的卷内信息为------" + dataAllMap);
        if (dataAllMap.size() > 1) {
            Map<Object, Object> jnxxMap = new HashMap<Object, Object>();
            String jnxxTitle = "";
            String itemOrder = "";
            String insertSql = "";
            for (int i = 1; i < dataAllMap.size(); i++) {
                jnxxMap = (Map<Object, Object>) dataAllMap.get(String.valueOf(i));
                jnxxTitle = (String) jnxxMap.get("JNXX_TITLE");
                itemOrder = (String) jnxxMap.get("ITEM_ORDER");
                jnxxNo = dbTran.getFirstSQLFieldValue("select jnxx_no from loan_main_jnxx where aj_code = '" + ywdataMap.get("AJ_CODE") + "' and jnxx_title = '" + jnxxTitle + "'");
                if (BasicStringUtil.isNullString(jnxxNo)) {
                    jnxxNo = dbTran.getFirstSQLFieldValue("SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajxxContentMap.get("AJ_TYPE") + "' AND NAME='" + jnxxTitle + "'");
                    if (BasicStringUtil.isNullString(jnxxNo)) {
                        jnxxNo = dbTran.getFirstSQLFieldValue("select max(jnxx_no)+10000 from loan_main_jnxx where aj_code = '" + ywdataMap.get("AJ_CODE") + "' ");
                        if (BasicStringUtil.isNullString(jnxxNo))
                            jnxxNo = "1";
                    }
                    jnxxMap.put("JNXX_NO", jnxxNo);
                    insertSql = "INSERT INTO LOAN_MAIN_JNXX (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO) VALUES ('{:AJ_CODE}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:JNXX_DATE}','{:ITEM_ORDER}','{:JNXX_TITLE}','{:JNXX_NO}' ) ";
                    insertSql = BasicParamString.getParseString(insertSql, jnxxMap, ajxxContentMap);
                    if (dbTran.ExecuteUpdateOnlyoneSQL(insertSql)) {
                        logger.info("插入目录数据成功");
                        flag = true;
                    } else {
                        logger.info("插入目录数据失败！sql:" + insertSql);
                        flag = false;
                    }
                } else {
                    flag = true;
                    logger.info("该目录已存在：jnxxTitle：" + jnxxTitle + ";ajCode:" + ywdataMap.get("AJ_CODE"));
                }
            }
        }
        return flag;
    }

    public boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ywdataMap) {
        boolean syncFileTbFlag = true;
        String selectSql = "SELECT FILEID, ITEM_ORDER, JNXX_TITLE, PAGE_NO, FILE_NAME, FILE_PATH, FILE_FLAG, YWXGSJ, DAGDSJ  FROM  ARC_DZDA_INFO_FILES_S05  WHERE  FILEID='{:FILEID}' AND FILE_FLAG IN ('01') ORDER BY JNXX_TITLE,ITEM_ORDER,PAGE_NO";
        String parseString = BasicParamString.getParseString(selectSql, ywdataMap);
        Map filesTbMap = cnfTranMgr.ExecuteSelectAllSQL(parseString);
        Map<Object, Object> fileTbMap = new HashMap<Object, Object>();
        if (filesTbMap.size() > 1) {
            logger.info("files表数据-进入-循环阶段");
            for (int i = 1; i < filesTbMap.size(); i++) {
                fileTbMap = (Map<Object, Object>) filesTbMap.get(String.valueOf(i));
                if (getFileAppend(tranMgr, cnfTranMgr, ywdataMap, fileTbMap)) {
                    logger.info("操作成功一个文件！");
                } else {
                    syncFileTbFlag = false;
                    logger.error("文件上传失败了！fileTbMap：" + fileTbMap);
                }
            }
        } else {
            String msg = "警告：ARC_DZDA_INFO_FILES_S05表中没有查询到FILEID=" + ywdataMap.get("FILEID") + "对应的文件信息，请检查业务数据库info表和File表确定数据的准确性，案卷创建成功—文件的迁移业务已跳过！";
            syncFileTbFlag = false;
        }
        System.out.println("files表数据-结束-循环");
        return syncFileTbFlag;
    }

    public boolean uploadAjxxUpdateFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map ywdataMap) {
        boolean syncFileTbFlag = true;
        String selectSql = "SELECT FILEID, ITEM_ORDER, JNXX_TITLE, PAGE_NO, FILE_NAME, FILE_PATH, FILE_FLAG, YWXGSJ, DAGDSJ  FROM  ARC_DZDA_INFO_FILES_S05  WHERE  FILEID={:FILEID} AND FILE_FLAG IN ('20','30') ORDER BY JNXX_TITLE,ITEM_ORDER,PAGE_NO";
        String parseString = BasicParamString.getParseString(selectSql, ywdataMap);
        Map filesTbMap = cnfTranMgr.ExecuteSelectAllSQL(parseString);
        Map<Object, Object> fileTbMap = new HashMap<Object, Object>();
        String dzdaFilePath = null;
        if (filesTbMap.size() > 1) {
            logger.info("files表数据-进入-循环阶段");
            for (int i = 1; i < filesTbMap.size(); i++) {
                fileTbMap = (Map<Object, Object>) filesTbMap.get(String.valueOf(i));
                if (getFileAppend(tranMgr, cnfTranMgr, ywdataMap, fileTbMap)) {
                    logger.info("操作成功一个文件！");
                } else {
                    syncFileTbFlag = false;
                    logger.error("文件上传失败了！fileTbMap：" + fileTbMap);
                }
            }
        } else {
            String msg = "警告：ARC_DZDA_INFO_FILES_S05表中没有查询到FILEID=" + ywdataMap.get("FILEID") + "对应的文件信息，请检查业务数据库info表和File表确定数据的准确性，案卷创建成功—文件的迁移业务已跳过！";
            syncFileTbFlag = false;
        }
        System.out.println("files表数据-结束-循环");
        return syncFileTbFlag;
    }

    public boolean getFileAppend(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTran, Map ywdataMap, Map fileTbMap) {
        String jnxxNo = "";
        String ajCode = (String) ywdataMap.get("AJ_CODE");
        boolean appendFlag = false;
        String getJnxxNo = "SELECT JNXX_NO FROM LOAN_MAIN_JNXX WHERE AJ_CODE='" + ajCode + "'  AND JNXX_TITLE='" + (String) fileTbMap.get("JNXX_TITLE") + "'";
        jnxxNo = tranMgr.getFirstSQLFieldValue(getJnxxNo);
        logger.info("ajCode:" + ajCode + ", " + "jnxxNo:" + jnxxNo);
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
            if (appendDzdaFile(tranMgr, cnfTran, fileTbMap, ajCode, jnxxNo, (String) fileTbMap.get("FILE_FLAG"))) {
                String dzdaFileName = tranMgr.getFirstSQLFieldValue("select file_name from loan_main_file where aj_code = '" + ajCode + "' and jnxx_no = " + jnxxNo + " order by page_no desc ");
                docJnxxPathOperator djpo = new docJnxxPathOperator(tranMgr);
                String ajxxFilePath = djpo.getAjxxJnxxPath(ajCode, jnxxNo);
                ajxxFilePath = BasicFileUtil.getMakeFilePath(ajxxFilePath, dzdaFileName);
                ajxxFilePath = ajxxFilePath.replace("Z:", "/remote/data");
                ajxxFilePath = ajxxFilePath.replace("\\", "/");
                System.out.println("电子档案反显路径为----" + ajxxFilePath);
                String updateSql = BasicParamString.getParseString("update ARC_DZDA_INFO_FILES_S05 set FILE_FLAG = '40', FILE_PATH_DZDA='" + ajxxFilePath + "' where FILEID = '{:FILEID}' and JNXX_TITLE = '{:JNXX_TITLE}' and FILE_NAME = '{:FILE_NAME}' and FILE_PATH = '{:FILE_PATH}' ", fileTbMap);
                if (cnfTran.ExecuteUpdateOnlyoneSQL(updateSql)) {
                    appendFlag = true;
                } else {
                    logger.error("文件上传后，更新文件状态失败了！sql:" + updateSql);
                }
            } else {
                logger.error("文件上传失败了！");
            }
        } else {
            logger.info("档案目录不存在，无法进行后续操作！getJnxxNo：" + getJnxxNo);
        }
        return appendFlag;
    }

    public boolean appendDzdaFile(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map fileTbMap, String ajCode, String jnxxNo, String flag) {
        String message = null;
        boolean appendFlag = false;
        docClient client = new docClient();
        String realPath = (String) fileTbMap.get("FILE_PATH");
        System.out.println("业务表中所存文件路径为-----" + realPath);
        if (realPath.contains("/remote/data/"))
            realPath = realPath.replace("/remote/data/", "Z:/");
        System.out.println("业务表中所存文件路径为-----" + realPath);
        String filePathname = realPath;
        if (BasicStringUtil.isNotNullString(filePathname)) {
            File localFile = new File(filePathname);
            String ip = docServerConfig.getConfigString("svrAddr");
            int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
            boolean connectServer = client.connectServer(ip, port, "libo", "888888");
            if (connectServer) {
                logger.info("连接文档服务器成功！");
                logger.info("localPathName:" + realPath);
                if (localFile.exists() && localFile.length() > 0L) {
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        if (client.appendFile(filePathname)) {
                            appendFlag = true;
                            logger.info("文件上传成功！");
                        } else {
                            message = "文件上传失败了！message:" + client.getMessage();
                            logger.error(message);
                            backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "docClient日志：" + client.getMessage(), message);
                        }
                    } else {
                        message = "打开案卷失败！" + client.getMessage();
                        logger.error(message);
                        backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "docClient日志：" + client.getMessage(), message);
                    }
                    client.closeDocument();
                } else {
                    message = "本地文件不存在，或文件为0字节！！！";
                    logger.error(message);
                    backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "目录标题：" + fileTbMap.get("JNXX_TITLE") + ",文件路径：" + fileTbMap.get("FILE_PATH"), message);
                }
                client.disConnectServer();
            } else {
                message = "文档服务器连接失败！";
                logger.error(message);
                backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), "docClient日志：" + client.getMessage(), message);
            }
        }
        return appendFlag;
    }

    public void changeFilesTbPath(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map fileTbMap, String ajCode, String jnxxNo) {
        String JnxxSql = "SELECT FILE_NAME FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND  PAGE_NO=" + fileTbMap.get("PAGE_NO_NEW") + " AND JNXX_NO=" + jnxxNo;
        String fileName = tranMgr.getFirstSQLFieldValue(JnxxSql);
        docJnxxPathOperator docjnxxpath = new docJnxxPathOperator(tranMgr);
        String ajxxFilePath = docjnxxpath.getAjxxJnxxPath(ajCode, jnxxNo);
        String fileNamePath = BasicFileUtil.getMakeFilePath(ajxxFilePath, fileName);
        String updateFilesTb = "UPDATE ARC_DZDA_INFO_FILES_S05 SET FILE_FLAG=40, FILE_PATH_DZDA='" + fileNamePath + "',DAGDSJ=SYSDATE  " + " WHERE FILEID={:FILEID}" + " AND ITEM_ORDER={:ITEM_ORDER}" + " AND PAGE_NO={:PAGE_NO}" + " AND FILE_PATH='{:FILE_PATH}'";
        String parseString = BasicParamString.getParseString(updateFilesTb, fileTbMap);
        int updateFilesTbStu = cnfDBExTranMgr.ExecuteUpdateSQL(parseString);
        if (updateFilesTbStu >= 1) {
            logger.info("更新ARC_DZDA_INFO_FILES_S05状态成功，SQL=" + parseString);
        } else {
            String msg = "更新ARC_DZDA_INFO_FILES_S05状态失败-未修改;";
            backupAjxxOpLog(tranMgr, cnfDBExTranMgr, (String) fileTbMap.get("FILEID"), parseString, msg);
        }
    }

    private void backupLog(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBExTranMgr, Map operationLog) {
        String selectSql = "SELECT FILEID FROM ARC_DZDA_INFO_LOGS_S05 WHERE FILEID='" + operationLog.get("FILEID") + "'";
        String logSql = "INSERT INTO ARC_DZDA_INFO_LOGS_S05 (FILEID, PAGE_NO, FILE_NAME, SM, JLSJ) VALUES ({:FILEID}, " + operationLog.get("PAGE_NO_NEW") + ", '{:FILE_NAME}', '{:SM}', sysdate)";
        String updateLogSql = " UPDATE ARC_DZDA_INFO_LOGS_S05 SET FILEID = '{:FILEID}', PAGE_NO = '" + operationLog.get("PAGE_NO_NEW") + "'," + " FILE_NAME = '{:FILE_NAME}'," + " SM = '{:SM}'," + " JLSJ = SYSDATE" + " WHERE FILEID = '{:FILEID}'" + " AND PAGE_NO = '" + operationLog.get("PAGE_NO_NEW") + "'";
        logSql = BasicParamString.getParseString(logSql, operationLog);
        updateLogSql = BasicParamString.getParseString(updateLogSql, operationLog);
        if (cnfDBExTranMgr.isExistsData(selectSql)) {
            if (!cnfDBExTranMgr.ExecuteUpdateOnlyoneSQL(updateLogSql))
                logger.info("日志更新失败！" + updateLogSql);
        } else if (!cnfDBExTranMgr.ExecuteUpdateOnlyoneSQL(logSql)) {
            logger.info("日志插入失败！" + logSql);
        }
    }

    private void backupAjxxOpLog(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfDBTranMgr, String fileid, String concern, String msg) {
        String backUpErrorSql = "INSERT INTO AJQYERROR(FILEID,CONCERN,ERROR_TIME,CAUSE) VALUES('" + fileid + "','" + concern + "',sysdate,'" + msg + "')";
        String backUpdateErrorSql = "UPDATE AJQYERROR SET CONCERN ='" + concern + "',ERROR_TIME = SYSDATE,CAUSE = '" + msg + "' WHERE FILEID ='" + fileid + "'";
        String selectSql = "SELECT FILEID FROM AJQYERROR WHERE FILEID='" + fileid + "'";
        if (tranMgr.isExistsData(selectSql)) {
            if (tranMgr.ExecuteUpdateOnlyoneSQL(backUpdateErrorSql)) {
                logger.info("流水号:" + fileid + "日志存在,进行更新:" + msg + "****已更新备份本次信息");
            } else {
                logger.info(getClass().getName() + "日志备份失败！" + backUpdateErrorSql);
            }
        } else if (tranMgr.ExecuteUpdateOnlyoneSQL(backUpErrorSql)) {
            logger.info("流水号:" + fileid + "," + msg + "****已备份本次信息至AJQYERROR");
        } else {
            logger.info(getClass().getName() + "日志备份失败！" + backUpErrorSql);
        }
    }
}
