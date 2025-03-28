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

public class JianDingYanQianCustom implements customBasicSqlRunInterface {
    private Logger log = Logger.getLogger(JianDingYanQianCustom.class.getName());

    public int sqlExecute(RSMemoryMgr rsmgr, String custDesc) {
        log.info("开始鉴定信息字段验签...");

//        String signUrl = systemConfigMgr.getConfigString("sign.signUrl");
        String verifySignUrl = systemConfigMgr.getConfigString("sign.verifySignUrl");
        String certAlias = systemConfigMgr.getConfigString("sign.certAlias");
        String ID = rsmgr.getRowChangeSqlParseValue("row", "ID");
        Map<String, Object> ajMap = rsmgr.dbExecTran.getSelectSQLFieldMap("select * from DOC_JIANDING_WKBL WHERE ID='" + ID + "'");
        Map<String, Object> resMap = new HashMap<>();
        String JIANDING_TITLE;
        String JIANDING_DATE;
        String JIANDING_COUNT;
        String OPER_MAN;
        String DOC_BRANCH_CODE;
        String SIGN_DATA;
        JIANDING_TITLE = String.valueOf(ajMap.get("JIANDING_TITLE"));
        JIANDING_DATE = String.valueOf(ajMap.get("JIANDING_DATE"));
        JIANDING_COUNT = String.valueOf(ajMap.get("JIANDING_COUNT"));
        OPER_MAN = String.valueOf(ajMap.get("OPER_MAN"));
        DOC_BRANCH_CODE = String.valueOf(ajMap.get("DOC_BRANCH_CODE"));
        SIGN_DATA = String.valueOf(ajMap.get("SIGN_DATA"));
        Map<String, String> reqJsonMap = new HashMap<>();
        reqJsonMap.put("JIANDING_TITLE", JIANDING_TITLE);
        reqJsonMap.put("JIANDING_DATE", JIANDING_DATE);
        reqJsonMap.put("JIANDING_COUNT", JIANDING_COUNT);
        reqJsonMap.put("OPER_MAN", OPER_MAN);
        reqJsonMap.put("DOC_BRANCH_CODE", DOC_BRANCH_CODE);
        log.info("鉴定信息重要字段数据验签开始处理，ID：    " + ID + ",坚定标题：     " + JIANDING_TITLE);
        String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);
        log.info("b64OriginData   =  " + b64OriginData);
        b64OriginData = signEtl.stringToBase64(b64OriginData);
        log.info("b64OriginData   base64  =   " + b64OriginData);
        Map<String, String> reqMap = new HashMap<>();
        log.info("—————鉴定信息重要字段数据签名验证——————");
        String b64SignedData = SIGN_DATA;
        reqMap.put("b64OriginData", b64OriginData);
        reqMap.put("certAlias", certAlias);
        reqMap.put("serviceName", "default");
        reqMap.put("b64SignedData", b64SignedData);
        log.info("鉴定信息重要字段数据验签请求参数 = " + reqMap);

        String resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

        resMap = BasicJsonUtil.getMapFromJson(resJson);
        if ("0".equals(resMap.get("errorCode"))) {
            log.info("鉴定信息重要字段数据验签成功");
            log.info("鉴定信息重要字段数据验签结构化数据 = " + resMap);
            return 1;

        } else {
            log.error("验签请求失败，错误信息 = " + resMap.get("message"));
            return 0;

        }

    }
}
