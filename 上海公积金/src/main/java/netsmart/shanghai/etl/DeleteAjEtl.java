package netsmart.shanghai.etl;

import basic.BasicStringUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import database.cnfConnection.cnfDBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.enums.ZhengJianLeiXingEnum;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.text.DecimalFormat;
import java.util.Map;
import java.util.TreeMap;

/**
 * 删除档案
 */
public class DeleteAjEtl implements EtlCustomRunInterface {

    private static final Logger log = Logger.getLogger(DeleteAjEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        log.info("删除档案etl启动...");
        String etlDesc = etlField.getEtlRunDesc();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(DeleteAjEtl.class.getName());
        cnfDBExecuteTranMgr cnfDbTran = new cnfDBExecuteTranMgr(DeleteAjEtl.class.getName(), "danganguan");
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, DeleteAjEtl.class.getName());
        String sql;
        String ajCode = "";
        String FIELD01 = "";
        String FIELD03 = "";
//        String aj_type = "'3764','3883','3886','3887'";
        String ajType = "";

        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("删除档案etl运行备注信息===" + etlDesc);

            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);

            if (!ObjectUtils.isEmpty(paramMap)) {
                ajCode = BasicStringUtil.isNotNullString(paramMap.get("ajCode")) ? paramMap.get("ajCode") : ajCode;
                ajType = BasicStringUtil.isNotNullString(paramMap.get("ajType")) ? paramMap.get("ajType") : ajType;
            } else {
                log.error("删除档案etl运行备注信息转换Map失败 = " + etlDesc);
            }
            log.info("删除档案etl备注获取结构化数据  = " + paramMap);
        }

        if (BasicStringUtil.isNotNullString(ajCode)) {
            sql = "SELECT AJ_CODE,FIELD01,FIELD03 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (" + ajType + ") AND BOX_WKBL IS NULL AND AJ_CODE='" + ajCode + "'";
        } else {
            sql = "SELECT AJ_CODE,FIELD01,FIELD03 FROM LOAN_MAIN_AJXX WHERE AJ_TYPE IN (" + ajType + ") AND BOX_WKBL IS NULL ORDER BY AJ_CODE";
        }

        log.info("sql:{}" + sql);
        if (util.loadDbData(sql)) {
            Map<String, String> nextMap;
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("删除档案etl——————手动停止!");
                    break;
                }
                nextMap = util.next();
                if (nextMap == null || ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }
                ajCode = nextMap.get("AJ_CODE");
                FIELD01 = nextMap.get("FIELD01");
                FIELD03 = nextMap.get("FIELD03");

                log.info("开始删除档案ajCode： " + ajCode);

                docClient client = GuidangEtl_04.getDocClient();
                if (client != null) {
                    dbTran.ExecuteUpdateSQL("DELETE FROM YEWU_LIST WHERE YWLSH='" + FIELD01 + "' AND YWLXDM='" + FIELD03 + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM YEWU_DETAIL WHERE YWLSH='" + FIELD01 + "' AND YWLXDM='" + FIELD03 + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM YEWU_DETAIL_FILE WHERE YWLSH='" + FIELD01 + "' AND YWLXDM='" + FIELD03 + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM YEWU_DETAIL_LCXX WHERE YWLSH='" + FIELD01 + "' AND YWLXDM='" + FIELD03 + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM YEWU_DETAIL_XXGH WHERE YWLSH='" + FIELD01 + "' AND YWLXDM='" + FIELD03 + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_LOG WHERE AJ_CODE='" + ajCode + "'");
                    dbTran.ExecuteUpdateSQL("DELETE FROM LOAN_MAIN_MARK_LOG WHERE AJ_CODE='" + ajCode + "'");
                    client.deleteMultDocument(ajCode);
                    client.disConnectServer();

                } else {
                    log.error("文档服务器连接失败！");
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
            pushMap.put("ELECTRONIC_DOCUMENT_NAME", dataMap.get("ELECTRONIC_DOCUMENT_NAME"));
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
