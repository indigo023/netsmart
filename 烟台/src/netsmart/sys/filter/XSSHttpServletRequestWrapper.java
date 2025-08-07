package netsmart.sys.filter;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class XSSHttpServletRequestWrapper extends HttpServletRequestWrapper {
    private Map<String, String> xssMap;

    private final HttpServletRequest httpReq;

    public XSSHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
        this.httpReq = request;
    }

    public XSSHttpServletRequestWrapper(HttpServletRequest request, Map<String, String> xssMap) {
        super(request);
        this.xssMap = xssMap;
        this.httpReq = request;
    }

    /**
     * 处理多部分表单数据（文件上传）中的字段验证
     */
    public void checkKey() {
        if (ServletFileUpload.isMultipartContent(this.httpReq))
            try {
                List<FileItem> multiparts = (new ServletFileUpload(new DiskFileItemFactory())).parseRequest(this.httpReq);
                Iterator<FileItem> var2 = multiparts.iterator();
                while (var2.hasNext()) {
                    FileItem item = var2.next();
                    if (!item.isFormField()) {
                        System.out.println("不是字段数据");
                        continue;
                    }
                    String fieldName = item.getFieldName();
                    String fieldValue = item.getString();
                    System.out.println(fieldName + ": " + fieldValue);
                }
            } catch (Exception var6) {
                var6.printStackTrace();
            }
    }

    private String cleanXSS(String value) {
        for (String key : this.xssMap.keySet()) {
            String v = this.xssMap.get(key);
            value = value.replaceAll(key, v);
        }
        return value;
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

        // 检查并限制单次查询条数
        if ("pageSize".equals(parameter)) {
            try {
                int pageSize = Integer.parseInt(value);
                if (pageSize > 1000) { // 限制单次查询最大条数为1000
                    value = "1000";
                    System.out.println("限制单次查询最大条数为 = "+value);

                }
            } catch (NumberFormatException e) {
                // 处理非法的pageSize值
                value = "10"; // 默认值
            }
        }

        return (value == null) ? null : cleanXSS(value);
    }

    public String getHeader(String name) {
        String value = super.getHeader(name);
        return (value == null) ? null : cleanXSS(value);
    }


    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> map = new LinkedHashMap<>();
        Map<String, String[]> parameters = super.getParameterMap();
        Iterator<String> var3 = parameters.keySet().iterator();
        while (var3.hasNext()) {
            String key = var3.next();
            String[] values = parameters.get(key);
            for (int i = 0; i < values.length; i++)
                values[i] = cleanXSS(values[i]);
            map.put(key, values);
        }
        return map;
    }

    public static void main(String[] args) {
    }
}
