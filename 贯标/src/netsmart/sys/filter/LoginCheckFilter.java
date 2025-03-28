package netsmart.sys.filter;

import basic.BasicStringUtil;
import httpvardefine.SessionDefine;
import org.apache.log4j.Logger;
import org.springframework.web.filter.OncePerRequestFilter;
import systemconfig.systemConfigMgr;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

public class LoginCheckFilter extends OncePerRequestFilter
{
	private Logger logger = Logger.getLogger(LoginCheckFilter.class);

	/**
	 * 免登录模式
	 */
	private static Pattern AVOID_LOGIN_PATTERN  = null;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException
	{

		firstRun();

		String url = getMappingUrl(request);
		logger.info("request into:\t" + url);

		// 符合免登录模式的会话请求，允许通过
		if (AVOID_LOGIN_PATTERN.matcher(url).matches())
		{
			logger.info("request pass 0:" + url);
			filterChain.doFilter(request, response);
			return;
		}

		// 缺少用户信息的会话请求，转向登录页
		String userCode = (String) request.getSession().getAttribute(SessionDefine.UserCode);
		if (BasicStringUtil.isNullString(userCode))
		{
			logger.warn("request login check faild:\t" + url);
			request.setAttribute("RequestErrorMessage", "请先登录！");
			request.getRequestDispatcher("/UserLogin.jsp").forward(request, response);
			return ;
		}
		
		logger.info("request pass 1:" + url);
		filterChain.doFilter(request, response);
		return;
	}

	
	
	@SuppressWarnings("unused")
	private void setCookie (HttpServletRequest request)
	{
		Cookie[] cookies = request.getCookies();
		Cookie cookie = null;
		for (int i = 0; i < cookies.length; i++)
		{
			cookie = cookies[i];
			if (cookie.getName().equals("JSESSIONID"))
			{
				// servlet-api.jar 7以上有该方法
//				cookie.setHttpOnly(true);
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	private void firstRun () {
		if (AVOID_LOGIN_PATTERN == null)
		{
			List<String> patternList = systemConfigMgr.getConfigFileList("loginCheckFilter.excludeMapping.pattern");
			if (patternList != null && patternList.size() > 0) {
				String regex = patternList.toString().replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
				AVOID_LOGIN_PATTERN = Pattern.compile(regex);
			} else {
				AVOID_LOGIN_PATTERN = Pattern.compile("");
			}
		}
	}
	
	private void initRsaKey() {
//		if (session.getAttribute("RSAKEY") == null)
//		{
//			Map<String, String> temp1 = RSAUtils.createKeys(true);
//			Map<String, String> temp2 = RSAUtils.createKeys(true);
//
//			Map<String, String> beforeKey = new HashMap<String, String>();
//			beforeKey.put("publicKey1", temp1.get("publicKey"));
//			beforeKey.put("privateKey2", temp2.get("privateKey"));
//			request.setAttribute("RSAKEY", beforeKey);
//
//			Map<String, String> afterKey = new HashMap<String, String>();
//			afterKey.put("publicKey2", temp2.get("publicKey"));
//			afterKey.put("privateKey1", temp1.get("privateKey"));
//			session.setAttribute("RSAKEY", afterKey);
//		}
	}
	
	private String getMappingUrl (HttpServletRequest request) {
		String contextPath = request.getContextPath();
		String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
		String url = uri + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
		return url;
	}

}
