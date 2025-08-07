package netsmart.sys.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class XSSFilter implements Filter {
    private static final int MAX_REQUESTS_PER_MINUTE = 500; // 每秒最大请求数，适当放宽限制
    private static final ConcurrentHashMap<String, AtomicInteger> ipRequestCounts = new ConcurrentHashMap<>();
    private static volatile long lastResetTime = System.currentTimeMillis();
    private static final long RESET_INTERVAL = 10*1000; // 1秒
    private static Map<String, String> xssMap = new LinkedHashMap<>();

    @Override
    public void init(FilterConfig filterConfig) {
        // 恢复使用正则表达式进行XSS过滤
        initXssMap();
    }

    private void initXssMap() {
        xssMap.put("[A|a][L|l][E|e][R|r][T|t]\\s*\\(.*\\)", "");
        xssMap.put("[s|S][c|C][r|R][i|I][p|P][t|T]", "");
        xssMap.put("[j][J][a][A][v][V][a][A][s|S][c|C][r|R][i|I][p|P][t|T]", "");
        xssMap.put("[\\\"\\'][\\s]*[j|J][a|A][v|V][a|A][s|S][c|C][r|R][i|I][p|P][t|T]:(.*)[\\\"\\']", "\"\"");
        xssMap.put("[E|e][X|x][E|e][C|c][S|s][C|c][R|r][I|i][P|p][T|t]\\s*\\(.*\\)", "");
        xssMap.put("[e|E][v|V][a|A][l|L]\\s*\\(.*\\)", "");
        xssMap.put("[W|w][I|i][N|n][D|d][O|o][W|w]\\.[L|l][O|o][C|c][A|a][T|t][I|i][O|o][N|n]\\s*=", "");
        xssMap.put("[S|s][T|t][Y|y][L|l][E|e]\\s*=.*[X|x]:[E|e][X|x].*[P|p][R|r][E|e][S|s]{1,2}[I|i][O|o][N|n]\\s*\\(.*\\)", "");
        xssMap.put("[D|d][O|o][C|c][U|u][M|m][E|e][N|n][T|t]\\.[C|c][O|o]{2}[K|k][I|i][E|e].*", "");
        xssMap.put("[U|u][N|n][E|e][S|s][C|c][A|a][P|p][E|e]\\s*\\(.*\\)", "");
        xssMap.put("[M|m][S|s][G|g][B|b][O|o][X|x]\\s*\\(.*\\)", "");
        xssMap.put("[C|c][O|o][N|n][F|f][I|i][R|r][M|m]\\s*\\(.*\\)", "");
        xssMap.put("[P|p][R|r][O|o][M|m][P|p][T|t]\\s*\\(.*\\)", "");
        xssMap.put("[S|s][C|c][R|r][I|i][P|p][T|t]>.*</[S|s][C|c][R|r][I|i][P|p][T|t]>", "");
        xssMap.put("<", "&lt;");
        xssMap.put(">", "&gt;");
        xssMap.put("\\(", "(");
        xssMap.put("\\)", ")");
        xssMap.put("'", "'");
        xssMap.put("\"", "\"");

        // 优化XSS过滤规则，精确匹配常见的事件属性而不是宽泛的on\\w+
        xssMap.put("(?i)\\s*onload\\s*=\\s*", "");      // 过滤 onload 事件
        xssMap.put("(?i)\\s*onerror\\s*=\\s*", "");     // 过滤 onerror 事件
        xssMap.put("(?i)\\s*onclick\\s*=\\s*", "");     // 过滤 onclick 事件
        xssMap.put("(?i)\\s*onmouseover\\s*=\\s*", ""); // 过滤 onmouseover 事件
        xssMap.put("(?i)\\s*onmouseout\\s*=\\s*", "");  // 过滤 onmouseout 事件
        xssMap.put("(?i)\\s*onfocus\\s*=\\s*", "");     // 过滤 onfocus 事件
        xssMap.put("(?i)\\s*onblur\\s*=\\s*", "");      // 过滤 onblur 事件
        xssMap.put("(?i)\\s*onkeydown\\s*=\\s*", "");   // 过滤 onkeydown 事件
        xssMap.put("(?i)\\s*onkeyup\\s*=\\s*", "");     // 过滤 onkeyup 事件
        xssMap.put("(?i)\\s*onsubmit\\s*=\\s*", "");    // 过滤 onsubmit 事件
        xssMap.put("(?i)\\s*onreset\\s*=\\s*", "");     // 过滤 onreset 事件
        xssMap.put("(?i)\\s*onchange\\s*=\\s*", "");    // 过滤 onchange 事件
        xssMap.put("(?i)\\s*onselect\\s*=\\s*", "");    // 过滤 onselect 事件
        xssMap.put("(?i)\\s*expression\\(.*\\)", "");   // 过滤 CSS expression
        xssMap.put("(?i)javascript:", "");              // 过滤 javascript: 协议
    }

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest) request;

        /*// 每隔一段时间重置计数器
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastResetTime > RESET_INTERVAL) {
            synchronized (XSSFilter.class) {
                if (currentTime - lastResetTime > RESET_INTERVAL) {
                    ipRequestCounts.clear();
                    lastResetTime = currentTime;
                }
            }
        }

        // 检查请求频率
        String clientIp = getClientIp(httpReq);
        AtomicInteger requestCount = ipRequestCounts.computeIfAbsent(clientIp, k -> new AtomicInteger(0));

        if (requestCount.incrementAndGet() > MAX_REQUESTS_PER_MINUTE) {
            // 如果超过最大请求数，拒绝请求
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setStatus(429); // SC_TOO_MANY_REQUESTS = 429
            httpResponse.getWriter().write("Too Many Requests");
            System.out.println("Too Many Requests");

            return;
        }*/

        XSSHttpServletRequestWrapper httpReqWarp = new XSSHttpServletRequestWrapper(httpReq, xssMap);
        chain.doFilter(httpReqWarp, response);
    }

    /*private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty() || "unknown".equalsIgnoreCase(xfHeader)) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }*/

    public void destroy() {
    }
}