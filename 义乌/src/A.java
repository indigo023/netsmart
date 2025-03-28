import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import systemconfig.systemConfigMgr;

import java.util.Map;

public class A implements EtlCustomRunInterface {


    @Override
    public int etlRun(EtlField etlField) {
        Map descMap = BasicStringUtil.getParseMapString(etlField.etlRunDesc);

        System.out.println("~~~~~~~~~~~~~~~~~~~传参为:" + descMap);
        String ajcode = (String) descMap.get("ajcode");
        docClient client = getDocClient();
        String filePath = "D:\\test";//文件路径，下载文件存储路径
        BasicFileUtil.makeDirectory(filePath);
        client.setLocalDirectory(filePath);//设置文件路径，程序运行系统可以直接访问，绝对路径

        boolean loadAllAjxxFile = client.loadAllAjxxFileFormat(ajcode);//下载案卷下所有文件
        System.out.println(loadAllAjxxFile);
        return 0;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

        return (client.connectServer(ip, port, "libo", "888888") != false) ? client : null;
    }
}
