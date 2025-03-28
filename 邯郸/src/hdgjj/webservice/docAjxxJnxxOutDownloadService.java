package hdgjj.webservice;

/** 邯郸影像资料联合推送
 * author hl
 */
public interface docAjxxJnxxOutDownloadService {

    /**
     *
     * @param field01 流水号
     * @param instruct 推送地方
     * @param businessCode 业务代码
     * @return
     */
    public String uploadCaFile(String field01, String instruct,String businessCode);
}
