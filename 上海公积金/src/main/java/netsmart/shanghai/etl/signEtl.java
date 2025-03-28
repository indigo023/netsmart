package netsmart.shanghai.etl;

import basic.BasicJsonUtil;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 数据加签
 */
public class signEtl implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(signEtl.class.getName());

    final String verifySignUrl = systemConfigMgr.getConfigString("sign.verifySignUrl");
    final String certAlias = systemConfigMgr.getConfigString("sign.certAlias");
    @Override
    public int etlRun(EtlField etlField) {
        log.info("=======信息签名——————启动!=======");
        String signUrl = systemConfigMgr.getConfigString("sign.signUrl");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(signEtl.class.getName());
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, signEtl.class.getName());

        log.info("=======用户信息加签——————启动!=======");

        //用户信息加签
        signUsers(etlField, util, dbTran, certAlias, signUrl, verifySignUrl);
        log.info("=======岗位权限信息加签——————启动!=======");

        //岗位权限信息加签
        signGroups(etlField, util, dbTran, certAlias, signUrl, verifySignUrl);
        log.info("=======案卷信息重要字段加签——————启动!=======");

        //案卷信息重要字段加签
        signAjxxFileds(etlField, util, dbTran, certAlias, signUrl, verifySignUrl);
        log.info("=======鉴定信息加签——————启动!=======");

        //鉴定信息加签
        signJianding(etlField, util, dbTran, certAlias, signUrl, verifySignUrl);
        return 1;

    }

    private static void signUsers(EtlField etlField, BasicLoadDbDynamicFileUtil util, DBExecuteTranMgr dbTran, String certAlias, String signUrl, String verifySignUrl) {
        String sql = "select * from users where sign_flag='0' order by id ";
        String b64SignedData = "";
        if (util.loadDbData(sql)) {
            Map<String, Object> nextMap;
            String ID;
            String NAME;
            String USERNAME;
            String BRANCH_CODE;

            Map<String, String> reqJsonMap = new HashMap<>();

            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======用户数据签名——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }
                ID = String.valueOf(nextMap.get("ID"));
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE users SET sign_flag = 5 WHERE sign_flag = 0 AND id='" + ID + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + ID);
                    continue;
                }
                List RESOURCES = dbTran.ExecuteSelectAllSQL2List("select * from resources_groups where GROUP_ID in (select GROUP_ID from groups_users where USER_ID= '" + ID + "')");

                NAME = String.valueOf(nextMap.get("NAME"));
                USERNAME = String.valueOf(nextMap.get("USERNAME"));
                BRANCH_CODE = String.valueOf(nextMap.get("BRANCH_CODE"));
                reqJsonMap.put("NAME", NAME);
                reqJsonMap.put("USERNAME", USERNAME);
                reqJsonMap.put("BRANCH_CODE", BRANCH_CODE);
                reqJsonMap.put("RESOURCES", String.valueOf(RESOURCES.size()));


                log.info("用户数据签名开始处理，账号：    " + NAME + ",名称：     " + USERNAME + ",机构编码：  " + BRANCH_CODE);

                //待签名数据
                String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);
                log.info("b64OriginData   =  " + b64OriginData);
                //待签名数据转base64
                b64OriginData = stringToBase64(b64OriginData);
                log.info("b64OriginData   base64  =   " + b64OriginData);
                log.info("—————数据签名——————");
                Map<String, String> headerMap = new HashMap<>();
                headerMap.put("content-type", "application/json;charset=utf-8");
