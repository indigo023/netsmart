package hdgjj.webservice;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;
import util.DocumentUtil;
import util.FileToBase64;

import java.util.*;

public class ViewdataDownloadServiceUtil {

    private static Logger logger = Logger.getLogger(ViewdataDownloadServiceUtil.class.getName());
    private final static String BdcChannel = "15";//15-不动产渠道
    private final static String BdcType = "4";//4-不动产  机构类型

    public String uploadViewFile(String centerId, String channel, String xingming, String zjhm, String ywlsh, String type) {

        DBExecuteTranMgr dbTran = new DBExecuteTranMgr(ViewdataDownloadServiceUtil.class.getName());
        Map resultMap = new LinkedHashMap();
        Map dataMap = new HashMap();
        List<Map<Object, Object>> MlxxList = new ArrayList<>();

        logger.info("ViewdataDownloadServiceUtil接收参数-----centerId:" + centerId);//城市代码
        logger.info("ViewdataDownloadServiceUtil接收参数-----channel:" + channel);//渠道标记
        logger.info("ViewdataDownloadServiceUtil接收参数-----xingming:" + xingming);//姓名
        logger.info("ViewdataDownloadServiceUtil接收参数-----zjhm:" + zjhm);//证件号码
        logger.info("ViewdataDownloadServiceUtil接收参数-----ywlsh:" + ywlsh);//业务流水号
        logger.info("ViewdataDownloadServiceUtil接收参数-----type:" + type);//机构类型
        if (BdcChannel.equals(channel)) {
            dataMap.put("CHANNEL", "bdc");
        } else {
            System.out.println("未找到此渠道的查询代码，请检查渠道参数");
            resultMap.put("code", 0);
            resultMap.put("msg", "未找到此渠道的查询代码，请检查渠道参数");
        }
        dataMap.put("FIELD01", ywlsh);
        dataMap.put("FIELD02", zjhm);

        String branchVolumn = systemConfigMgr.getConfigString("BRANCH_VOLUMN");//获取相应查询城市代码
        System.out.println("branchVolumn 为-------------" + branchVolumn);

        if (branchVolumn.equals(centerId)) {
            if (getFile(dbTran, dataMap, resultMap, MlxxList)) {
                System.out.println("推送成功");
                resultMap.put("code", "1");
                resultMap.put("msg", "推送成功");
            } else {
                System.out.println("获取文件失败");
            }
        } else {
            System.out.println("无此城市代码，请输入正确的城市代码");
            resultMap.put("code", 0);
            resultMap.put("msg", "无此城市代码，请输入正确的城市代码");
        }
        resultMap.put("mlxx", MlxxList);

        return JSONObject.fromObject(resultMap).toString();
    }

