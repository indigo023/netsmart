package netsmart.sys.filter;

import basic.xss.XSSHttpServletRequestWrapper;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class XSSFilter implements Filter {
    private static Map<String, String> xssMap = new LinkedHashMap<>();

    public void init(FilterConfig filterConfig) throws ServletException {
        xssMap.put("[A|a][L|l][E|e][R|r][T|t]\\s*\\(.*\\)", "");
        xssMap.put("[s|S][c|C][r|R][i|C][p|P][t|T]", "");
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
    }

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpReq = (HttpServletRequest)request;
        XSSHttpServletRequestWrapper httpReqWarp = new XSSHttpServletRequestWrapper(httpReq, xssMap);
        chain.doFilter((ServletRequest)httpReqWarp, response);
    }

    public void destroy() {}
}
