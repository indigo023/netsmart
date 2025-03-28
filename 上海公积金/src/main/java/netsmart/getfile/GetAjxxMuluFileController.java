package netsmart.getfile;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import net.sf.json.JSONArray;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping({"/netsmart/getfile/GetAjxxMuluFileController"})
public class GetAjxxMuluFileController {
    private final Logger logger = Logger.getLogger(GetAjxxMuluFileController.class.getName());

    @RequestMapping({"/getAjxxMulu"})
    @ResponseBody
    public String getAjxxMulu(HttpServletRequest request, Model model) {
        String ajCode = request.getParameter("AJ_CODE");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        Map allMap = dbTran.ExecuteSelectAllSQL("select aj_code,jnxx_no,jnxx_title,item_order from loan_main_jnxx where aj_code = '" + ajCode + "'");
        List<Map<Object, Object>> list = new ArrayList();
        docClient client = getDocClient();
        if (client != null) {
            if (allMap.size() > 1)
                for (int i = 1; i < allMap.size(); i++) {
                    Map<Object, Object> tempMap = new HashMap<>();
                    tempMap = (Map<Object, Object>)allMap.get(String.valueOf(i));
                    String jnxxTitle = (String)tempMap.get("JNXX_TITLE");
                    try {
                        jnxxTitle = URLEncoder.encode(jnxxTitle, "utf-8");
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                    tempMap.put("jnxxTitle", jnxxTitle);
                    String fileNum = dbTran.getFirstSQLFieldValue("SELECT COUNT(1) FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "' AND JNXX_NO=" + tempMap.get("JNXX_NO"));
                    tempMap.put("fileNum", fileNum);
                    String fileName = dbTran.getFirstSQLFieldValue("select file_name from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no = " + tempMap.get("JNXX_NO") + " and page_no =1");
                    if (BasicStringUtil.isNotNullString(fileName)) {
                        String filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", ajCode, (String)tempMap.get("JNXX_NO"));
                        if (BasicFileUtil.makeDirectory(filePath)) {
                            client.setLocalDirectory(filePath);
                            if (client.openDocument(ajCode, (String)tempMap.get("JNXX_NO"), 1)) {
                                String loadFile = client.loadFile(1);
                                tempMap.put("FILE_PATH", BasicFileUtil.getMakeFilePath("temp", ajCode, (String)tempMap.get("JNXX_NO"), loadFile));
                                this.logger.info("1文件下载成功！" + BasicFileUtil.getMakeFilePath("temp", ajCode, (String)tempMap.get("JNXX_NO"), loadFile));
                                client.closeDocument();
                            } else {
                                this.logger.info("开文档服务失败了！" + client.getMessage());
                            }
                        } else {
                            this.logger.error("创建临时目录失败了filePath:" + filePath);
                        }
                    } else {
                        this.logger.info("该目录下无文件");
                    }
                    list.add(tempMap);
                }
            client.disConnectServer();
        } else {
            this.logger.error("文档服务连接失败！");
        }
        JSONArray obj = JSONArray.fromObject(list);
        return obj.toString();
    }

    @RequestMapping({"/getAjxxMuluFile"})
    @ResponseBody
    public String getAjxxMuluFile(HttpServletRequest request, Model model) {
        String ajCode = request.getParameter("AJ_CODE");
        String jnxxNo = request.getParameter("jnxxNo");
        DBExecuteTranMgr dbTran = new DBExecuteTranMgr();
        List<Map<Object, Object>> list = new ArrayList();
        docClient client = getDocClient();
        if (client != null) {
            Map allFileMap = dbTran.ExecuteSelectAllSQL("select page_no,file_Name from loan_main_file where aj_code ='" + ajCode + "' and jnxx_no = " + jnxxNo + " ");
            if (allFileMap.size() > 1) {
                String filePath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", ajCode, jnxxNo);
                if (BasicFileUtil.makeDirectory(filePath)) {
                    client.setLocalDirectory(filePath);
                    if (client.openDocument(ajCode, jnxxNo, 1)) {
                        for (int j = 1; j < allFileMap.size(); j++) {
                            Map<Object, Object> tempMap = new HashMap<>();
                            Map<Object, Object> tempFileMap = new HashMap<>();
                            tempFileMap = (Map<Object, Object>)allFileMap.get(String.valueOf(j));
                            String pageNo = (String)tempFileMap.get("PAGE_NO");
                            String loadFile = client.loadFile(Integer.valueOf(pageNo).intValue());
                            if (BasicStringUtil.isNotNullString(loadFile)) {
                                tempMap.put("FILE_PATH", BasicFileUtil.getMakeFilePath("temp", ajCode, jnxxNo, loadFile));
                                tempMap.put("FILE_NAME", loadFile);
                                list.add(tempMap);
                                this.logger.info("2文件下载成功！" + BasicFileUtil.getMakeFilePath("temp", ajCode, jnxxNo, loadFile));
                            } else {
                                this.logger.error("下载文件失败了！message:" + client.getMessage());
                            }
                        }
                        client.closeDocument();
                    } else {
                        this.logger.info("开文档服务失败了！" + client.getMessage());
                    }
                } else {
                    this.logger.error("创建临时目录失败了filePath:" + filePath);
                }
            }
            client.disConnectServer();
        } else {
            this.logger.error("文档服务连接失败！");
        }
        JSONArray obj = JSONArray.fromObject(list);
        return obj.toString();
    }

    private docClient getDocClient() {
        docClient client = new docClient();
        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));
        this.logger.info("ip:" + ip + ",port:" + port);
        return client.connectServer(ip, port, "libo", "888888") ? client : null;
    }

    private static String getRootPath() {
        String classpath = GetAjxxMuluFileController.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }
}
