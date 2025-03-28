package dygjj.webservice;

import javax.activation.DataHandler;

public interface BatchGuiDangService
{
	public String guiDangBatchFile(DataHandler gdwjb);

	public String guiDangRequest(String QQSJ, String QQBS);
}