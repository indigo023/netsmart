package netsmart.sys.multipart;

import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.log4j.Logger;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.http.HttpServletRequest;

public class WzMultipartResolver extends CommonsMultipartResolver
{
	private Logger logger = Logger.getLogger(WzMultipartResolver.class);

	public boolean isMultipart(HttpServletRequest request)
	{
		boolean flag = (request != null) && (ServletFileUpload.isMultipartContent(request));

//		.asp，.jsp，.php

		if (flag)
		{
			String contextPath = request.getContextPath();
			String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
			String url = uri + (request.getQueryString() != null ? "?" + request.getQueryString() : "");

			logger.info("Upload request:" + url);

			// 如果是EBS请求的文件上传，例如PDF模板新增修改，需要返回false，不进spring文件解析器
			if (url.startsWith("/RSMemoryAction.do") || url.startsWith("/services/"))
			{
				logger.info("Don't into spring multipartResolver:" + url);
				flag = false;
			}
		}

		return flag;
	}

}
