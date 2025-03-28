package xmlTemplate;

import basic.BasicStringUtil;
import org.apache.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReadTemplate {
    private static final Logger logger = Logger.getLogger("xmlTemplate.ReadTemplate");

    public HashMap fieldMap = new HashMap<Object, Object>();

    private static Map paraMap = new HashMap<Object, Object>();

    public String ajType;

    public String checkType;

    public String checkValue;

    static {
        if (!initalXml())
            logger.error("初始化xml失败!");
    }

    private static boolean initalXml() {
        boolean bRet = false;
        String clazzXmlPath = (new Object() {
            public String getClassPath() {
                String clazzPath = getClass().getResource("") + "template.xml";
                return clazzPath.substring(6);
            }
        }).getClassPath();
        System.out.println("clazzXmlPath:" + clazzXmlPath);
        XMLTagContext xmlTagContext = new XMLTagContext(clazzXmlPath);
        XMLTag xmlTag = null;
        List<XMLTag> xmlTagList = xmlTagContext.getElementListByXpath("/documents/doc");
        if (xmlTagList.size() > 0) {
            for (XMLTag tag1 : xmlTagList) {
                String attri = xmlTagContext.getAttributeValue(tag1.getUniXPath(), "ywlx");
                xmlTag = xmlTagContext.getXmlValueMap().get(tag1.getUniXPath());
                Map<Object, Object> ywlxMap = new TreeMap<Object, Object>();
                Map<Object, Object> fieldAttriMap = new HashMap<Object, Object>();
                String ajType = null;
                String checkValue = null;
                String checkType = null;
                if (xmlTag.isSubTag()) {
                    List<XMLTag> tagList = xmlTag.getSubXMLTag();
                    for (XMLTag tag2 : tagList) {
                        if (BasicStringUtil.isEqualIgnoreCaseInString(tag2.getName(), "type")) {
                            ajType = tag2.getxValue();
                            continue;
                        }
                        if (BasicStringUtil.isEqualIgnoreCaseInString(tag2.getName(), "check")) {
                            checkValue = tag2.getxValue();
                            checkType = xmlTagContext.getAttributeValue(tag2.getUniXPath(), "type");
                            continue;
                        }
                        if (BasicStringUtil.isEqualIgnoreCaseInString(tag2.getName(), "field")) {
                            fieldAttriMap.put(xmlTagContext.getAttributeValue(tag2.getUniXPath(), "name"), xmlTagContext.getAttributeValue(tag2.getUniXPath(), "fieldName"));
                            continue;
                        }
                        return false;
                    }
                    if (BasicStringUtil.isNotNullString(ajType, checkType, checkValue)) {
                        ywlxMap.put("ajType", ajType);
                        ywlxMap.put("checkType", checkType);
                        ywlxMap.put("checkValue", checkValue);
                        ywlxMap.put("fieldMap", fieldAttriMap);
                    }
                } else {
                    bRet = false;
                    break;
                }
                paraMap.put(attri, ywlxMap);
                bRet = true;
            }
        } else {
            bRet = false;
        }
        return bRet;
    }

    public boolean getFieldName(String ywdl, String ywxl) {
        Map xmlMap = (Map)paraMap.get(String.valueOf(ywdl) + ywxl);
        this.fieldMap = (HashMap)xmlMap.get("fieldMap");
        this.ajType = (String)xmlMap.get("ajType");
        this.checkType = (String)xmlMap.get("checkType");
        this.checkValue = (String)xmlMap.get("checkValue");
        if (BasicStringUtil.isNotNullString(this.ajType) && this.fieldMap != null && this.fieldMap.size() > 0)
            return true;
        return false;
    }

    public HashMap getFieldMap() {
        return this.fieldMap;
    }

    public void setFieldMap(HashMap fieldMap) {
        this.fieldMap = fieldMap;
    }

    public String getAjType() {
        return this.ajType;
    }

    public void setAjType(String ajType) {
        this.ajType = ajType;
    }

    public String getCheckType() {
        return this.checkType;
    }

    public void setCheckType(String checkType) {
        this.checkType = checkType;
    }

    public String getCheckValue() {
        return this.checkValue;
    }

    public void setCheckValue(String checkValue) {
        this.checkValue = checkValue;
    }
}
