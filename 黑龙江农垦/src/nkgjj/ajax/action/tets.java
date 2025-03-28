package nkgjj.ajax.action;

import basic.BasicFileSHA1;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class tets {
    public static void main(String[] args) throws IOException {
//        SAXReader reader = new SAXReader();
//        Document document = null;
//        try {
//            document = reader.read("C:\\Users\\Administrator\\Desktop\\1.xml");
//        } catch (DocumentException localDocumentException) {
//            localDocumentException.printStackTrace();
//        }
//        String field01 = document.selectSingleNode("/flzlGD/field01").getText().trim();
//        String business_code = document.selectSingleNode("/flzlGD/business_code").getText().trim();
//        List formList = document.selectNodes("/flzlGD/jilu");
//        System.out.println(field01);
//        System.out.println(business_code);
//
//        Element formElement;
//        int formDataNum;
//        DbFieldSqlUtil dbFieldForm;
//        for (int j = 0;j < formList.size();j++) {
//            formElement = (Element) formList.get(j);
//            formDataNum = formElement.elements().size();
//
//            System.out.println(formDataNum);
//
//
//            String formColName = "";
//            String formColValue = "";
//
//            for (int k = 1; k <= formDataNum; k++) {
//                formColName = "jilu" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
//                formColValue = "jilu" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
//                System.out.println(formElement.elementTextTrim(formColValue));
//            }
//        }
//
//
//
//        Element root = DocumentHelper.createElement("flzlGD");
//        root.addElement("code").addText("1");
//        root.addElement("msg").addText("哈哈哈");
//        Document document1 = DocumentHelper.createDocument(root);
//
//        String requestData = document1.asXML();
//
//        String saveFilePath = "C:\\Users\\Administrator\\Desktop\\";
//        String dateNow = (new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss")).format(new Date());
//        java.io.FileWriter fw = new java.io.FileWriter(saveFilePath + dateNow +".xml");
//        fw.write(requestData);
//        fw.close();







        String a ="F:\\project\\nkgjj\\hardcdl\\batch\\000001\\00000100000587\\2022000249000008\\20220725161330697.jpg";
        a="F:\\project\\nkgjj\\hardcdl\\batch\\000001\\00000100000587\\2022000249000009\\123.jpg";
        String b = BasicFileSHA1.getSHA1(a);
        System.out.println(b);

    }


    public static String post(String url, Map<String, String> reqParam) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        try {
            // 创建httppost.
            HttpPost httppost = new HttpPost(url);
            //setConnectTimeout：设置连接超时时间，单位毫秒。
            // setConnectionRequestTimeout：设置从connect Manager获取Connection 超时时间，单位毫秒。
            // setSocketTimeout：请求获取数据的超时时间，单位毫秒。 如果访问一个接口，多少时间内无法返回数据，就直接放弃此次调用。
            RequestConfig defaultRequestConfig = RequestConfig.custom().setConnectTimeout(5000).setConnectionRequestTimeout(5000).setSocketTimeout(15000).build();
            httppost.setConfig(defaultRequestConfig);
            //装填参数
            List<NameValuePair> nvps = new ArrayList<NameValuePair>();
            if (reqParam != null) {
                for (Map.Entry<String, String> entry : reqParam.entrySet()) {
                    nvps.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
            }
            UrlEncodedFormEntity reqEntity = new UrlEncodedFormEntity(nvps, "utf-8");
            httppost.setEntity(reqEntity);
            // 执行post请求.
            CloseableHttpResponse response = httpclient.execute(httppost);
            try {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new RuntimeException("请求失败");
                } else {
                    // 响应实体
                    HttpEntity entity = response.getEntity();
                    if (entity != null) {
                        // 响应内容
                        return EntityUtils.toString(entity, Charset.forName("UTF-8"));
                    }
                }
            } finally {
                response.close();
            }
        } finally {
            // 关闭连接,释放资源
            try {
                httpclient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }


}


