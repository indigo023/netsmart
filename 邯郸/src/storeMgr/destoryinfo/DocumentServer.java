package storeMgr.destoryinfo;

import basic.BasicUtil;
import docftp.javaclient.docClient;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.XMLConfiguration;
import org.apache.commons.lang.SystemUtils;
import org.apache.xpath.XPathAPI;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import systemconfig.systemConfigMgr;

import javax.xml.transform.TransformerException;
import java.util.HashMap;
import java.util.Map;

public class DocumentServer {
    private boolean _$6 = false;

    private docClient _$3 = new docClient();

    private String _$1 = systemConfigMgr.getConfigString("docsvrconfig.docsvraddr");

    private int _$2 = BasicUtil.getNumber(systemConfigMgr.getConfigString("docsvrconfig.docsvrport"));

    public String Path = systemConfigMgr.getConfigString("system.tmppath");

    public static final int READ_ONLY_PATTERN = 0;

    public static final int OPEN_MODIFY_PATTERN = 1;

    public static final int OPEN_EXCLUSIVE_PATTERN = 2;

    public static final int CREATE_PATTERN = 3;

    private int _$4;

    private int _$5;

    public docClient getClient() {
        return this._$3;
    }

    public String getPath() {
        return this.Path;
    }

    public void setPath(String paramString) {
        this.Path = paramString;
    }

    public String getIpAdress() {
        return this._$1;
    }

    public void setIpAdress(String paramString) {
        this._$1 = paramString;
    }

    public int getPort() {
        return this._$2;
    }

    public void setPort(int paramInt) {
        this._$2 = paramInt;
    }

    public boolean connect() {
        this._$6 = this._$3.connectServer(this._$1, this._$2, "libo", "888888");
        System.out.println("this.isConnect:" + this._$6);
        if (this._$6 == false) {
            System.out.println("连接服务器失败！");
            String str = this._$3.getMessage();
            System.out.println("错误信息：" + str);
            return false;
        }
        return true;
    }

    public boolean isErr(long paramLong) {
        if (paramLong < 1L) {
            String str = getLastError();
            System.out.println("错误信息：" + str);
            return false;
        }
        return true;
    }

    public boolean setLocalFolder() {
        return this._$3.setLocalDirectory(this.Path);
    }

    public void disConnect() {
        this._$3.disConnectServer();
        this._$4 = 0;
    }

    public boolean openDocument(String paramString1, String paramString2, String paramString3, String paramString4, int paramInt) {
        return this._$3.openDocument(paramString4, paramString3, paramInt);
    }

    public String getLastError() {
        return this._$3.getMessage();
    }

    public void closeDocument() {
        this._$3.closeDocument();
        this._$5 = 0;
    }

    public boolean loadFile(int paramInt, String paramString) {
        return this._$3.loadFile(paramInt, paramString);
    }

    public int getMaxPage() {
        return this._$3.getDocumentMaxPage();
    }

    public boolean getDocumentInfo(String paramString) {
        return this._$3.getDocumentInfo(paramString);
    }

    public boolean isConnect() {
        return this._$6;
    }

    public void setConnect(boolean paramBoolean) {
        this._$6 = paramBoolean;
    }

    public boolean deleteFile(int paramInt) {
        return this._$3.deleteFile(paramInt);
    }

    public Map LoadFileFromServer(String paramString1, String paramString2, int paramInt) {
        if (this._$6 == false) {
            System.out.println("文档服务已经断开！");
            return null;
        }
        if (openDocument("0001", "002", paramString2, paramString1, 1) == false)
            return null;
        if (getDocumentInfo("docinfo.xml") == false) {
            closeDocument();
            return null;
        }
        Map map;
        if ((map = ReaderDocFileInfo(String.valueOf(this.Path) + "docinfo.xml", paramInt)) == null) {
            closeDocument();
            return null;
        }
        String str1 = (String)map.get("file_Name");
        String str2;
        if ((str2 = (String)map.get("file_Desc")) != null) {
            if (loadFile(paramInt, str1)) {
                HashMap hashMap;
                (hashMap = new HashMap()).put("file_Path", String.valueOf(this.Path) + SystemUtils.FILE_SEPARATOR + str1);
                hashMap.put("file_Desc", str2);
                return hashMap;
            }
            closeDocument();
        } else {
            closeDocument();
        }
        return null;
    }

    public Map ReaderDocFileInfo(String paramString, int paramInt) {
        try {
            XMLConfiguration xMLConfiguration;
            (xMLConfiguration = new XMLConfiguration()).load(paramString);
            Document document;
            Node node1;
            if ((node1 = XPathAPI.selectSingleNode(document = xMLConfiguration.getDocument(), "//docDocIndexField/docFileIndexField[boolean(page_No/text()=" + paramInt + ")]")) == null)
                return null;
            Node node2 = XPathAPI.selectSingleNode(node1, "file_Name/text()");
            Node node3 = XPathAPI.selectSingleNode(node1, "file_Desc/text()");
            HashMap hashMap = new HashMap();
            if (node2 != null)
                hashMap.put("file_Name", node2.getNodeValue());
            if (node3 != null)
                hashMap.put("file_Desc", node3.getNodeValue());
            return hashMap;
        } catch (ConfigurationException configurationException2) {
            ConfigurationException configurationException1;
            (configurationException1 = null).printStackTrace();
            return null;
        } catch (TransformerException transformerException2) {
            TransformerException transformerException1;
            (transformerException1 = null).printStackTrace();
            return null;
        }
    }
}
