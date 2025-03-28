package netsmart.sys.filter;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


public class SessionFilter implements Filter {
    private static final Logger log = Logger.getLogger(SessionFilter.class);
    private static Pattern AVOID_LOGIN_PATTERN = null;

    public void destroy() {
    }

    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String requestStr = getRequestString(request);
        log.info("requestStr： ======================== " + requestStr);
        log.info("完整的地址是====" + request.getRequestURL().toString());
        log.info("提交的方式是========" + request.getMethod());

        if (request.getRequestURL().toString().contains("login-form.jsp")) {

            if ("bingo".equals(guolv2(requestStr))
                    || "bingo".equals(guolv2(request.getRequestURL().toString()))) {
                System.out.println("======访问地址发现非法字符，已拦截======");
                log.info("======访问地址发现非法字符，已拦截======其非法地址为：" + guolv2(request.getRequestURL().toString()));
                response.sendRedirect(request.getContextPath() + "/login-form.jsp");
                return;
            }

            firstRun();
            String url = getMappingUrl(request);
            if (AVOID_LOGIN_PATTERN.matcher(url).matches()) {
                Map<String, String[]> parameters = request.getParameterMap();
                log.info(parameters.toString());
                if (parameters.size() > 0) {
                    for (String o : parameters.keySet()) {
                        String[] values = parameters.get(o);
                        for (int i = 0; i < values.length; i++) {
                            values[i] = guolv(values[i]);
                            System.out.println(values[i]);
                        }
                    }
                }
                filterChain.doFilter(servletRequest, servletResponse);
                return;
            }
        }


        filterChain.doFilter(servletRequest, servletResponse);
    }

    public void init(FilterConfig filterConfig) {

    }


    private String getRequestString(HttpServletRequest req) {
        String requestPath = req.getServletPath();
        String queryString = req.getQueryString();
        if (queryString != null)
            return requestPath + "?" + queryString;
        else
            return requestPath;
    }

    public static String guolv(String a) {
//        a = a.replaceAll("%22", "");
//        a = a.replaceAll("%27", "");
//        a = a.replaceAll("%3E", "");
//        a = a.replaceAll("%3e", "");
//        a = a.replaceAll("%3C", "");
//        a = a.replaceAll("%3c", "");
//        a = a.replaceAll("<", "");
//        a = a.replaceAll(">", "");
        a = a.replaceAll("www.", "");
        a = a.replaceAll(".com", "");
        a = a.replaceAll(".cn", "");
        // a = a.replaceAll("\"", "");
        //   a = a.replaceAll("'", "");
        // a = a.replaceAll("\\+", "");
        //   a = a.replaceAll("\\(", "");
        //   a = a.replaceAll("\\)", "");
        //   a = a.replaceAll(" and ", "");
        //  a = a.replaceAll(" or ", "");
        //  a = a.replaceAll(" 1=1 ", "");
        return a;
    }

//    public String guolv2(String a) {
//        if (StringUtils.isNotEmpty(a)) {
//            if (a.contains("%22") || a.contains("%3E") || a.contains("%3e")
//                    || a.contains("%3C") || a.contains("%3c")
//                    || a.contains("<") || a.contains(">") || a.contains("\"")
//                    || a.contains("'") || a.contains(" |")
//                   || a.contains("@") || a.contains(" \"")
//                    || a.contains("\\'") || a.contains("\\\\\"") || a.contains("(")
//                    || a.contains(")")|| a.contains("+") || a.contains("0x0d")
//                    || a.contains("0x0a") || a.contains(" ,") || a.contains("\\")
//                   ) {
//                return "bingo";
//            }
//        }
//        return a;
//    }

    public String guolv2(String a) {
        if (StringUtils.isNotEmpty(a)) {
            if (a.contains("%22") || a.contains("%3E") || a.contains("%3e")
                    || a.contains("%3C") || a.contains("%3c")
                    || a.contains("<") || a.contains(">") || a.contains("\"")
                    || a.contains("'")
                    //  || a.contains(" and ") || a.contains(" or ")
                    //  || a.contains("1=1") ||
                    || a.contains("(") || a.contains(")")) {
                return "bingo";
            }
        }
        return a;
    }


    private void firstRun() {
        List<Object> patternList = new ArrayList<>();

        patternList.add("/.*?url=.*");
//         patternList.add("/.*?Url=.*");
//         patternList.add("/.*?URL=.*");
//        patternList.add("/.*?redirect=.*");
//        patternList.add("/.*?redirect_to=.*");
//        patternList.add("/.*?redirect_url=.*");
//        patternList.add("/.*?jump=.*");
//        patternList.add("/.*?target=.*");
        System.out.println("patternList = " + patternList);
        if (patternList.size() > 0) {
            String regex = patternList.toString().replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
            AVOID_LOGIN_PATTERN = Pattern.compile(regex);
        } else {
            AVOID_LOGIN_PATTERN = Pattern.compile("");
        }
    }

    private String getMappingUrl(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
        return uri + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
    }
}