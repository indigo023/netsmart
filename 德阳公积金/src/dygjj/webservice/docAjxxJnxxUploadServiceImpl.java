package dygjj.webservice;

import javax.activation.DataHandler;

public class docAjxxJnxxUploadServiceImpl implements docAjxxJnxxUploadService
{
	@Override
	public String docUpload(DataHandler gdsj)
	{
		docAjxxJnxxUploadServiceUtil util = new docAjxxJnxxUploadServiceUtil();
		return util.docUpload(gdsj);
	}
}