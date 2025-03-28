package netsmart;

import org.apache.commons.io.FileUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/netsmart/OcrTest")
public class OcrTest {
    @RequestMapping(value = "/general", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public static String general(HttpServletRequest request) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        String url = "http://10.10.0.76:8506/lab/ocr/predict/general";

        System.out.println("开始ocr识别测试");
        String filePath = request.getParameter("filePath");
        System.out.println("filePath:" + filePath);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> param = new HashMap<>();
        param.put("image", Base64.getEncoder().encodeToString(FileUtils.readFileToByteArray(new File(filePath))));
        param.put("scene", "chinese_print");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("vis_flag", false);
        parameters.put("rotateupright", false);
        parameters.put("sdk", true);
        param.put("parameters", parameters);

        HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(param, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        System.out.println("识别结果");
        System.out.println(response.getBody());
        return response.getBody().toString();

    }


}