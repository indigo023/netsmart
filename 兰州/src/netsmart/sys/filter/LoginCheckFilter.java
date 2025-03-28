package netsmart.sys.filter;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import org.springframework.web.filter.OncePerRequestFilter;
import systemconfig.systemConfigMgr;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

public class LoginCheckFilter extends OncePerRequestFilter {
    private Logger logger = Logger.getLogger(LoginCheckFilter.class);

    private static Pattern AVOID_LOGIN_PATTERN = null;

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        firstRun();
        String url = getMappingUrl(request);
        this.logger.info("request into:\t" + url);
        if (AVOID_LOGIN_PATTERN.matcher(url).matches()) {
            this.logger.info("request pass 0:" + url);
            filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
            System.out.println("111111111111111111111111");
            return;
        }
        String userCode = (String)request.getSession().getAttribute("SessionUserCode");
        if (BasicStringUtil.isNullString(userCode)) {
            this.logger.warn("request login check faild:\t" + url);
            request.setAttribute("RequestErrorMessage", "请先登录！");
            request.getRequestDispatcher("/UserLogin.jsp").forward((ServletRequest)request, (ServletResponse)response);
            return;
        }
        this.logger.info("request pass 1:" + url);
        filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
    }

    private void setCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        Cookie cookie = null;
        for (int i = 0; i < cookies.length; i++) {
            cookie = cookies[i];
            cookie.getName().equals("JSESSIONID");
        }
    }

    private void firstRun() {
        if (AVOID_LOGIN_PATTERN == null) {
            List<String> patternList = systemConfigMgr.getConfigFileList("loginCheckFilter.excludeMapping.pattern");
            if (patternList != null && patternList.size() > 0) {
                String regex = patternList.toString().replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
                AVOID_LOGIN_PATTERN = Pattern.compile(regex);
            } else {
                AVOID_LOGIN_PATTERN = Pattern.compile("");
            }
        }
    }

    private void initRsaKey() {}

    private String getMappingUrl(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
        String url = String.valueOf(uri) + ((request.getQueryString() != null) ? ("?" + request.getQueryString()) : "");
        return url;
    }
}
