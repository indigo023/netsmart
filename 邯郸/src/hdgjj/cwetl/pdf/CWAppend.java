package hdgjj.cwetl.pdf;

import database.DBExecuteTranMgr;

import java.util.Map;

public interface CWAppend {
	public boolean createPDF(DBExecuteTranMgr dbTran, String doDate, String businessCode, String fileType);

	public boolean createDaySheetAjxxJnxx(DBExecuteTranMgr dbTran, Map dataMap, String businessCode, String ajType);

	public boolean createDaySheetPdf(Map dataMap, String pdfTempDirPath, String fileName);
}
