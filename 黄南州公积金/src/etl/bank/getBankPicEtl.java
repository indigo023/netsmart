package etl.bank;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class getBankPicEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(getBankPicEtl.class);

    public int etlRun(EtlField arg0) {
        logger.info("银行回单上传任务运行开始。。。");
        String jnxxNo = "90020";
        String jnxxTitle = "银行回单";
        String desc = arg0.getEtlRunDesc();
        Map<String, String> descMap = BasicStringUtil.getParseMapString(desc);
        String id = descMap.get("ID");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        cnfDBExecuteTranMgr cnfTran = new cnfDBExecuteTranMgr("ywxt");
        String getYwxtDataSql;
        if (BasicStringUtil.isNotNullString(id)) {
            getYwxtDataSql = "select * from ARC_DZDA_BANK_INFO_S05 where dzda_flag='0' and id = '" + id + "'";
        } else {
            getYwxtDataSql = "select * from ARC_DZDA_BANK_INFO_S05 where dzda_flag='0' order by aj_date,id";
        }
        logger.info("查询待处理回单的sql：" + getYwxtDataSql);
        BasicLoadDbDynamicFileUtil dbLoadFile = new BasicLoadDbDynamicFileUtil(cnfTran, getBankPicEtl.class.getName());
        Map<String, String> tmpMap = new HashMap<>();
        if (dbLoadFile.loadDbData(getYwxtDataSql)) {
            while (dbLoadFile.hasNext()) {
                tmpMap.clear();
                tmpMap.putAll(dbLoadFile.next());
                if (BasicStringUtil.isNullString(tmpMap.get("BANK01")) || BasicStringUtil.isNullString(tmpMap.get("BANK_CODE"))) {
                    cnfTran.ExecuteUpdateOnlyoneSQL("update ARC_DZDA_BANK_INFO_S05 set dzda_flag ='2',message='BANK01或BANK_CODE为空' where ID='" + tmpMap.get("ID") + "'");
                    continue;
                }
                if (BasicStringUtil.isNullString(tmpMap.get("AJ_DATE"))) {
                    tmpMap.put("DZDA_FLAG", "2");
                    tmpMap.put("MESSAGE", "业务日期为空");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }
                tmpMap.put("AJ_YEAR", BasicStringUtil.left(tmpMap.get("AJ_DATE"), 4));

                if (BasicStringUtil.isNullString(tmpMap.get("PDF_PATH"))) {
                    tmpMap.put("DZDA_FLAG", "2");
                    tmpMap.put("MESSAGE", "银行回单路径为空");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }
//                if (BasicStringUtil.isNullString(tmpMap.get("AJ_BRANCH"))) {
//                    tmpMap.put("DZDA_FLAG", "2");
//                    tmpMap.put("MESSAGE", "机构代码为空");
//                    markFlag(cnfTran, tmpMap);
//                    continue;
//                }
//                if (BasicStringUtil.isNullString(tmpMap.get("AJ_SCANBRANCH"))) {
//                    tmpMap.put("DZDA_FLAG", "2");
//                    tmpMap.put("MESSAGE", "扫描机构代码为空");
//                    markFlag(cnfTran, tmpMap);
//                    continue;
//                }
                if (BasicStringUtil.isNullString(tmpMap.get("USERID"))) {
                    tmpMap.put("DZDA_FLAG", "2");
                    tmpMap.put("MESSAGE", "经办人代码为空");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }
                if (BasicStringUtil.isNullString(tmpMap.get("BANK05"))) {
                    tmpMap.put("DZDA_FLAG", "2");
                    tmpMap.put("MESSAGE", "交易日期为空");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }
                String realPath = tmpMap.get("PDF_PATH");
                System.out.println("业务表中所存文件路径为-----" + realPath);
                if (realPath.contains("/remote/data/"))
                    realPath = realPath.replace("/remote/data/", "Z:/");
                System.out.println("业务表中所存文件路径为-----" + realPath);
                tmpMap.put("PDF_PATH", realPath);

                if (!BasicFileUtil.isExistFile(realPath) || BasicFileUtil.getFileSize(realPath) <= 0) {
                    tmpMap.put("DZDA_FLAG", "3");
                    tmpMap.put("MESSAGE", "根据银行回单路径未找到实际文件或文件大小为0");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }
                if (createAjxx(dbTran, tmpMap)) {
                    String existFileSql = "select 1 from loan_main_jnxx where aj_code ='" + tmpMap.get("AJ_CODE") + "' and jnxx_no=" + jnxxNo;
                    tmpMap.put("JNXX_NO", jnxxNo);
                    tmpMap.put("JNXX_TITLE", jnxxTitle);
                    if (!dbTran.isExistsData(existFileSql)) {
                        String itemOder = dbTran.getFirstSQLFieldValue("select max(item_order)+1 from loan_main_jnxx where aj_code='" + tmpMap.get("AJ_CODE") + "'");
                        if (BasicStringUtil.isNullString(itemOder)) {
                            itemOder = "1";
                        }
                        String insertJnxxSql = "INSERT INTO LOAN_MAIN_JNXX (AJ_CODE,JNXX_NO,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,JNXX_TITLE,ITEM_ORDER) VALUES ('{:AJ_CODE}','{:JNXX_NO}','{:AJ_TYPE}','{:AJ_YEAR}','{:AJ_BRANCH}','{:AJ_DATE}','{:JNXX_TITLE}'," + itemOder + ")";
                        insertJnxxSql = BasicParamString.getParseString(insertJnxxSql, tmpMap);
                        if (!dbTran.ExecuteUpdateOnlyoneSQL(insertJnxxSql)) {
                            tmpMap.put("DZDA_FLAG", "4");
                            tmpMap.put("MESSAGE", "目录处理失败");
                            markFlag(cnfTran, tmpMap);
                            continue;
                        }
                    }
                    if (!appendFile(tmpMap)) {
                        tmpMap.put("DZDA_FLAG", "4");
                        tmpMap.put("MESSAGE", "回单处理失败");
                        markFlag(cnfTran, tmpMap);
                        continue;
                    }
                } else {
                    tmpMap.put("DZDA_FLAG", "4");
                    tmpMap.put("MESSAGE", "搜寻凭证档案或添加回单档案失败");
                    markFlag(cnfTran, tmpMap);
                    continue;
                }

                tmpMap.put("DZDA_FLAG", "1");
                tmpMap.put("MESSAGE", "成功");
                markFlag(cnfTran, tmpMap);
            }
            logger.info("数据处理完毕。");

        } else {
            logger.info("无可处理数据。");
        }

        logger.info("银行回单上传任务运行结束。。。");

        return 1;
    }

    private boolean appendFile(Map<String, String> tmpMap) {
        boolean result = false;
        docClient docClient = getDocClient();
        if (docClient != null) {
            if (docClient.openDocument(tmpMap.get("AJ_CODE"), tmpMap.get("JNXX_NO"), 1)) {
                if (docClient.appendFile(tmpMap.get("PDF_PATH"))) {
                    result = true;
                } else {
                    logger.error("上传文件失败：" + docClient.getMessage());
                }
            } else {
                logger.error("打开目录失败：" + docClient.getMessage());
            }
            docClient.closeDocument();
        } else {
            logger.error("文档服务连接失败");
        }
        return result;
    }

    private void markFlag(cnfDBExecuteTranMgr cnfTran, Map<String, String> tmpMap) {
        cnfTran.ExecuteUpdateOnlyoneSQL("update ARC_DZDA_BANK_INFO_S05 set dzda_flag ='" + tmpMap.get("DZDA_FLAG") + "',message='" + tmpMap.get("MESSAGE") + "' where ID='" + tmpMap.get("ID") + "' and bank01 ='" + tmpMap.get("BANK01") + "' and bank_code ='" + tmpMap.get("BANK_CODE") + "'");
    }


    private boolean createAjxx(DBExecuteTranMgr dbTran, Map<String, String> tmpMap) {
        boolean retFlag = false;
        String field01 = tmpMap.get("ID");//记账凭证号
        System.out.println("ID=" + field01);
        String ajType = dbTran.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='JZPZ')");
        tmpMap.put("AJ_TYPE", ajType);
        String sql = "select AJ_CODE,AJ_BRANCH,AJ_DATE,AJ_YEAR from loan_main_ajxx where field01 = '" + field01 + "' and aj_type = '" + ajType + "' ";
        Map<String, String> result = dbTran.getSelectSQLFieldMap(sql);
        if (result == null || result.isEmpty()) {
            System.out.println("凭证档案不存在，field01：" + field01);

//            System.out.println("凭证档案不存在需要创建临时档案----" + tmpMap.get("ID"));
//            String ajSaveTime = dbTran.getFirstSQLFieldValue("select doc_time from basic_doc_info where code ='" + ajType + "'");
//            if (BasicStringUtil.isNullString(ajSaveTime)) {
//                ajSaveTime = "4";
//            }
//            String ajBranch = tmpMap.get("AJ_BRANCH");
//            String ajScanBranch = tmpMap.get("AJ_SCANBRANCH");
//            String userCode = tmpMap.get("USERID");
//            String ajDate = tmpMap.get("AJ_DATE");
//            String ajNo = databaseIDMgr.getFieldNextValue(dbTran, "LOAN_MAIN_AJXX", "AJ_NO", "alaways", tmpMap.get("BANK05") + "-" + ajBranch + "-" + ajType);
//            ajNo = BasicStringUtil.fillLeftString(ajNo, 5, "0");
//            String ajCode = "303" + tmpMap.get("BANK05") + ajBranch + ajNo;
//
//            tmpMap.put("AJ_CODE", ajCode);
//            tmpMap.put("AJ_NAME", "银行回单");
//            tmpMap.put("AJ_DATE", ajDate);
//            tmpMap.put("AJ_YEAR", BasicStringUtil.left(tmpMap.get("AJ_DATE"), 4));
//            tmpMap.put("AJ_NO", ajNo);
//            tmpMap.put("AJ_BRANCH", ajBranch);
//            tmpMap.put("AJ_SCANBRANCH", ajScanBranch);
//            tmpMap.put("AJ_SCANMAN", userCode);
//            tmpMap.put("AJ_SAVETIME", ajSaveTime);
//            tmpMap.put("AJ_SCANDATE", BasicDateUtil.getCurrentDateString());

//            String insertAjxxSql = "INSERT INTO LOAN_MAIN_AJXX (AJ_CODE,AJ_NAME,AJ_YEAR,AJ_TYPE,AJ_NO,AJ_DATE,AJ_BRANCH,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SAVETIME,AJ_SCANDATE,FIELD01,FIELD02,FIELD03,FIELD04) VALUES ('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_NO}','{:AJ_DATE}','{:AJ_BRANCH}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SAVETIME}','{:AJ_SCANDATE}','{:BANK01}','{:FIELD02}','{:FIELD03}','{:FIELD01}')";
//            if (dbTran.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(insertAjxxSql, tmpMap))) {
//                System.out.println("档案创建成功");
//                retFlag = true;
//            } else {
//                this.logger.info("创建档案失败了");
//            }
            return false;

        } else {
            System.out.println("凭证档案存在ajcode" + result.get("AJ_CODE"));

            tmpMap.putAll(result);
            retFlag = true;
        }

        return retFlag;
    }


    public static docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

}
