package hfgjj.webservice;

import basic.BasicStringUtil;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class elementTest {
    public static void main(String[] args) {
        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read("G:\\1.xml");
        } catch (DocumentException localDocumentException) {
            localDocumentException.printStackTrace();
        }

        List flzlList = document.selectNodes("/flzlGD/data");
        int dataNum = 0;
        Element flzlElement = (Element) flzlList.get(0);
        dataNum= flzlElement.elements().size();
        System.out.println(dataNum);




        List formList = document.selectNodes("/flzlGD/form/form_data");
        Element formElement;
        Map formDataMap = new HashMap();
        int formDataNum;
        for (int j = 0;j < formList.size();j++){
            formElement = (Element) formList.get(j);
            formDataNum= formElement.elements().size();
            System.out.println("formDataNum"+formDataNum);


            String formColName = "";
            String formColValue = "";

            for (int k = 1; k <= formDataNum; k++) {
                formColName = "data" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                formColValue = "data_" + BasicStringUtil.fillLeftString(String.valueOf(k), 2, "0");
                formDataMap.put(formColName, formElement.elementTextTrim(formColValue));
            }

        }



    }
}
