package com.example.xmlparser.parser;

import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.*;
import java.io.*;

/**
 * SAX解析器 - 事件驱动，流式处理
 * 优点：内存占用最小，适合超大XML文件
 * 缺点：只能顺序读取，不能随机访问
 */
public class SaxXmlParser {

    /**
     * 检查XML中是否存在指定节点（不区分大小写）
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 是否存在
     */
    public static boolean hasNodeIgnoreCase(String xmlContent, String nodeName) throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();
        
        NodeFoundHandler handler = new NodeFoundHandler(nodeName);
        try {
            saxParser.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")), handler);
        } catch (NodeFoundException e) {
            // 找到节点后立即停止解析，提高效率
            return true;
        }
        return false;
    }

    /**
     * 获取节点值（不区分大小写）
     */
    public static String getNodeValueIgnoreCase(String xmlContent, String nodeName) throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();
        
        NodeValueHandler handler = new NodeValueHandler(nodeName);
        try {
            saxParser.parse(new ByteArrayInputStream(xmlContent.getBytes("UTF-8")), handler);
        } catch (NodeFoundException e) {
            // 找到节点后停止
        }
        return handler.getValue();
    }

    /**
     * 自定义处理器 - 用于查找节点
     */
    private static class NodeFoundHandler extends DefaultHandler {
        private final String targetNodeName;
        
        public NodeFoundHandler(String nodeName) {
            this.targetNodeName = nodeName.toLowerCase();
        }
        
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) 
                throws SAXException {
            if (qName.equalsIgnoreCase(targetNodeName)) {
                // 找到后立即抛出异常停止解析，提高效率
                throw new NodeFoundException();
            }
        }
    }

    /**
     * 自定义处理器 - 用于获取节点值
     */
    private static class NodeValueHandler extends DefaultHandler {
        private final String targetNodeName;
        private boolean isTargetNode = false;
        private StringBuilder value = new StringBuilder();
        
        public NodeValueHandler(String nodeName) {
            this.targetNodeName = nodeName.toLowerCase();
        }
        
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) 
                throws SAXException {
            if (qName.equalsIgnoreCase(targetNodeName)) {
                isTargetNode = true;
                value.setLength(0); // 清空之前的内容
            }
        }
        
        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            if (isTargetNode) {
                value.append(ch, start, length);
            }
        }
        
        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            if (qName.equalsIgnoreCase(targetNodeName)) {
                isTargetNode = false;
                // 找到值后停止解析
                throw new NodeFoundException();
            }
        }
        
        public String getValue() {
            return value.length() > 0 ? value.toString().trim() : null;
        }
    }

    /**
     * 用于提前终止解析的异常
     */
    private static class NodeFoundException extends SAXException {
        public NodeFoundException() {
            super("Node found");
        }
    }
}
