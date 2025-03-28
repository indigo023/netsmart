package netsmart.sys.filter;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class FileReadCheckFilter implements Filter {
    private Logger logger = Logger.getLogger(FileReadCheckFilter.class);


    public void destroy() {
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        Map paraMap = BasicStringUtil.getParseMapString(request.getQueryString(), "&");
        System.out.println("paraMap = " + paraMap);
//        String charset = BasicStringUtil.isNull((String) paraMap.get("charset"), "UTF-8");
//        request.setCharacterEncoding(charset);
//        response.setCharacterEncoding("UTF-8");

        String url = getMappingUrl(request);
        System.out.println("url = " + url);
        if (url.contains("FileShowAction.do?showfile=")) {
            if (String.valueOf(paraMap.get("showfile")).contains(".conf")
                    || String.valueOf(paraMap.get("showfile")).contains(".properties")
                    || String.valueOf(paraMap.get("showfile")).contains(".log") || String.valueOf(paraMap.get("showfile")).contains(".ini") ||
                    String.valueOf(paraMap.get("showfile")).contains(".sh") || String.valueOf(paraMap.get("showfile")).contains(".bat")
                    || String.valueOf(paraMap.get("showfile")).contains(".bat") || String.valueOf(paraMap.get("showfile")).contains(".exe")
                    || String.valueOf(paraMap.get("showfile")).contains(".dll") || String.valueOf(paraMap.get("showfile")).contains(".so")
                    || String.valueOf(paraMap.get("showfile")).contains(".jar") || String.valueOf(paraMap.get("showfile")).contains(".class")
                    || String.valueOf(paraMap.get("showfile")).contains(".war") || String.valueOf(paraMap.get("showfile")).contains(".ear")
                    || String.valueOf(paraMap.get("showfile")).contains(".zip") || String.valueOf(paraMap.get("showfile")).contains(".rar")
                    || String.valueOf(paraMap.get("showfile")).contains(".7z") || String.valueOf(paraMap.get("showfile")).contains(".tar")) {
                logger.error("任意文件读取风险,非法参数");
                response.getWriter().write("非法参数");
                return;
            }

        }

        chain.doFilter(req, res);
    }

    public void init(FilterConfig arg0) throws ServletException {
    }

    private String getMappingUrl(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
        String url = uri + ((request.getQueryString() != null) ? ("?" + request.getQueryString()) : "");
        return url;
    }
}
