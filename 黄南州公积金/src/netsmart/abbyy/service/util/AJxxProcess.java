package netsmart.abbyy.service.util;

import basic.BasicDateUtil;
import database.DBExecuteMgr;
import docftp.javaclient.docClient;
import storeMgr.doccreate.docAjxxJnxxCreateUtil;
import systemconfig.systemConfigMgr;

import java.util.HashMap;
import java.util.Map;

public class AJxxProcess {
    private String ajCode;

    private String userCode;

    private String businessCode;

    private String jnxxNo;

    private String filePath;

    public static void main(String[] args) {
        String filePath = "F:/Projects/abbyy/webapps/ROOT/temp/202006122042595049F9N.jpg";
        String fileName = filePath.substring(filePath.lastIndexOf("/") + 1);
        System.out.println(fileName);
        System.out.println(filePath.substring(0, filePath.lastIndexOf("/") + 1));
    }

    public AJxxProcess(String ajCode, String userCode, String businessCode, String jnxxNo, String filePath) {
        this.ajCode = ajCode;
        this.userCode = userCode;
        this.businessCode = businessCode;
        this.jnxxNo = jnxxNo;
        this.filePath = filePath;
    }

    public boolean appendFileUtil(String ajCode, String jnxxNo, String filePath, String fileName) {
        boolean flag = false;
        docClient client = new docClient();
        boolean connectServer = client.connectServer(systemConfigMgr.getConfigString("docsvrconfig.docsvraddr"), Integer.valueOf(systemConfigMgr.getConfigString("docsvrconfig.docsvrport")).intValue(), "libo", "888888");
        if (connectServer) {
            client.setLocalDirectory(filePath);
            if (client.openDocument(ajCode, jnxxNo, 1)) {
                if (client.appendFile(fileName)) {
                    flag = true;
                } else {
                    System.out.println("文件上传失败:" + client.getMessage());
                    flag = false;
                }
            } else {
                System.out.println("打开案卷失败:" + client.getMessage());
                flag = false;
            }
            client.closeDocument();
        } else {
            System.out.println("文档服务连接失败:" + client.getMessage());
            flag = false;
        }
        client.disConnectServer();
        return flag;
    }

    public boolean createAjxxAndJnxx() {
        Map<String, String> dataMap = new HashMap<>();
        String tempBranch = DBExecuteMgr.getFirstSQLFieldValue("SELECT BRANCH_CODE FROM USERS WHERE NAME='" + this.userCode + "' ");
        dataMap.put("AJ_CODE", this.ajCode);
        dataMap.put("AJ_NAME", "OCR识别文件建立的案卷");
        dataMap.put("user", this.userCode);
        dataMap.put("mode", "scan");
        dataMap.put("AJ_SCANMAN", this.userCode);
        dataMap.put("AJ_BRANCH", tempBranch);
        dataMap.put("AJ_SCANBRANCH", tempBranch);
        dataMap.put("FLOW_CODE", this.userCode);
        dataMap.put("AJ_DATE", BasicDateUtil.getCurrentDateString());
        dataMap.put("BUSINESS_CODE", this.businessCode);
        dataMap.put("FIELD01", this.ajCode);
        dataMap.put("FIELD02", BasicDateUtil.getCurrentDateString());
        dataMap.put("FIELD03", this.businessCode);
        dataMap.put("FIELD04", "");
        dataMap.put("FIELD05", "");
        dataMap.put("FIELD06", "");
        dataMap.put("FIELD07", "");
        dataMap.put("FIELD08", "");
        docAjxxJnxxCreateUtil ajxxJnxx = new docAjxxJnxxCreateUtil(null);
        boolean flag = ajxxJnxx.createDocument(this.businessCode, dataMap, null);
        System.out.println("******************");
        System.out.println(ajxxJnxx.getMessage());
        return flag;
    }

    public boolean excute() {
        boolean flag = true;
        String checkSql = "SELECT * FROM LOAN_MAIN_AJXX WHERE AJ_CODE='" + this.ajCode + "' ";
        if (!DBExecuteMgr.isExistsData(checkSql))
            flag = createAjxxAndJnxx();
        if (flag) {
            String fileName = this.filePath.substring(this.filePath.lastIndexOf("/") + 1);
            String path = this.filePath.substring(0, this.filePath.lastIndexOf("/") + 1);
            flag = appendFileUtil(this.ajCode, this.jnxxNo, path, fileName);
        }
        return flag;
    }

    public String toString() {
        return "【ajCode=" + this.ajCode + ",userCode=" + this.userCode + ",businessCode=" + this.businessCode + ",jnxxNo=" + this.jnxxNo + ",filePath=" + this.filePath + "】";
    }
}
