package hdgjj.wt;

import basic.BasicFileUtil;
import basic.BasicParamString;
import basic.BasicStringUtil;
import database.DBExecuteTranMgr;
import docftp.javaclient.docClient;
import httpvardefine.ApplicationDefine;
import net.sf.json.JSONObject;
import org.apache.commons.io.FileUtils;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;
import util.linkHelpUtil;
import util.uploadFileUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class NWCheckGrrzkUpDateAction implements AjaxJsonInterface {

    private static String code = "0";
    private static String message = "转移档案失败";
    private static Logger logger = Logger.getLogger("hdgjj.wt.NWCheckGrrzkUpDateAction");
    private String urlstr = systemConfigMgr.getConfigString("wtAddr") + "/RSMemoryAction.do?action=AjaxAction&ajaxactioncode=WWCheckGrrzkUpDateAction&JsFrame=miniui&vailduserlogin=false";
    private DBExecuteTranMgr dbTranMgr = new DBExecuteTranMgr("hdgjj.wt.NWCheckGrrzkUpDateAction");


    @Override
    public boolean ajaxExecute(AjaxJsonActionItem actionItem, HttpServletRequest request, RSMemoryMgr rsMemoryMgr) {

        actionItem.response.setHeader("Access-Control-Allow-Origin", "*");
        String ajCode = "";
        Map resultMap = new HashMap();
        //根据 & 将链接转为 Map
        Map parseMapString = BasicStringUtil.getParseMapString(request.getQueryString(), "&");
        String businessCode = linkHelpUtil.getValueByUpperKey(parseMapString, "business_code");
        logger.info(businessCode);
        String field01 = linkHelpUtil.getValueByUpperKey(parseMapString, "field01");
        logger.info(field01);
        String field02 = linkHelpUtil.getValueByUpperKey(parseMapString, "field02");
        logger.info(field02);
        System.out.println("+++++++++++++++field01：" + field01 + ",business_code:" + businessCode + ",field02:" + field02);

        if (BasicStringUtil.isNotNullString(field01, businessCode, field02)) {
            //先获取是否存在案卷
            ajCode = this.dbTranMgr.getFirstSQLFieldValue("SELECT AJ_CODE FROM LOAN_MAIN_AJXX WHERE FIELD02='" + field02 + "' AND AJ_TYPE = (SELECT CODE FROM BASIC_DOC_INFO WHERE ID = (SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE = '" + businessCode + "'))");
            if (BasicStringUtil.isNotNullString(ajCode)) {
                if (PackAjxxbyAjcode(request, ajCode, field01, businessCode, field02, resultMap)) {
                    System.out.println("文件打包成功");
                } else {
                    System.out.println("文件打包失败");
                }
            }else {
                code="2";
                message = "案卷信息为空。";
            }
        } else {
            code="0";
            message = "field01/business_code/user均不能为空。";
        }

        resultMap.put("code", code);
        resultMap.put("message", message);
        actionItem.setAjaxReturnMap(resultMap);
        return false;
    }

    //通过ajcode打包对应文件
    private boolean PackAjxxbyAjcode(HttpServletRequest request, String ajCode, String field01, String businessCode, String field02, Map resultMap) {

        boolean flag=false;
        String ajType = this.dbTranMgr.getFirstSQLFieldValue("SELECT CODE FROM BASIC_DOC_INFO WHERE ID=(SELECT DOC_ID FROM BASIC_DOC_BUSINESS WHERE BUSINESS_CODE='" + businessCode + "')");
        System.out.println("-----------------------------被转移外网档案aj_code为：  " + ajCode);
        String existSql = "SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='" + ajCode + "'";

        Map ajxxMap = this.dbTranMgr.getSelectSQLFieldMap("SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + ajCode + "'");
        Map jnxxMap = null;
        jnxxMap = this.dbTranMgr.ExecuteSelectAllSQL("SELECT * FROM  WHERE AJ_CODE='" + ajCode + "'");
        String ajCodeDir = BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode);
        if (!BasicFileUtil.isExistFolder(ajCodeDir)) {
            BasicFileUtil.makeDirectory(ajCodeDir);
        }

        if (ajxxMap.size() > 0) {
            //创建案卷 ajxx 表
            if (this.createAjxx(ajxxMap, jnxxMap, ajCodeDir, businessCode, ajCode, ajType,field01)) {
                // 创建推送的文件xml  以及推送文件打包
                if (this.appendFile(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode, businessCode, ajType,field01,jnxxMap)) {
                    code = "1";
                    message = "推送文件成功";
                    this.dbTranMgr.ExecuteUpdateOnlyoneSQL("UPDATE LOAN_MAIN_AJXX SET FLAG = '9' WHERE AJ_CODE='" + ajCode + "'");
                    BasicFileUtil.deleteFolder(BasicFileUtil.getMakeFilePath(ApplicationDefine.getRootFileDefinePath(request, "temp"), ajCode + "grrzkappend"));
                    flag=true;
                } else {
                    flag=false;
                    message = "推送文件失败！";
                }
            } else {
                flag=false;
                message = "创建档案失败！";
            }
        } else {
            flag=false;
            message = "档案没有图片，不能转移，" + field01 + "，业务代码为" + businessCode + "的档案";
        }
        return flag;
    }

    //创建ajxx 的xml表
    private boolean createAjxx(Map ajxxMap, Map jnxxMap, String ajCodeDir, String businessCode, String ajCode, String ajType,String field01) {
        Element root = DocumentHelper.createElement("Grrzkcheckupdata");
        Document document = DocumentHelper.createDocument(root);
        this.writeAjxxDoc(root, ajxxMap);
        this.writeJnxxDoc(root, jnxxMap);
        String xmlPath = BasicFileUtil.getMakeFilePath(ajCodeDir, "Grrzkcheckupdata.xml");
        OutputFormat format = new OutputFormat("", true, "GB2312");
        XMLWriter writer = null;

        try {
            writer = new XMLWriter(new FileOutputStream(new File(xmlPath)), format);
            writer.write(document);
            writer.close();
        } catch (UnsupportedEncodingException var16) {
            var16.printStackTrace();
        } catch (FileNotFoundException var17) {
            var17.printStackTrace();
        } catch (IOException var18) {
            var18.printStackTrace();
        }

        String url = this.urlstr + "&mode=create&businesscode=" + businessCode + "&ajtype=" + ajType + "&ajcode=" + ajCode+ "&field01=" + field01;
        String upResult = "";

        try {
            upResult = uploadFileUtil.uploadFile(new File(xmlPath), url);
        } catch (IOException var15) {
            var15.printStackTrace();
        }

        JSONObject jsonText = JSONObject.fromObject(upResult);

        return "1".equals(jsonText.get("code").toString());
    }

    private boolean appendFile(String tempPath, String ajCode, String businessCode, String ajType,String field01,Map jnxxMap) {
        boolean bRet = false;
        String ajCodeAppendDir = BasicFileUtil.getMakeFilePath(tempPath, ajCode + "grrzkappend");
        if (!BasicFileUtil.isExistFolder(ajCodeAppendDir)) {
            BasicFileUtil.makeDirectory(ajCodeAppendDir);
        }

        Element root = DocumentHelper.createElement("scanfiles");
        Document document = DocumentHelper.createDocument(root);
        Element jnxxnoEle = root.addElement("jnxxno");
        Element batchSubmitFileNotCleanJnxxEle = root.addElement("batchSubmitFileNotCleanJnxx");
        batchSubmitFileNotCleanJnxxEle.addText("true");
        String xmlPath = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, "scanbatch.xml");
        String zipPath = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, "scanbatch.zip");
        List files = new ArrayList();
        docClient client = new docClient();
        String jnxxNo = "";
        new HashMap();
        new HashMap();
        String fileName = "";
        String docsvraddr = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");
        String docsvrport = systemConfigMgr.getConfigString("docsvrconfig.docsvrport");
        boolean connectServer = client.connectServer(docsvraddr, Integer.valueOf(docsvrport), "libo", "888888");
        if (connectServer) {
            if (client.setLocalDirectory(ajCodeAppendDir)) {
                Map jnxxMapCell = null;

                Element jnxxEle;
                for (int i = 1; i < jnxxMap.size(); ++i) {
                    jnxxEle = root.addElement("jnxx");
                    jnxxMapCell = (Map) jnxxMap.get(String.valueOf(i));
                    jnxxNo = (String) jnxxMapCell.get("JNXX_NO");
                    if (i == 1) {
                        jnxxnoEle.addText(jnxxNo);
                    } else {
                        jnxxnoEle.addText("," + jnxxNo);
                    }

                    if (!client.openDocument(ajCode, jnxxNo, 1)) {
                        message = "案卷打开失败";
                        break;
                    }

                    Map fileMap = this.dbTranMgr.ExecuteSelectAllSQL(BasicParamString.getParseString("SELECT * FROM LOAN_MAIN_FILE WHERE AJ_CODE='{:AJ_CODE}' AND JNXX_NO={:JNXX_NO} ORDER BY JNXX_NO,PAGE_NO", jnxxMapCell));

                    for (int j = 1; j < fileMap.size(); ++j) {
                        Element fileEle = jnxxEle.addElement("file");
                        Map fileMapCell = (Map) fileMap.get(String.valueOf(j));
                        fileName = client.loadFile(j);
                        if (BasicFileUtil.getFileSize(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName)) / 1024L > 1024L) {
                            System.out.println("该图片大于1024KB，需要压缩");
                            String fileType = BasicFileUtil.getFileType(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName));
                            String newFileName = BasicFileUtil.getSingleFileName("." + fileType);
                            String newFile = "";

                            try {
                                byte[] bytes = FileUtils.readFileToByteArray(new File(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName)));
                                newFile = BasicFileUtil.getMakeFilePath(ajCodeAppendDir, newFileName);
                                bytes = uploadFileUtil.compressPicForScale(bytes, 1024L, newFile);
                                FileUtils.writeByteArrayToFile(new File(newFile), bytes);
                            } catch (IOException var36) {
                                var36.printStackTrace();
                            }

                            BasicFileUtil.deleteFile(BasicFileUtil.getMakeFilePath(ajCodeAppendDir, fileName));
                            fileName = newFileName;
                        }

                        fileEle.addText(fileName);
                        files.add(fileName);
                    }
                }

                OutputFormat format = new OutputFormat("   ", true, "GB2312");
                jnxxEle = null;
                System.out.println("filePath:" + ajCodeAppendDir);
                System.out.println("zipPath:" + zipPath);
                System.out.println("files:" + files);

                try {
                    XMLWriter writer = new XMLWriter(new FileOutputStream(new File(xmlPath)), format);
                    writer.write(document);
                    files.add(xmlPath);
                    uploadFileUtil.zipFiles(ajCodeAppendDir, files, new File(zipPath));
                    writer.close();
                    if (BasicFileUtil.isExistFile(zipPath)) {
                        bRet = true;
                    }
                } catch (UnsupportedEncodingException var33) {
                    var33.printStackTrace();
                } catch (FileNotFoundException var34) {
                    var34.printStackTrace();
                } catch (IOException var35) {
                    var35.printStackTrace();
                }
            } else {
                message = "设置工作目录失败";
            }
        } else {
            message = "文档服务器连接失败！";
        }

        client.closeDocument();
        client.disConnectServer();
        if (bRet) {
            bRet = false;
            if (this.transZip(zipPath, ajCode, ajType, businessCode,field01)) {
                bRet = true;
            }
        }
        return bRet;
    }

    private void writeAjxxDoc(Element root, Map ajxxMap) {
        String ajxxSql = "INSERT INTO LOAN_MAIN_AJXX(AJ_CODE,AJ_NAME,AJ_YEAR,AJ_DATE,AJ_TYPE,AJ_BRANCH,AJ_NO,AJ_ONEEVENT,AJ_SAVETIME,AJ_DESC,AJ_FILE,AJ_JNXXPAGE,AJ_ROOM,AJ_SCANBRANCH,AJ_SCANMAN,AJ_SCANDATE,FLAG,HANDTAKE_WKBL,BOX_WKBL,BOX_DOC_POS,AJ_HREF,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11,FIELD12,FIELD13,FIELD14,FIELD15,FIELD16,FIELD17,FIELD18,FIELD19,FIELD20,FIELD21,FIELD22,FIELD23,FIELD24,FIELD25,FIELD26,FIELD27,FIELD28,FIELD29,FIELD30,BACKUP_FLAG) VALUES('{:AJ_CODE}','{:AJ_NAME}','{:AJ_YEAR}','{:AJ_DATE}','{:AJ_TYPE}','{:AJ_BRANCH}','{:AJ_NO}',{:AJ_ONEEVENT},{:AJ_SAVETIME},'{:AJ_DESC}','0',{:AJ_JNXXPAGE},'{:AJ_ROOM}','{:AJ_SCANBRANCH}','{:AJ_SCANMAN}','{:AJ_SCANDATE}',100,'{:HANDTAKE_WKBL}','{:BOX_WKBL}',{:BOX_DOC_POS},'{:AJ_HREF}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}','{:FIELD12}','{:FIELD13}','{:FIELD14}','{:FIELD15}','{:FIELD16}','{:FIELD17}','{:FIELD18}','{:FIELD19}','{:FIELD20}','{:FIELD21}','{:FIELD22}','{:FIELD23}','{:FIELD24}','{:FIELD25}','{:FIELD26}','{:FIELD27}','{:FIELD28}','{:FIELD29}','{:FIELD30}','{:BACKUP_FLAG}')";
        String parseString = BasicParamString.getParseString(ajxxSql, ajxxMap);
        Element ajxxEle = root.addElement("ajxx");
        ajxxEle.addText(parseString);
    }

    private void writeJnxxDoc(Element root, Map jnxxMap) {
        String insertJnxxSql = "INSERT INTO (AJ_CODE,JNXX_NO,ITEM_ORDER,AJ_YEAR,AJ_TYPE,AJ_BRANCH,AJ_ONEEVENT,JNXX_DATE,JNXX_DOCNO,JNXX_TITLE,JNXX_PAPER,JNXX_DESC,JNXX_PAGES,JNXX_PAGESNO,DOC_FLAG,IMAGE_FLAG,PROCESS_FLAG,MODIFY_FLAG,MODIFY_MAN,FIELD01,FIELD02,FIELD03,FIELD04,FIELD05,FIELD06,FIELD07,FIELD08,FIELD09,FIELD10,FIELD11) VALUES('{:AJ_CODE}',{:JNXX_NO},{:ITEM_ORDER},'{:AJ_YEAR}','{:AJ_TYPE}','{:AJ_BRANCH}',{:AJ_ONEEVENT},'{:JNXX_DATE}','{:JNXX_DOCNO}','{:JNXX_TITLE}',{:JNXX_PAPER},'{:JNXX_DESC}',{:JNXX_PAGES},{:JNXX_PAGESNO},{:DOC_FLAG},{:IMAGE_FLAG},{:PROCESS_FLAG},{:MODIFY_FLAG},'{:MODIFY_MAN}','{:FIELD01}','{:FIELD02}','{:FIELD03}','{:FIELD04}','{:FIELD05}','{:FIELD06}','{:FIELD07}','{:FIELD08}','{:FIELD09}','{:FIELD10}','{:FIELD11}')";

        for (int i = 1; i < jnxxMap.size(); ++i) {
            Element jnxxEle = root.addElement("jnxx");
            String parseString = BasicParamString.getParseString(insertJnxxSql, (Map) jnxxMap.get(String.valueOf(i)));
            jnxxEle.addText(parseString);
        }

    }

    //传输压缩包
    private boolean transZip(String zipPath, String ajCode, String ajType, String businessCode,String field01) {
        boolean bRet = false;
        String url = this.urlstr + "&mode=append&businesscode=" + businessCode + "&ajtype=" + ajType + "&ajcode=" + ajCode+ "&field01=" + field01;
        String upResult = "";

        try {
            upResult = uploadFileUtil.uploadFile(new File(zipPath), url);
        } catch (IOException var9) {
            var9.printStackTrace();
        }

        JSONObject jsonText = JSONObject.fromObject(upResult);

        if ("1".equals(jsonText.get("code").toString())) {
            bRet = true;
        } else {
            bRet = false;
        }

        return bRet;
    }
}
