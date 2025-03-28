package hdgjj.webservice;

public class docAjxxJnxxOutDownloadServiceImpl implements docAjxxJnxxOutDownloadService {
    @Override
    public String uploadCaFile(String field01, String instruct,String businessCode ) {

        docAjxxJnxxOutDownloadServiceUtil util=new docAjxxJnxxOutDownloadServiceUtil();


        return util.uploadCaFile(field01,instruct,businessCode);
    }
}
