package com.example.xmlparser.parser;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.xpath.*;
import java.io.*;

/**
 * XPath解析器 - 使用XPath表达式查询
 * 优点：功能强大，支持复杂查询
 * 缺点：性能相对较低
 * 适用：复杂的XML查询场景
 */
public class XPathXmlParser {

    /**
     * 使用XPath检查节点是否存在（不区分大小写）
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 是否存在
     */
    public static boolean hasNodeIgnoreCaseXPath(String xmlContent, String nodeName) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        // 创建不区分大小写的XPath表达式
        String xpathExpression = String.format(
            "//*[translate(local-name(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']",
            nodeName.toLowerCase()
        );
        
        NodeList nodes = (NodeList) xpath.evaluate(xpathExpression, document, XPathConstants.NODESET);
        return nodes.getLength() > 0;
    }

    /**
     * 使用XPath获取节点值（不区分大小写）
     */
    public static String getNodeValueXPath(String xmlContent, String nodeName) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        String xpathExpression = String.format(
            "//*[translate(local-name(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']/text()",
            nodeName.toLowerCase()
        );
        
        return (String) xpath.evaluate(xpathExpression, document, XPathConstants.STRING);
    }

    /**
     * 使用标准XPath查询（区分大小写）
     */
    public static String queryByXPath(String xmlContent, String xpathExpression) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        return (String) xpath.evaluate(xpathExpression, document, XPathConstants.STRING);
    }

    /**
     * 获取多个节点
     */
    public static NodeList queryNodesByXPath(String xmlContent, String xpathExpression) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")));
        
        XPathFactory xPathFactory = XPathFactory.newInstance();
        XPath xpath = xPathFactory.newXPath();
        
        return (NodeList) xpath.evaluate(xpathExpression, document, XPathConstants.NODESET);
    }
}
