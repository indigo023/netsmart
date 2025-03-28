package hfgjj.webservice;

/**
 * @Date： 2021/10/21 10:41
 * @Description:
 * @Author：NJW
 */
public class docAjxxJnxxLoanUpLoadServiceImpl implements docAjxxJnxxLoanUpLoadService {

    @Override
    public String uploadCaFile(String paramString1, String paramString2, String paramString3, String paramString4, String paramString5, String paramString6,String paramString7) {
        docAjxxJnxxLoanUploadServiceUtil docUtil = new docAjxxJnxxLoanUploadServiceUtil();
        return docUtil.uploadCaFile(paramString1, paramString2, paramString3, paramString4, paramString5, paramString6,paramString7);


    }

    @Override
    public String uploadCaFileStamp(String paramString1, String paramString2, String paramString3, String paramString4, String paramString5,String paramString6) {
        docAjxxJnxxLoanUploadServiceUtil docUtil = new docAjxxJnxxLoanUploadServiceUtil();
        return docUtil.uploadCaFileStamp(paramString1, paramString2, paramString3, paramString4, paramString5,paramString6);
    }


}
