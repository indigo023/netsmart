package storeMgr.jieyue;

import basic.BasicDateUtil;
import basic.BasicFileUtil;
import basic.BasicParamString;
import database.DBExecuteMgr;
import httpvardefine.RequestDefine;
import httpvardefine.UploadFileField;
import net.sf.json.JSONObject;
import rsmemory.RSMemoryMgr;
import rsmemory.json.miniui.AjaxJsonActionItem;
import rsmemory.json.miniui.AjaxJsonInterface;
import systemconfig.systemConfigMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class UploadjieyueFileAction implements AjaxJsonInterface {


    public boolean ajaxExecute(AjaxJsonActionItem arg0, HttpServletRequest arg1, RSMemoryMgr arg2) {
        System.out.println("接收数据");
        arg0.response.setHeader("Access-Control-Allow-Origin", "*");
        HttpServletResponse resp = arg0.response;
        String borrowCode = arg1.getParameter("borrowCode");
        String mode = arg1.getParameter("mode");
        System.out.println("mode: " + mode);
        System.out.println("borrowCode: " + borrowCode);

        Map<Object, Object> resMap = new HashMap<Object, Object>();
        Map<Object, Object> reqMap = new HashMap<Object, Object>();
        if ("upload".equals(mode)) {
            String clientFilePath = arg1.getParameter("filename");
            System.out.println("filename = " + clientFilePath);

            // 解码 filename 参数
            clientFilePath = URLDecoder.decode(clientFilePath);
            String fileId = arg1.getParameter("fileId");
            String fileName = arg1.getParameter("fn");
            System.out.println("filename = " + clientFilePath);
            System.out.println("fn = " + fileName);

            Vector<UploadFileField> vcFile = RequestDefine.getUploadFile(arg1);
            UploadFileField field00 = vcFile.get(0);
            String serverFilePath = field00.getUploadFilePath();
            System.out.println("serverFilePath = " + serverFilePath);
            String fileSize = String.valueOf(field00.getFileSize());
            File file = new File(serverFilePath);
            if (file.length() == Long.valueOf(fileSize).longValue()) {
                System.out.println("大小一致");
                String newFileName = String.valueOf(BasicDateUtil.getCurrentDateSeriesString()) + "-" + fileName;
                String newFilePath = BasicFileUtil.getMakeFilePath(BasicFileUtil.getFileParent(serverFilePath), newFileName);
                file.renameTo(new File(newFilePath));
                String jieyueAttachmentPath = systemConfigMgr.getConfigString("OAJieyue.attachmentPath");
                System.out.println(jieyueAttachmentPath);
                BasicFileUtil.CopyFile(new File(newFilePath), new File(BasicFileUtil.getMakeFilePath(jieyueAttachmentPath, newFileName)));
                reqMap.put("SERVER_FILE_PATH", BasicFileUtil.getMakeFilePath(jieyueAttachmentPath, newFileName));
                reqMap.put("FILE_NAME", fileName);
                reqMap.put("CLIENT_FILE_PATH", clientFilePath);
                reqMap.put("FILE_SIZE", fileSize);
                reqMap.put("FILE_ID", fileId);
                reqMap.put("BORROW_CODE", borrowCode);
                String existSql = "SELECT * FROM BORROW_FILE_LINK WHERE BORROW_CODE='{:BORROW_CODE}' AND FILE_ID = '{:FILE_ID}'";
                String inSql = "INSERT INTO BORROW_FILE_LINK (BORROW_CODE,FILE_NAME,SERVER_FILE_PATH,CLIENT_FILE_PATH,FILE_SIZE,FILE_ID)VALUES('{:BORROW_CODE}','{:FILE_NAME}','{:SERVER_FILE_PATH}','{:CLIENT_FILE_PATH}','{:FILE_SIZE}','{:FILE_ID}')";
                if (!DBExecuteMgr.isExistsData(BasicParamString.getParseString(existSql, reqMap))) {
                    if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(inSql, reqMap))) {
                        resMap.put("fileId", fileId);
                        resMap.put("code", "1");
                        resMap.put("message", "success");
                    } else {
                        resMap.put("code", "-1");
                        resMap.put("message", "fail");
                    }
                } else {
                    resMap.put("code", "-2");
                    resMap.put("message", "exist");
                }
            } else {
                resMap.put("code", "-3");
                resMap.put("message", "fail");
            }
        } else if ("delete".equals(mode)) {
            System.out.println("mode:" + mode);
            String delSql = "DELETE FROM BORROW_FILE_LINK WHERE BORROW_CODE ='{:BORROW_CODE}' AND FILE_ID='{:FILE_ID}'";
            String fileId = arg1.getParameter("fileId");
            reqMap.put("BORROW_CODE", borrowCode);
            reqMap.put("FILE_ID", fileId);
            if (DBExecuteMgr.ExecuteUpdateOnlyoneSQL(BasicParamString.getParseString(delSql, reqMap))) {
                resMap.put("code", "1");
                resMap.put("message", "success");
            } else {
                resMap.put("code", "-4");
                resMap.put("message", "success");
            }
        }
        outJson(resp, resMap);
        System.out.println("接收完毕");
        return false;
    }

    private void outJson(HttpServletResponse resp, Object data) {
        PrintWriter out = null;
        try {
            out = resp.getWriter();
            JSONObject json = JSONObject.fromObject(data);
            out.write(json.toString());
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null)
                out.close();
        }
    }
}
