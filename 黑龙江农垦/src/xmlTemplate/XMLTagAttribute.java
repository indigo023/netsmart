package xmlTemplate;

public class XMLTagAttribute {
    private String name;

    private String value;

    private String uniXPath;

    public XMLTagAttribute(String name, String value, String uniXPath) {
        this.name = name;
        this.value = value;
        this.uniXPath = uniXPath;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getUniXPath() {
        return this.uniXPath;
    }

    public void setUniXPath(String uniXPath) {
        this.uniXPath = uniXPath;
    }

    public String toString() {
        return "[" + getClass() + ":" + getName() + "|" + getUniXPath() + "|" + getValue() + "]";
    }
}
