package com.example.xmlparser.parser;

import java.util.regex.*;

/**
 * 正则表达式解析器 - 最快的方式
 * 优点：速度极快，代码简单
 * 缺点：不验证XML合法性，复杂结构可能出错
 * 适用：简单规范的XML，对性能要求极高的场景
 */
public class RegexXmlParser {

    /**
     * 使用正则快速检查（不解析XML结构）
     * 注意：不验证XML合法性，仅做简单匹配
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 是否存在
     */
    public static boolean hasNodeIgnoreCase(String xmlContent, String nodeName) {
        // 匹配 <nodeName> 或 <nodeName 开头的标签（不区分大小写）
        String regex = String.format("<%s(?:\\s|>|/)", Pattern.quote(nodeName));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(xmlContent).find();
    }

    /**
     * 快速提取节点值
     * @param xmlContent XML字符串
     * @param nodeName 节点名称
     * @return 节点值
     */
    public static String getNodeValueIgnoreCase(String xmlContent, String nodeName) {
        String regex = String.format("<%s[^>]*>(.+?)</%s>", 
                                    Pattern.quote(nodeName), 
                                    Pattern.quote(nodeName));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(xmlContent);
        
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    /**
     * 提取节点值（包含嵌套的CDATA）
     */
    public static String getNodeValueWithCDATA(String xmlContent, String nodeName) {
        String regex = String.format("<%s[^>]*>(.*?)</%s>", 
                                    Pattern.quote(nodeName), 
                                    Pattern.quote(nodeName));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(xmlContent);
        
        if (matcher.find()) {
            String value = matcher.group(1);
            // 处理CDATA
            if (value.contains("<![CDATA[")) {
                value = value.replaceAll("<!\\[CDATA\\[", "").replaceAll("\\]\\]>", "");
            }
            return value.trim();
        }
        return null;
    }

    /**
     * 提取属性值
     */
    public static String getAttributeValue(String xmlContent, String nodeName, String attributeName) {
        String regex = String.format("<%s[^>]*\\s%s\\s*=\\s*[\"']([^\"']*)[\"'][^>]*>", 
                                    Pattern.quote(nodeName),
                                    Pattern.quote(attributeName));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(xmlContent);
        
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 检查是否为自闭合标签
     */
    public static boolean isSelfClosingTag(String xmlContent, String nodeName) {
        String regex = String.format("<%s[^>]*/\\s*>", Pattern.quote(nodeName));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(xmlContent).find();
    }
}
