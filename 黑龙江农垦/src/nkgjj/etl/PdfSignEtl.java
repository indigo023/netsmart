package nkgjj.etl;


import basic.BasicStringUtil;
import cn.biceng.service.IBicengRSASealService;
import cn.biceng.service.IBicengUserService;
import cn.biceng.service.impl.BiengRSASealServiceImpl;
import cn.biceng.service.impl.BiengUserServiceImpl;
import cn.biceng.util.FileUtil;
import cn.biceng.util.ParmUtil;
import cn.eseals.seal.data.SealInfo;
import etl.etlrun.EtlCustomRunInterface;
import etl.etlrun.EtlField;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.Map;

public class PdfSignEtl implements EtlCustomRunInterface {
    private final Logger logger = Logger.getLogger(PdfSignEtl.class);
    IBicengUserService userService = new BiengUserServiceImpl();
    IBicengRSASealService sealService = new BiengRSASealServiceImpl();

    @Override
    public int etlRun(EtlField etlField) {
        logger.info("进入pdf签章任务");
        String desc = etlField.getEtlRunDesc();
        Map descMap = BasicStringUtil.getParseMapString(desc);
        String oldPath = (String) descMap.get("oldPath");//原始PDF完整路径
        String keyword = (String) descMap.get("keyWord");//所需盖章位置关键字

        /*logger.info("进入pdf签章任务");
        //获取备注，格式:ajCode=xxxxxxxxxx;date=xxxxxxxxx
        String desc = etlField.getEtlRunDesc();
        Map descMap = BasicStringUtil.getParseMapString(desc);
        String oldPath = (String) descMap.get("oldPath");
        String newPath = (String) descMap.get("newPath");
        String keyword = (String) descMap.get("keyWord");
        String xmlName = (String) descMap.get("xmlName");
        System.out.println(desc);

        System.out.println(descMap);


        try {
            String realPath = PathUtil.getRealPath();
            String infoStr = XmlTransformation.xmlToString(realPath + "/resource/测试XMl.xml");
            SealInfo info = userService.getSealFromLocalFile(infoStr);

            System.out.println(info);

            byte[] pdfData = FileUtil.File2byte(new File(oldPath));
            byte[] end = sealService.pdfStampWithKeyWordBox(info, pdfData, keyword, 1, 0.0f, 0.0f);
//            StampPosition position = new StampPosition(1, 0, 0);
//            byte[] end = sealService.pdfStampWithPostion(info, pdfData, position);

            System.out.println(end.length);

            FileUtil.byte2File(end, "C:/", "321gjz.pdf");
        } catch (Exception e) {
            e.printStackTrace();
        }
        logger.info("pdf签章任务-----------------------------over");*/


        File file = new File(oldPath);
        // 将pdf文档转为byte[]
        byte[] pdfData = FileUtil.File2byte(file);
        // 从印章平台取章
        String UserId="12345678";
        String url="http://10.51.11.150:8080/SealServer/";
        //String keyWord="南京";
        String sealString = null;
        try {
            sealString = userService.getSealByMobile(UserId, url);
            // 将印章字符串转为SealInfo对象
            SealInfo info = ParmUtil.dealResSeal(sealString, "");
            // 用用户手机号和密码从平台取证书
            String userStr = userService.getPFXfromPersonalPlat(UserId, "a1234567",url);
            // 将字符串类型证书解析为byte[]
            byte[] cert = ParmUtil.dealResPfx(userStr);
            // 在pdf文档最后一页盖章
            byte[] end = sealService.pdfStampWithKeyWordBox(info, cert, "11111111", pdfData, keyword,1,0f, 0f);
            // 将byte[]的pdf文档转为File
            //输出PDF路径
            FileUtil.byte2File(end, "C:\\", "321new.pdf");
        } catch (Exception e) {
            e.printStackTrace();
        }

        logger.info("pdf签章任务-----------------------------over");

        return 0;
    }
}
