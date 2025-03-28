package ajax;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import httpvardefine.RequestDefine;
import org.apache.log4j.Logger;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import sun.misc.BASE64Encoder;
import weblogic.utils.encoders.BASE64Decoder;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AppendAjxxFileAction implements AjaxJsonInterface {
    private final Logger logger = Logger.getLogger(AppendAjxxFileAction.class.getName());

    @Override
    public boolean ajaxExecute(AjaxJsonActionItem ajaxJsonActionItem, HttpServletRequest httpServletRequest, RSMemoryMgr rsMemoryMgr) {
        ajaxJsonActionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        ajaxJsonActionItem.response.setContentType("text/html;charset=UTF-8");
        System.out.println("==========================================进入AppendAjxxFileAction");
        Map map = new HashMap<String, Object>();
        //获取参数信息
        String ywlxdm = RequestDefine.getParameterFromMutiRequest(httpServletRequest, "YWLXDM"); //业务类型代码
        String ywlsh = RequestDefine.getParameterFromMutiRequest(httpServletRequest, "YWLSH"); //业务流水号
        String wjlxdm = RequestDefine.getParameterFromMutiRequest(httpServletRequest, "WJLXDM"); //文件类型代码
        String wjbase = RequestDefine.getParameterFromMutiRequest(httpServletRequest, "WJBASE"); //BASE64
        if (BasicStringUtil.isNotNullString(ywlxdm, ywlsh, wjlxdm, wjbase)) {
            String timeStr1 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            //temp路径下创建当天日期文件夹
            String dirPath=BasicFileUtil.getMakeFilePath(getRootTempPath(), BasicDateUtil.getCurrentDateString());
            BasicFileUtil.makeDirectory(dirPath);
            //pdf文件保存完整路径
            String filePath = BasicFileUtil.getMakeFilePath(dirPath,ywlxdm+"-"+wjlxdm+"-"+timeStr1 + ".pdf") ;
            if (!str2File(wjbase, filePath)) {
                map.put("message", "上传失败，base64转pdf失败，请检查");
                map.put("code", 0);
                logger.error("警告：base64转pdf失败，请检查");
                ajaxJsonActionItem.setAjaxReturnMap(map);
                return true;
            }

            boolean uploadFlag =false;
            File file = new File(filePath);
            if (file.exists() && file.length() > 0L) {
                DBExecuteTranMgr tranMgr = new DBExecuteTranMgr();
                String sql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + ywlxdm + "')) AND FIELD01 = '" + ywlsh + "'  ";
                Map fieldMap = tranMgr.getSelectSQLFieldMap(sql);
                fieldMap.put("MATERIAL_NAME", wjlxdm);
                if (fieldMap.size() >= 1) {
                    if (tranMgr.beginTran()){
                        if (insertJnxx(tranMgr, fieldMap)) {
                            //上传pdf
                            logger.info("==============================57" + String.valueOf(fieldMap.get("AJ_CODE")) + "=======" + String.valueOf(fieldMap.get("JNXX_NO")));
                            AppendAjxxFileAction appendAjxxFileAction = new AppendAjxxFileAction();
                            if (appendAjxxFileAction.uploadPdf(String.valueOf(fieldMap.get("AJ_CODE")), String.valueOf(fieldMap.get("JNXX_NO")), filePath)) {
                                map.put("message", "上传成功");
                                map.put("code", 1);
                                uploadFlag=true;
                            }
                        }
                        if (uploadFlag){
                            tranMgr.commitTran();
                        }else {
                            tranMgr.rollbackTran();
                        }
                    }

                } else {
                    map.put("message", "不存在档案信息!");
                    map.put("code", 0);
                    logger.error("警告：请检查档案信息是否存在");
                }
            } else {
                map.put("message", "pdf上传失败");
                map.put("code", 0);
                logger.error("警告：pdf上传失败");
            }
        } else {
            map.put("message", "上传失败，参数不能为空，请检查参数");
            map.put("code", 0);
            logger.error("警告：上传失败，参数不能为空，请检查参数");
        }
        ajaxJsonActionItem.setAjaxReturnMap(map);
        return true;
    }

    public boolean uploadPdf(String ajCode, String jnxxNo, String filePath) {
        boolean flag = false;
        String name = "libo";
        String passwd = "888888";
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = Integer.parseInt(docServerConfig.getConfigString("svrPort"));
        int mode = docClient.DOC_ONE_MODE;
        docClient client = new docClient();
        if (client.connectServer(ip, port, name, passwd)) {
            //连接成功
            if (appendFileNoDir(client, ajCode, jnxxNo, mode, filePath)) {
                flag = true;
            } else {
                flag = false;
            }
        } else {
            flag = false;
            logger.error("连接文件服务失败，请检查配置");
        }
        return flag;
    }

    /**
     * @param client 连接
     * @param ajCode 案卷code
     * @param jnxxNo 卷内编号
     * @param mode   读写模式
     * @return
     */
    public boolean appendFileNoDir(docClient client, String ajCode, String jnxxNo, int mode, String filePath) {
        boolean flag = false;
        logger.info("ajCode：" + ajCode + "jnxxNo:" + jnxxNo + "mode:" + mode);
        if (client.openDocument(ajCode, jnxxNo, mode)) {
            if (client.appendFile(filePath)) {
                logger.info("文件上传成功" + client.getMessage());
                flag = true;
            } else {
                logger.error("文件上传失败" + client.getMessage());
            }
            client.closeDocument();
        } else {
            logger.error("打开案卷失败" + client.getMessage());
        }
        return flag;
    }

    /**
     * @return 返回系统ROOT下temp路径
     */
    public static String getRootTempPath() {
        String classpath = AppendAjxxFileAction.class.getClassLoader().getResource("/").getPath();
        String rootPath = BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
        return BasicFileUtil.getMakeStandardFilePath(rootPath, "temp");

    }


    public boolean insertAjxx(DBExecuteTranMgr tranMgr, Map fieldMap) {
        boolean flag = false;
        return flag;
    }

    /**
     * 插入目录表
     *
     * @param tranMgr  数据库连接
     * @param fieldMap 案卷档案map
     * @return
     */
    public boolean insertJnxx(DBExecuteTranMgr tranMgr, Map fieldMap) {
        boolean flag = false;
        String sql = "SELECT MAX(ITEM_ORDER)+1 AS ITEM_ORDER,MAX(JNXX_NO)+1 AS JNXX_NO FROM  WHERE AJ_CODE = '" + fieldMap.get("AJ_CODE") + "'";
        Map map = tranMgr.getSelectSQLFieldMap(sql);
        String timeStr1 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String insertSql = "INSERT INTO  (AJ_CODE,AJ_TYPE,AJ_YEAR,AJ_BRANCH,JNXX_DATE,ITEM_ORDER,JNXX_TITLE,JNXX_NO,MATERIAL_NAME) VALUES ('" + fieldMap.get("AJ_CODE") + "','" + fieldMap.get("AJ_TYPE") + "','" + fieldMap.get("AJ_YEAR") + "','" + fieldMap.get("AJ_BRANCH") + "','" + timeStr1 + "','" + map.get("ITEM_ORDER") + "','测试标题','" + map.get("JNXX_NO") + "','" + fieldMap.get("MATERIAL_NAME") + "') ";
        if (tranMgr.ExecuteUpdateOnlyoneSQL(insertSql)) {
            flag = true;
            logger.info("AJ_CODE为:" + fieldMap.get("AJ_CODE") + "--JNXX_NO为：" + map.get("JNXX_NO") + " 下的目录插入成功");
            fieldMap.put("JNXX_NO", map.get("JNXX_NO"));
        } else {
            logger.info("AJ_CODE为:" + fieldMap.get("AJ_CODE") + "--JNXX_NO为：" + map.get("JNXX_NO") + " 下的目录插入失败");
            flag = false;
        }
        return flag;
    }


    /**
     * @Description :  文件与base64的互相转换操作
     * @Author : mabo
     */
    public static String file2Str(String filePath) {

        //定义输出流对象
        InputStream in = null;
        byte[] data = null;
        // 读取文件字节数组
        try {
            in = new FileInputStream(filePath);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                assert in != null;
                in.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // 对字节数组Base64编码
        BASE64Encoder encoder = new BASE64Encoder();
        // 返回 Base64 编码过的字节数组字符串
        assert data != null;
        return encoder.encode(data);
    }

    /**
     * @Description :  文件与base64的互相转换操作
     * @Author : mabo
     */
    public static boolean str2File(String base64FileStr, String filePath) {

        // 数据为空
        if (base64FileStr == null) {
            return false;
        }
        //判断文件夹是否存在
        File outputFile = new File(filePath);
        File fileP = outputFile.getParentFile();
        if (!fileP.exists() && !fileP.mkdirs() && !fileP.mkdir()) {
            throw new IllegalArgumentException("创建文件目录失败");
        }
        BASE64Decoder decoder = new BASE64Decoder();
        OutputStream out = null;
        try {
            // Base64解码,对字节数组字符串进行Base64解码并生成文件
            byte[] byt = decoder.decodeBuffer(base64FileStr);
            for (int i = 0, len = byt.length; i < len; ++i) {
                // 调整异常数据
                if (byt[i] < 0) {
                    byt[i] += 256;
                }
            }
            InputStream input = new ByteArrayInputStream(byt);
            // 生成指定格式的文件
            out = new FileOutputStream(filePath);
            byte[] buff = new byte[1024];
            int len;
            while ((len = input.read(buff)) != -1) {
                out.write(buff, 0, len);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                assert out != null;
                out.flush();
                out.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return true;
    }

    public static void main(String[] args) {
        // System.out.println(file2Str("C:\\Users\\Admin\\Desktop\\李小港-文档\\档案流程文档\\档案配置操作.pdf"));
        AppendAjxxFileAction appendAjxxFileAction = new AppendAjxxFileAction();
        appendAjxxFileAction.uploadPdf("BF2021000178100010", "4392", "C:\\Users\\Admin\\Desktop\\李小港-文档\\pdf文件20230321175022.pdf");
        /*str2File(base64,"C:\\Users\\Admin\\Desktop\\李小港-文档\\337.pdf");*/
        //String timeStr1= LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        //System.out.println(timeStr1);

    }
}
