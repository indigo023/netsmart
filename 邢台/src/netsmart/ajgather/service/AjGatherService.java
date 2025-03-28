package netsmart.ajgather.service;

import basic.BasicFileUtil;
import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteMgr;
import docftp.docServerConfig;
import docftp.javaclient.docClient;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import rsmemory.RSMemoryMgr;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AjGatherService {

    private static docClient connectClient() {
        docClient client = new docClient();

        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

        boolean connectFlag = client.connectServer(ip, port, "libo", "8080");
        if (connectFlag) {
            return client;
        } else {
            return null;
        }
    }

    public static Map<String, Object> getDocInfo(String ajCode, String dirName) {

        Map<String, Object> result = new HashMap<String, Object>();

        List<Map<String, String>> jnxxs = DBExecuteMgr.ExecuteSelectAllSQL2List("select JNXX_TITLE,JNXX_NO from  where aj_code = '" + ajCode + "' order by ITEM_ORDER,JNXX_NO");
        List<Map<String, String>> files = DBExecuteMgr.ExecuteSelectAllSQL2List("select JNXX_NO,FILE_DESC,FILE_NAME,PAGE_NO from loan_main_file where aj_code = '" + ajCode + "' ORDER BY JNXX_NO,PAGE_NO");

        docClient client = new docClient();

        String ip = docServerConfig.getConfigString("svrAddr");
        int port = BasicNumberUtil.getNumber(docServerConfig.getConfigString("svrPort"));

        boolean connectFlag = client.connectServer(ip, port, "libo", "8080");
        if (!connectFlag) {
            result.put("flag", false);
            return result;
        }
        for (int i = 0; i < files.size(); i++) {
            Map<String, String> item = files.get(i);

            downloadFile(client, ajCode, item.get("JNXX_NO"), item.get("FILE_NAME"), Integer.parseInt(item.get("PAGE_NO")), getRootPath() + File.separator + "temp" + File.separator + dirName);
        }
        client.disConnectServer();
        Map<String, Object> data = new HashMap<String, Object>();

        data.put("jnxxs", jnxxs);
        data.put("files", files);
        result.put("flag", true);
        result.put("data", data);

        return result;
    }

    public static Map<String, Object> getJnxxs(String ajCode) {

        Map<String, Object> result = new HashMap<String, Object>();

        List<Map<String, String>> jnxxs = DBExecuteMgr.ExecuteSelectAllSQL2List("select JNXX_TITLE,JNXX_NO, FILE_NUM from  where aj_code = '" + ajCode + "' order by ITEM_ORDER,JNXX_NO");

        Map<String, Object> data = new HashMap<String, Object>();

        data.put("jnxxs", jnxxs);
        result.put("flag", true);
        result.put("data", data);

        return result;
    }

    public static Map<String, Object> getFilesByJnxxNo(String ajCode, String jnxxNo) {
        boolean retFlag = true;
        Map<String, Object> result = new HashMap<String, Object>();

        List<Map<String, String>> data = DBExecuteMgr.ExecuteSelectAllSQL2List("select FILE_DESC,FILE_NAME,PAGE_NO from loan_main_file where JNXX_NO = '" + jnxxNo + "' and aj_code = '" + ajCode + "' ORDER BY JNXX_NO,PAGE_NO");

        String pageNo = "";
        String fileName = "";
        String destPath = BasicFileUtil.getMakeFilePath(getRootPath(), "temp", ajCode, jnxxNo);
        if (!BasicFileUtil.isExistFolder(destPath)) {
            if (!BasicFileUtil.makeDirectory(destPath)) {
                System.out.println("目录创建失败了！");
                retFlag = false;
            }
        }

        docClient client = connectClient();
        if (client != null) {
            for (Map mapAjxxFileMap : data) {
                pageNo = (String) mapAjxxFileMap.get("PAGE_NO");
                fileName = (String) mapAjxxFileMap.get("FILE_NAME");
                if (!downloadFileByPageNo(client, ajCode, jnxxNo, fileName, Integer.valueOf(pageNo), destPath)) {
                    System.out.println("文件下载失败了！ajCode：" + ajCode + ";jnxxNo:" + jnxxNo + ";pageNo:" + pageNo);
                    retFlag = false;
                }
            }
        }


        result.put("flag", retFlag);
        result.put("data", data);
        return result;
    }

    public static boolean downloadFileByPageNo(docClient client, String ajCode, String jnxxNo, String fileName, int pageNo, String destPath) {
        boolean downFlag = false;
        if (client.openDocument(ajCode, jnxxNo, 1)) {
            if (client.setLocalDirectory(destPath)) {
                downFlag = client.loadFile(pageNo, fileName);
                String newFileName = client.loadFile(pageNo);
                if (downFlag) {
                    System.out.println("下载成功！");
                } else {
                    System.out.println("下载失败！");
                }
            } else {
                System.out.println("------设置工作路径失败！");
            }
        } else {
            System.out.println("------打开文档失败！");
        }
        client.closeDocument();

        return downFlag;
    }

    public static void downloadFile(docClient client, String ajCode, String jnxxNo, String fileName, int pageNo, String destPath) {
        if (client.openDocument(ajCode, jnxxNo, 1)) {
            if (client.setLocalDirectory(destPath)) {
                boolean downFlag = client.loadFile(pageNo, fileName);
                String newFileName = client.loadFile(pageNo);
                if (downFlag) {
                    System.out.println("下载成功！");
                    //增加水印


                    String filepath = BasicFileUtil.getMakeFilePath(destPath, fileName);

//                    String syPdfFileName="sy"+fileName;
//                    String syPdfFilePath=BasicFileUtil.getMakeFilePath(destPath, syPdfFileName);

                    String sy = systemConfigMgr.getConfigString("shuiYin");

//                    if (fileName.endsWith(".pdf") || fileName.endsWith(".PDF")) {
//                        BufferedOutputStream bos;
//                        BasicFileUtil.renameFile(filepath,syPdfFilePath);
//                        try {
//                            bos = new BufferedOutputStream(new FileOutputStream(new File(filepath)));
//
//                            try {
//                                addFileSyUtil.setWatermark(bos, syPdfFilePath, sy);
//                            } catch (DocumentException e) {
//                                e.printStackTrace();
//                            } catch (IOException e) {
//                                e.printStackTrace();
//                            }
//                        } catch (FileNotFoundException e) {
//                            e.printStackTrace();
//                        }
//
//                    } else
                        if (fileName.endsWith(".jpg") || fileName.endsWith(".JPG") || fileName.endsWith(".jpeg") || fileName.endsWith(".JPEG") || fileName.endsWith(".png")
                            || fileName.endsWith(".PNG")) { //图片
                        addFileSyUtil.ImageByText(sy, filepath, filepath, -35);

                    }


                } else {
                    System.out.println("下载失败！");
                }
            } else {
                System.out.println("------设置工作路径失败！");
            }
        } else {
            System.out.println("------打开文档失败！");
        }
        client.closeDocument();
    }






    /**
     * 获取ROOT根路径
     *
     * @return
     */
    public static String getRootPath() {
        String classpath = AjGatherService.class.getClassLoader().getResource("/").getPath();
        return BasicFileUtil.getFileParent(BasicFileUtil.getFileParent(classpath));
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> mergeAdd(String jsonData, HttpServletRequest request) {
        Map<String, Object> data = JSONObject.fromObject(jsonData);

        Map<String, Object> resultMap = new HashMap<String, Object>();
        boolean flag = true;
        String msg = "成功完成";

        RSMemoryMgr mainRsMgr = null;
        if (BasicStringUtil.isNotNullString((String) data.get("rsmemoryname"))) {
            mainRsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(request.getSession(), (String) data.get("rsmemoryname"));
        }

        if (mainRsMgr != null) {

            if (mainRsMgr.addRow(data)) {

                System.out.println(data);
                Object object = data.get("children");
                if (object != null) {
                    RSMemoryMgr childRsMgr = null;
                    List<Map<String, Object>> children = (List<Map<String, Object>>) object;

                    int JNXX_NO = 100000;

                    for (Map<String, Object> child : children) {
                        if (childRsMgr == null && BasicStringUtil.isNotNullString((String) child.get("rsmemoryname"))) {
                            childRsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(request.getSession(), (String) child.get("rsmemoryname"));
                        }

                        if (childRsMgr != null) {
                            String t = BasicParamString.getParseString(JSONObject.fromObject(child).toString(), data);
                            child = JSONObject.fromObject(t);
                            child.put("JNXX_NO", String.valueOf(JNXX_NO++));
                            System.out.println(child);
                            if (childRsMgr.addRow(child)) {
                                System.out.println(child);
                            } else {
                                msg = "child新增失败" + t;
                                flag = false;
                                break;
                            }
                        } else {
                            msg = "childRsMgr为空【" + child.get("rsmemoryname") + "】";
                            flag = false;
                            break;
                        }
                    }
                }
            } else {
                msg = "main新增失败" + jsonData;
                flag = false;
            }
        } else {
            msg = "mainRsMgr为空【" + data.get("rsmemoryname") + "】";
            flag = false;
        }

        if (flag) {
            String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
            String next = "/scandoc/exe-scanCtaisDocument.jsp?usercode=" + userCode + "&syscode=dsm&rsmemoryname={:rsmemoryname}&backrsmemoryname={:rsmemoryname}&selectrsmemoryrow={:rownumber}&selectrsmemoryname={:rsmemoryname}&ajcode={:AJ_CODE}&ajname={:AJ_NAME}&openmode=1";
            next = BasicParamString.getParseString(next, data);
            resultMap.put("nextUrl", next);
        }

        resultMap.put("excuteAction", flag);
        resultMap.put("message", msg);

        return resultMap;

    }

}