    //获取文件，并将文件转换为base64
    private boolean getFile(DBExecuteTranMgr dbTran, Map dataMap, Map resultMap, List<Map<Object, Object>> MlxxList) {

        boolean flag = false;

        String ajxxMapSql = "SELECT AJ_CODE,AJ_TYPE FROM LOAN_MAIN_AJXX WHERE FIELD01='{:FIELD01}' AND FIELD02='{:FIELD02}'";
        String ajxxNameSql = "SELECT ID,CATALOG_CODE FROM LOAN_MAIN_AJXXNAME WHERE AJ_TYPE='{:AJ_TYPE}' AND CATALOG_CODE IS NOT NULL";
        String fileExistSql = "SELECT FILE_NUM FROM  WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO= '{:JNXX_NO}'  AND FILE_NUM > 0";
        String fileMapSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE = '{:AJ_CODE}' AND JNXX_NO = '{:JNXX_NO}'";

        List<Map<Object, Object>> FjxxList =null;
        Map<Object, Object> MlxxMap = null;
        Map<Object, Object> fixxMap = null;


        Map ajxxMap = dbTran.getSelectSQLFieldMap(BasicParamString.getParseString(ajxxMapSql, dataMap));


        Map fileMap = null;
        Map fileTempMap = null;
        Map ajxxnameMap = null;
        Map ajxxnameTempMap = null;

        String fileNum = "";
        String pageNo = "";
        String fileName = "";
        String filePath = "";
        String base64 = "";
        //案卷打包放置的临时文件路径
        String rootTempDirStr = "";
        String rootTempDir = "";
        String catalogCode = "";
        String jnxxNo = "";
        if (BasicStringUtil.isNotNullString((String) ajxxMap.get("AJ_CODE"))) {
            //案卷打包放置的临时文件路径
            rootTempDirStr = BasicFileUtil.getMakeFilePath(DocumentUtil.getRootPath(), "temp", "dabao", (String) dataMap.get("AJ_CODE"));//打包目录
            ajxxnameMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(ajxxNameSql, ajxxMap));
            System.out.println("ajxxNameSql 为："+BasicParamString.getParseString(ajxxNameSql, ajxxMap));
            for (int i = 1; i < ajxxnameMap.size(); i++) {
                logger.info("ajxxnameMap 循环开始");
                ajxxnameTempMap = (Map) ajxxnameMap.get(String.valueOf(i));
                catalogCode = (String) ajxxnameTempMap.get("CATALOG_CODE");
                jnxxNo = (String) ajxxnameTempMap.get("ID");
                System.out.println("要生成的材料项目录为***************************************：" + catalogCode);
                System.out.println("文件目录号为***************************************：" + jnxxNo);
                dataMap.put("JNXX_NO", jnxxNo);
                //临时路径存放文件
                rootTempDir = BasicFileUtil.getMakeFilePath(rootTempDirStr, (String) dataMap.get("FIELD01"), catalogCode);//生成材料项目录
                if (!BasicFileUtil.isExistFolder(rootTempDir)) {
                    BasicFileUtil.makeDirectory(rootTempDir);
                }
                System.out.println("-------------------------创建的目录：" + rootTempDir);

                logger.info("fileExistSql *****  ： " + BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap));
                if (dbTran.isExistsData(BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap))) {
                    fileNum = dbTran.getFirstSQLFieldValue(BasicParamString.getParseString(fileExistSql, dataMap, ajxxMap));
                    logger.info("此目录编码 " + catalogCode + "的影像资料数量为" + fileNum);
                    fileMap = dbTran.ExecuteSelectAllSQL(BasicParamString.getParseString(fileMapSql, dataMap, ajxxMap));
                    docClient client = DocumentUtil.getDocClient();
                    logger.info("-------------开始使用文档服务----------------------");
                    FjxxList = new ArrayList<>();
                    if (client != null) {
                        for (int j = 1; j < fileMap.size(); j++) {
                            logger.info("fileMap 循环开始");
                            fileTempMap = (Map) fileMap.get(String.valueOf(j));
                            pageNo = (String) fileTempMap.get("PAGE_NO");
                            System.out.println("文件目录PAGE_NO 序号为:" +  fileTempMap.get("PAGE_NO"));
                            if (client.openDocument((String) ajxxMap.get("AJ_CODE"), (String) dataMap.get("JNXX_NO"), 1)) {
                                System.out.println("开始打开案卷");
                                client.setLocalDirectory(rootTempDir);
                                fileName = client.loadFile(Integer.parseInt((String) fileTempMap.get("PAGE_NO")));
                                if (BasicStringUtil.isNotNullString(fileName)) {
                                    System.out.println("下载文件名 为 : "+fileName);
                                    filePath = BasicFileUtil.getMakeFilePath(rootTempDir, fileName);
                                    try {
                                        base64 = FileToBase64.encodeBase64File(filePath);
                                        if (base64 != null) {
                                            flag = true;
                                            logger.info("---------------base64转码成功");
                                            fixxMap= new LinkedHashMap<>();
                                            fixxMap.put("fj", base64);
                                            fixxMap.put("fjmc", fileName);
                                            fixxMap.put("fjml", catalogCode);
                                            fixxMap.put("xh", pageNo);
                                            FjxxList.add(fixxMap);
                                           // System.out.println("FjxxList 为  ： "+FjxxList);
                                        } else {
                                            flag = false;
                                            logger.info("base64转化失败");
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    flag = false;
                                    logger.info("文件下载失败----------2");
                                    client.closeDocument();
                                    client.disConnectServer();
                                    break;
                                }

                            } else {
                                flag = false;
                                System.out.println("打开案卷失败！");
                                resultMap.put("code", String.valueOf(0));
                                resultMap.put("message", "打开案卷失败！");
                            }
                            client.closeDocument();
                        }
                        MlxxMap = new LinkedHashMap<>();
                        MlxxMap.put("fjml", catalogCode);
                        MlxxMap.put("fjsl", fileNum);
                        MlxxMap.put("fjxx", FjxxList);
                        MlxxMap.put("fyjsl", "0");
                        MlxxMap.put("yjsl", fileNum);
                        MlxxList.add(MlxxMap);
                        //System.out.println("MlxxList"+MlxxList);
                    } else {
                        flag = false;
                        System.out.println("文档服务器连接失败");
                        resultMap.put("code", String.valueOf(0));
                        resultMap.put("message", "文档服务连接失败！");
                    }
                    client.disConnectServer();

                } else {
                    System.out.println("此推送目录未拍摄影像资料");
                }

            }
        } else {
            flag = false;
            resultMap.put("code", 0);
            resultMap.put("msg", "此人未办理电子影像采集");
            System.out.println("此人未办理电子影像采集");
        }

        if (flag) {
            if (BasicFileUtil.isExistFolder(rootTempDirStr)) {
                BasicFileUtil.deleteFolder(rootTempDirStr);
            } else {
                System.out.println("清除文件失败");
            }
        }
        return flag;
    }
}
