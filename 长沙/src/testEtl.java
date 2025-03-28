import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

public class testEtl implements EtlCustomRunInterface {
    static final Logger logger = Logger.getLogger(testEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        DBExecuteTranMgr DbTranMgr = new DBExecuteTranMgr(testEtl.class.getName());
        logger.info("测试复用信息查询-----------------------------");

        String sql="SELECT FUYONG02 FROM  cshf.v_da_tqxt WHERE SFZ = '43052519880621742X'";
        String sql1="SELECT FUYONG02 FROM cshf.V_DA_DKYW WHERE SFZH='43052519880621742X'";
        logger.info(sql);
        logger.info("查询结果-----------------------------"+DbTranMgr.getFirstSQLFieldValue(sql));
        logger.info(sql1);
        logger.info("查询结果-----------------------------"+DbTranMgr.getFirstSQLFieldValue(sql1));

        return 1;

    }
}
