package storeMgr.businessdocinfo;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XMLUtil {
    public static void main(String[] args) {
        Map<String, String> map = readXMLByParentNode("/config/dbconfig.xml", "//root/dbConnection/source");
        System.out.println(map);
    }

    public static Map<String, String> readXMLByParentNode(String path, String parentNode) {
        Map<String, String> xmlMap = new HashMap<String, String>();
        try {
            SAXReader saxReader = new SAXReader();
            Document document = saxReader.read(XMLUtil.class.getClass().getResource(path));
            Element root = document.getRootElement();
            Element database = (Element)root.selectSingleNode(parentNode);
            List<Element> list = database.elements();
            for (Element obj : list) {
                Element element = obj;
                xmlMap.put(element.getName(), element.getText());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return xmlMap;
    }

    public static String readXMLBySingleNode(String path, String parentNode, String childNode) {
        String elementValue = null;
        try {
            SAXReader saxReader = new SAXReader();
            Document document = saxReader.read(XMLUtil.class.getClass().getResource(path));
            Element root = document.getRootElement();
            Element database = (Element)root.selectSingleNode(parentNode);
            List<Element> list = database.elements();
            for (Element obj : list) {
                Element element = obj;
                if (element.getName().equals(childNode))
                    elementValue = element.getText();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return elementValue;
    }

    public static String readXMLBySingleNode(String path, String parentNode) {
        String elementValue = null;
        try {
            SAXReader saxReader = new SAXReader();
            Document document = saxReader.read(path);
            Element root = document.getRootElement();
            List<Element> list = root.elements();
            for (Element obj : list) {
                Element element = obj;
                if (element.getName().equals(parentNode))
                    elementValue = element.getText();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return elementValue;
    }
}
