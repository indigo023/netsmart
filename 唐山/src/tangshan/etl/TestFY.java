package tangshan.etl;

import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.codehaus.xfire.client.Client;

import javax.activation.DataHandler;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;

public class TestFY implements EtlCustomRunInterface {
    public static void saveDataHandlerToFile(DataHandler dataHandler, String outputFilePath) throws Exception {
        // 将DataHandler内容保存到文件中
        try (InputStream inputStream = dataHandler.getInputStream();
             FileOutputStream outputStream = new FileOutputStream(outputFilePath)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            System.out.println("File saved to: " + outputFilePath);
        }
    }
    public int etlRun(EtlField etlField) {




        try {
            String ipUrl = "192.168.62.23:8090";
            Client client = new Client(new URL("http://" + ipUrl + "/services/reuseDzdaService?wsdl"));
            client.setProperty("mtom-enabled", "true");
            client.setProperty("urn:xfire:transport:http:chunking-enabled", "true");
            String field01 = "d1cd95f0a49746e79f17d54096c907f9";
            String ywlxbm = "000347";
            Object[] response = client.invoke("offerReuseDzda", new Object[] { field01, ywlxbm });
            if (response != null && response.length > 0) {
                System.out.println("response = " + response.length);
                DataHandler dataHandler = (DataHandler) response[0];
                saveDataHandlerToFile(dataHandler,"/data/app/dzda/apache-tomcat-8.5.95/123.zip");

//                System.out.println("获取到文件名:" + (dataHandler != null ? dataHandler.getName() : "null"));
            } else {
                System.out.println("响应为空");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
