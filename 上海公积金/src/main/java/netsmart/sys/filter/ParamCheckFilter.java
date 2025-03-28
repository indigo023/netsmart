package netsmart.sys.filter;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import systemconfig.systemConfigMgr;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class ParamCheckFilter implements Filter {
    private static final Logger logger = Logger.getLogger(ParamCheckFilter.class);

    public static void main(String[] args) {
        String paraValue = "SELECT ,ALTER ,DELETE ,UPDATE ,EXEC ,NET ,INSERT ,DROP ,DECLARE ,CREATE ,AND ".toUpperCase();
        if (BasicStringUtil.indexOfInSplitString(paraValue, "SELECT ,ALTER ,DELETE ,UPDATE ,EXEC ,NET ,INSERT ,DROP ,DECLARE ,CREATE ,AND "))
            logger.info("111");
    }

    public void destroy() {
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String url = getMappingUrl(request);
        if (url.contains("/netsmart/commons/ToolController/editGroupInfo")) {
            chain.doFilter(request, response);
            return;
        }
        if (url.contains("/netsmart/commons/ToolController/editUserInfo")) {
            chain.doFilter(request, response);
            return;
        }
        String keyWords = "CHR(,SELECT ,ALTER ,DELETE ,UPDATE ,EXEC ,NET ,INSERT ,DROP ,DECLARE ,CREATE ,AND ,OR ";
        Map paraMap = BasicStringUtil.getParseMapString(request.getQueryString(), "&");
        String charset = BasicStringUtil.isNull((String) paraMap.get("charset"), "UTF-8");
        request.setCharacterEncoding(charset);
        Map parameterMap = request.getParameterMap();
        String sqlFields = systemConfigMgr.getConfigString("sqlFields");
        String[] sqlWords = sqlFields.split(",");
        String[] values;
        String paraValue;
        for (String sqlWord : sqlWords) {
            if (parameterMap.containsKey(sqlWord)) {
                logger.info("匹配到的key：" + sqlWord);
                keyWords = "UDATE、DELETE、CREATE、DROP";
                break;
            }
        }
        for (Object paramName : parameterMap.keySet()) {
            if ("submitData".equals(paramName) || "AJ_TYPE".equals(paramName)) {
                continue;
            }

            values = (String[]) parameterMap.get(paramName);
            paraValue = values[0].toUpperCase();
            if (BasicStringUtil.indexOfInSplitString(paraValue, keyWords)) {
                logger.info("paramName = " + paramName);
                logger.info("paraValue = " + paraValue);
                logger.info("SQL注入风险,非法参数");
                response.getWriter().write("SQL注入风险,非法参数");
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
        return uri + ((request.getQueryString() != null) ? ("?" + request.getQueryString()) : "");
    }
}
