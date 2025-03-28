package custom;

import rsmemory.RSMemoryMgr;
import rsmemory.sqlrun.customBasicSqlRunInterface;

public class BoxPersonName implements customBasicSqlRunInterface {
    @Override
    public int sqlExecute(RSMemoryMgr rsMemoryMgr, String s) {
        return 0;

    }
}
