package netsmart.sys.filter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.Map;

public final class XSSHttpServletRequestWrapper extends HttpServletRequestWrapper {
    private Map<String, String> xssMap;

    public XSSHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    public XSSHttpServletRequestWrapper(HttpServletRequest request, Map<String, String> xssMap) {
        super(request);
        this.xssMap = xssMap;
    }

    public String[] getParameterValues(String parameter) {
        String[] values = super.getParameterValues(parameter);
        if (values == null)
            return null;
        int count = values.length;
        String[] encodedValues = new String[count];
        for (int i = 0; i < count; i++)
            encodedValues[i] = cleanXSS(values[i]);
        return encodedValues;
    }

    public String getParameter(String parameter) {
        String value = super.getParameter(parameter);
        if (value == null)
            return null;
        return cleanXSS(value);
    }

    public String getHeader(String name) {
        String value = super.getHeader(name);
        if (value == null)
            return null;
        return cleanXSS(value);
    }

    private String cleanXSS(String value) {
        for (String key : this.xssMap.keySet()) {
            String v = this.xssMap.get(key);
            value = value.replaceAll(key, v);
        }
        return value;
    }
}
