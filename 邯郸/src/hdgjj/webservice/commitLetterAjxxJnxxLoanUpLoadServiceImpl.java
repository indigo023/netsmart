package hdgjj.webservice;

public class commitLetterAjxxJnxxLoanUpLoadServiceImpl
        implements commitLetterAjxxJnxxLoanUpLoadService {
    public String uploadCaFile(String field01, String businessCode, String zipFileBase) {
        commitLetterAjxxJnxxLoanUpLoadServiceUtil util = new commitLetterAjxxJnxxLoanUpLoadServiceUtil();

        return util.uploadCaFile(field01, businessCode, zipFileBase);
    }

}
