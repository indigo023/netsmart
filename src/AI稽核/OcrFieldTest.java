package AI稽核;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import okhttp3.*;
import org.apache.commons.io.IOUtils;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class OcrFieldTest {
    private static final String ocrAddr = "http://59.172.93.178:11093/lab/ocr/predict/smart_structure";
    private static final String ROOT_PATH = "H:\\北京网智易通\\AI稽核\\OCR图片\\通用\\银行卡";
    private static final Map<String, List<String>> fieldMap = new HashMap<>();
    private static final String LOG_PATH = "H:\\北京网智易通\\AI稽核\\测试结果\\ocr_log.log";

    static {
        fieldMap.put("身份证", Arrays.asList("姓名", "性别", "民族", "公民身份号码", "出生年月"));
        fieldMap.put("银行卡", Arrays.asList("银行名称", "银行卡号"));
        fieldMap.put("营业执照", Arrays.asList("统一社会信用代码", "名称", "类型", "法定代表人", "住所", "成立日期", "办证日期"));
        fieldMap.put("契税发票", Arrays.asList("纳税人识别号", "填发日期", "纳税人名称", "原凭证号", "税种", "金额"));
        fieldMap.put("不动产登记证明", Arrays.asList("不动产证号", "证明权利或事项", "权利人", "义务人", "坐落", "不动产单元号", "预告登记种类", "抵押方式", "担保债权数额", "借款人"));
        fieldMap.put("不动产权证", Arrays.asList("产权号", "权利人", "共有情况", "坐落", "不动产单元号", "权利类型", "权利性质", "用途", "房屋建筑面积", "房屋总层数", "所在层数"));
        fieldMap.put("预售许可证", Arrays.asList("楼栋地址", "住宅面积", "住宅套数", "法人代表", "建筑总面积", "竣工日期", "交付使用日期", "预售许可证号", "开发商名称"));
        fieldMap.put("结婚证", Arrays.asList("姓名", "身份证号码"));
        fieldMap.put("社保卡", Arrays.asList("姓名", "发卡日期", "社会保障号码", "卡号", "银行卡号"));

    }

    public static void main(String[] args) throws Exception {
        System.out.println("开始处理文件...");
        if (Files.exists(Paths.get(LOG_PATH))) {
            Files.delete(Paths.get(LOG_PATH));
        }

// 替换原有的System.out.println
        try (FileWriter writer = new FileWriter(LOG_PATH, true)) {
            writer.write("开始处理文件...\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 创建一个线程池
        ExecutorService executor = Executors.newFixedThreadPool(1);

        processFiles(Paths.get(ROOT_PATH), executor);

        // 在完成所有文件处理后关闭线程池
        executor.shutdown();
        try {
            if (executor.awaitTermination(1, TimeUnit.HOURS)) {
                System.out.println("所有文件处理完成！");
                // 替换System.out.println
                try (FileWriter writer = new FileWriter(LOG_PATH, true)) {
                    writer.write("所有文件处理完成！\n");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("结束！");

    }

    private static void processFiles(Path rootPath, ExecutorService executor) throws Exception {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(rootPath)) {
            for (Path path : stream) {
                if (Files.isDirectory(path)) {
                    processFiles(path, executor); // 递归处理子目录
                } else {
                    executor.execute(() -> processSingleFile(path));
                }
            }
        }
    }


    private static void processSingleFile(Path filePath) {
        try {
            Map<String, Object> map = new HashMap<>();
            Map<String, Object> largeModeldMap = new HashMap<>();
            largeModeldMap.put("det", "general_text_det_v2.0");
            largeModeldMap.put("recog", "general_text_reg_nb_v1.0_faster");
            largeModeldMap.put("sdk", false);
            largeModeldMap.put("vis_flag", true);
            StringBuilder fieldLabel = new StringBuilder();
            String LOG_PATH;

            boolean found = false;
            for (String key : fieldMap.keySet()) {
                if (!found && filePath.toString().contains(key)) {
                    found = true;
                    LOG_PATH = "H:\\北京网智易通\\AI稽核\\测试结果\\" + key + ".log";
                    for (int i = 0; i < fieldMap.get(key).size(); i++) {
                        fieldLabel.append(fieldMap.get(key).get(i));
                        if (i != fieldMap.get(key).size() - 1) {
                            fieldLabel.append("|");
                        }
                    }
                    byte[] fileContent = Files.readAllBytes(filePath);
                    String base64Data = Base64.getEncoder().encodeToString(fileContent);

                    largeModeldMap.put("keys", fieldLabel.toString());
                    map.put("image", base64Data);
                    map.put("parameters", largeModeldMap);
                    map.put("scene", "smart_structure_v1");
                    map.put("ocrAddr", ocrAddr);
                    System.out.println(filePath);

                    String responseBody = OkHttpClient(map);

                    if (responseBody != null) {
                        ObjectMapper mapper = new ObjectMapper();
                        // 1. String转JSON对象
                        JsonNode jsonNode = mapper.readTree(responseBody);
                        ArrayNode keyResults = (ArrayNode) jsonNode.get("data").get("result");
                        StringJoiner resultJoiner = new StringJoiner("\n");  // 创建结果拼接器
                        for (JsonNode item : keyResults) {
                            JsonNode node = item.get("data");
                            for (JsonNode nodes : node) {
                                // 提取键值对
                                String k = nodes.get("element_name").asText();
                                String value = nodes.get("element_value").asText();  // 取texts数组第一个元素
                                resultJoiner.add(k + ": " + value);
                            }

                        }

                        System.out.println(resultJoiner);  // 最终单行输出
                        System.out.println();
                        // 替换原有的三个System.out.println
                        try (FileWriter writer = new FileWriter(LOG_PATH, true)) {
                            writer.write(filePath + "\n");
                            writer.write(resultJoiner + "\n\n");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String OkHttpClient(Map<String, Object> objectMap) {
        OkHttpClient client = new OkHttpClient();
        String objectStr;
        ObjectMapper mapper = new ObjectMapper();

        try {
            objectStr = mapper.writeValueAsString(objectMap);
        } catch (JsonProcessingException e) {
            System.out.println("反序列化失败!");
            return null;
        }
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, objectStr);
        Request request = new Request.Builder()
                .url(String.valueOf(objectMap.get("ocrAddr")))
                .post(body)
                .build();
        Response response = null;
        String wxStr = null;
        try {
            response = client.newCall(request).execute();
            if (response.body() != null) {
                wxStr = IOUtils.toString(response.body().bytes(), "UTF-8");
            }

            if (!(response.code() == 200)) {
                return null;
            }
        } catch (IOException e) {
            System.out.println("调取OCR接口出现异常ocrDiscern error:{}-{}" + "," + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (response != null) {
                response.close();
            }
        }
        return wxStr;
    }
}
