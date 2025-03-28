package netsmart.shanghai.custom;

import basic.BasicJsonUtil;
import netsmart.shanghai.etl.signEtl;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class YanQianCustom implements customBasicSqlRunInterface {
    private Logger log = Logger.getLogger(YanQianCustom.class.getName());

    public int sqlExecute(RSMemoryMgr rsmgr, String custDesc) {
        log.info("开始案卷信息字段验签...");

//        String signUrl = systemConfigMgr.getConfigString("sign.signUrl");
        String verifySignUrl = systemConfigMgr.getConfigString("sign.verifySignUrl");
        String certAlias = systemConfigMgr.getConfigString("sign.certAlias");
        String ajCode = rsmgr.getRowChangeSqlParseValue("row", "AJ_CODE");
        Map<String, Object> ajMap = rsmgr.dbExecTran.getSelectSQLFieldMap("select * from LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        Map<String, Object> resMap = new HashMap<>();
        String AJ_NAME;
        String FIELD01;
        String FIELD04;
        String FIELD05;
        String FIELD06;
        String SIGN_DATA;
        AJ_NAME = String.valueOf(ajMap.get("AJ_NAME"));
        FIELD01 = String.valueOf(ajMap.get("FIELD01"));
        FIELD04 = String.valueOf(ajMap.get("FIELD04"));
        FIELD05 = String.valueOf(ajMap.get("FIELD05"));
        FIELD06 = String.valueOf(ajMap.get("FIELD06"));
        SIGN_DATA = String.valueOf(ajMap.get("SIGN_DATA"));
        Map<String, String> reqJsonMap = new HashMap<>();
        reqJsonMap.put("AJ_NAME", AJ_NAME);
        reqJsonMap.put("FIELD01", FIELD01);
        reqJsonMap.put("FIELD04", FIELD04);
        reqJsonMap.put("FIELD05", FIELD05);
        reqJsonMap.put("FIELD06", FIELD06);
        log.info("案卷信息重要字段数据验签开始处理，档案编号：    " + ajCode + ",档案题名：     " + AJ_NAME);
        String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);
        log.info("b64OriginData   =  " + b64OriginData);
        b64OriginData = signEtl.stringToBase64(b64OriginData);
        log.info("b64OriginData   base64  =   " + b64OriginData);
        Map<String, String> reqMap = new HashMap<>();
        log.info("—————案卷信息重要字段数据签名验证——————");
        String b64SignedData = SIGN_DATA;
        reqMap.put("b64OriginData", b64OriginData);
        reqMap.put("certAlias", certAlias);
        reqMap.put("serviceName", "default");
        reqMap.put("b64SignedData", b64SignedData);
        log.info("案卷信息重要字段数据验签请求参数 = " + reqMap);

        String resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

        resMap = BasicJsonUtil.getMapFromJson(resJson);
        if ("0".equals(resMap.get("errorCode"))) {
            log.info("案卷信息重要字段数据验签成功");
            log.info("案卷信息重要字段数据验签结构化数据 = " + resMap);
            return 1;

        } else {
            log.error("验签请求失败，错误信息 = " + resMap.get("message"));
            return 0;

        }

    }
}
