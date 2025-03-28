package webservice;

import javax.activation.DataHandler;

public class DocFileUploadServiceImpl implements DocFileUploadService{
    @Override
    public String uploadFile(String YWLSH, String YWLXDM, DataHandler GDSJ) {
        DocFileUploadServiceUtil docFileUploadServiceUtil = new DocFileUploadServiceUtil();
        return docFileUploadServiceUtil.uploadFile(YWLSH,YWLXDM,GDSJ);
    }
}
