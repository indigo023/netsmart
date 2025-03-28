package hdgjj.webservice;

public class ViewdataDownloadServiceImpl implements ViewdataDownloadService {
    @Override
    public String uploadViewFile(String paramString1, String paramString2, String paramString3, String paramString4, String paramString5,String paramString6) {

        ViewdataDownloadServiceUtil util= new ViewdataDownloadServiceUtil();

        return util.uploadViewFile(paramString1,paramString2,paramString3,paramString4,paramString5,paramString6);
    }
}
