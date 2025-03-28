package netsmart.commons;

import basic.BasicStringUtil;
import httpvardefine.SessionDefine;
import net.sf.json.JSONObject;
import netsmart.commons.service.ToolService;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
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
@RequestMapping(value="/netsmart/commons/ToolController")
public class ToolController
{
	/**
	 * 岗位编辑页面数据提交
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/editGroupInfo", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String editGroupInfo (HttpServletRequest request) throws IOException
	{
		String jsonData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8);

		Map<String, Object> res = new ToolService().editGroupInfo(jsonData);

		return JSONObject.fromObject(res).toString();
	}

	/**
	 * 自定义风格更新获取
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/handleUserStyle", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String handleUserStyle (HttpServletRequest request) throws IOException
	{

//		String userCode = request.getParameter("userCode");
//		if (userCode.isEmpty()) {
//
//		}
		String userCode = BasicStringUtil.isNull(request.getParameter("name"), (String) request.getSession().getAttribute(SessionDefine.UserCode));
		String styleNumber = request.getParameter("styleNumber");
		String content = request.getParameter("content");

		String lean = request.getParameter("lean");

		Map<String, Object> res = new ToolService().handleUserStyle(userCode, styleNumber, content);

		if ("true".equals(lean) && res.containsKey("data")) {
			return (String) ((Map)res.get("data")).get("CONTENT");
		}

		return JSONObject.fromObject(res).toString();
	}



	/**
	 * 用户编辑页面数据提交
	 *
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/editUserInfo", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String editUserInfo (HttpServletRequest request) throws IOException
	{
		String jsonData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8);
		RSMemoryMgr rsMgr = RSMemoryMgr.getRSMemoryMgrfromSession(request.getSession(), "UserMgr");

		Map<String, Object> res = new ToolService().editUserInfo(jsonData, rsMgr);

		return JSONObject.fromObject(res).toString();
	}


	/**
	 * 更新用户头像
	 *
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/updateUserPhoto", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String updateUserPhoto (HttpServletRequest request)
	{
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		String imgData = request.getParameter("imgData");

		Map<String, Object> res = new ToolService().updateUserPhoto(userCode, imgData);

		return JSONObject.fromObject(res).toString();
	}

	/**
	 * 获取用户头像
	 *
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/queryUserPhoto", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String queryUserPhoto (HttpServletRequest request)
	{
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);

		Map<String, Object> res = new ToolService().qyeryUserPhoto(userCode);
		return JSONObject.fromObject(res).toString();
	}

	/**
	 * 查询主页数据
	 *
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/queryMainHomeData", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String queryMainHomeData (HttpServletRequest request)
	{
		Map<String, Object> res = new ToolService().queryMainHomeData();

		return JSONObject.fromObject(res).toString();
	}


	/**
	 * 查询主页数据
	 *
	 * @param request
	 * @param response
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value="/downloadEditedXmlFile")
	public void downloadEditedXmlFile (HttpServletRequest request, HttpServletResponse response) throws IOException
	{
		response.setCharacterEncoding("UTF-8");

		URL resource = ToolController.class.getClassLoader().getResource("../../rsmemory-xml");
		if (resource != null)
		{
			File dir = new File(resource.getFile());
			File[] listFiles = dir.listFiles();
			if (listFiles.length > 0)
			{
				response.setHeader("Content-Disposition", "attachment; filename=xml.zip");
				ZipOutputStream out = new ZipOutputStream(response.getOutputStream());
				for (File file : listFiles)
				{
					if (!file.isDirectory())
					{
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


	@RequestMapping(value="/updateLogo", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String updateLogo (HttpServletRequest request)
	{
		String imgData = request.getParameter("imgData");

		Map<String, Object> res = new ToolService().updateLogo(imgData);

		return JSONObject.fromObject(res).toString();
	}

	@RequestMapping(value="/updateLoginBG", produces="application/json;charset=UTF-8")
	@ResponseBody
	public String updateLoginBG (HttpServletRequest request)
	{
		try {
			String imgData = IOUtils.toString(request.getInputStream(), Charsets.UTF_8);
			Map<String, Object> res = new ToolService().updateLoginBG(request.getParameter("bgIndex"),imgData);
			return JSONObject.fromObject(res).toString();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}


}
