package storeMgr.etl;

import basic.BasicDateUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import database.DBTableField;
import docftp.javaclient.docClient;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CopyArchiveEtl implements EtlCustomRunInterface {
    private static final Logger log = Logger.getLogger(CopyArchiveEtl.class.getName());

//    public static void main(String[] args) {
//        PropertyConfigurator.configure("log4j.properties");
//        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521/orcl");
//        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");
//        DBconnectionMgr.setUserName("huangnanzhou");
//        DBconnectionMgr.setPassword("huangnanzhou");
//        DBconnectionMgr.setDbType("oracle");
//        DBconnectionMgr.setMaxIdelNumber(10);
//        DBconnectionMgr.setConnectionNumber(10);
//        DBconnectionMgr.initConnection();
//        CopyArchiveEtl etl = new CopyArchiveEtl();
//        etl.etlRun(null);
//    }


    @Override
    public int etlRun(EtlField etlField) {
        log.info("复制档案开始>>>>>");
//        String etlDesc = etlField.getEtlRunDesc();
        // 获取数据库连接
        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr(CopyArchiveEtl.class.getName());
        ArrayList<String> list = new ArrayList<>();
        list.add("620423199303081032");
        list.add("620123199308263218");
        list.add("622727199306290810");
        docClient client = getDocClient();
        if (client != null) {
            DBTableField ajxxTbale = new DBTableField(dbTranMgr, "LOAN_MAIN_AJXX");
            DBTableField jnxxTbale = new DBTableField(dbTranMgr, "LOAN_MAIN_JNXX");
            ajxxTbale.setShowMessageFlag(true);
            jnxxTbale.setShowMessageFlag(true);
            for (String sfz : list) {
                Map map = dbTranMgr.getSelectSQLFieldMap("select * from loan_main_ajxx where field04='" + sfz + "' and field03='二手房'");

                if (!map.isEmpty()) {
                    String ajCode = map.get("AJ_CODE").toString();
                    List<Map> jnxxList = dbTranMgr.ExecuteSelectAllSQL2List("select * from loan_main_jnxx where aj_code='" + map.get("AJ_CODE") + "'");
                    for (int i = 1; i <= 70; i++) {
                        log.info("任务 " + i + " 处理");
                        String ajCodeNew = "CV" + BasicDateUtil.getCurrentDateString() + BasicStringUtil.getRandomString(4) + i;
                        map.put("AJ_CODE", ajCodeNew);
                        map.remove("FIELD01");
                        map.remove("FIELD04");
                        // 执行业务逻辑
                        if (dbTranMgr.isExistsData("select 1 from loan_main_ajxx where aj_code='" + ajCodeNew + "'")) {
                            client.deleteMultDocument(ajCodeNew);
                        }
                        if (ajxxTbale.insert(map)) {
                            log.info("复制档案成功");
                            for (Map jnxxMap : jnxxList) {
                                jnxxMap.put("AJ_CODE", ajCodeNew);
                                if (jnxxTbale.insert(jnxxMap)) {
                                    log.info("复制目录成功");
                                } else {
                                    log.error("复制目录失败：" + jnxxTbale.getMessage());
                                    break;
                                }
                            }
                            if (client.copyMultDocument(ajCode, ajCodeNew)) {
                                log.info("复制文件成功");
                            }
                        } else {
                            log.error("复制档案失败：" + ajxxTbale.getMessage());
                        }
                    }
                } else {
                    log.error("ajCode为空：sfz:" + sfz);
                }

            }
            client.disConnectServer();
        } else {
            log.error("档案目录打开失败!" + client.getMessage());
        }

        log.info("<<<<<复制档案结束");


        return 1;
    }


    public docClient getDocClient() {
        docClient client = new docClient();
        String ip = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        int port = BasicNumberUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));
        log.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }
}






