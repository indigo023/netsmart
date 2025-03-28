package netsmart.shanghai.uploadExcel;

import basic.BasicFileUtil;
import basic.BasicJsonUtil;
import basic.BasicStringUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.DBExecuteTranMgr;
import netsmart.shanghai.util.HttpPostUtil;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 *
 */
@Controller
@CrossOrigin(
        origins = {"*"},
        maxAge = 3600L
)
@RequestMapping(value = "/netsmart/shanghai/UploadExcelController", produces = {"application/json;charset=UTF-8"})
public class UploadExcelController extends HttpServlet {
    Logger logger = Logger.getLogger(getClass());

    @RequestMapping(value = "/downloadFile")
    @ResponseBody
    public String downloadFile(HttpServletRequest request, HttpServletResponse response) {
        logger.info("进入excel模板下载接口");
        String message = "下载模板失败。";
        String code = "0";

        File file = new File("/FTP/hardcdl/batch/jianhangEXCLE/importTEST.xlsx");
        Map<String, Object> resMap = new HashMap<>();
        try {
            FileInputStream fis = new FileInputStream(file.getAbsolutePath());
            OutputStream os = response.getOutputStream();

            // 获取文件长度
            long fileLength = fis.getChannel().size();

            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
            response.setHeader("Content-Length", String.valueOf(fileLength));

            // 读取文件并写入响应输出流
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            // 刷新输出流
            os.flush();
        } catch (IOException e) {
            System.err.println("下载excle文件异常: " + e.getMessage());
            e.printStackTrace();
            // 处理异常，例如记录日志或返回错误信息
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        resMap.put("code", code);
        resMap.put("message", message);
        return BasicJsonUtil.getJsonFromMap(resMap);
//        return resMap.toString();
    }

    @RequestMapping(value = "/uploadFile", method = RequestMethod.POST)
    @ResponseBody
    public String uploadFile(HttpServletRequest request, HttpServletResponse response) {
        logger.info("进入excel批量装盒装箱接口");
        String message = "";
        String code = "0";

        Map<String, Object> resMap = new HashMap<>();
        try {
            MultipartHttpServletRequest mRequest = (MultipartHttpServletRequest) request;
            MultipartFile file = mRequest.getFile("file");
            boolean flag = false;
            if (ObjectUtil.isEmpty(file)) {
                code = "0";
                message = "文件参数ExcelFile为空！";
                logger.error("message:" + message);
            } else {

                String configString = BasicFileUtil.getMakeFilePath(HttpPostUtil.getRootTempPath(), "excelDir");
                if (BasicFileUtil.makeDirectory(configString)) {
                    logger.info("文件夹创建成功!" + configString);
                }
                //压缩包完整路径
                String zipName = file.getOriginalFilename();
                String filePathName = BasicFileUtil.getMakeFilePath(configString, zipName);
                logger.info("filePathName");
                logger.info(filePathName);
                if (file.getSize() > 0) {
                    InputStream in = null;
                    FileOutputStream fileOut = null;
                    try {
                        in = file.getInputStream();
                        fileOut = new FileOutputStream(filePathName);
                        byte[] buf = new byte[1024 * 8];
                        while (true) {
                            int read = 0;
                            if (in != null) {
                                read = in.read(buf);
                            }
                            if (read == -1) {
                                break;
                            }
                            fileOut.write(buf, 0, read);
                        }
                        // 查看文件获取是否成功
                        if (fileOut.getFD().valid()) {
                            logger.info("获取文件保存成功");
                            flag = true;
                        } else {
                            logger.info("获取文件失败");
                        }
                        in.close();
                        fileOut.flush();
                        fileOut.close();
                    } catch (IOException e) {
                        logger.error("程序异常!");
                        e.printStackTrace();
                    } finally {
                        try {
                            if (in != null) {
                                in.close();
                            }
                            if (fileOut != null) {
                                fileOut.flush();
                            }
                            if (fileOut != null) {
                                fileOut.close();
                            }
                        } catch (IOException e) {
                            logger.error("程序异常!");
                            e.printStackTrace();
                        }
                    }
                    if (flag) {
                        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("UploadExcelController");
                        try {
                            HttpServletRequest request1 = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                            String ip = request1.getServerName();
                            int port = request1.getServerPort();
                            logger.info("ip = " + ip + "，  port = " + port);
                            String redirectUrl = "http://" + ip + ":" + port + "/EXCEL/uploadExcel/controller/UploadExcelController/uploadFile";
                            String res = HttpPostUtil.sendFilePost(redirectUrl, new File(filePathName));
                            if (!ObjectUtil.isEmpty(res)) {
                                List<List<String>> data = null;

                                // 创建 ObjectMapper 实例
                                ObjectMapper objectMapper = new ObjectMapper();

                                // 定义 List 的类型
                                JavaType type = objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, ArrayList.class);

                                // 将 JSON 字符串转换为 List
                                try {
                                    data = objectMapper.readValue(res, type);
                                } catch (JsonProcessingException e) {
                                    e.printStackTrace();
                                }
                                //                        Map<String, List<String>> map = ExcelReaderUtil.getColumnDataByHeader(filePathName);
                                if (ObjectUtil.isNotEmpty(data)) {
                                    message = "读取excel内数据成功";
                                    logger.info("message:" + message);
                                    List<Map<String, String>> branchLsit = dbTranMgr.ExecuteSelectAllSQL2List("SELECT CODE FROM BASIC_BRANCH_INFO WHERE PARENT_ID = (SELECT ID FROM BASIC_BRANCH_INFO WHERE NAME ='建设银行') OR NAME  ='建设银行'");
                                    List<String> codeLsit = new ArrayList<>();
                                    for (Map<String, String> map : branchLsit) {
                                        codeLsit.add(map.get("CODE"));
                                    }
                                    System.out.println("codeLsit = " + codeLsit);
                                    String ajBranch = "";
                                    String name = "";
                                    String userName = "";
                                    String ajDate = "";
                                    String box = "";
                                    String xiang = "";
                                    String szkf = "";//所在库房位置
                                    int i = 0;
                                    int tol = 0;
                                    for (List<String> list : data) {
                                        logger.info("list = " + list);
                                        i++;
                                        if (i == 1) {
                                            continue;
                                        }
                                        try {
                                            ajBranch = list.get(1);
                                            name = list.get(2);
                                            userName = list.get(3);
                                            ajDate = list.get(4);
                                            box = list.get(5);
                                            xiang = list.get(6);
                                            szkf = list.get(7);
                                        } catch (Exception e) {
                                        }
                                        if (ObjectUtil.isNotEmpty(ajBranch) && ObjectUtil.isNotEmpty(name) && ObjectUtil.isNotEmpty(ajDate)
                                                && ObjectUtil.isNotEmpty(box) && ObjectUtil.isNotEmpty(xiang)) {

                                            ajBranch = getAjBranch(ajBranch);
                                            name = getUser(name);
                                            if (!codeLsit.contains(ajBranch)) {
                                                logger.info("该机构代码不是建行所属机构，跳过 = " + ajBranch);
                                                continue;
                                            }
                                            /*if (dbTranMgr.isExistsData("SELECT 1 FROM LOAN_MAIN_AJXX WHERE AJ_SCANMAN='" + name + "' AND AJ_BRANCH='" + ajBranch + "' AND AJ_DATE='" + ajDate + "' AND SOURCE_CHECK_FLAG!='10'")){
                                                message="创建人："+name+"，机构："+ajBranch+"，业务日期："+ajDate+"下有四性检测未通过档案，批量装盒失败 ，请检查！";
                                                break;
                                            }*/
                                            String sql = "UPDATE LOAN_MAIN_AJXX SET BOX_WKBL='" + box + "',XIANG_ID='" + xiang + "',FLAG='30',FIELD30='" + szkf + "' WHERE AJ_SCANMAN='" + name + "' AND AJ_BRANCH='" + ajBranch + "' AND AJ_DATE='" + ajDate + "'";
                                            logger.info("sql:" + sql);
                                            int num = dbTranMgr.ExecuteUpdateSQL(sql);
                                            tol += num;
                                            code = "1";
                                            if (tol > 0) {
                                                message = "批量装盒装箱完成！共更新数量：" + tol;
                                            } else {
                                                message = "档案库无数据可更新";
                                            }
                                            logger.info("message:" + message);
                                        }
                                    }


                                } else {
                                    code = "0";
                                    message = "读取excel内数据为空！";
                                    logger.error("message:" + message);
                                }
                            } else {
                                code = "0";
                                message = "excel内数据转换失败！";
                                logger.error("message:" + message);
                            }
                        } catch (Exception e) {
                            code = "0";
                            message = "读取excel内数据失败！";
                            logger.error("message:" + message);
                            e.printStackTrace();
                        }

                    } else {
                        code = "0";
                        message = "excel文件保存失败！";
                        logger.error("message:" + message);
                    }
                } else {
                    code = "0";
                    message = "excel文件大小为0！";
                    logger.error("message:" + message);
                }

            }
        } catch (Exception e) {
            code = "0";
            message = "请求异常！";
            logger.error("message:" + message);
            e.printStackTrace();
        }
        resMap.put("code", code);
        resMap.put("message", message);
        return BasicJsonUtil.getJsonFromMap(resMap);
//        return resMap.toString();
    }


