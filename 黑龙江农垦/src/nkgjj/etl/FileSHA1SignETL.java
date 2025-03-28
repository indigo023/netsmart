package nkgjj.etl;

import basic.BasicStringUtil;
import cn.com.infosec.netsign.agent.NetSignAgent;
import cn.com.infosec.netsign.agent.NetSignResult;
import cn.com.infosec.netsign.agent.exception.NetSignAgentException;
import cn.com.infosec.netsign.agent.exception.ServerProcessException;
import database.BasicLoadDbFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class FileSHA1SignETL implements EtlCustomRunInterface {

    /*public static boolean init() {
        DBconnectionMgr.setUserName("nkgjj");//用户名
        DBconnectionMgr.setPassword("nkgjj");//密码
        DBconnectionMgr.setJDBCName("jdbc:oracle:thin:@127.0.0.1:1521:orcl");//jdbc
        DBconnectionMgr.setClassName("oracle.jdbc.driver.OracleDriver");//驱动
        DBconnectionMgr.setDbType("ORACLE");//数据库类型
        DBconnectionMgr.setConnectionNumber(10);//连接数
        DBconnectionMgr.setMaxIdelNumber(10);//最大空闲连接
        return DBconnectionMgr.initConnection();
    }

    public static void main(String[] args) {
        init();

        DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr();
        String ajCode = "2022000249000009";

        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbExecuteTranMgr, FileSHA1SignETL.class.getName());

        BasicLoadDbFileUtil dbFileUtil1 = new BasicLoadDbFileUtil(dbExecuteTranMgr, FileSHA1SignETL.class.getName());

        if (dbFileUtil1.loadDbData("select file_sha1 from loan_main_file where aj_code='" + ajCode + "'", 1000)) {
            while (dbFileUtil1.hasNext()) {
                Map map = dbFileUtil1.next();
                System.out.println(map);

            }
        }


    }*/

    private final Logger logger = Logger.getLogger(FileSHA1SignETL.class);

    @Override
    public int etlRun(EtlField etlField) {


        logger.info("进入file表SHA1值签名任务");
        //获取备注，格式:ajCode=xxxxxxxxxx,date=xxxxxxxxx
        String desc = etlField.getEtlRunDesc();
        Map descMap = BasicStringUtil.getParseMapString(desc);
        String date = (String) descMap.get("date");
        String ajCode = (String) descMap.get("ajCode");
        String bankCodeDesc = (String) descMap.get("bank_code");
        String dzdaTestFlag = (String) descMap.get("test_flag");

        try {
            DBExecuteTranMgr dbExecuteTranMgr = new DBExecuteTranMgr();

            BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbExecuteTranMgr, FileSHA1SignETL.class.getName());

            NetSignAgent.initialize();
            Map map = new HashMap();
            String sha1;
            String sha1SignSql;
            if (dbFileUtil.loadDbData("select file_sha1 from loan_main_file where file_sha1 is not null and (file_sha1_sign_flag =0 or file_sha1_sign_flag is null) order by create_time", 1000)) {
                while (dbFileUtil.hasNext()) {
                    map = dbFileUtil.next();
                    if (map.size() > 0) {
                        sha1 = map.get("FILE_SHA1").toString();
                        if (BasicStringUtil.isNotNullString(sha1)) {
                            //签名原文
                            byte[] laintext = sha1.getBytes();
                            //签名证书DN，null表示用服务器默认证书进行签名
                            String subject = null;
                            //摘要算法，null表示用服务器默认的摘要算法
                            String digestAlg = null;
                            //是否做TSA签名
                            boolean useTSA = false;
                            //签名
                            NetSignResult result = NetSignAgent.detachedSignature(laintext, subject, digestAlg, useTSA);
                            //获取byte形式的签名结果
                            byte[] signedText = result.getByteArrayResult(NetSignResult.SIGN_TEXT);
                            //获取base64编码后的签名结果
                            String signedTextB64 = result.getStringResult(NetSignResult.SIGN_TEXT);

                            System.out.println("signedText---:" + signedText);

                            System.out.println("signedTextB64:" + signedTextB64);
                            if (BasicStringUtil.isNotNullString(signedTextB64)) {
                                sha1SignSql = "update loan_main_file set file_sha1_sign = '" + signedTextB64 + "',file_sha1_sign_flag=1 where file_sha1 = '" + sha1 + "'";
                                if (!dbExecuteTranMgr.ExecuteUpdateOnlyoneSQL(sha1SignSql)) {
                                    logger.error("更新失败,sql:" + sha1SignSql);
                                    break;
                                }
                                /*System.out.println("开始验签");
                                // 签名原文
                                byte[] laintext1 = sha1.getBytes();
                                // base64编码的签名
                                String signedText1 = signedTextB64;
                                // base64编码的TSA
                                String tsaText = null;
                                // 是否需要返回签名证书
                                boolean needCert = false;
                                // 验签名
                                NetSignResult result1 = NetSignAgent.detachedVerify(laintext1, signedText1, tsaText, needCert);
                                // 签名证书主题
                                System.out.println(result1.getStringResult(NetSignResult.SIGN_SUBJECT));
                                // 签名证书颁发者主题为
                                System.out.println(result1.getStringResult(NetSignResult.SIGN_ISSUER_SUBJECT));
                                // 签名证书序列号为
                                System.out.println(result1.getStringResult(NetSignResult.SIGN_SER_NUMBER));
                                // 签名证书起始时间为
                                System.out.println(result1.getStringResult(NetSignResult.SIGN_START_TIME));
                                // 签名证书终止时间为
                                System.out.println(result1.getStringResult(NetSignResult.SIGN_END_TIME));
                                // 签名证书
                                X509Certificate cert = (X509Certificate) result
                                        .getResult(NetSignResult.SIGN_CERT);

                                System.out.println("cert:"+cert);*/

                            }
                        }
                    }

                }
            }


        } catch (NetSignAgentException e) {
            e.printStackTrace();
            System.out.println("errorCode:" + e.getErrorCode());
            System.out.println("errorMsg:" + e.getMessage());
        } catch (ServerProcessException e) {
            e.printStackTrace();
            System.out.println("errorCode:" + e.getErrorCode());
            System.out.println("errorMsg:" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("getMessage:" + e.getMessage());
        }
        this.logger.info("进入file表SHA1值签名任务------------------------over----------------");

        return 0;

    }
}