//                headerMap.put("dataFormat", dataFormat);
                Map<String, String> reqMap = new HashMap<>();
                reqMap.put("b64OriginData", b64OriginData);
                reqMap.put("certAlias", certAlias);
                log.info("数据签名请求参数 = " + reqMap);
                String resJson = HttpPostUtil.sendPost(signUrl, BasicJsonUtil.getJsonFromMap(reqMap));
                log.info("数据签名返回结果 = " + resJson);
                Map resMap = BasicJsonUtil.getMapFromJson(resJson);
                if ("0".equals(resMap.get("errorCode"))) {
                    log.info("签名成功");
                    log.info("数据签名结构化数据 = " + resMap);
                    log.info("—————数据签名验证——————");
                    b64SignedData = String.valueOf(resMap.get("b64SignedData"));
                    reqMap.clear();
                    reqMap.put("b64OriginData", b64OriginData);
                    reqMap.put("certAlias", certAlias);
                    reqMap.put("serviceName", "default");
                    reqMap.put("b64SignedData", b64SignedData);

                    log.info("数据验签请求参数 = " + reqMap);

                    resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                    resMap = BasicJsonUtil.getMapFromJson(resJson);
                    if ("0".equals(resMap.get("errorCode"))) {
                        log.info("验签成功");
                        log.info("数据验签结构化数据 = " + resMap);
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE users SET sign_flag = '1',sign_data = '" + b64SignedData + "' WHERE id='" + ID + "'");

                    } else {
                        log.error("验签请求失败，错误信息 = " + resMap.get("message"));
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE users SET sign_flag = 3 WHERE sign_flag = 5 AND id='" + ID + "'");

                    }
                } else {
                    log.error("签名请求失败，错误信息 = " + resMap.get("message"));
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE users SET sign_flag = 2 WHERE sign_flag = 5 AND id='" + ID + "'");
                }
            }
        }
    }

    private static void signGroups(EtlField etlField, BasicLoadDbDynamicFileUtil util, DBExecuteTranMgr dbTran, String certAlias, String signUrl, String verifySignUrl) {
        String sql = "select * from GROUPS where sign_flag='0' order by id ";
        String b64SignedData = "";
        if (util.loadDbData(sql)) {
            Map<String, Object> nextMap;
            String ID;
            String NAME;

            Map<String, String> reqJsonMap = new HashMap<>();
            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======岗位权限数据签名——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                ID = String.valueOf(nextMap.get("ID"));
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE GROUPS SET sign_flag = 5 WHERE sign_flag = 0 AND id='" + ID + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + ID);
                    continue;
                }
                NAME = String.valueOf(nextMap.get("NAME"));
                List RESOURCES = dbTran.ExecuteSelectAllSQL2List("select * from resources_groups where GROUP_ID='" + ID + "'");

                reqJsonMap.put("NAME", NAME);
                reqJsonMap.put("RESOURCES", String.valueOf(RESOURCES.size()));

                log.info("岗位权限数据签名开始处理，岗位名称：    " + NAME);

                String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);

                log.info("b64OriginData   =  " + b64OriginData);

                b64OriginData = stringToBase64(b64OriginData);

                log.info("b64OriginData   base64  =   " + b64OriginData);
                log.info("—————岗位权限数据签名——————");
                Map<String, String> headerMap = new HashMap<>();
                headerMap.put("content-type", "application/json;charset=utf-8");
//                headerMap.put("dataFormat", dataFormat);

                Map<String, String> reqMap = new HashMap<>();
                reqMap.put("b64OriginData", b64OriginData);
                reqMap.put("certAlias", certAlias);
                log.info("岗位权限数据签名请求参数 = " + reqMap);
                String resJson = HttpPostUtil.sendPost(signUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                log.info("岗位权限数据签名返回结果 = " + resJson);
                Map resMap = BasicJsonUtil.getMapFromJson(resJson);

                if ("0".equals(resMap.get("errorCode"))) {
                    log.info("岗位权限签名成功");
                    log.info("岗位权限数据签名结构化数据 = " + resMap);
                    log.info("—————岗位权限数据签名验证——————");
                    b64SignedData = String.valueOf(resMap.get("b64SignedData"));
                    reqMap.clear();
                    reqMap.put("b64OriginData", b64OriginData);
                    reqMap.put("certAlias", certAlias);
                    reqMap.put("serviceName", "default");
                    reqMap.put("b64SignedData", b64SignedData);

                    log.info("岗位权限数据验签请求参数 = " + reqMap);

                    resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                    resMap = BasicJsonUtil.getMapFromJson(resJson);
                    if ("0".equals(resMap.get("errorCode"))) {
                        log.info("岗位权限验签成功");
                        log.info("岗位权限数据验签结构化数据 = " + resMap);
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE GROUPS SET sign_flag = '1',sign_data = '" + b64SignedData + "' WHERE id='" + ID + "'");

                    } else {
                        log.error("验签请求失败，错误信息 = " + resMap.get("message"));
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE GROUPS SET sign_flag = 3 WHERE sign_flag = 5 AND id='" + ID + "'");

                    }
                } else {
                    log.error("签名请求失败，错误信息 = " + resMap.get("message"));
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE GROUPS SET sign_flag = 2 WHERE sign_flag = 5 AND id='" + ID + "'");
                }
            }
        }
    }


    private static void signJianding(EtlField etlField, BasicLoadDbDynamicFileUtil util, DBExecuteTranMgr dbTran, String certAlias, String signUrl, String verifySignUrl) {
        String sql = "SELECT * FROM DOC_JIANDING_WKBL WHERE SIGN_FLAG='0' ORDER BY ID";
        String b64SignedData = "";
        if (util.loadDbData(sql)) {
            Map<String, Object> nextMap;
            String ID;
            String JIANDING_TITLE;
            String JIANDING_DATE;
            String JIANDING_COUNT;
            String OPER_MAN;
            String DOC_BRANCH_CODE;

            Map<String, String> reqJsonMap = new HashMap<>();

            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======鉴定信息数据签名——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }
                ID = String.valueOf(nextMap.get("ID"));
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_JIANDING_WKBL SET sign_flag = 5 WHERE sign_flag = 0 AND ID='" + ID + "'")) {
                    log.info("该笔数据已被其他进程任务处理,ID： " + ID);
                    continue;
                }
                JIANDING_TITLE = String.valueOf(nextMap.get("JIANDING_TITLE"));
                JIANDING_DATE = String.valueOf(nextMap.get("JIANDING_DATE"));
                JIANDING_COUNT = String.valueOf(nextMap.get("JIANDING_COUNT"));
                OPER_MAN = String.valueOf(nextMap.get("OPER_MAN"));
                DOC_BRANCH_CODE = String.valueOf(nextMap.get("DOC_BRANCH_CODE"));
                reqJsonMap.put("JIANDING_TITLE", JIANDING_TITLE);
                reqJsonMap.put("JIANDING_DATE", JIANDING_DATE);
                reqJsonMap.put("JIANDING_COUNT", JIANDING_COUNT);
                reqJsonMap.put("OPER_MAN", OPER_MAN);
                reqJsonMap.put("DOC_BRANCH_CODE", DOC_BRANCH_CODE);

                log.info("鉴定信息数据签名开始处理，ID：    " + ID + ",鉴定标题：     " + JIANDING_TITLE);

                String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);

                log.info("b64OriginData   =  " + b64OriginData);

                b64OriginData = stringToBase64(b64OriginData);

                log.info("b64OriginData   base64  =   " + b64OriginData);
                log.info("—————鉴定信息数据签名——————");
                Map<String, String> headerMap = new HashMap<>();
                headerMap.put("content-type", "application/json;charset=utf-8");
