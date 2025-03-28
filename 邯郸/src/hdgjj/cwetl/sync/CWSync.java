package hdgjj.cwetl.sync;

import database.DBExecuteTranMgr;
import database.cnfConnection.cnfDBExecuteTranMgr;

import java.util.Map;

public interface CWSync {
	public boolean syncSheetFloatData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate);

	public boolean syncSheetGridData(DBExecuteTranMgr dbTran, cnfDBExecuteTranMgr cnfDbTran, String doDate);

	public boolean isExistGridData(DBExecuteTranMgr dbTran, Map tmpMap);

	public boolean isExistFloatData(DBExecuteTranMgr dbTran, Map tempMap);

	public boolean insertSheetGridData(DBExecuteTranMgr dbTran, Map tempMap);

	public boolean insertSheetFloatData(DBExecuteTranMgr dbTran, Map tempMap);
}
