package tangshan.etl;

import com.sun.istack.ByteArrayDataSource;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.codehaus.xfire.client.Client;
import sun.misc.BASE64Encoder;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import java.io.*;
import java.net.URL;

public class xfireWebServiceEtl implements EtlCustomRunInterface {
    public int etlRun(EtlField etlField) {
        try {
            String ipUrl = "192.168.62.23:8090";
            Client client = new Client(new URL("http://" + ipUrl + "/services/batchGuiDangService?wsdl"));
            client.setProperty("mtom-enabled", "true");
            client.setProperty("urn:xfire:transport:http:chunking-enabled", "true");
            String bussinescode = "000329";
            String field01 = "b878291b8eb84d9e998ca19fca87faef";
            String zipPath = "/data/app/dzda/apache-tomcat-8.5.95/hardcdl/DocErrlog/guidangTempBatchZip/20241015/2-Batch-1728982500575.zip";
            DataHandler baseStr = getDataHandler(zipPath);
            Object[] result = client.invoke("guiDangBatchFile", new Object[] { "1", baseStr });
            System.out.println(result[0]);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static DataHandler getDataHandler(String sourceFile) {
        byte[] compressedData = new byte[0];
        try {
            compressedData = readFile(sourceFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
        ByteArrayDataSource byteArrayDataSource = new ByteArrayDataSource(compressedData, "application/zip");
        DataHandler dataHandler = new DataHandler((DataSource)byteArrayDataSource);
        return dataHandler;
    }

    private static byte[] readFile(String filePath) throws IOException {
        File file = new File(filePath);
        byte[] buffer = new byte[(int)file.length()];
        FileInputStream fis = new FileInputStream(file);
        BufferedInputStream bis = new BufferedInputStream(fis);
        try {
            bis.read(buffer, 0, buffer.length);
        } finally {
            bis.close();
            fis.close();
        }
        return buffer;
    }

    public static String getFileStr(String filePath) {
        InputStream in = null;
        byte[] data = null;
        try {
            in = new FileInputStream(filePath);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                in.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        BASE64Encoder encoder = new BASE64Encoder();
        return encoder.encode(data);
    }

    public static void main(String[] args) {
        DataHandler baseStr = getDataHandler("D:\\muti.zip");
    }
}
