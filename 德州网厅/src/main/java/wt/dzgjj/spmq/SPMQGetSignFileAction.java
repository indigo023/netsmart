package wt.dzgjj.spmq;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import httpvardefine.RequestDefine;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.CommonUtil;
import wt.dzgjj.util.RSAUtils;
import wt.dzgjj.util.WriteErrorLogUtil;

import javax.servlet.http.HttpServletRequest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SPMQGetSignFileAction implements AjaxJsonInterface {

    Logger logger = Logger.getLogger(SPMQGetSignFileAction.class.getName());
    private final String hostAddr = systemConfigMgr.getConfigString("hostAddr");
    private final DBExecuteTranMgr dbTran = new DBExecuteTranMgr();

    private String rootPath = "";
    private String tempPath = "";
    private String workPath = "";
    private String code = "0";
    private String message = "操作失败";

    public static void main(String[] args) throws NoSuchAlgorithmException, InvalidKeySpecException {
        //与面签平台约定加密
        String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0hA6eCFlyPOR8RtFHmIyRUubrK5OQZq21czk9wT4gyaIb2VE3cHNf/KSiXoFN7anl4z3G4e6ldLDm0tVcfAkP5NCkCC3+TbhlIIE4VnpEm4+s+AzVO32hSSETs3RcJBnOJEv35N4/7i8kDtz+Z57KA7FVR6wjqHjwDUcbHt08UTkz+PseCDddlrItU9T82BOljtb0w3xo3xpgWwJ2kVRuVnRLhHa5QdTIVnGLLz2QHwSD4RPJciYUv8LZYzkJqNMD6WUlXxNNR8K9bdhuPDzaKYS6ef7xTtBll2I1JFcslXV/0roymQwe/MFsXTyiCRUPz+EbDHcyIdEnN6f995psQIDAQAB";
        String privateKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQDSEDp4IWXI85HxG0UeYjJFS5usrk5BmrbVzOT3BPiDJohvZUTdwc1/8pKJegU3tqeXjPcbh7qV0sObS1Vx8CQ/k0KQILf5NuGUggThWekSbj6z4DNU7faFJIROzdFwkGc4kS/fk3j/uLyQO3P5nnsoDsVVHrCOoePANRxse3TxROTP4+x4IN12Wsi1T1PzYE6WO1vTDfGjfGmBbAnaRVG5WdEuEdrlB1MhWcYsvPZAfBIPhE8lyJhS/wtljOQmo0wPpZSVfE01Hwr1t2G48PNophLp5/vFO0GWXYjUkVyyVdX/SujKZDB78wWxdPKIJFQ/P4RsMdzIh0Sc3p/33mmxAgMBAAECggEAAhBuwqdxXJwoHvppn3bPj6bCjNvZoQNoMImm5laCKqfCR3XzS0qQPmWf0wID8xw0YWTdOMQIrVg429nNqST29jj4OnpX1HcZmF/+tEgx5iB3NUVKu9bqyTwmoK+dE0IYAZJLqiLE2Z5zG+e5qAZKp4Ydokx+56fnmQfsk5RS/dvu4oyHVvU+2xEYnXE3HmgP6IfkJuGTNAFhZEMI5gocoGH90uEDh4NpAdZGHAv/Ikd7Aclyg+nFCPF/Ls13E7D9d79cajTFEJxESa6ru5EHzTnjYc4iml21EzA2tblN/usQw+nTYaibkuSMTRPXHIS7tpFT/KO6E8pOrVzIb+ZAAQKBgQD3OjKMKq32yxE0z599yxI4tkIDG3t7c7IBFMNFJdpO93gokuPxHYFgYjBNBlvl58V7+hH3FLDupczFlITlRbjXHhtLhrLtpVT7ag2x6gTMVaJvtt7U+YFmPUlVRhxal9sLSfED9Zm6iQsJXOn0zwWSqZS9QgFFRYLb9DlG9lb3AQKBgQDZhG9u0TD8zkm0R4sKx6MHVCDTo84ONFQwHpOi4uxWCfvQAv7YFESMfKpKHZdznaL+hikUvkvCCgDuPnzpv392PYihenCenZINLkNcPFVZDymOpoHVgN6mhRaggCQGyPbxRptd4YQCEqi0IZrRDwuVVz2jZrnY5XK7eSibhG+isQKBgAv2SenUStSNIMkAXsQ0Zi5OS0VhOAlSIMPCoGwhF74IZUz5RoQtHExwk8u2Sg4Gt9x2zhW5b5IsfYr107RQOlBWSZXO76tl+4WqrPz1yMOmRRTIsWF2rRcoUfsJSGftvxB9xGafpI+M//a1AzDwL2HYSLUbk3opkdpYp8jSNIUBAoGAb2YgG8UPLaoInUe2sgKkP/CaD0npEeVC6JIAUn+dQkNCr7mZAtj+cmS2Ydbd5dxpyai0CWecLPgqmdlu59enU8sX2nt2igVw80cqQGa13zKgueoUvF+PqACpIfH+gWsS7WaX03DXxqf/tqEvRLpL2GQhsTm/HJIGPHVEksE020ECgYEA27QLyaGx5Zk9uLmiNDkfRYNcTuwoG8geBI3PX2TEpPumC8+WcabNmdIprQRKLEQV7HvYIM30KV1XmJcCYqC5WlLEb1psDHH2X0f4M8aiGPknmlfH+zQL3Z69y02fNCNGkNUvcgIEpqvi0d2Nar0VNqyAkWqOKLl6jASmTh59Nq4=";

        //德州原本与业务系统约定加密
        publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAIfw7Vpo83D-nAOlTl3SlzeGyWwobWZZrl4wgaAbqeR3BJ64ZJuOtQWHOa8Ro5cu5igUw9Igy5nyQzvoN4wB7tkCAwEAAQ";
        privateKey = "MIIBVAIBADANBgkqhkiG9w0BAQEFAASCAT4wggE6AgEAAkEAh_DtWmjzcP6cA6VOXdKXN4bJbChtZlmuXjCBoBup5HcEnrhkm461BYc5rxGjly7mKBTD0iDLmfJDO-g3jAHu2QIDAQABAkB02X5cQWxIC0L1y0jyUstSmlRW2OU4ngvIwK8bfcvqKbJQ-cTW5gTh8qU3GalMe1qD36qHwfx3RfgnJbCHf4OBAiEA3dmhTc7Ptgmj56_uBGJ57ArXdgQJQkcKjNSzCUXMjmkCIQCc3elOFYCt-btFC9Y3GPJeDcKphwPc2CP80XTnZPEu8QIgEpBfew9POkBcQsrp89v5r9LIbMuxqqYfL-GsiZ4Zm-ECIGgCg7UwcLfqRA9N_-VcdyeBvDanvRnrfkEdqIPc3EYhAiEA0-mWibmW4aUmv0KG66eYXfIMN1JAruqIUBuCiDORjXQ";

        String str = "{'business_code':'WT_DK_QFZH01','field01':'WT_DK_QFZH0128','file_type':'DKHTB'}";
//        str = "{'business_code':'G8','field01':'-d1ds4s56','file_type':'GZXCNS'}";
//        str = "{'business_code':'G8','field01':'-d1ds4s56','file_type':'GZXCNS'}";
        str = "{'pdf_type': 'DKHT_001','mode': 'scan','business_code': 'D18','user': 'wt'," +
                "'aj_branch': '100','aj_scanbranch': '100','is_sign':'true','flow_code': '0'," +
                "'aj_name': '测试测试测测试4','aj_date': '20230331','time': 1630320088193," +
                "'field01': '10020230504020','field02': '20230331','field03': 'D18'," +
                "'field04': '1234','field05': '20210830001','field06': '20220830002'," +
                "'field07': '于智琦'," +
                "'sign_01': '张三','sign_02': '40016584951475268X','sign_03': '李四','sign_04': '40016584951475269X','sign_05': '123'," +
                "'sign_06': '李四'," +
                "'sign_07': '李四','sign_08': '123','sign_09': '身份证','sign_10': '20210830001'," +
                "'sign_11': '20210830001','sign_12': '76288147-3','sign_13': '北京网智易通科技有限公司'," +
                "'sign_14': '湖北省武汉市洪山区友谊大道万科金域华府','sign_15': '本科','sign_16': '湖北省武汉市'," +
                "'sign_17': '1','sign_18': '1','sign_19': '1','sign_20': '10000','sign_21': '1','sign_22': '6000'," +
                "'sign_23': '10','sign_24': '1','sign_25': '110.00㎡','sign_26': '张飞','sign_27': '15478521414','sign_28': '父子'," +
                "'sign_29': '李四','sign_30': '身份证','sign_31': '1234','sign_32': '15487545525','sign_33': '湖北省武汉市武昌区友谊大道'," +
                "'sign_34': '北京网智易通科技有限公司','sign_35': '湖北省武汉市洪山区友谊大道万科金域华府','sign_36': '硕士','sign_37': '湖北省武汉市'," +
                "'sign_38': '10','sign_39': '1','sign_40': '1','sign_41': '1','sign_42': '当代云谷','sign_43': '当代云谷','sign_44': '光谷东佛祖岭'," +
                "'sign_45': '202109280001','sign_46': '111.00㎡','sign_47': '张三','sign_48': '1000000.00'," +
                "'sign_49': '500000.00','sign_50': '李四','sign_51': '8000000.00','sign_52': '2000000.00'}";

        str = "{'SIGN_01':'张阳','SIGN_02':'371402199004271917','SIGN_03':'李四','SIGN_04':'610525199405064619','BUSINESS_CODE':'D18','PDF_TYPE':'DKHT_001','FIELD01':'10020230912001'}";
        System.out.println(str);
        String encodeData = RSAUtils.publicEncrypt(str, RSAUtils.getPublicKey(publicKey));
//        encodeData=encodeData.replace(" ","");

        encodeData = "Z-6WtlzN5DlIMUImvBa12UfT8AGxFQcsRS0-NBFGKuGqMhvmOd1wIkJkUjsYtNjxddUV_zXeLTOTwRd2er1jaoKCMZJIyl9m6czy2Y0-k_f_GKeMIB7Q3c2VsRjE3QDOrS5khJLEdbUcnnzfTVdhLNlxHJKKYdsGTY3ESAyLpj9x1QZPuEyJLSXusy_GZ2wO8flDcfg2ICDRvoIWO8VC_SQIvbe5kZ53Cb1XaUug0chp7NfRrqrc6BZeeNzYm4eaSHoqimEJiF5alV0DTcdH7fYQNrb_Z2GT4rbAbEvYWwQJgH0l3SmRICihzrohgUzWDWh7UtTGUBqPo1msB7vLmV-RwUBDa3lo-uhkjj9Jg1HiLlrX3WA-gIUqSQG3IN83yYgL57qfpDzB_M9ZaN46gVvA1J3AqwjQUfoFt9Fe2qkRaBp7zWwkpiOWJY8WPIOhtXCC9ue2m-eFVE__KqbC8B_ifn2dd9gLyvk6VQqs_rX3_gKqEorbL5YkBNbAJ57nJH_248-vTrIy4iNMmE0XjpntonchEqCrvxu1oL3VlhF54x94PjyQG_fSYvIsGGvCqMOvbLehk9GaPxDKp8bFbg";
        System.out.println("加密参数：");
        System.out.println(encodeData);
//        System.out.println("https://gjjwt.dezhou.gov.cn:8996/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=WWGetSPMQAction&vailduserlogin=false&encodeData=" + encodeData);
        System.out.println("https://gjjwt.dezhou.gov.cn:8996/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=getSingerContract&vailduserlogin=false&encodeData=" + encodeData);
//        System.out.println("https://gjjwt.dezhou.gov.cn/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=WWGetSPMQAction&vailduserlogin=false&encodeData=" + encodeData);
        System.out.println("https://gjjwt.dezhou.gov.cn/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=getSingerContract&vailduserlogin=false&encodeData=" + encodeData);

        Map map = CommonUtil.getRSAdecodeData(encodeData, privateKey);
        System.out.println("解密参数：" + map);
    }

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        logger.info("---获取业务待签字文件---");
        // TODO Auto-generated method stub
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        rootPath = this.getClass().getResource("").getPath();
        rootPath = rootPath.substring(0, rootPath.indexOf("WEB-INF"));
        tempPath = RequestDefine.getRealRootSubPath(arg1, "temp");
        Map resultMap = new HashMap();
        try {
            String encodeData = arg1.getParameter("encodeData");
            if (BasicStringUtil.isNullString(encodeData)) {
                JSONObject reqJson = CommonUtil.getPostParameters(arg1);
                Map reqMap = CommonUtil.getMapByJson(reqJson, true);
                encodeData = (String) reqMap.get("ENCODEDATA");
            }
            Map reqMap = CommonUtil.getRSAdecodeData(encodeData, systemConfigMgr.getConfigString("RSA.js.privateKey"));
            String field01 = (String) reqMap.get("FIELD01");
            String businessCode = (String) reqMap.get("BUSINESS_CODE");
            String pdfType = (String) reqMap.get("FILE_TYPE");
            WriteErrorLogUtil.writeErrLog("SPMQGetSignFileAction", "ajaxExecute", reqMap.toString(), "SPMQParamLog",
                    "SPMQParamLog.txt");
            if (BasicStringUtil.isNotNullString(field01, businessCode)) {
                String selSql = "";
                String ajCode = "";
                Map pdfDateMap = dbTran.getSelectSQLFieldMap("SELECT * FROM TRANS_PDF_DATA WHERE FIELD01 = '" + field01 + "'");
                String uuid = (String) pdfDateMap.get("UUID");
                String selManSql = "SELECT JNXX_NO FROM SIGN_PERSON_INFO WHERE UUID = '" + uuid + "' AND SIGN_FLAG = '1' ORDER BY RELATION_NAME DESC";
                String pdfJnxxNo = dbTran.getFirstSQLFieldValue(selManSql);

                if (BasicStringUtil.isNotNullString(ajCode)) {
                    selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE AJ_CODE = '" + ajCode + "'";
                } else {
                    selSql = "SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD01 = '" + field01 + "_QMZL' AND FIELD03 = 'QMZL'";
                }

                logger.info("selSql:" + selSql);
                if (dbTran.isExistsData(selSql)) {
                    if (BasicStringUtil.isNullString(ajCode) && BasicStringUtil.isNotNullString(field01, businessCode)) {
                        ajCode = dbTran.getFirstSQLFieldValue(selSql);
                    }
                    String jnxxSql = "SELECT * FROM PDF_CUSTOM_JNXX WHERE CODE = '" + pdfType + "'";
                    Map pdfMap = dbTran.getSelectSQLFieldMap(jnxxSql);
                    if (!(pdfMap == null) && pdfMap.size() > 0) {
                        logger.info("pdfMap---" + pdfMap);
                        if (BasicStringUtil.isNullString(pdfJnxxNo)) {
                            pdfJnxxNo = (String) pdfMap.get("JNXX_NO");
                        }
                        //三个需要签字的文件对应目录
                        String[] strings = new String[]{"2022031", "2022033", "22121401"};
                        List pdfResultList = new ArrayList();

                        for (String jnxxNo : strings) {
                            Map mlMap = new HashMap();
                            List fileList = new ArrayList();

                            pdfJnxxNo = jnxxNo;
                            if (BasicStringUtil.isNotNullString(ajCode, pdfJnxxNo)) {
                                selSql = "SELECT * FROM  WHERE AJ_CODE = '" + ajCode + "' AND JNXX_NO = '" + pdfJnxxNo
                                        + "' AND FILE_NUM > 0";
                                Map jnxxMap = dbTran.getSelectSQLFieldMap(selSql);
                                if (jnxxMap.size() > 0) {
                                    String mlmc = (String) jnxxMap.get("JNXX_TITLE");
                                    mlMap.put("mlmc", mlmc);

                                    workPath = BasicFileUtil.getMakeFilePath(tempPath, ajCode);
                                    if (!BasicFileUtil.isExistFolder(workPath)) {
                                        BasicFileUtil.makeDirectory(workPath);
                                    }
                                    Map downloadMap = new HashMap();
                                    downloadMap.put("AJ_CODE", ajCode);
                                    downloadMap.put("JNXX_NO", pdfJnxxNo);
                                    downloadMap.put("WORK_PATH", workPath);
                                    String downloadFilePath = CommonUtil.downloadFileOnly(downloadMap);
                                    logger.info("downloadFilePath:" + downloadFilePath);
                                    if (BasicFileUtil.isExistFile(downloadFilePath)) {
                                        List pdfImageList = CommonUtil.pdfToImagePath(ajCode, downloadFilePath, tempPath, pdfJnxxNo);
                                        String hostAddrTempStr = hostAddr + "/temp/";
                                        for (int i = 0; i < pdfImageList.size(); i++) {
                                            String fileUrl = pdfImageList.get(i).toString().replace(tempPath, hostAddrTempStr).replace("\\", "/");
                                            fileUrl = fileUrl + "?time=" + System.currentTimeMillis();
                                            logger.info("fileUrl:" + fileUrl);
                                            fileList.add(fileUrl);
                                        }
                                        if (fileList.size() > 0) {
                                            mlMap.put("fileUrl", fileList);
                                            pdfResultList.add(mlMap);
                                            code = "1";
                                            message = "下载成功";
                                            logger.info(message);

                                        } else {
                                            message = "1004-该档案合同文件格式转换失败";
                                            logger.info(message);

                                        }
                                    } else {
                                        message = "1003-该档案合同文件下载失败";
                                        logger.info(message);

                                    }
                                } else {
                                    message = "1002-合同文件不存在";
                                    logger.info(message);

                                }
                            } else {
                                message = "1006-模板目录未找到";
                                logger.info(message);

                                logger.info(selSql);

                            }
                        }

                        resultMap.put("file_base", pdfResultList);
                        logger.info("返回文件列表信息为：" + pdfResultList);

                    } else {
                        message = "1005-PDF模板目录未配置";
                        logger.info(message);
                        logger.info(jnxxSql);
                    }
                } else {
                    message = "1001-档案不存在";
                    logger.info(message);

                }
            } else {
                message = "1000-参数不全";
                logger.info(message);

            }
        } catch (Exception e) {
            logger.error("程序未知异常，异常信息为：", e);
            message = "9999-程序未知异常";
        }
        resultMap.put("code", code);
        resultMap.put("message", message);

        arg0.setAjaxReturnMap(resultMap);

        return false;
    }

}
