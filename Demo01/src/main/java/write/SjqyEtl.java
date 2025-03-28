package write;

import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

public class SjqyEtl implements EtlCustomRunInterface {
    private static final Logger logger = Logger.getLogger(SjqyEtl.class.getName());

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入sjqyETL接口成功!");

        return 0;
    }
}
