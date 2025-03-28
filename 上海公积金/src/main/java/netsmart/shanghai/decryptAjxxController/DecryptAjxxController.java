package netsmart.shanghai.decryptAjxxController;

import basic.BasicStringUtil;
import com.sansec.demo.Symmertry.Decrypt;
import com.sansec.demo.Symmertry.GenerateInternalKey;
import com.sansec.jce.provider.SwxaProvider;
import database.DBExecuteTranMgr;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.security.Key;
import java.security.Security;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述：字段解密
 */
@Controller
@CrossOrigin(
        origins = {"*"},
        maxAge = 3600L
)
@RequestMapping({"/netsmart/DecryptAjxxController"})
public class DecryptAjxxController {

    private static final Logger log = Logger.getLogger(DecryptAjxxController.class.getName());
    private static final String alg = "SM4";
    private static final int keyIndex = 201;//密钥索引号码
    private static final String mode = "ECB";  //SM4对称算法加解密模式在此选用ECB模式不填充 ，具体选择以实际应用中为准
    private static final String padding = "PKCS5PADDING"; //选择填充模式，在此选择填充


    /**
     * 回调地址，通过此接口获取授权码
     *
     * @return
     */
    @RequestMapping(value = {"/DecryptAjxx"}, produces = {"application/json;charset=UTF-8"})
    @ResponseBody
    public String DecryptAjxx(HttpServletRequest request, HttpServletResponse response) {
        log.info("解密开始");

        Map<String, String> jmMap = new HashMap<>();

        String code = "";
        String message = "";
        //生成外部密钥
        //构造内部密钥key对象
        Key key = null;
        try {
            if (Security.getProvider("SwxaJCE") == null) {
                System.out.println("添加");
                Security.addProvider(new SwxaProvider());
            }
            key = GenerateInternalKey.genKey(alg, keyIndex);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (key == null) {
            message = "解密密钥生成失败";
            log.error(message);
            return message;
        }
        log.info("密钥为:" + key);
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String errmsg = "";
        String AJ_CODE = request.getParameter("AJ_CODE");
        if (BasicStringUtil.isNotNullString(AJ_CODE)) {
            log.info("接收AJ_CODE = " + AJ_CODE);

            Map<String, String> miWenMap = new HashMap<>();
            miWenMap = dbTran.getSelectSQLFieldMap("SELECT FIELD07,FIELD08,FIELD10 FROM LOAN_MAIN_AJXX WHERE ENCRYPT_FLAG = 1 AND AJ_CODE='" + AJ_CODE + "'");

            String FIELD07 = miWenMap.get("FIELD07");
            String FIELD08 = miWenMap.get("FIELD08");
            String FIELD10 = miWenMap.get("FIELD10");
            jmMap.put("单位名称", FIELD07);
            jmMap.put("发生额", FIELD08);
            jmMap.put("联系电话", FIELD10);
            boolean isSuccess = false;
            for (String jmKey : jmMap.keySet()) {
                String jmValue = jmMap.get(jmKey);
                if (BasicStringUtil.isNotNullString(jmValue)) {
                    try {
                        System.out.println("密文为:" + jmValue);
                        //解密方法
                        byte[] encdataa = com.sun.org.apache.xml.internal.security.utils.Base64.decode(jmValue);
                        //解密验证
                        jmValue = new String(Decrypt.decrypt(alg, mode, padding, key, encdataa));
                        System.out.println("解密得到的明文为：" + jmValue);
                        jmMap.put(jmKey, jmValue);
                        isSuccess = true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            if (isSuccess) {
                log.info("解密成功,AJ_CODE： " + AJ_CODE);
            } else {
                message = "解密失败";
                log.error(message);

            }
        } else {
            errmsg = "传递AJ_CODE为空，请检查";
            log.error(errmsg);
        }


        if (!jmMap.isEmpty()) {
            return jmMap.toString();
        } else {
            return message;
        }
    }


    /**
     * post获取传参
     */
    public String getStringParameters(HttpServletRequest request) {
        String jo = null;
        try {
            StringBuilder requestBody = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                requestBody.append(line);
            }
            reader.close();

            // 现在可以使用requestBodyString变量来处理请求体内容
            jo = requestBody.toString();
        } catch (Exception var6) {
            var6.printStackTrace();
        }
        return jo;
    }


}
