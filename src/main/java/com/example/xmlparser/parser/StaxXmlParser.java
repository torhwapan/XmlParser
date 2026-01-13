package com.example.xmlparser.parser;

import javax.xml.stream.*;
import java.io.*;

/**
 * StAX解析器 - 拉式解析
 * 优点：性能好，内存占用小，代码简洁
 * 缺点：相比DOM不能随机访问
 * 推荐：大多数场景的最佳选择
 */
public class StaxXmlParser {

    /**
     * 高效检查节点是否存在（不区分大小写）
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 是否存在
     */
    public static boolean hasNodeIgnoreCase(String xmlContent, String nodeName) {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        
        try (StringReader reader = new StringReader(xmlContent)) {
            XMLStreamReader streamReader = factory.createXMLStreamReader(reader);
            
            while (streamReader.hasNext()) {
                int event = streamReader.next();
                
                if (event == XMLStreamConstants.START_ELEMENT) {
                    if (streamReader.getLocalName().equalsIgnoreCase(nodeName)) {
                        streamReader.close();
                        return true;
                    }
                }
            }
            streamReader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 高效获取节点值（不区分大小写）
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 节点值
     */
    public static String getNodeValueIgnoreCase(String xmlContent, String nodeName) {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        
        try (StringReader reader = new StringReader(xmlContent)) {
            XMLStreamReader streamReader = factory.createXMLStreamReader(reader);
            
            while (streamReader.hasNext()) {
                int event = streamReader.next();
                
                if (event == XMLStreamConstants.START_ELEMENT 
                    && streamReader.getLocalName().equalsIgnoreCase(nodeName)) {
                    // 读取文本内容
                    String value = streamReader.getElementText();
                    streamReader.close();
                    return value;
                }
            }
            streamReader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取节点的所有属性
     */
    public static java.util.Map<String, String> getNodeAttributes(String xmlContent, String nodeName) {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        java.util.Map<String, String> attributes = new java.util.HashMap<>();
        
        try (StringReader reader = new StringReader(xmlContent)) {
            XMLStreamReader streamReader = factory.createXMLStreamReader(reader);
            
            while (streamReader.hasNext()) {
                int event = streamReader.next();
                
                if (event == XMLStreamConstants.START_ELEMENT 
                    && streamReader.getLocalName().equalsIgnoreCase(nodeName)) {
                    // 读取所有属性
                    for (int i = 0; i < streamReader.getAttributeCount(); i++) {
                        attributes.put(
                            streamReader.getAttributeLocalName(i),
                            streamReader.getAttributeValue(i)
                        );
                    }
                    streamReader.close();
                    break;
                }
            }
            if (streamReader != null) {
                streamReader.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return attributes;
    }
}
