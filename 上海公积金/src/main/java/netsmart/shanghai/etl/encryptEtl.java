package netsmart.shanghai.etl;

import basic.BasicStringUtil;
import com.sansec.demo.Symmertry.Decrypt;
import com.sansec.demo.Symmertry.Encrypt;
import com.sansec.demo.Symmertry.GenerateInternalKey;
import com.sansec.jce.provider.SwxaProvider;
import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.security.Key;
import java.security.Security;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据加密
 */
public class encryptEtl implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(encryptEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        BasicLoadDbDynamicFileUtil util = new BasicLoadDbDynamicFileUtil(dbTran, encryptEtl.class.getName());

        log.info("=======加密数据ETL——————启动!=======");
        if (Security.getProvider("SwxaJCE") == null) {
            System.out.println("添加");
            Security.addProvider(new SwxaProvider());
        }

        String ajCode = "";
        String etlDesc = etlField.getEtlRunDesc();
        if (BasicStringUtil.isNotNullString(etlDesc)) {
            log.info("业务对接测试etl运行备注信息===" + etlDesc);
            Map<String, String> paramMap = HttpPostUtil.getMapFromString(etlDesc);
            if (!ObjectUtils.isEmpty(paramMap)) {
                ajCode = paramMap.get("ajCode");
            } else {
                log.error("业务归档etl运行备注信息转换Map失败===" + etlDesc);
            }

            log.info("备注获取结构化数据  = " + paramMap);
        }
        //声明加解密所用的算法，在此选用SM4为例子
        String alg = "SM4";
        String code = "";
        String message = "";
        //生成外部密钥
        int keylength = 128;//密钥长度


       /* key = GenerateExternalKey.genExtKey(alg, keylength);

        if (ObjectUtil.isNotEmpty(key)) {
            DBTableField guidangTable = new DBTableField(tranMgr, "YEWU_JIAMI");
            guidangTable.setShowMessageFlag(true);
            Map<String, Object> jiamiMap = new HashMap<>();
            jiamiMap.put("ALGORITHM", alg);
            jiamiMap.put("KEY_LENGTH", String.valueOf(keylength));
            jiamiMap.put("KEY", String.valueOf(key));
            jiamiMap.put("MESSAGE", BasicDateUtil.getCurrentDateString() + "通过加密机获取密钥成功");
            jiamiMap.put("UPDATE_TIME", "sysdate");
            jiamiMap.put("GET_SOURCE", "加密机");
            String id = tranMgr.getFirstSQLFieldValue("select id from YEWU_JIAMI where ALGORITHM='" + alg + "' and KEY_LENGTH='" + keylength + "' and GET_SOURCE='加密机'");
            if (BasicStringUtil.isNotNullString(id)) {
                jiamiMap.put("ID", id);
                if (guidangTable.update(jiamiMap)) {
                    code = "1";
                    message = "更新成功";
                    log.info(message);
                } else {
                    message = "更新表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            } else {
                id = databaseIDMgr.getFieldNextValue(tranMgr, "YEWU_JIAMI", "ID", "always", "");
                jiamiMap.put("ID", id);
                if (guidangTable.insert(jiamiMap)) {
                    code = "1";
                    message = "插入成功";
                    log.info(message);
                } else {
                    message = "插入表失败,sql:" + guidangTable.getRunSql();
                    log.error(message);
                }
            }

        }
*/
        //构造内部密钥key对象
        int keyIndex = 201;//密钥索引号码
        Key key = GenerateInternalKey.genKey(alg, keyIndex);


        //SM4对称算法加解密模式在此选用ECB模式不填充 ，具体选择以实际应用中为准
        String mode = "ECB";

        //选择填充模式，在此选择填充
        String padding = "PKCS5PADDING";
        //String padding="NOPADDING";

        if (null == key) {
            log.error("加密密钥生成失败");
            return 0;
        }
        log.info("密钥为:" + key);
        log.info("加密开始");

        String sql;
        if (BasicStringUtil.isNotNullString(ajCode)) {
            sql = "SELECT AJ_CODE,FIELD07,FIELD08,FIELD10 FROM LOAN_MAIN_AJXX WHERE ENCRYPT_FLAG = 0 AND AJ_CODE='" + ajCode + "'";
        } else {
            sql = "SELECT AJ_CODE,FIELD07,FIELD08,FIELD10 FROM LOAN_MAIN_AJXX WHERE ENCRYPT_FLAG = 0 ORDER BY AJ_CODE";
        }
        log.info("sql: " + sql);
        if (util.loadDbData(sql, 100)) {
            Map<String, String> nextMap;
            Map<String, String> jmMap = new HashMap<>();

            while (util.hasNext()) {
                if (etlField.IsStopRunFlag()) {
                    log.info("=======加密数据etl——————手动停止!=======");
                    break;
                }

                nextMap = util.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    continue;
                }

                String AJ_CODE = nextMap.get("AJ_CODE");
                if (!dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET ENCRYPT_FLAG = 5 WHERE ENCRYPT_FLAG = 0 AND AJ_CODE='" + AJ_CODE + "'")) {
                    log.info("该笔数据已被其他进程任务处理,AJ_CODE： " + AJ_CODE);
                    continue;
                }
                String FIELD07 = nextMap.get("FIELD07");
                String FIELD08 = nextMap.get("FIELD08");
                String FIELD10 = nextMap.get("FIELD10");

                AJ_CODE = nextMap.get("AJ_CODE");

                jmMap.put("FIELD07", FIELD07);
                jmMap.put("FIELD08", FIELD08);
                jmMap.put("FIELD10", FIELD10);
                boolean isSuccess = false;
                for (String jmKey : jmMap.keySet()) {
                    if (BasicStringUtil.isNotNullString(jmMap.get(jmKey))) {
                        try {
                            String jmValue = jmMap.get(jmKey);
                            byte[] plain = jmValue.getBytes();
                            System.out.println("明文为:" + jmValue);
                            //加密方法
                            byte[] encdataa = Encrypt.encrypt(alg, mode, padding, key, plain);
                            //加密后转base64存储
                            String jmValue_enc = com.sun.org.apache.xml.internal.security.utils.Base64.encode(encdataa);
                            System.out.println("加密后base64 = " + jmValue_enc);
                            jmMap.put(jmKey, jmValue_enc);
                            encdataa = com.sun.org.apache.xml.internal.security.utils.Base64.decode(jmValue_enc);
                            //解密验证
                            jmValue = new String(Decrypt.decrypt(alg, mode, padding, key, encdataa));
                            System.out.println("解密得到的明文为：" + jmValue);
                            isSuccess = true;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                if (isSuccess) {
                    log.info("加密成功,AJ_CODE： " + AJ_CODE);
                    if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FIELD07='" + jmMap.get("FIELD07") + "',FIELD08='" + jmMap.get("FIELD08") + "',FIELD10='" + jmMap.get("FIELD10") + "',ENCRYPT_FLAG = 1 WHERE ENCRYPT_FLAG = 5 AND AJ_CODE='" + AJ_CODE + "'")) {
                        log.info("更新成功,AJ_CODE： " + AJ_CODE);
                    }
                }

            }
        }


        return 1;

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
