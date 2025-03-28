package etl;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranInterface;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;

import java.io.File;
import java.util.Map;

public class SyncXieTongTiquAjxxJnxxFileDataLocalEtl implements EtlCustomRunInterface {
    private Logger logger = Logger.getLogger(getClass());

    docClient zhengshiClient = null;

    boolean isUploadFlag = false;

    public int etlRun(EtlField arg0) {
        this.logger.info("进入SyncXieTongAjxxJnxxFileDataLocalEtl  start。。。。。");
        DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfTranMgr = new cnfDBExecuteTranMgr("ywxt");
        if (initDocServerClient()) {
            this.logger.info("连接文档服务器成功！");
            if (syncAllAjxxData(tranMgr, cnfTranMgr))
                return 1;
            this.logger.info("终止SyncXieTongAjxxJnxxFileDataLocalEtl  break。。。。。");
        } else {
            this.logger.info("文档服务连接失败。。。。");
        }
        this.logger.info("结束SyncXieTongAjxxJnxxFileDataLocalEtl  end。。。。。");
        return 0;
    }

    private boolean syncAllAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr) {
        boolean syncFlag = false;
        String cnfSelectSql = "SELECT FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09 FROM V_TIQU WHERE FIELD03='T1' ";
        Map<String, String> ywTempMap = null;
        BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil((DBExecuteTranInterface)cnfTranMgr, "ntgjj.xtdata.SyncXieTongTiquAjxxJnxxFileDataLocalEtl");
        if (dbFileUtil.loadDbData(cnfSelectSql, 1000))
            while (dbFileUtil.hasNext()) {
                ywTempMap = dbFileUtil.next();
                String qianyiYwdm = String.valueOf(ywTempMap.get("FIELD03")) + "_QY";
                ywTempMap.put("QIANYIYWDM", qianyiYwdm);
                this.isUploadFlag = false;
                if (!isExistRecordYw(tranMgr, ywTempMap)) {
                    if (syncAjxxData(tranMgr, cnfTranMgr, ywTempMap)) {
                        this.logger.info("同步业务案卷数据成功。。。。FIELD01:" + (String)ywTempMap.get("FIELD01"));
                        if (this.isUploadFlag) {
                            if (uploadAjxxFiles(tranMgr, cnfTranMgr, ywTempMap)) {
                                if (recordYw(tranMgr, ywTempMap)) {
                                    this.logger.info("流水号为：" + (String)ywTempMap.get("FIELD01") + ",业务代码：" + (String)ywTempMap.get("FIELD03") + ",迁移成功！");
                                    continue;
                                }
                                this.logger.info("流水号为：" + (String)ywTempMap.get("FIELD01") + ",业务代码：" + qianyiYwdm + ",迁移状态记录失败！");
                                break;
                            }
                            this.logger.info("流水号为：" + (String)ywTempMap.get("FIELD01") + ",业务代码：" + qianyiYwdm + ",图片迁移失败！");
                        }
                        continue;
                    }
                    this.logger.info("流水号为：" + (String)ywTempMap.get("FIELD01") + ",业务代码：" + qianyiYwdm + ",业务数据同步失败！");
                    continue;
                }
                this.logger.info("业务图片已经同步，流水号为：" + (String)ywTempMap.get("FIELD01") + ",业务代码：" + (String)ywTempMap.get("FIELD03") + " ");
            }
        return syncFlag;
    }

    private boolean uploadAjxxFiles(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map datemp) {
        boolean uploadFlag = true;
        String selectSql = "SELECT YWID,JBWD,SJLX,ID,PID,MXID,NAME,PATHNAME,SJNAME,SJDM,SJMC FROM V_ARCSJ WHERE SJLX||YWID='" + (String)datemp.get("FIELD01") + "'";
        Map sjMap = cnfTranMgr.ExecuteSelectAllSQL(selectSql);
        Map sjTempMap = null;
        if (sjMap.size() > 1)
            for (int i = 1; i < sjMap.size(); i++) {
                if (!uploadFlag)
                    break;
                sjTempMap = (Map)sjMap.get(String.valueOf(i));
                String ywid = (String)sjTempMap.get("YWID");
                String sjlx = (String)sjTempMap.get("SJLX");
                String sjmc = (String)sjTempMap.get("SJMC");
                String pathname = "/dzta/" + (String)sjTempMap.get("PATHNAME");
                String name = (String)sjTempMap.get("NAME");
                if (BasicStringUtil.isNotNullString(sjmc))
                    if (BasicFileUtil.isExistFolder(pathname)) {
                        this.logger.info("进入上传程序:...........:");
                        uploadFlag = docServerAppendData(tranMgr, sjTempMap);
                        if (!uploadFlag) {
                            this.logger.info("上传失败。。ywId::" + (String)sjTempMap.get("sjlx") + (String)sjTempMap.get("ywid") + ",ywDm:" + (String)sjTempMap.get("sjlx") + ",sjmc:" + sjmc + "。。。fileName：" + name + ",localUploadPath:" + pathname);
                            break;
                        }
                    } else {
                        uploadFlag = false;
                        this.logger.info("目录不存在：" + pathname);
                        break;
                    }
            }
        return uploadFlag;
    }

    private boolean docServerAppendData(DBExecuteTranMgr tranMgr, Map dateppm) {
        boolean appendFlag = false;
        String ajCode = null;
        String jnxxNo = null;
        String selectSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + (String)dateppm.get("sjlx") + (String)dateppm.get("ywid") + "' AND FIELD03='" + (String)dateppm.get("sjlx") + "_QY'";
        ajCode = tranMgr.getFirstSQLFieldValue(selectSql);
        if (BasicStringUtil.isNotNullString(ajCode)) {
            String selectAjType = "SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + (String)dateppm.get("sjlx") + "_QY')";
            String ajType = tranMgr.getFirstSQLFieldValue(selectAjType);
            if (BasicStringUtil.isNotNullString(ajType)) {
                String selectAjxxName = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND NAME='" + (String)dateppm.get("sjmc") + "'";
                jnxxNo = tranMgr.getFirstSQLFieldValue(selectAjxxName);
                if (BasicStringUtil.isNullString(jnxxNo)) {
                    selectAjxxName = "SELECT ID FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='" + ajType + "' AND NAME like '%其他%'";
                    jnxxNo = tranMgr.getFirstSQLFieldValue(selectAjxxName);
                }
            }
        }
        this.logger.info("案卷：" + ajCode + ",目录：" + jnxxNo);
        if (BasicStringUtil.isNotNullString(ajCode, jnxxNo)) {
            this.logger.info("案卷：" + ajCode + ",目录：" + jnxxNo + ",filename: " + (String)dateppm.get("NAME") + ",开始上传");
            if (this.zhengshiClient.isConnServer()) {
                this.logger.info("localPath:" + (String)dateppm.get("PATHNAME"));
                if (this.zhengshiClient.setLocalDirectory((String)dateppm.get("PATHNAME"))) {
                    File localFile = new File((String)dateppm.get("PATHNAME"));
                    if (localFile.exists()) {
                        if (localFile.length() > 0L)
                            if (this.zhengshiClient.openDocument(ajCode, jnxxNo, 1)) {
                                appendFlag = this.zhengshiClient.appendFile((String)dateppm.get("NAME"));
                                if (!appendFlag)
                                    this.logger.info("文档服务器上传文件失败。。。。");
                                this.zhengshiClient.closeDocument();
                                this.zhengshiClient.disConnectServer();
                            }
                    } else {
                        this.logger.info("文件存在。。。。");
                        appendFlag = false;
                    }
                } else {
                    this.logger.info("设置上传文件夹localPath：" + (String)dateppm.get("PATH NAME") + ",失败。。。!");
                }
            } else {
                this.logger.info("文档服务器连接失败！");
            }
        }
        return appendFlag;
    }

    private boolean syncAjxxData(DBExecuteTranMgr tranMgr, cnfDBExecuteTranMgr cnfTranMgr, Map<String, String> dataMap) {
        boolean syncFlag = false;
        String field01 = (String)dataMap.get("FIELD01");
        String field02 = (String)dataMap.get("FIELD02");
        String field03 = (String)dataMap.get("FIELD03");
        String field04 = (String)dataMap.get("FIELD04");
        String field05 = (String)dataMap.get("FIELD05");
        String field06 = (String)dataMap.get("FIELD06");
        String field07 = (String)dataMap.get("FIELD07");
        String field08 = (String)dataMap.get("FIELD08");
        String branchCode = (String)dataMap.get("FIELD09");
        String qianyiYwdm = (String)dataMap.get("QIANYIYWDM");
        if (BasicStringUtil.isNullString(field02))
            return false;
        String user = "libo";
        if (BasicStringUtil.isNullString(branchCode))
            branchCode = "999";
        dataMap.put("FIELD03", qianyiYwdm);
        dataMap.put("AJ_BRANCH", branchCode);
        dataMap.put("AJ_SCANBRANCH", branchCode);
        dataMap.put("AJ_SCANMAN", user);
        String businessCode = qianyiYwdm;
        String ajType = tranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + qianyiYwdm + "')");
        String ajName = field07;
        String ajDate = field02;
        if (BasicStringUtil.isNullString(ajName))
            ajName = tranMgr.getFirstSQLFieldValue("SELECT NAME FROM BASIC_DOC_INFO WHERE CODE='" + ajType + "'");
        dataMap.put("AJ_NAME", ajName);
        dataMap.put("AJ_DATE", ajDate);
        String existSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01='" + field01 + "' AND AJ_TYPE='" + ajType + "'";
        RSMemoryMgr mgr = new RSMemoryMgr();
        docAjxxJnxxCreateUtil createUtil = new docAjxxJnxxCreateUtil(tranMgr);
        if (BasicStringUtil.isNotNullString(field01))
            if (BasicStringUtil.isNotNullString(qianyiYwdm))
                if (BasicStringUtil.isNotNullString(ajType))
                    if (BasicStringUtil.isNotNullString(ajDate))
                        if (!tranMgr.isExistsData(existSql)) {
                            syncFlag = createUtil.createDocument(businessCode, dataMap, null);
                            if (syncFlag) {
                                this.logger.info("流水号(field01)为" + field01 + "的档案创建成功！");
                                this.isUploadFlag = true;
                            }
                        } else {
                            this.logger.info("流水号(field01)为" + field01 + "的档案已经存在！");
                            this.isUploadFlag = true;
                            syncFlag = true;
                        }
        return syncFlag;
    }

    private boolean isExistRecordYw(DBExecuteTranMgr tranMgr, Map ywMap) {
        String selectSql = "SELECT FIELD02 FROM YW_QIANYI_RECORD WHERE FIELD01='{:FIELD01}'";
        String retStr = tranMgr.getFirstSQLFieldValue(BasicParamString.getParseString(selectSql, ywMap));
        if (BasicStringUtil.isNullString(retStr))
            return false;
        return true;
    }

    private boolean recordYw(DBExecuteTranMgr tranMgr, Map ywMap) {
        boolean recordFlag = false;
        String updateSql = "INSERT INTO YW_QIANYI_RECORD (FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09) VALUES ('{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}')";
        return tranMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(updateSql, ywMap));
    }

    private boolean initDocServerClient() {
        this.zhengshiClient = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        return this.zhengshiClient.connectServer(ip, port, "libo", "888888");
    }
}
