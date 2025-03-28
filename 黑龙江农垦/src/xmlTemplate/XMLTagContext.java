package xmlTemplate;

import basic.BasicFileUtil;
import basic.BasicStringUtil;
import org.apache.log4j.Logger;
import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.util.*;

public class XMLTagContext {

    private String file;

    private static final Logger logger = Logger.getLogger(XMLTagContext.class.getName());

    private SAXReader saxReader;

    private Document document;

    private Map<String, XMLTag> xmlValueMap;

    public static void main(String[] args) {
        XMLTagContext context = new XMLTagContext("D:\\MyEclipse\\GYPro\\src\\xml\\template.xml");
        if (context.loadXML()) {
            System.out.println(context.getElementCount("/documents/doc"));
            System.out.println(context.getElementListByXpath("/documents/doc"));
            System.out.println(context.getAttributeValue("/struts-config/action-mappings/action[1]", "path"));
            System.out.println("finished...............................................................................................................");
        }
    }

    public XMLTagContext() {}

    public XMLTagContext(String file) {
        this.file = file;
        setXmlValueMap(new HashMap<String, XMLTag>());
        loadXML();
    }

    public boolean loadXML() {
        boolean isLoad = false;
        if (BasicStringUtil.isNotNullString(getFile()))
            if (BasicFileUtil.isExistFile(getFile())) {
                Element root = getRootElement();
                if (root != null) {
                    getElement(root);
                    isLoad = true;
                }
            } else {
                logger.error(String.valueOf(this.file) + "不存在！");
            }
        return isLoad;
    }

