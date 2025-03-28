import cn.org.bjca.anysign.components.bean.message.ExternalAnyWriteInfo;
import cn.org.bjca.anysign.components.bean.message.ExternalEncryptPackageInfo;
import cn.org.bjca.anysign.components.bean.message.MessageBodyReference;
import cn.org.bjca.anysign.terminal.model.CachetInfo;
import cn.org.bjca.anysign.terminal.model.SignRuleInfo;
import cn.org.bjca.common.model.DocumentExtType;
import cn.org.bjca.common.model.GeneratePDFInfo;
import cn.org.bjca.seal.esspdf.client.message.ChannelMessage;
import cn.org.bjca.seal.esspdf.client.tools.AnySignClientTool;
import cn.org.bjca.seal.esspdf.client.utils.ClientUtil;
import junit.framework.Assert;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EncrySignTest {

    private static AnySignClientTool anySignClientTool = null;
   static {
       String ip = "192.168.1.129";
       int port = 8002;
       try {
           anySignClientTool = new AnySignClientTool(ip, port);
       } catch (Exception e) {
           e.printStackTrace();
       }
   }

    public static void main(String[] args) throws Exception {
        List<ExternalAnyWriteInfo> externalAnyWriteInfoList = new ArrayList<ExternalAnyWriteInfo>();
        ExternalAnyWriteInfo externalAnyWriteInfo = new ExternalAnyWriteInfo();
        externalAnyWriteInfo.setChannel("20220105");
        //设置原文
        setPdfFile(externalAnyWriteInfo);
        //设置加密包
        setEncryptPackage(externalAnyWriteInfo);
        //设置签章
        setCacheInfo(externalAnyWriteInfo);
        //组装好的签名信息添加到签名任务数组
        externalAnyWriteInfoList.add(externalAnyWriteInfo);
        //发送请求
        ChannelMessage channelMessage = anySignClientTool.anyWritePDFSignFacade(externalAnyWriteInfoList);
        fetchSignResult(channelMessage,Thread.currentThread().getStackTrace()[1].getMethodName());
    }

    private static void fetchSignResult(ChannelMessage channelMessage, String methodName) throws Exception {

        System.out.println("签名状态码" + channelMessage.getStatusCode());
        System.out.println("签名状态信息：" + channelMessage.getStatusInfo());
        Assert.assertEquals("200", channelMessage.getStatusCode());
        //签名成功
        if ("200".equals(channelMessage.getStatusCode())) {
            // 获取messageBody
            List<MessageBodyReference> messageBodyReferenceList = channelMessage.getMessageBodyReferenceList();
            MessageBodyReference messageBodyReference = null;
            for (int i = 0; i < messageBodyReferenceList.size(); i++) {

                //创建保存签名文件的File 的实例对象
                File signedFile = new File("D://" + methodName+i+".pdf");
                messageBodyReference = messageBodyReferenceList.get(i);
                //保存签名文件
                ClientUtil.writeByteArrayToFile(signedFile, messageBodyReference.getFileBty());
                //调用验签方法
                ChannelMessage verifyChannelMessage = anySignClientTool.pdfVerify(messageBodyReference.getFileBty());
                System.out.println("验签状态码" + verifyChannelMessage.getStatusCode());
                System.out.println("验签状态信息：" + verifyChannelMessage.getStatusInfo());
                // 输出已签名文件地址
                System.out.println("save signed file path is:"+ signedFile.getAbsolutePath());
            }
        }
    }

    private static void setEncryptPackage(ExternalAnyWriteInfo externalAnyWriteInfo) throws IOException {
        ExternalEncryptPackageInfo externalEncryptPackageInfo = new ExternalEncryptPackageInfo();
        externalEncryptPackageInfo.setEncData(FileUtils.readFileToByteArray(new File("D:\\test\\20220422191947828WVRQ.txt")));
        //externalEncryptPackageInfo.setEncData(FileUtils.readFileToByteArray(new File(encDataPath+"手写签名加密包.txt")));
        List<ExternalEncryptPackageInfo> encryptPackageInfoList = new ArrayList<ExternalEncryptPackageInfo>();
        encryptPackageInfoList.add(externalEncryptPackageInfo);
        externalAnyWriteInfo.setEncryptPackageInfoList(encryptPackageInfoList);
    }

    private static void setPdfFile(ExternalAnyWriteInfo externalAnyWriteInfo) throws IOException {
        List<GeneratePDFInfo> generatePDFInfoList = new ArrayList<GeneratePDFInfo>();
        GeneratePDFInfo generatePDFInfo = new GeneratePDFInfo();
        generatePDFInfo.setDocContent(FileUtils.readFileToByteArray(new File("D:\\test\\202204221933427505HSR.pdf")));
        generatePDFInfo.setDocumentExtType(DocumentExtType.PDF);
        generatePDFInfoList.add(generatePDFInfo);
        externalAnyWriteInfo.setGeneratePDFInfoList(generatePDFInfoList);
    }

    private static void setCacheInfo(ExternalAnyWriteInfo externalAnyWriteInfo) throws IOException {
        CachetInfo cachetInfo = new CachetInfo();
        SignRuleInfo signRuleInfo = new SignRuleInfo();
        //ruleType ：0 关键字签章，1 坐标签章，2 签章规则签章
        signRuleInfo.setRuleType("2");
        signRuleInfo.setTid("C718BE30336EBDD");
        cachetInfo.setSignRule(signRuleInfo);
        cachetInfo.setIsTSS("false");
        externalAnyWriteInfo.getCachetInfoList().add(cachetInfo);
    }
}
