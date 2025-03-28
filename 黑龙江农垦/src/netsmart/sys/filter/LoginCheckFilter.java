package netsmart.sys.filter;

import basic.BasicStringUtil;
import database.DBExecuteMgr;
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
import java.util.Map;
import java.util.regex.Pattern;

public class LoginCheckFilter extends OncePerRequestFilter {
    private static Logger logger = Logger.getLogger(LoginCheckFilter.class);

    private static Pattern AVOID_LOGIN_PATTERN = null;


    public static void main(String[] args) {
        String menuClick = "/index_RSMemoryShowServlet.*?includefile=modelhelp/model1_hel.*";
        String regex = menuClick.replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
        System.out.println("regex = " + regex);
        String url ="/index_RSMemoryShowServlet.jsp?includefile=modelhelp/model1_help.html&treecontrol=basicdoctreebookitemcnf&userAddOtherName=ShowTreeType&ShowTreeType=1";

        Pattern AVOID_LOGIN_PATTERN = Pattern.compile(regex);
        if (AVOID_LOGIN_PATTERN.matcher(url).matches()) {
            System.out.println("匹配");
        }else {
            System.out.println("不匹配");
        }
    }

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        boolean flag = true;
        firstRun();
        String url = getMappingUrl(request);
        logger.info("request into:  " + url);
        if (AVOID_LOGIN_PATTERN.matcher(url).matches()) {
            flag = false;
            logger.info("login_request pass:    " + url);

            filterChain.doFilter(request, response);
            return;
        }
        String userCode = (String) request.getSession().getAttribute("SessionUserCode");
        if (BasicStringUtil.isNullString(userCode)) {
            logger.warn("request login check faild:\t" + url);
            request.setAttribute("RequestErrorMessage", "请先登录！");
            request.getRequestDispatcher("/UserLogin.jsp").forward(request, response);
            return;
        }
        Map urlInfoMap = DBExecuteMgr.ExecuteSelectAllSQL("select * from URL_MENUS where FLAG=1 ");
        if (urlInfoMap.size() > 1) {
            Map<String, String> dataMap;
            for (int i = 1; i < urlInfoMap.size(); i++) {
                dataMap = (Map<String, String>) urlInfoMap.get(String.valueOf(i));
                String menuClick = dataMap.get("MENU_CLICK");
                String code = dataMap.get("CODE");
                String regex = menuClick.replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
                AVOID_LOGIN_PATTERN = null;
                AVOID_LOGIN_PATTERN = Pattern.compile(regex);
                if (AVOID_LOGIN_PATTERN.matcher(url).matches()) {
                    if (DBExecuteMgr.isExistsData("SELECT * FROM USERS WHERE ID IN(SELECT USER_ID FROM GROUPS_USERS WHERE GROUP_ID IN( SELECT  GROUP_ID FROM RESOURCES_GROUPS WHERE RESOURCE_ID IN (select ID from RESOURCES WHERE CODE='" + code + "'))) AND NAME='" + userCode + "'")) {
                        logger.info("有权，请求通过:" + url);
                        filterChain.doFilter(request, response);
                        return;
                    }else {
                        logger.warn("无权，请求拒绝" + url);
                        request.setAttribute("RequestErrorMessage", "该用户没有访问权限！");
                        request.getRequestDispatcher("/UserLogin.jsp").forward(request, response);
                        return;
                    }

                }
            }
        }
        logger.info("request pass 1:" + url);
        filterChain.doFilter(request, response);
    }

    private void setCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        Cookie cookie;
        for (int i = 0; i < cookies.length; i++) {
            cookie = cookies[i];
            cookie.getName().equals("JSESSIONID");
        }
    }

    private void firstRun() {
        List patternList = systemConfigMgr.getConfigFileList("loginCheckFilter.excludeMapping.pattern");
        System.out.println(patternList.toString());
        if (!patternList.isEmpty()) {
            String regex = patternList.toString().replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
            AVOID_LOGIN_PATTERN = Pattern.compile(regex);
        } else {
            AVOID_LOGIN_PATTERN = Pattern.compile("");
        }
    }

    private void initRsaKey() {
    }

    private String getMappingUrl(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("/+", "/");
        return uri + ((request.getQueryString() != null) ? ("?" + request.getQueryString()) : "");
    }
}