//                headerMap.put("dataFormat", dataFormat);

                Map<String, String> reqMap = new HashMap<>();
                reqMap.put("b64OriginData", b64OriginData);
                reqMap.put("certAlias", certAlias);
                log.info("鉴定信息数据签名请求参数 = " + reqMap);
                String resJson = HttpPostUtil.sendPost(signUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                log.info("鉴定信息数据签名返回结果 = " + resJson);
                Map resMap = BasicJsonUtil.getMapFromJson(resJson);

                if ("0".equals(resMap.get("errorCode"))) {
                    log.info("鉴定信息数据签名成功");
                    log.info("鉴定信息数据签名结构化数据 = " + resMap);
                    log.info("—————鉴定信息数据签名验证——————");
                    b64SignedData = String.valueOf(resMap.get("b64SignedData"));
                    reqMap.clear();
                    reqMap.put("b64OriginData", b64OriginData);
                    reqMap.put("certAlias", certAlias);
                    reqMap.put("serviceName", "default");
                    reqMap.put("b64SignedData", b64SignedData);

                    log.info("鉴定信息数据验签请求参数 = " + reqMap);

                    resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                    resMap = BasicJsonUtil.getMapFromJson(resJson);
                    if ("0".equals(resMap.get("errorCode"))) {
                        log.info("鉴定信息数据验验签成功");
                        log.info("鉴定信息数据验验签结构化数据 = " + resMap);
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_JIANDING_WKBL SET sign_flag = '1',sign_data = '" + b64SignedData + "' WHERE ID='" + ID + "'");

                    } else {
                        log.error("验签请求失败，错误信息 = " + resMap.get("message"));
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_JIANDING_WKBL SET sign_flag = 3 WHERE sign_flag = 5 AND ID='" + ID + "'");

                    }
                } else {
                    log.error("签名请求失败，错误信息 = " + resMap.get("message"));
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE DOC_JIANDING_WKBL SET sign_flag = 2 WHERE sign_flag = 5 AND ID='" + ID + "'");
                }
            }
        }
    }


    private static void signAjxxFileds(EtlField etlField, BasicLoadDbDynamicFileUtil util, DBExecuteTranMgr dbTran, String certAlias, String signUrl, String verifySignUrl) {
        String sql = "select * from loan_main_ajxx where sign_flag='0' order by aj_code ";
        String b64SignedData = "";
        if (util.loadDbData(sql)) {
            Map<String, Object> nextMap;
            String AJ_CODE;
            String AJ_NAME;
            String FIELD01;
            String FIELD04;
            String FIELD05;
            String FIELD06;

            Map<String, String> reqJsonMap = new HashMap<>();

            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======案卷信息重要字段数据签名——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }
                AJ_CODE = String.valueOf(nextMap.get("AJ_CODE"));
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE loan_main_ajxx SET sign_flag = 5 WHERE sign_flag = 0 AND AJ_CODE='" + AJ_CODE + "'")) {
                    log.info("该笔数据已被其他进程任务处理,AJ_CODE： " + AJ_CODE);
                    continue;
                }

                AJ_NAME = String.valueOf(nextMap.get("AJ_NAME"));
                FIELD01 = String.valueOf(nextMap.get("FIELD01"));
                FIELD04 = String.valueOf(nextMap.get("FIELD04"));
                FIELD05 = String.valueOf(nextMap.get("FIELD05"));
                FIELD06 = String.valueOf(nextMap.get("FIELD06"));
                reqJsonMap.put("AJ_NAME", AJ_NAME);
                reqJsonMap.put("FIELD01", FIELD01);
                reqJsonMap.put("FIELD04", FIELD04);
                reqJsonMap.put("FIELD05", FIELD05);
                reqJsonMap.put("FIELD06", FIELD06);

                log.info("案卷信息重要字段数据签名开始处理，档案编号：    " + AJ_CODE + ",档案题名：     " + AJ_NAME);

                String b64OriginData = BasicJsonUtil.getJsonFromMap(reqJsonMap);

                log.info("b64OriginData   =  " + b64OriginData);

                b64OriginData = stringToBase64(b64OriginData);

                log.info("b64OriginData   base64  =   " + b64OriginData);
                log.info("—————案卷信息重要字段数据签名——————");
                Map<String, String> headerMap = new HashMap<>();
                headerMap.put("content-type", "application/json;charset=utf-8");
