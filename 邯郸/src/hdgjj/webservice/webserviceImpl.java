package hdgjj.webservice;

public class webserviceImpl implements webservice{
    @Override
    public String downlodanFile(String p1, String p2) {
        webservieceUtil webservieceUtil = new webservieceUtil();
        return webservieceUtil.downlodanFile(p1,p2);
    }
}
