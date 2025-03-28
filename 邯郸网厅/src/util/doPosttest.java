package util;

import basic.BasicFileUtil;
import net.sf.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class doPosttest {
    public static void main(String[] args) {
        String url = "http://192.0.2.71:8080/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=docAjxxJnxxCreateDischarge&vailduserlogin=false";
        Map<String, Object> data = new HashMap<>();
        data.put("encodeData", "hFYwMrIpdD0daQEzaS9s3gOn4jRslcnKuelytcMcbSsrCadwmWxhS_qKRe1qevN7QBozGMx-xD8My7g70mD6ghkuP7Y_RIFAnqDJKM-CvNIwqlGXHRcnY5ypLWKXp7laM57EieRXdHmGi6FgnHAm2HvgJy-KozxpYvtHX_-CDHhHTt4g6IF7uQXVNs-YIGGaOm7spyjd8yqvpW-KYmKRqwMkl9h6Lwv-Ea-8Yen3NDrVBSUUlBxTRdIyQgiosAhmY_CDCZ-XSL82u_jMP2iFGKGkr1h0O8v-k5-qJBNJenPj6cXhbAoZAmIEcQywKrb5eg-hNNawOOPdhTGVy3uE5l6n1OyT6judm_-CP5eiccytol_EXHxoo-_Q4Bsn7FNjLm-ZzgoCUdat24bUsQziF1gO0US0_1W3YLdPMpZdTudbcVsJIGLs3hfUrb8Yxt0tZ5pZPCs7Gl8rpLwliD5ZruzPuKX2w3SB74nx2RWCXSeW9q7Ga2cSSmpcy7phqpOKKIh1DmEXttanNze21RkshdcoYt6kpneNv3OUsOiKpWneLHk9ySR-Iwjjug7JArcy_1hv4va3_xha1tnIIH4GsgjmF4zweDCpcnSo1jyyid32u4dxphBuvA8tiHWQrXb0EP98Ymk7P1xucbcNKUFTRcxmWG6OEc1ZvFaZ5vpV9upC-GolKvt3jVOTsX3UVw27UfZdS0ejQHxVCe8tfTybIvpAYNKNk8BA5LRrGLOnwnqUbjztOyGkLHNrWPknNZqF");
        String result = HttpRequest.sendPost(url, JSONObject.fromObject(data).toString());
        System.out.println(result);
        JSONObject jSONObject = JSONObject.fromObject(result);
        String file = (String)jSONObject.get("data");
        System.out.println(file);
        String filePath = BasicFileUtil.getMakeFilePath("C:\\Users\\ysbyx\\Desktop\\", "pdf", "123.pdf");
        if (result != null)
            try {
                FileToBase64.decoderBase64File(file, filePath);
            } catch (Exception e) {
                e.printStackTrace();
            }
    }
}