//                headerMap.put("dataFormat", dataFormat);

                Map<String, String> reqMap = new HashMap<>();
                reqMap.put("b64OriginData", b64OriginData);
                reqMap.put("certAlias", certAlias);
                log.info("案卷信息重要字段数据签名请求参数 = " + reqMap);
                String resJson = HttpPostUtil.sendPost(signUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                log.info("案卷信息重要字段数据签名返回结果 = " + resJson);
                Map resMap = BasicJsonUtil.getMapFromJson(resJson);

                if ("0".equals(resMap.get("errorCode"))) {
                    log.info("案卷信息重要字段数据签名成功");
                    log.info("案卷信息重要字段数据签名结构化数据 = " + resMap);
                    log.info("—————案卷信息重要字段数据签名验证——————");
                    b64SignedData = String.valueOf(resMap.get("b64SignedData"));
                    reqMap.clear();
                    reqMap.put("b64OriginData", b64OriginData);
                    reqMap.put("certAlias", certAlias);
                    reqMap.put("serviceName", "default");
                    reqMap.put("b64SignedData", b64SignedData);

                    log.info("案卷信息重要字段数据验签请求参数 = " + reqMap);

                    resJson = HttpPostUtil.sendPost(verifySignUrl, BasicJsonUtil.getJsonFromMap(reqMap));

                    resMap = BasicJsonUtil.getMapFromJson(resJson);
                    if ("0".equals(resMap.get("errorCode"))) {
                        log.info("案卷信息重要字段数据验签成功");
                        log.info("案卷信息重要字段数据验签结构化数据 = " + resMap);
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE loan_main_ajxx SET sign_flag = '1',sign_data = '" + b64SignedData + "' WHERE AJ_CODE='" + AJ_CODE + "'");

                    } else {
                        log.error("验签请求失败，错误信息 = " + resMap.get("message"));
                        dbTran.ExecuteUpdateOnlyoneSQL("UPDATE loan_main_ajxx SET sign_flag = 3 WHERE sign_flag = 5 AND AJ_CODE='" + AJ_CODE + "'");

                    }
                } else {
                    log.error("签名请求失败，错误信息 = " + resMap.get("message"));
                    dbTran.ExecuteUpdateOnlyoneSQL("UPDATE loan_main_ajxx SET sign_flag = 2 WHERE sign_flag = 5 AND AJ_CODE='" + AJ_CODE + "'");
                }
            }
        }
    }


    public static String base64ToString(String base64Encoded) {
        // 获取Base64的Decoder实例
        Base64.Decoder decoder = Base64.getDecoder();

        // 对Base64编码的字符串进行解码
        byte[] decodedBytes = decoder.decode(base64Encoded);

        // 返回解码后的字符串
        return new String(decodedBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public static String stringToBase64(String input) {
        // 获取Base64的Encoder实例
        Base64.Encoder encoder = Base64.getEncoder();

        // 将字符串转换成字节数组
        byte[] inputBytes = input.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // 对字节数组进行Base64编码
        byte[] encodedBytes = encoder.encode(inputBytes);

        // 返回编码后的字符串
        return new String(encodedBytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public static Map<String, String> getMapFromString(String input) {
        Map<String, String> map = new HashMap<>();


        try {
            // 去除字符串中的花括号和空格
            String cleanedInput = input.replace("{", "").replace("}", "").replace(" ", "").replace("\n", "");

            // 按逗号分割字符串
            String[] keyValuePairs = cleanedInput.split(",");

            // 创建一个HashMap来存储键值对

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
            throw new RuntimeException("Error parsing string to map: " + input, e);
        }
        return map;
    }
}
