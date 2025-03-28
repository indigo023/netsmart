package cn.biceng.test;
import cn.biceng.service.impl.BiengRSASealServiceImpl;
import cn.biceng.service.impl.BiengUserServiceImpl;
import cn.biceng.util.FileUtil;
import cn.biceng.util.ParmUtil;
import cn.eseals.seal.data.SealInfo;

import java.io.File;
public class Test {
    BiengRSASealServiceImpl sealService = new BiengRSASealServiceImpl();
    BiengUserServiceImpl userService = new BiengUserServiceImpl();
    // 在pdf文档最后一页盖章
    public void pdfStampInFinalPage() throws Exception {
//*************************盖章********************************************************************
        File file = new File("C:\\321.pdf");
        // 将pdf文档转为byte[]
        byte[] pdfData = FileUtil.File2byte(file);
        // 从印章平台取章
        String UserId="12345678";
        String url="http://10.51.11.150:8080/SealServer/";
        String keyWord="南京";
        String sealString = userService.getSealByMobile(UserId, url);
        // 将印章字符串转为SealInfo对象
        SealInfo info = ParmUtil.dealResSeal(sealString, "");
        // 用用户手机号和密码从平台取证书
        String userStr = userService.getPFXfromPersonalPlat(UserId, "a1234567",url);
        // 将字符串类型证书解析为byte[]
        byte[] cert = ParmUtil.dealResPfx(userStr);
        // 在pdf文档最后一页盖章
        byte[] end = sealService.pdfStampWithKeyWordBox(info, cert, "11111111", pdfData, keyWord,1,0f, 0f);
        // 将byte[]的pdf文档转为File
        FileUtil.byte2File(end, "C:\\", "321new.pdf");
//***************************验章******************************************************************
        //验证pdf文档
        /*List<StampVerifyResult> list = SimpleStamper.verify(pdfData, "D://bjca.pdf", "");
        Iterator<StampVerifyResult> iterator = list.iterator();
        while (iterator.hasNext()) {
            StampVerifyResult stampVerifyResult = (StampVerifyResult) iterator.next();
            System.out.println(stampVerifyResult.toString());
        }*/
    }
}
