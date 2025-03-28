//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package netsmart.commons;

import basic.BasicStringUtil;
import net.sf.json.JSONObject;
import netsmart.commons.service.ToolService;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import rsmemory.RSMemoryMgr;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Controller
@RequestMapping({"/netsmart/commons/ToolController"})
public class ToolController {
    static final Logger logger = Logger.getLogger("netsmart.netsmart.commons.ToolController");

    public ToolController() {
    }

    @RequestMapping(
            value = {"/editGroupInfo"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String editGroupInfo(HttpServletRequest request) throws IOException {
        String jsonData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8);
        Map<String, Object> res = (new ToolService()).editGroupInfo(jsonData);
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping(
            value = {"/handleUserStyle"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String handleUserStyle(HttpServletRequest request) throws IOException {
        String userCode = BasicStringUtil.isNull(request.getParameter("name"), (String)request.getSession().getAttribute("SessionUserCode"));
        String styleNumber = request.getParameter("styleNumber");
        String content = request.getParameter("content");
        String lean = request.getParameter("lean");
        Map<String, Object> res = (new ToolService()).handleUserStyle(userCode, styleNumber, content);
        return "true".equals(lean) && res.containsKey("data") ? (String)((Map)res.get("data")).get("CONTENT") : JSONObject.fromObject(res).toString();
    }

    @RequestMapping(
            value = {"/editUserInfo"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String editUserInfo(HttpServletRequest request) throws IOException {
        String jsonData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8).trim();
        logger.info("editUserInfo jsonData:" + jsonData);
        RSMemoryMgr rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(request.getSession(), "UserMgr");
        Map<String, Object> res = (new ToolService()).editUserInfo(jsonData, rsMgr);
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping(
            value = {"/updateUserPhoto"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String updateUserPhoto(HttpServletRequest request) {
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        String imgData = request.getParameter("imgData");
        Map<String, Object> res = (new ToolService()).updateUserPhoto(userCode, imgData);
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping(
            value = {"/queryUserPhoto"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String queryUserPhoto(HttpServletRequest request) {
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        Map<String, Object> res = (new ToolService()).qyeryUserPhoto(userCode);
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping(
            value = {"/queryMainHomeData"},
            produces = {"application/json;charset=UTF-8"}
    )
    @ResponseBody
    public String queryMainHomeData(HttpServletRequest request) {
        Map<String, Object> res = (new ToolService()).queryMainHomeData();
        return JSONObject.fromObject(res).toString();
    }

    @RequestMapping({"/downloadEditedXmlFile"})
    public void downloadEditedXmlFile(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        URL resource = ToolController.class.getClassLoader().getResource("../../rsmemory-xml");
        if (resource != null) {
            File dir = new File(resource.getFile());
            File[] listFiles = dir.listFiles();
            if (listFiles.length > 0) {
                response.setHeader("Content-Disposition", "attachment; filename=xml.zip");
                ZipOutputStream out = new ZipOutputStream(response.getOutputStream());
                File[] var10 = listFiles;
                int var9 = listFiles.length;

                for(int var8 = 0; var8 < var9; ++var8) {
                    File file = var10[var8];
                    if (!file.isDirectory()) {
                        out.putNextEntry(new ZipEntry(file.getName()));
                        byte[] readFileToByteArray = FileUtils.readFileToByteArray(file);
                        out.write(readFileToByteArray);
                        out.closeEntry();
                    }
                }

                out.close();
                return;
            }
        }

        PrintWriter out = response.getWriter();
        out.write("没有内容");
        out.flush();
        out.close();
    }
}
