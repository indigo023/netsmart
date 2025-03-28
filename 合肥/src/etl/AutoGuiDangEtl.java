package etl;

import database.DBExecuteTranMgr;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

public class AutoGuiDangEtl
  implements EtlCustomRunInterface
{
  private final Logger logger = Logger.getLogger(AutoGuiDangEtl.class.getName());

  public int etlRun(EtlField etlField)
  {
    this.logger.info("----------自动归档ETL跑批程序开始----------");

    DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    int i = dbTran.ExecuteUpdateSQL("UPDATE LOAN_MAIN_AJXX SET FLAG='70' WHERE PAPER_FLAG='1' AND FLAG = 5");

    if (i > 0)
      this.logger.info("----------自动归档ETL跑批成功----------");
    else {
      this.logger.error("----------自动归档ETL跑批失败----------");
    }

    return 0;
  }
}