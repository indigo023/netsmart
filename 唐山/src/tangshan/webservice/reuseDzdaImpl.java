package tangshan.webservice;

import javax.activation.DataHandler;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;
import javax.xml.ws.soap.MTOM;
import java.util.logging.Logger;

@WebService
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT)
@MTOM
public class reuseDzdaImpl implements reuseDzda {
    public static final Logger logger = Logger.getLogger(reuseDzdaImpl.class.getName());

    public DataHandler offerReuseDzda(String field01, String businessCode) {
        logger.info("-------start---------进入档案档案复用接口！");
        logger.info("----------field01:" + field01 + ";businessCode:" + businessCode);
        reuseDzdaImplUtil redzdaUtil = new reuseDzdaImplUtil();
        DataHandler result = redzdaUtil.getReuserDzdaResult(field01, businessCode);
        logger.info("----------offerReuseDzda: 返回文件名=" + (result != null ? result.getName() : "null"));
        return result;
    }
}
