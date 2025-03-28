package makeArchive;

import database.DBExecuteTranInterface;

import java.util.Map;

public interface makeArchiveInterface 
{
		public boolean makeResult(DBExecuteTranInterface dbTran, Map reqMap, String reguDesc, String classDesc);
}
