package xmlTemplate;

import java.util.List;

public class XMLTag {
    private String id;

    private String parentUniPath;

    private String name;

    private String xValue;

    private String type;

    private String uniXPath;

    private String xPath;

    private boolean isAttribute;

    private boolean isSubTag;

    private List<XMLTagAttribute> attribute;

    private List<XMLTag> subXMLTag;

    public XMLTag(String name, String xValue, String type, String uniXPath, String xPath) {
        this.name = name;
        this.type = type;
        this.uniXPath = uniXPath;
        this.xPath = xPath;
        this.xValue = xValue;
    }

    public XMLTag(String id, String parentUniPath, String name, String xValue, String type, String uniXPath, String xPath) {
        this.id = id;
        this.parentUniPath = parentUniPath;
        this.name = name;
        this.xValue = xValue;
        this.type = type;
        this.uniXPath = uniXPath;
        this.xPath = xPath;
    }

    public XMLTag(String id, String name, String xValue, String type, String uniXPath, String xPath) {
        this.id = id;
        this.name = name;
        this.xValue = xValue;
        this.type = type;
        this.uniXPath = uniXPath;
        this.xPath = xPath;
    }

    public XMLTag(String name, String type, String uniXPath, String xPath, boolean isAttribute, boolean isSubTag) {
        this.name = name;
        this.type = type;
        this.uniXPath = uniXPath;
        this.xPath = xPath;
        this.isAttribute = isAttribute;
        this.isSubTag = isSubTag;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return this.type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUniXPath() {
        return this.uniXPath;
    }

    public void setUniXPath(String uniXPath) {
        this.uniXPath = uniXPath;
    }

    public String getxPath() {
        return this.xPath;
    }

    public void setxPath(String xPath) {
        this.xPath = xPath;
    }

    public boolean isAttribute() {
        return this.isAttribute;
    }

    public void setAttribute(boolean isAttribute) {
        this.isAttribute = isAttribute;
    }

    public String getxValue() {
        return this.xValue;
    }

    public void setxValue(String xValue) {
        this.xValue = xValue;
    }

    public List<XMLTag> getSubXMLTag() {
        return this.subXMLTag;
    }

    public void setSubXMLTag(List<XMLTag> subXMLTag) {
        this.subXMLTag = subXMLTag;
    }

    public boolean isSubTag() {
        return this.isSubTag;
    }

    public void setSubTag(boolean isSubTag) {
        this.isSubTag = isSubTag;
    }

    public List<XMLTagAttribute> getAttribute() {
        return this.attribute;
    }

    public void setAttribute(List<XMLTagAttribute> attribute) {
        this.attribute = attribute;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getParentUniPath() {
        return this.parentUniPath;
    }

    public void setParentUniPath(String parentUniPath) {
        this.parentUniPath = parentUniPath;
    }

    public String toString() {
        return "[" + getClass() + ":" + getName() + "|" + getxValue() + "|" + getType() + "|" + getUniXPath() + "|" + getxPath() + "|" + isAttribute() + "|" + isSubTag() + "]";
    }
}
