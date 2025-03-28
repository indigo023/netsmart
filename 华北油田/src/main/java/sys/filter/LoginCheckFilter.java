package sys.filter;

import basic.BasicStringUtil;
import org.springframework.web.filter.OncePerRequestFilter;
import systemconfig.systemConfigMgr;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

public class LoginCheckFilter extends OncePerRequestFilter {
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI().replaceFirst(contextPath, "").replaceAll("//", "/");
        String url = String.valueOf(uri) + ((request.getQueryString() != null) ? ("?" + request.getQueryString()) : "");
        List<String> patternList = systemConfigMgr.getConfigFileList("loginCheckFilter.excludeMapping.pattern");
        if (patternList != null && patternList.size() > 0) {
            String regex = patternList.toString().replace("[", "(").replace("]", ")").replaceAll(", ", ")|(");
            Pattern compile = Pattern.compile(regex);
            if (compile.matcher(url).matches()) {
                System.out.println("登录校验忽略如下请求----------------------\n" + url);
                filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
                return;
            }
        }
        HttpSession session = request.getSession();
        String userCode = (String)session.getAttribute("SessionUserCode");
        if (BasicStringUtil.isNullString(userCode)) {
            System.out.println("登录校验截住如下请求----------------------\n" + url);
            request.setAttribute("RequestErrorMessage", "请先登录！");
            request.getRequestDispatcher("/UserLogin.jsp").forward((ServletRequest)request, (ServletResponse)response);
            return;
        }
        filterChain.doFilter((ServletRequest)request, (ServletResponse)response);
    }
}
