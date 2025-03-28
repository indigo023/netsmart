package netsmart.custom.util;

import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class XmlToMapConverter {
    /**
     * 将XML文件内容转换为有序的Map<String, String>，其中key为标签名，value为标签对应的值。
     *
     * @param xmlFilePath XML文件的完整路径
     * @return 包含XML内容的有序Map
     */
    public static Map<String, String> convertXmlToMap(String xmlFilePath) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        try {
            File xmlFile = new File(xmlFilePath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            Element rootElement = doc.getDocumentElement();
            parseElement(rootElement, resultMap);
        } catch (ParserConfigurationException | SAXException | IOException e) {
            e.printStackTrace();
        }
        return resultMap;
    }

    private static void parseElement(Element element, Map<String, String> resultMap) {
        NamedNodeMap attributes = element.getAttributes();
        if (attributes != null) {
            for (int i = 0; i < attributes.getLength(); i++) {
                Attr attr = (Attr) attributes.item(i);
                String attributeName = attr.getName();
                String attributeValue = attr.getValue();
                resultMap.put(attributeName, attributeValue);
            }
        }

        NodeList childNodes = element.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element childElement = (Element) node;
                String nodeName = childElement.getNodeName();
                String nodeValue = getNodeText(childElement);
                resultMap.put(nodeName, nodeValue.isEmpty() ? "" : nodeValue);
                parseElement(childElement, resultMap); // 递归处理子元素
            }
        }
    }

    private static String getNodeText(Element element) {
        StringBuilder text = new StringBuilder();
        NodeList nodeList = element.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.TEXT_NODE) {
                text.append(node.getTextContent());
            }
        }
        return text.toString().trim();
    }

    public static void main(String[] args) {
        // 测试方法
        String xmlFilePath = "E:\\桌面\\流程测试--1(1)\\说明文件.xml"; // 替换为实际的XML文件路径
        Map<String, String> result = convertXmlToMap(xmlFilePath);
        result.forEach((key, value) -> System.out.println(key + ": " + value));

        System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

        xmlFilePath = "E:\\桌面\\流程测试--1(1)\\2024年\\永久\\办公室\\流程测试---1\\元数据.xml";
        result .putAll(convertXmlToMap(xmlFilePath));
        result.forEach((key, value) -> System.out.println(key + ": " + value));



    }
}
