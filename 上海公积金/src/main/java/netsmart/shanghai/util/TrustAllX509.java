package netsmart.shanghai.util;

import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;

/**
 * 此类用于解决生产环境https证书验证问题
 */
public class TrustAllX509 implements X509TrustManager {

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType) {
        // 不执行任何操作
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType) {
        // 不执行任何操作
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }
}
