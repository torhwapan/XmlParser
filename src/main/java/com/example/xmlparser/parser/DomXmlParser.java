package com.example.xmlparser.parser;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;

/**
 * DOM解析器 - 将整个XML加载到内存
 * 优点：可以随机访问任意节点
 * 缺点：内存占用大，速度相对较慢
 */
public class DomXmlParser {

    /**
     * 检查XML中是否存在指定节点（不区分大小写）
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 是否存在
     */
    public static boolean hasNodeIgnoreCase(String xmlContent, String nodeName) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        return findNodeIgnoreCase(document.getDocumentElement(), nodeName);
    }

    /**
     * 递归查找节点（不区分大小写）
     */
    private static boolean findNodeIgnoreCase(Node node, String nodeName) {
        if (node.getNodeName().equalsIgnoreCase(nodeName)) {
            return true;
        }
        
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (findNodeIgnoreCase(children.item(i), nodeName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取节点内容（不区分大小写）
     */
    public static String getNodeValueIgnoreCase(String xmlContent, String nodeName) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        Node foundNode = getNodeIgnoreCase(document.getDocumentElement(), nodeName);
        return foundNode != null ? foundNode.getTextContent() : null;
    }

    /**
     * 递归获取节点（不区分大小写）
     */
    private static Node getNodeIgnoreCase(Node node, String nodeName) {
        if (node.getNodeName().equalsIgnoreCase(nodeName)) {
            return node;
        }
        
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node found = getNodeIgnoreCase(children.item(i), nodeName);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
