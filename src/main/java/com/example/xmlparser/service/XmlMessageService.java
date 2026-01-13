package com.example.xmlparser.service;

import com.example.xmlparser.parser.*;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

/**
 * XML消息处理服务
 * 提供统一的XML解析接口
 */
@Slf4j
@Service
public class XmlMessageService {

    /**
     * 处理XML消息 - 使用StAX解析器（推荐）
     * @param xmlMessage XML消息字符串
     */
    public void processXmlMessage(String xmlMessage) {
        try {
            // 检查是否存在 alarmHeader 节点（不区分大小写）
            if (hasAlarmHeader(xmlMessage)) {
                String alarmHeaderValue = getAlarmHeaderValue(xmlMessage);
                log.info("找到 alarmHeader 节点，值为: {}", alarmHeaderValue);
                // 继续处理业务逻辑
            } else {
                log.info("未找到 alarmHeader 节点");
            }
        } catch (Exception e) {
            log.error("处理XML消息失败", e);
        }
    }

    /**
     * 检查是否存在 alarmHeader 节点
     */
    public boolean hasAlarmHeader(String xmlMessage) {
        return StaxXmlParser.hasNodeIgnoreCase(xmlMessage, "alarmHeader");
    }

    /**
     * 获取 alarmHeader 节点的值
     */
    public String getAlarmHeaderValue(String xmlMessage) {
        return StaxXmlParser.getNodeValueIgnoreCase(xmlMessage, "alarmHeader");
    }

    /**
     * 使用DOM解析器检查节点
     */
    public boolean hasNodeByDom(String xmlMessage, String nodeName) {
        try {
            return DomXmlParser.hasNodeIgnoreCase(xmlMessage, nodeName);
        } catch (Exception e) {
            log.error("DOM解析失败", e);
            return false;
        }
    }

    /**
     * 使用SAX解析器检查节点
     */
    public boolean hasNodeBySax(String xmlMessage, String nodeName) {
        try {
            return SaxXmlParser.hasNodeIgnoreCase(xmlMessage, nodeName);
        } catch (Exception e) {
            log.error("SAX解析失败", e);
            return false;
        }
    }

    /**
     * 使用StAX解析器检查节点
     */
    public boolean hasNodeByStax(String xmlMessage, String nodeName) {
        return StaxXmlParser.hasNodeIgnoreCase(xmlMessage, nodeName);
    }

    /**
     * 使用正则表达式检查节点
     */
    public boolean hasNodeByRegex(String xmlMessage, String nodeName) {
        return RegexXmlParser.hasNodeIgnoreCase(xmlMessage, nodeName);
    }

    /**
     * 使用XPath检查节点
     */
    public boolean hasNodeByXPath(String xmlMessage, String nodeName) {
        try {
            return XPathXmlParser.hasNodeIgnoreCaseXPath(xmlMessage, nodeName);
        } catch (Exception e) {
            log.error("XPath解析失败", e);
            return false;
        }
    }

    /**
     * 获取节点值 - 使用StAX（推荐）
     */
    public String getNodeValue(String xmlMessage, String nodeName) {
        return StaxXmlParser.getNodeValueIgnoreCase(xmlMessage, nodeName);
    }
}
