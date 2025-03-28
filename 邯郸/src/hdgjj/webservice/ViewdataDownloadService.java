package hdgjj.webservice;

/**
 * 县管理-不动产推送接口
 * 将图片转化为base64，将图片的base64以及相关信息放在json中传给不动产中
 */


public  interface ViewdataDownloadService{

    public abstract String uploadViewFile(String paramString1, String paramString2, String paramString3,String paramString4,String paramString5,String paramString6);
}
