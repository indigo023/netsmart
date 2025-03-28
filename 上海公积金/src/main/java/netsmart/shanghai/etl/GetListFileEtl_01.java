package netsmart.shanghai.etl;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.DBExecuteTranMgr;
import database.DBTableField;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import io.minio.DownloadObjectArgs;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import netsmart.shanghai.dto.yewu.YewuListFileDTO;
import netsmart.shanghai.dto.yewu.YewuListFileDataDTO;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;
import systemconfig.systemConfigMgr;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.TreeMap;

/**
 * 获取业务清单文件
 */
public class GetListFileEtl_01 implements EtlCustomRunInterface {
    public static final Logger log = Logger.getLogger(GetListFileEtl_01.class.getName());
    String url = systemConfigMgr.getConfigString("ywxt.minio.url");
    String bucketName = systemConfigMgr.getConfigString("ywxt.minio.bucketName");
    String accessKey = systemConfigMgr.getConfigString("ywxt.minio.accessKey");
    String secretKey = systemConfigMgr.getConfigString("ywxt.minio.secretKey");

    @Override
    public int etlRun(EtlField etlField) {
        String code = "0";
        String message = "";
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(GetListFileEtl_01.class.getName());

        String objectName = etlField.getEtlRunDesc();
        log.info("开始通过minio下载业务清单数据文件。。。");
        if (BasicStringUtil.isNullString(url, bucketName, accessKey, secretKey)) {

            log.error("minio配置信息为空，请检查配置信息");
            System.out.println("url = " + url);
            System.out.println("bucketName = " + bucketName);
            System.out.println("accessKey = " + accessKey);
            System.out.println("secretKey = " + secretKey);
            return 0;
        } else {
            if (BasicStringUtil.isNullString(objectName)) {
                objectName = BasicDateUtil.getCurrentDateString() + "SXDA";
                log.error("etl备注文件名为空，自动获取当日文件: " + objectName);
//                return 0;
            }

            try {
                // 创建 MinioClient 实例
                // 使用静态方法创建MinioClient实例
                MinioClient minioClient = MinioClient.builder()
                        .endpoint(url)
                        .credentials(accessKey, secretKey)
                        .region("cn-north-1") // 添加这一行
                        .build();
                // 列出桶中的所有对象
                /*Iterable<Result<Item>> myObjects = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).build());

                for (Result<Item> result : myObjects) {
                    Item item = result.get();
                    System.out.println("存在文件：   " + item.objectName());
                }*/

                String filePath = BasicFileUtil.getMakeStandardFilePath(HttpPostUtil.getRootTempPath(), objectName);
                // 指定下载到本地的路径
                File file = new File(filePath);
                log.info("开始下载文件：" + objectName);
                try {
                    // 尝试获取对象的元数据
                    minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
                    System.out.println("文件存在.");
                    // 下载文件
                    DownloadObjectArgs downloadObjectArgs = DownloadObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .filename(file.getAbsolutePath())
                            .build();

                    minioClient.downloadObject(downloadObjectArgs);
                    System.out.println("File downloaded successfully.");

                    // 指定文件路径
                    Path jsonPath = Paths.get(filePath);

                    try {
                        // 读取文件的所有文本
                        String content = new String(Files.readAllBytes(jsonPath), StandardCharsets.UTF_8);

                        // 输出文件内容
                        ObjectMapper listDataMapper = new ObjectMapper();
                        YewuListFileDTO list = listDataMapper.readValue(content, new TypeReference<YewuListFileDTO>() {
                        });
                        if (!ObjectUtils.isEmpty(list)) {
                            for (YewuListFileDataDTO data : list.getData()) {
                                String id;
                                DBTableField guidangTable = new DBTableField(dbTran, "YEWU_LIST");
                                guidangTable.setShowMessageFlag(true);
                                Map<String, String> guidangMap = new TreeMap<>();
                                guidangMap.put("YWLSH", data.getYwlsh());
                                guidangMap.put("YWLXDM", data.getYwlxdm());
                                guidangMap.put("YWDL", data.getTag());
                                guidangMap.put("YWRQ", BasicDateUtil.getCurrentDateString());
//                                guidangMap.put("FLAG", "0");
                                id = dbTran.getFirstSQLFieldValue("SELECT ID FROM YEWU_LIST WHERE YWLSH='" + data.getYwlsh() + "' AND YWLXDM ='" + data.getYwlxdm() + "'");
                                if (BasicStringUtil.isNotNullString(id)) {
                                    guidangMap.put("ID", id);
                                    if (guidangTable.update(guidangMap)) {
                                        code = "1";
                                        message = "更新成功";
                                        log.info(message);
                                    } else {
                                        message = "更新表失败,sql:" + guidangTable.getRunSql();
                                        log.error(message);
                                    }
                                } else {
                                    id = dbTran.getSequence("S_YEWU_LIST");
                                    guidangMap.put("ID", id);

                                    if (guidangTable.insert(guidangMap)) {
                                        code = "1";
                                        message = "插入成功";
                                        log.info(message);
                                    } else {
                                        message = "插入表失败,sql:" + guidangTable.getRunSql();
                                        log.error(message);
                                    }
                                }
                            }
                        } else {
                            log.error("业务文件清单数据为空，文件名：  " + filePath);
                        }
                    } catch (IOException e) {
                        log.error("读取文件异常：" + e.getMessage());
                        // 处理读取文件时可能出现的异常
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    log.error("文件不存在.");
                    e.printStackTrace();
                }


            } catch (Exception e) {
                log.error("下载文件异常：" + e.getMessage());
                e.printStackTrace();
            }
        }


        return 1;
    }
}
