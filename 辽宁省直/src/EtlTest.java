import database.BasicLoadDbDynamicFileUtil;
import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.Map;

//@Log4j
public class EtlTest implements EtlCustomRunInterface {
//    static DBExecuteTranMgr dbTran = new DBExecuteTranMgr(EtlTest.class.getName());
//    //final static BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbTran, EtlTest.class.getName());
//    static BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, EtlTest.class.getName());

    static final Logger log = Logger.getLogger(EtlTest.class.getName());

    public static void main(String[] args) {
        InitDBConn.init();
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(EtlTest.class.getName());
        for (int i = 1; i <= 5; i++) {

            int finalI = i;

            new Thread(() -> {
                EtlTest etlTest = new EtlTest();
                etlTest.extracted(finalI);
                System.out.println("i = " + finalI);
            }).start();
        }


    }

    @Override
    public int etlRun(EtlField etlField) {

        EtlTest etlTest = new EtlTest();
        int i = etlTest.extracted(Integer.parseInt(etlField.getEtlRunDesc()));

        System.out.println("i = " + i);
        return 1;
    }

    private int extracted(int i) {

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(EtlTest.class.getName());
//    //final static BasicLoadDbFileUtil dbFileUtil = new BasicLoadDbFileUtil(dbTran, EtlTest.class.getName());
        BasicLoadDbDynamicFileUtil dbFileUtil = new BasicLoadDbDynamicFileUtil(dbTran, EtlTest.class.getName());

        log.info("启动线程" + i);
        String sql;

        sql = "SELECT * FROM LOAN_MAIN_JNXX WHERE JNXX_NO=13 AND CHECK_DUPLICAT_FLAG=0";

        log.info("sql:{:}:" + sql);
        long startTime = System.currentTimeMillis();
        int j = 0;
        if (dbFileUtil.loadDbData(sql, 10)) {

            Map<String, Object> nextMap = new HashMap<>();
            while (dbFileUtil.hasNext()) {
                nextMap = dbFileUtil.next();
                if (ObjectUtils.isEmpty(nextMap)) {
                    log.info("数据为空");
                } else {
                    String ajCode = String.valueOf(nextMap.get("AJ_CODE"));
                    String jnxxNo = String.valueOf(nextMap.get("JNXX_NO"));
                    if (dbTran.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_JNXX SET CHECK_DUPLICAT_FLAG = " + i + " WHERE CHECK_DUPLICAT_FLAG = 0 AND  AJ_CODE ='" + ajCode + "' AND JNXX_NO='" + jnxxNo + "'")) {
                        boolean chuliFlag = false;
                        log.info(i + "处理成功");
                        j++;
                    } else {
                        log.info("数据已被其他线程使用处理" + ajCode + "-" + jnxxNo);
                        continue;
                    }
                }
                try {
                    Thread.sleep(50);
//                    log.info("暂停一秒。。。");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

        }
        return j;
    }
}