    public String getAttributeUniPath(String xPath, String attriName) {
        String result = "";
        List<XMLTagAttribute> attributeList = new LinkedList<XMLTagAttribute>();
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath))
                if (((XMLTag)getXmlValueMap().get(xPath)).isAttribute()) {
                    attributeList = ((XMLTag)getXmlValueMap().get(xPath)).getAttribute();
                    for (XMLTagAttribute attri : attributeList) {
                        if (attri.getName().equals(attriName))
                            result = attri.getUniXPath();
                    }
                }
        return result;
    }

    public String getAttributeValue(String xPath, String attriName) {
        String result = "";
        List<XMLTagAttribute> attributeList = new LinkedList<XMLTagAttribute>();
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath))
                if (((XMLTag)getXmlValueMap().get(xPath)).isAttribute()) {
                    attributeList = ((XMLTag)getXmlValueMap().get(xPath)).getAttribute();
                    for (XMLTagAttribute attri : attributeList) {
                        if (attri.getName().equals(attriName))
                            result = attri.getValue();
                    }
                }
        return result;
    }

    public List<XMLTagAttribute> getAttributeListByXpath(String xPath) {
        List<XMLTagAttribute> attributeList = new LinkedList<XMLTagAttribute>();
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath))
                if (((XMLTag)getXmlValueMap().get(xPath)).isAttribute())
                    attributeList = ((XMLTag)getXmlValueMap().get(xPath)).getAttribute();
        return attributeList;
    }

    public List<XMLTag> getElementListByXpath(String xPath) {
        List<XMLTag> elementList = new LinkedList<XMLTag>();
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath)) {
                if (((XMLTag)getXmlValueMap().get(xPath)).isSubTag())
                    elementList = ((XMLTag)getXmlValueMap().get(xPath)).getSubXMLTag();
            } else {
                String newXpath = xPath.substring(0, xPath.lastIndexOf('/'));
                if (getXmlValueMap().containsKey(newXpath))
                    if (((XMLTag)getXmlValueMap().get(newXpath)).isSubTag())
                        elementList = ((XMLTag)getXmlValueMap().get(newXpath)).getSubXMLTag();
            }
        return elementList;
    }

    public int getElementCount(String xPath) {
        int iCount = -1;
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath)) {
                if (((XMLTag)getXmlValueMap().get(xPath)).isSubTag())
                    iCount = ((XMLTag)getXmlValueMap().get(xPath)).getSubXMLTag().size();
            } else {
                String newXpath = xPath.substring(0, xPath.lastIndexOf('/'));
                if (getXmlValueMap().containsKey(newXpath)) {
                    if (((XMLTag)getXmlValueMap().get(newXpath)).isSubTag())
                        iCount = ((XMLTag)getXmlValueMap().get(newXpath)).getSubXMLTag().size();
                } else {
                    iCount = -1;
                }
            }
        return iCount;
    }

    public String getElementValue(String xPath) {
        String result = "";
        if (BasicStringUtil.isNotNullString(xPath))
            if (getXmlValueMap().containsKey(xPath))
                result = ((XMLTag)getXmlValueMap().get(xPath)).getxValue();
        return result;
    }

    public String getElementValue(String xPath, String iCount) {
        String result = "";
        if (BasicStringUtil.isNotNullString(xPath)) {
            String newPath = String.valueOf(xPath) + "[" + iCount + "]";
            if (getXmlValueMap().containsKey(newPath))
                result = ((XMLTag)getXmlValueMap().get(newPath)).getxValue();
        }
        return result;
    }

    private List<XMLTag> getSubElement(Element element) {
        List<XMLTag> elementList = new LinkedList<XMLTag>();
        Iterator<Element> elements = element.elementIterator();
        while (elements.hasNext()) {
            Element e = elements.next();
            elementList.add(new XMLTag(e.getName(), e.getTextTrim(), e.isTextOnly() ? "Text" : "Element", e.getUniquePath(), e.getPath()));
        }
        return elementList;
    }

    private Element getElement(Element element) {
        Element elem = null;
        if (element.isTextOnly()) {
            elem = element;
            XMLTag xmlTag = new XMLTag(element.getName(), element.getTextTrim(), "Text", element.getUniquePath(), element.getPath());
            if (element.attributeCount() > 0) {
                xmlTag.setAttribute(true);
                xmlTag.setAttribute(getTagAttribute(element));
            }
            getXmlValueMap().put(element.getUniquePath(), xmlTag);
        } else {
            XMLTag xmlTag = new XMLTag(element.getName(), element.getTextTrim(), "Element", element.getUniquePath(), element.getPath());
            List<XMLTag> elements = getSubElement(element);
            if (element.attributeCount() > 0) {
                xmlTag.setAttribute(true);
                xmlTag.setAttribute(getTagAttribute(element));
            }
            if (elements.size() > 0) {
                xmlTag.setSubTag(true);
                xmlTag.setSubXMLTag(getSubElement(element));
            }
            getXmlValueMap().put(element.getUniquePath(), xmlTag);
            Iterator<Element> elementIterator = element.elementIterator();
            while (elementIterator.hasNext())
                getElement(elementIterator.next());
        }
        return elem;
    }

    private List<XMLTagAttribute> getTagAttribute(Element e) {
        List<XMLTagAttribute> attributeList = new LinkedList<XMLTagAttribute>();
        Iterator<Attribute> attris = e.attributeIterator();
        while (attris.hasNext()) {
            Attribute attribute = attris.next();
            attributeList.add(new XMLTagAttribute(attribute.getName(), attribute.getValue(), attribute.getUniquePath()));
        }
        return attributeList;
    }

    private Element getRootElement() {
        setSaxReader(new SAXReader());
        try {
            setDocument(getSaxReader().read(new File(getFile())));
        } catch (DocumentException e) {
            e.printStackTrace();
            logger.error(String.valueOf(e.getMessage()) + ":" + getFile() + "解析异常");
        }
        return getDocument().getRootElement();
    }

    public SAXReader getSaxReader() {
        return this.saxReader;
    }

    public void setSaxReader(SAXReader saxReader) {
        this.saxReader = saxReader;
    }

    public Document getDocument() {
        return this.document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public String getFile() {
        return this.file;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public Map<String, XMLTag> getXmlValueMap() {
        return this.xmlValueMap;
    }

    public void setXmlValueMap(Map<String, XMLTag> xmlValueMap) {
        this.xmlValueMap = xmlValueMap;
    }
}
