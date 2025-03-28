package hfgjj.webservice;

/**
 * @Date： 2021/10/21 10:40
 * @Description:
 * @Author：NJW
 */
public abstract interface docAjxxJnxxLoanUpLoadService {
    public abstract String uploadCaFile(String paramString1, String paramString2, String paramString3,
                                        String paramString4, String paramString5, String paramString6,String paramString7);

    public abstract String uploadCaFileStamp(String paramString1, String paramString2, String paramString3,
                                        String paramString4, String paramString5,String paramString6);
}
