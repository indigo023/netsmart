package getBankEtl.util;

import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class getBankDataUtil {
    private final Logger logger = Logger.getLogger(getBankDataUtil.class.getName());

    public Map getBankUrlData(DBExecuteTranMgr dbTran, Map tmpMap) {
        Map urlMap = dbTran.getSelectSQLFieldMap("SELECT BANK_URL,BANK_CODE FROM BASIC_BANK_URL_INFO WHERE BANK_CODE ='" + (String) tmpMap.get("BANK_CODE") + "'");

        logger.info("-----------urlMap:" + urlMap);
        if ((urlMap != null) && (urlMap.size() > 0)) {
            String data = "";


            if (BasicStringUtil.isNotNullString((String) urlMap.get("BANK_CODE"))) {
//                String passWord = (String) urlMap.get("PASSWORD");
                if (((String) urlMap.get("BANK_CODE")).startsWith("jianhang")) {
                    logger.info("--建行参数获取---");
                    data = getSendBankData(tmpMap, data);
                } else if (((String) urlMap.get("BANK_CODE")).startsWith("69")) {
                    logger.info("--邯郸--中国银行参数获取---");
                    Map dataMap = new HashMap();
                    dataMap.put("bank01", (String) tmpMap.get("BANK01"));
                    dataMap.put("bank03", (String) tmpMap.get("BANK03"));
                    dataMap.put("bank04", (String) tmpMap.get("BANK04"));
                    dataMap.put("bank05", (String) tmpMap.get("BANK05"));

                    Map newMap = new HashMap();
                    newMap.put("dataStr", dataMap);
                    data = JSONObject.fromObject(newMap).toString();
                    logger.info("接口调用，传参为：" + data);
                } else {
                    logger.info("通用接口传参！-----");
                    Map dataMap = new HashMap();
                    dataMap.put("bank01", (String) tmpMap.get("BANK01"));
                    dataMap.put("bank03", (String) tmpMap.get("BANK03"));
                    dataMap.put("bank04", (String) tmpMap.get("BANK04"));
                    dataMap.put("bank05", (String) tmpMap.get("BANK05"));
                    Map newMap = new HashMap();
                    newMap.put("dataStr", dataMap);
                    data = JSONObject.fromObject(newMap).toString();

                    logger.info("接口调用，传参为：" + data);
                }

                urlMap.put("DATA", data);
            } else {
                logger.error("从档案银行配置表中，获取到的BANK_CODE为空！" + urlMap);
            }

        }
        return urlMap;
    }


    private String getSendBankData(Map tmpMap, String data) {
        Map dataMap = new HashMap();
        dataMap.put("bank01", (String) tmpMap.get("BANK01"));
        dataMap.put("bank03", (String) tmpMap.get("BANK03"));
        dataMap.put("bank04", (String) tmpMap.get("BANK04"));
        dataMap.put("bank05", (String) tmpMap.get("BANK05"));

        Map newMap = new HashMap();
        newMap.put("dataStr", dataMap);
        data = JSONObject.fromObject(newMap).toString();

        logger.info("接口调用，加密前的传参为：" + data);


        /**
         * 聊城建行，暂时不加密。
         */
//		logger.info("加密密码为："+password);
//		String content = data;
//		// 加密
//		System.out.println("加密前：" + content);
//		byte[] encode = JianHangAesUtil.encrypt(content, password);
//		// 传输过程,不转成16进制的字符串，程序容易崩溃
//		String code = JianHangAesUtil.parseByte2HexStr(encode);
//		System.out.println("密文字符串：" + code);
//		return code;

        return data;

    }


    /*public String getBankDataAse(String resultData, Map urlDataMap) {
        String passWord = (String) urlDataMap.get("PASSWORD");
        if (("xxxxx905".equals(urlDataMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord))) {
            AESUtils aes = new AESUtils();
            resultData = aes.desCrypt(passWord, resultData);
        } else if (("xxxx901".equals(urlDataMap.get("BANK_CODE"))) && (BasicStringUtil.isNotNullString(passWord))) {
            bankAesCbcUtil aescbc = new bankAesCbcUtil();
            resultData = aescbc.desEncrypt(resultData, passWord);
        } else {
            resultData = resultData;
            logger.info("数据表中，passWord密码为空，无需加密");
        }


        return resultData;
    }*/

    public Map getMapFromStr(String resultData) {
        Map<String, Object> dataMap = JSONObject.fromObject(resultData);

        return dataMap;
    }
}
