package netsmart.shanghai.util;

import org.apache.commons.collections.MapUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
/**
 * @author liszt
 * * @date 2024/7/1
 */
public class HttpUtil {
    private final static ContentType CONTENT_TYPE = ContentType.create("multipart/form-data", Charset.forName("UTF-8"));

    private HttpUtil() {

    }

    public static String postFormData(String url, String authorization, Map<String, Object> params, File file) throws IOException {
        // 创建HttpClient实例
        CloseableHttpClient httpClient = HttpClients.createDefault();
        RequestConfig requestConfig = RequestConfig.custom()
                // 默认连接超时
                .setConnectTimeout(6 * 10000)
                .setConnectionRequestTimeout(6 * 10000)
                // 请求超时
                .setSocketTimeout(6 * 10000)
                .build();
        String responseContent = null;
        try {
            // 创建HttpPost实例
            HttpPost httpPost = new HttpPost(url);
            httpPost.setConfig(requestConfig);

            // 使用MultipartEntityBuilder构建多部件实体
            MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
            multipartEntityBuilder.setCharset(StandardCharsets.UTF_8);
            //设置模式，防止传输附件到第三方系统文件名乱码
            multipartEntityBuilder.setMode(HttpMultipartMode.RFC6532);
            multipartEntityBuilder.setContentType(ContentType.MULTIPART_FORM_DATA);
            multipartEntityBuilder.addBinaryBody("file", file);
            if (MapUtils.isNotEmpty(params)) {
                Iterator<String> iterator = params.keySet().iterator();
                while (iterator.hasNext()) {
                    String key = iterator.next();
                    Object value = params.get(key);
                    StringBody stringBody = new StringBody(value.toString(), CONTENT_TYPE);
                    multipartEntityBuilder.addPart(key, stringBody);
                }
            }
            HttpEntity httpEntity = multipartEntityBuilder.build();
            httpPost.setHeader("Authorization", authorization);
            httpPost.setEntity(httpEntity);

            // 执行POST请求
            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                // 处理响应
                //System.out.println("Response Status: " + response.getStatusLine());
                int statusCode = response.getStatusLine().getStatusCode();
                if(statusCode == 200) {
                    HttpEntity responseEntity = response.getEntity();
                    if (responseEntity != null) {
                        responseContent = EntityUtils.toString(responseEntity);
                    }
                }else{
                    System.out.println("发送请求失败！状态码："+ statusCode);
                }

            } finally {
                response.close();
            }
        } finally {
            httpClient.close();
        }
        return responseContent;
    }
}