    /**
     * 盒内明细界面上传excel导入页码数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/ShangChuanYeMa", method = RequestMethod.POST)
    @ResponseBody
    public String ShangChuanYeMa(HttpServletRequest request, HttpServletResponse response) {
        logger.info("进入盒内明细界面上传excel导入页码数据接口");
        String message = "";
        String code = "0";

        Map<String, Object> resMap = new HashMap<>();
        try {
            MultipartHttpServletRequest mRequest = (MultipartHttpServletRequest) request;
            MultipartFile file = mRequest.getFile("file");
            boolean flag = false;
            if (ObjectUtil.isEmpty(file)) {
                code = "0";
                message = "文件参数ExcelFile为空！";
                logger.error("message:" + message);
            } else {
                String configString = BasicFileUtil.getMakeFilePath(HttpPostUtil.getRootTempPath(), "excelDir");
                if (BasicFileUtil.makeDirectory(configString)) {
                    logger.info("文件夹创建成功!" + configString);
                }
                //压缩包完整路径
                String zipName = file.getOriginalFilename();
                String filePathName = BasicFileUtil.getMakeFilePath(configString, zipName);
                logger.info("filePathName");
                logger.info(filePathName);
                if (file.getSize() > 0) {
                    InputStream in = null;
                    FileOutputStream fileOut = null;
                    try {
                        in = file.getInputStream();
                        fileOut = new FileOutputStream(filePathName);
                        byte[] buf = new byte[1024 * 8];
                        while (true) {
                            int read = 0;
                            if (in != null) {
                                read = in.read(buf);
                            }
                            if (read == -1) {
                                break;
                            }
                            fileOut.write(buf, 0, read);
                        }
                        // 查看文件获取是否成功
                        if (fileOut.getFD().valid()) {
                            logger.info("获取文件保存成功");
                            flag = true;
                        } else {
                            logger.info("获取文件失败");
                        }
                        in.close();
                        fileOut.flush();
                        fileOut.close();
                    } catch (IOException e) {
                        logger.error("程序异常!");
                        e.printStackTrace();
                    } finally {
                        try {
                            if (in != null) {
                                in.close();
                            }
                            if (fileOut != null) {
                                fileOut.flush();
                            }
                            if (fileOut != null) {
                                fileOut.close();
                            }
                        } catch (IOException e) {
                            logger.error("程序异常!");
                            e.printStackTrace();
                        }
                    }
                    if (flag) {
                        DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("UploadExcelController");
                        try {
                            HttpServletRequest request1 = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                            String ip = request1.getServerName();
                            int port = request1.getServerPort();
                            logger.info("ip = " + ip + "，  port = " + port);
                            String redirectUrl = "http://" + ip + ":" + port + "/EXCEL/uploadExcel/controller/UploadExcelController/uploadFile";
                            String res = HttpPostUtil.sendFilePost(redirectUrl, new File(filePathName));
                            if (!ObjectUtil.isEmpty(res)) {
                                List<List<String>> data = null;

                                // 创建 ObjectMapper 实例
                                ObjectMapper objectMapper = new ObjectMapper();

                                // 定义 List 的类型
                                JavaType type = objectMapper.getTypeFactory().constructCollectionType(ArrayList.class, ArrayList.class);

                                // 将 JSON 字符串转换为 List
                                try {
                                    data = objectMapper.readValue(res, type);
                                } catch (JsonProcessingException e) {
                                    e.printStackTrace();
                                }
                                //                        Map<String, List<String>> map = ExcelReaderUtil.getColumnDataByHeader(filePathName);
                                if (ObjectUtil.isNotEmpty(data)) {
                                    message = "读取excel内数据成功";
                                    logger.info("message:" + message);

                                    String AJ_CODE = "";
                                    String YEMA = "";

                                    int i = 0;
                                    int tol = 0;
                                    int AJ_CODE_LENGTH = 0;
                                    int YEMA_LENGTH = 0;
                                    for (List<String> list : data) {
                                        i++;
                                        if (i == 1) {
                                            continue;
                                        }
                                        logger.info("list = " + list);
                                        if (AJ_CODE_LENGTH == 0 || YEMA_LENGTH == 0) {
                                            logger.info("开始寻找案卷编码及页码字段下标。。。");
                                            for (int j = 0; j < list.size(); j++) {
                                                if ("案卷编码".equalsIgnoreCase(list.get(j))) {
                                                    AJ_CODE_LENGTH = j;
                                                }
                                                if ("页码".equalsIgnoreCase(list.get(j))) {
                                                    YEMA_LENGTH = j;
                                                }
                                            }
                                        }


                                        if (i >= 3) {
                                            AJ_CODE = list.get(AJ_CODE_LENGTH);
                                            YEMA = list.get(YEMA_LENGTH);
                                        }


                                        if (ObjectUtil.isNotEmpty(AJ_CODE)) {
                                            String sql = "UPDATE LOAN_MAIN_AJXX SET YEMA='" + YEMA + "' WHERE AJ_CODE='" + AJ_CODE + "'";
                                            logger.info("sql:" + sql);
                                            int num = dbTranMgr.ExecuteUpdateSQL(sql);
                                            tol += num;
                                            code = "1";
                                            if (tol > 0) {
                                                message = "批量更新页码完成！共更新数量：" + tol;
                                            } else {
                                                message = "档案库无数据可更新";
                                            }
                                            logger.info("message:" + message);
                                        }
                                    }


                                } else {
                                    code = "0";
                                    message = "读取excel内数据为空！";
                                    logger.error("message:" + message);
                                }
                            } else {
                                code = "0";
                                message = "excel内数据转换失败！";
                                logger.error("message:" + message);
                            }
                        } catch (Exception e) {
                            code = "0";
                            message = "读取excel内数据失败！";
                            logger.error("message:" + message);
                            e.printStackTrace();
                        }

                    } else {
                        code = "0";
                        message = "excel文件保存失败！";
                        logger.error("message:" + message);
                    }
                } else {
                    code = "0";
                    message = "excel文件大小为0！";
                    logger.error("message:" + message);
                }

            }
        } catch (Exception e) {
            code = "0";
            message = "请求异常！";
            logger.error("message:" + message);
            e.printStackTrace();
        }
        resMap.put("code", code);
        resMap.put("message", message);
        return BasicJsonUtil.getJsonFromMap(resMap);
//        return resMap.toString();
    }


    private String getUser(String userId) {
        Map<String, String> map = new HashMap<>();
        map.put("83766167", "renjing");
        map.put("26198621", "sunyijin");
        map.put("70250663", "tanxiaoli");
        map.put("35287917", "wuxueying");
        map.put("99661752", "yinmin");
        map.put("85665973", "xuminlei");
        map.put("38922707", "weimin");
        map.put("78862320", "zhuhuifang");
        map.put("18297315", "chouqinghua");
        map.put("29126555", "liuyi2");
        map.put("56706779", "loufei");
        map.put("28132350", "zhangxiaohong");
        map.put("82088799", "zhangying");
        map.put("88159118", "pengying");
        map.put("20300553", "yangting01");
        map.put("71778219", "qiujiali");
        map.put("55939513", "zhouliting");
        map.put("13879519", "xiajing");
        map.put("58309378", "shiying");
        map.put("51109828", "jingyiming");
        map.put("67371736", "yangyi1");
        map.put("92615202", "shenyulan");
        map.put("09965957", "yuanhui");
        map.put("87231667", "jinwenyu");
        map.put("16517335", "qianjiajie");
        map.put("27288981", "yurui");
        map.put("38768628", "renyi01");
        map.put("92167207", "liuxumin");
        map.put("20056308", "xiwentin");
        map.put("78275883", "kongwei");
        map.put("66271106", "sunliang");
        map.put("13530682", "zhangxiaolin");
        map.put("08391982", "zhangxin");
        map.put("10573152", "zhangming");
        map.put("88026508", "xuzhijie");
        map.put("09722237", "yinhongliang");
        map.put("58591563", "yinming");
        map.put("85377176", "shendinghao");
        map.put("19085708", "shajunchao");
        map.put("82539332", "wangyan1");
        map.put("99993130", "hanjiajing");
        map.put("88129397", "gukanmin");
        map.put("53362968", "huangbingying");
        map.put("50039769", "zhoujue");
        map.put("87559388", "sunhuiyi01");
        map.put("26603563", "zhulinjing");
        map.put("10078303", "wengyu");
        map.put("30105665", "dengxiaoqi");
        map.put("98803375", "yanwenbin");
        map.put("73505182", "lelijuan");
        map.put("95917987", "yuli");
        map.put("93210678", "jiwenjin");
        map.put("51072705", "zhuxuedan");
        map.put("32816638", "wangqihui");
        map.put("53911313", "fanhuiyun");
        map.put("32576107", "xiefang");
        map.put("17350987", "zhouyaping");
        map.put("81619937", "tangxiaochen");
        map.put("83853762", "yaohongfei");
        map.put("96669837", "jiangaihua");
        map.put("53353706", "pangxiaochen");
        map.put("35506118", "xuchunxiao");
        map.put("16931860", "zhuyizheng");
        map.put("05259931", "zhuyu");
        map.put("71917250", "lili");
        map.put("71961772", "tangminjun");
        map.put("80379120", "shenminhua");
        map.put("23363796", "shenyu");
        map.put("53205579", "panjianying");
        map.put("38920011", "wangying");
        map.put("12712916", "tiancaorui");
        map.put("97900176", "jinyufeng");
        map.put("27168585", "chenwenhuan");
        map.put("00826590", "chenjie_01");
        map.put("93659150", "mayiying");
        map.put("31995788", "tangjue");
        map.put("81021691", "gelinyan");
        map.put("75208025", "guyanjuan");
        map.put("93730213", "huangzhijie");
        map.put("38691061", "wuxb202410");
        map.put("53322995", "zhuye");
        map.put("98207132", "jiangyun");
        map.put("65039970", "fengguobin");
        map.put("98325600", "songyinjie");
        map.put("67933650", "shenyumin");
        map.put("58639880", "jiangli");
        map.put("00571530", "qiuchunmei");
        map.put("92126822", "zhengying01");
        map.put("96838355", "luqijun");
        map.put("22530919", "chenchenyi");
        map.put("32858060", "zhangzhihua");
        map.put("55071883", "chenle");
        map.put("63669008", "yangrongrong");
        map.put("53028895", "chenjiani");
        map.put("18595683", "chenjie");
        map.put("55718878", "yaojianhua");
        map.put("12956283", "yaoxiaoyun");
        map.put("99338720", "yangzhongxiao");
        map.put("22821122", "panlifeng");
        map.put("25576535", "panjie");
        map.put("33236356", "panxiaoqing");
        map.put("18063876", "xuminghui");
        map.put("02516337", "xingyili");
        map.put("53859007", "songjinjia");
        map.put("77936103", "xuxiaojun");
        map.put("97300055", "caoyuanyi");
        map.put("36853365", "hujun");
        map.put("69173556", "jiangzhengdong");
        map.put("06306515", "jiangwenjun");
        map.put("62973295", "liuwen1");
        map.put("15596371", "wuqian");
        map.put("01133983", "liqun");
        map.put("83529566", "chenxiaoqing");
        map.put("82510596", "xiangjialiang");
        map.put("23083776", "hushengping");
        map.put("62368890", "libin");
        map.put("12656227", "wangqian");
        map.put("75255133", "yansijia");
        map.put("25196338", "zhangwenqian");
        map.put("75963802", "xuyong");
        map.put("99128093", "jinshengyue");
        map.put("39021398", "jinzhong");
        map.put("00936007", "luhongzhen");
        map.put("97723051", "chouxiaowen");
        map.put("90810671", "huyue");
        map.put("86920692", "fanneng");
        map.put("91578059", "qianmengwei");
        map.put("32891933", "chenyan");
        map.put("71076897", "chenxiang");
        map.put("88389182", "gaoqinchuan");
        map.put("15961669", "yansheng");
        map.put("18693810", "zhuhao");
        map.put("19110165", "wangjiejia");
        map.put("59862958", "tanchunyi");
        map.put("32168979", "houfengying");
        map.put("31993600", "lvying");
        map.put("73870899", "xuwenqin");
        map.put("36161511", "huxin");
        map.put("70932197", "zhangqianlu");
        map.put("81378233", "zhaoqianyingying");
        map.put("00511008", "guzhengjun");
        map.put("27691926", "yinxuan");
        map.put("62615113", "wuhaijun");
        map.put("11637613", "hanghancong");
        map.put("55336331", "dingrongqin");
        map.put("01666609", "renyi");
        map.put("91876609", "wujun");
        map.put("55539956", "wujunhua");
        map.put("61583812", "fengwenjing");
        map.put("12706278", "zhuangzhiying");
        map.put("60337270", "jiangwenjing");
        map.put("53911677", "dingweiqion");
        map.put("10796134", "liuye");
        map.put("37315668", "yeyi");
        map.put("10358736", "wuzhenhao");
        map.put("10595132", "zhangwenjing");
        map.put("92886037", "lifeng01");
        map.put("67013198", "shenxiaohua");
        map.put("86757908", "shenjingxia");
        map.put("02255239", "liufeiyan");
        map.put("21362066", "zhoufei");
        map.put("29551689", "majun");
        map.put("10909592", "shiyueyan");
        map.put("61367553", "fantingting");
        map.put("99679329", "zhuhui");
        map.put("58512118", "yejun");
        map.put("15152598", "zhangxiaohua01");
        map.put("31875103", "zhaorenjie");
        map.put("23581636", "chenmin");
        map.put("20077986", "maminwen");
        map.put("07722025", "huangyan");
        map.put("80288710", "furuizhe");
        map.put("90278331", "linzhibin01");
        map.put("03606283", "yinping");
        map.put("93768659", "maoyewei");
        map.put("37138203", "wangxiaohua");
        map.put("09331606", "wangyan");
        map.put("79778615", "guwen");
        map.put("18029322", "wanyiwen");
        map.put("16135930", "liuxiaoting");
        map.put("77983673", "zuozhen");
        map.put("20721353", "liuxiaochen");
        map.put("16399651", "wangzhenbo");
        map.put("18129259", "juyanyan");
        map.put("31737905", "yuluxi");
        map.put("97737071", "zhangyidi");
        map.put("89209601", "wengyiling");
        map.put("57927626", "jiangliying");
        map.put("67155573", "yanliang");
        map.put("98800886", "zhouminyi");
        map.put("91326202", "pangshuyue");
        map.put("99553800", "shenye");
        map.put("63915787", "wangyibin");
        map.put("00289297", "wanghuiyan");
        map.put("36021123", "wangyu1");
        map.put("97092558", "caiyaoli");
        map.put("97550958", "gaoyaming");
        map.put("27107110", "zhujiayin");
        map.put("96226987", "zhuqingchen");
        map.put("61026328", "gongjiqing");
        map.put("67361373", "qiaoshiwen");
        map.put("55335582", "huazhongyan");
        map.put("19501383", "zhangshenghao");
        map.put("51950772", "zhangli");
        map.put("78636607", "zhangxinyue01");
        map.put("12087982", "shiwei");
        map.put("56981512", "caoxianghui");
        map.put("76523375", "xieyuying");
        map.put("16180851", "jinweiling");
        map.put("78381876", "chenjiali01");
        map.put("19119161", "yuyanyan");
        map.put("97126873", "wuxiaoxian");
        map.put("19365668", "zhoujing");
        map.put("76955116", "zhangjingli01");
        map.put("23277658", "daijie");
        map.put("56951053", "shenyichao01");
        map.put("09759133", "chenqiong");
        map.put("62503303", "danghui");
        map.put("30868223", "wangjuan01");
        map.put("86171535", "huangjiyu");
        map.put("10735111", "zhoujiaxian");
        map.put("89300961", "huxiaoyu01");
        map.put("62696259", "weijuan");
        map.put("98813623", "daiguangting");
        map.put("65922021", "shenjing1");
        map.put("70301307", "wanghui01");
        map.put("09527629", "chendongfang");
        map.put("67386625", "luyijun");
        map.put("36288833", "sunzhiyi");
        map.put("69102978", "lijiayan");
        map.put("30537259", "tenglijun");
        map.put("68557378", "wangjunyi");
        map.put("51516392", "jiangguoping");
        map.put("03615879", "jinwenyi");
        map.put("83792337", "chenli");
        map.put("82693828", "weifeng");
        map.put("25806886", "wujieping");
        map.put("05691597", "xiaxinran");
        map.put("63102896", "lubing");
        map.put("66199781", "nihaitin");
        map.put("99602028", "ranyiqiu");
        map.put("51195878", "liuchen");
        map.put("33015055", "zhuolu");
        map.put("52716216", "yaojia");
        map.put("92927559", "zhujunyun");
        map.put("09891677", "caiyuntian");
        map.put("73811995", "gaojun");
        map.put("67730728", "huangweili");
        map.put("85832810", "nizhijun");
        map.put("30981553", "yechengchen");
        map.put("20812398", "shicuixiang");
        map.put("21366020", "zhuliping");
        map.put("96656767", "shachaofei");
        map.put("77380883", "panhua");
        map.put("99788181", "yuanchenlu");
        map.put("61993360", "huangli");
        map.put("72607178", "zhouyue");
        map.put("52235163", "zhangyunzhu");
        map.put("58256801", "shenjiao");
        map.put("53501533", "guzhangyi");
        map.put("62695286", "yanhuan");
        map.put("23392196", "qiaobin");
        map.put("22773537", "niqiong");
        map.put("00580696", "zhoupeihong");
        map.put("20376037", "tanghui");
        map.put("68807679", "jiangxiuqing");
        map.put("03007080", "sunlichen");
        map.put("93658020", "jijun");
        map.put("33290137", "songchunyan");
        map.put("85601992", "kangdanni");
        map.put("22358696", "kangchen");
        map.put("97172982", "zhangfeng");
        map.put("70920902", "zhanglei01");
        map.put("31029810", "xuxiaoyan1276");
        map.put("01170031", "yangwenting");
        map.put("23886793", "shenlei1");
        map.put("19602893", "panhuaqin");
        map.put("55580227", "wanghe1");
        map.put("05692860", "zhaidongjiang");
        map.put("66569903", "gehaiyan");
        map.put("28169507", "cailijun");
        map.put("15980588", "caiyanmei");
        map.put("31212090", "caihua");
        map.put("67091811", "lulin1");
        map.put("12698823", "gujialu");
        map.put("80376681", "huangxiajie");
        map.put("17751975", "liuqindi01");
        map.put("18725726", "fujiang01");
        map.put("26355611", "xueqin01");
        map.put("32770872", "huanghong01");
        map.put("08239161", "niting");
        map.put("03557837", "weijiayi");
        map.put("30220906", "zhouyuan");
        map.put("25021836", "zhuchaoyang");
        map.put("25061022", "caiwen01");
        map.put("09598721", "guhuiqun");
        map.put("91122159", "madan");
        map.put("07678008", "huangxiaoxia");
        map.put("96130562", "huayiting");
        map.put("89760058", "geyong");
        map.put("05163701", "zhaoqing01");
        map.put("37753952", "guolan");
        map.put("36577677", "jinye");
        map.put("83678561", "chenyiqing01");
        map.put("35110356", "nimingan");
        map.put("93625800", "zhangtingting");
        map.put("58933270", "zhuyuechun");
        map.put("21893630", "wangyanying");
        map.put("75213036", "luliqun");
        map.put("59600190", "taoweifen");
        map.put("50855728", "zhangzeyi");
        map.put("13381765", "xuwenting");
        map.put("18093266", "litianjiao");
        map.put("89831900", "yanghong");
        map.put("61191186", "shenying");
        map.put("35396291", "wanglili220707");
        map.put("63385372", "gongqijiu");
        map.put("79582263", "shenjing");
        map.put("99700338", "qianxuefeng");
        map.put("76731181", "louming");
        map.put("76886505", "xufeng");
        map.put("16610931", "daiying");
        map.put("50603626", "lipeijue");
        map.put("88591233", "maoyan");
        map.put("06105696", "tanghonghui");
        map.put("39026112", "puhongwen");
        map.put("17758357", "huangwenyan");
        map.put("81101802", "panganqi.sh");
        map.put("19019021", "yangyu");
        map.put("17518827", "chengjialiu");
        map.put("57060813", "zhangzhen01");
        map.put("36803203", "chenlimin");
        map.put("28660335", "xubin01");

        if (BasicStringUtil.isNullString(map.get(userId))) {
            return userId;
        } else {
            return map.get(userId);
        }
    }


    private String getAjBranch(String branchId) {
        Map<String, String> map = new HashMap<>();
        map.put("310000000", "050000");
        map.put("310735900", "051032");
        map.put("310102537", "051075");
        map.put("310784000", "055068");
        map.put("310713600", "055085");
        map.put("310763600", "055097");
        map.put("310733636", "055123");
        map.put("310733600", "055124");
        map.put("310673600", "055165");
        map.put("310683600", "055178");
        map.put("310614036", "055216");
        map.put("310613836", "055229");
        map.put("310613936", "055232");
        map.put("310735200", "055245");
        map.put("310683900", "055290");
        map.put("310783600", "055314");
        map.put("310773800", "055478");
        map.put("310613639", "055494");
        map.put("310733900", "055517");
        map.put("310733800", "055520");
        map.put("310734100", "055533");
        map.put("310734000", "055546");
        map.put("310734200", "055559");
        map.put("310734300", "055562");
        map.put("310734500", "055575");
        map.put("310704000", "055754");
        map.put("310613736", "055766");
        map.put("310613739", "055782");
        map.put("310613638", "055847");
        map.put("310613636", "055877");
        map.put("310754200", "055889");
        map.put("310733700", "056008");
        map.put("310714200", "056095");
        map.put("310653636", "056134");
        map.put("310683800", "056176");
        map.put("310613841", "056202");
        map.put("310894100", "056299");
        map.put("310734600", "056480");
        map.put("310854500", "056545");
        map.put("310735300", "056626");
        map.put("310814300", "056668");
        map.put("310753643", "056697");
        map.put("310744800", "056781");
        map.put("310100579", "056902");
        map.put("310100726", "056969");
        map.put("310843600", "059048");
        map.put("310844000", "059049");
        map.put("310814200", "059050");
        map.put("310693638", "059089");
        map.put("310693700", "059128");
        map.put("310823600", "059307");
        map.put("310794800", "059323");
        map.put("310813600", "059351");
        map.put("310804000", "059378");
        map.put("310833637", "059381");
        map.put("310833600", "059382");
        map.put("310804900", "059830");
        if (BasicStringUtil.isNullString(map.get(branchId))) {
            return branchId;
        } else {
            return map.get(branchId);
        }
    }


}
