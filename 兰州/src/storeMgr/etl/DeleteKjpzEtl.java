package storeMgr.etl;

import basic.BasicNumberUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class DeleteKjpzEtl implements EtlCustomRunInterface {
    Logger logger = Logger.getLogger(DeleteKjpzEtl.class.getName());

    public int etlRun(EtlField etlField) {
        this.logger.info("删除会计凭证---begin---");
        String data = etlField.etlRunDesc;
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        String selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = '" + data + "'";
        this.logger.info("查询删除数据的sql：" + selSql);
        Map fieldMap = dbTran.ExecuteSelectAllSQL(selSql);
        this.logger.info("查到待删除数据量为：" + (fieldMap.size() - 1));
        docClient client = getDocClient();
        if (client != null) {
            System.out.println("文档服务连接成功！");
            Map<Object, Object> tmpMap = new HashMap<>();
            for (int i = 1; i < fieldMap.size(); i++) {
                tmpMap = (Map<Object, Object>) fieldMap.get(String.valueOf(i));
                String aj_code = (String) tmpMap.get("AJ_CODE");
                boolean flag = client.deleteMultDocument(aj_code);
                if (!flag)
                    this.logger.info("删除会计凭证失败------aj_code:" + aj_code);
            }
            client.disConnectServer();
        } else {
            System.out.println("文档服务连接失败！" + client.getMessage());
        }
        this.logger.info("删除会计凭证---end---");
        return 1;
    }

    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }
}
