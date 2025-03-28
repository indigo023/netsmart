package netsmart.sys.filter;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

public class CookieFilter implements Filter {
    public static final Logger logger = Logger.getLogger(CookieFilter.class);

    public void destroy() {
        logger.info("Cookie filter finished.");
    }

    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        HttpServletResponse response = (HttpServletResponse)servletResponse;
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragrma", "no-cache");
        response.setDateHeader("Expires", 0L);
        response.setHeader("Content-Security-Policy", "object-src 'none'; frame-ancestors 'self'; base-uri 'self'; form-action 'self';");
        response.setHeader("Strict-Transport-Security", "max-age=3600; includeSubDomains");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("X-XSS-Protection", "1; mode=block");
        HttpSession session = request.getSession();
        String userCode = (String)session.getAttribute("SessionUserCode");
        if (BasicStringUtil.isNotNullString(userCode)) {
            String queryString = request.getQueryString();
            if (BasicStringUtil.isNotNullString(queryString)) {
                Map parseMap = BasicStringUtil.getParseMapString(queryString, "&");
                String user = (String)parseMap.get("user");
                if (BasicStringUtil.isNotNullString(user) && !userCode.equals(user)) {
                    System.out.println("parseMap:" + parseMap);
                    request.getRequestDispatcher("/error.html").forward((ServletRequest)request, (ServletResponse)response);
                    return;
                }
            }
        }
        String referer = request.getHeader("Referer");
        String requestUrl = request.getRequestURL().toString();
        String configString = requestUrl.substring(0, requestUrl.indexOf("/", requestUrl.indexOf("//") + 2));
        System.out.println("22222222222222222222222222");
        if (BasicStringUtil.isNotNullString(referer) && referer.startsWith(configString)) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null)
                for (int i = 0; i < cookies.length; i++) {
                    Cookie cookie = cookies[i];
                    String value = cookie.getValue();
                    response.setHeader("Set-Cookie", "JSESSIONID=" + value + "; HttpOnly; ");
                }
        } else if (BasicStringUtil.isNotNullString(referer)) {
            request.getRequestDispatcher("/error.html").forward((ServletRequest)request, (ServletResponse)response);
            return;
        }
        filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
    }

    public void init(FilterConfig filterConfig) throws ServletException {}
}
