package com.example.xmlparser.example;

import com.example.xmlparser.parser.*;
import com.example.xmlparser.service.XmlMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 使用示例
 * 演示如何在实际业务中使用XML解析器
 */
@Component
public class UsageExample {

    @Autowired
    private XmlMessageService xmlMessageService;

    /**
     * 示例1：处理告警消息
     */
    public void example1_ProcessAlarmMessage() {
        String alarmXml = 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<message>" +
            "  <header>" +
            "    <messageId>MSG_001</messageId>" +
            "    <timestamp>2026-01-13 10:30:00</timestamp>" +
            "  </header>" +
            "  <AlarmHeader>" +
            "    <alarmType>CRITICAL</alarmType>" +
            "    <alarmLevel>1</alarmLevel>" +
            "    <description>系统异常告警</description>" +
            "  </AlarmHeader>" +
            "  <body>" +
            "    <content>服务器CPU使用率超过90%</content>" +
            "  </body>" +
            "</message>";

        // 方式1：使用 Service（推荐）
        if (xmlMessageService.hasAlarmHeader(alarmXml)) {
            System.out.println("✅ 发现告警消息");
            String alarmInfo = xmlMessageService.getAlarmHeaderValue(alarmXml);
            System.out.println("告警信息: " + alarmInfo);
        }

        // 方式2：直接使用 StAX 解析器
        if (StaxXmlParser.hasNodeIgnoreCase(alarmXml, "alarmHeader")) {
            System.out.println("✅ StAX 检测到告警节点");
        }
    }

    /**
     * 示例2：处理不同大小写的节点
     */
    public void example2_HandleDifferentCases() {
        String[] testXmls = {
            "<root><alarmheader>小写</alarmheader></root>",
            "<root><ALARMHEADER>大写</ALARMHEADER></root>",
            "<root><AlarmHeader>混合</AlarmHeader></root>",
            "<root><aLaRmHeAdEr>随意</aLaRmHeAdEr></root>"
        };

        for (String xml : testXmls) {
            boolean exists = StaxXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
            String value = StaxXmlParser.getNodeValueIgnoreCase(xml, "alarmHeader");
            System.out.println("存在: " + exists + ", 值: " + value);
        }
    }

    /**
     * 示例3：性能敏感场景 - 使用正则表达式
     */
    public void example3_HighPerformanceScenario() {
        String simpleXml = "<root><AlarmHeader>urgent</AlarmHeader></root>";

        // 对于简单、规范的XML，使用正则最快
        long start = System.nanoTime();
        boolean exists = RegexXmlParser.hasNodeIgnoreCase(simpleXml, "alarmHeader");
        long time = System.nanoTime() - start;

        System.out.println("正则方式耗时: " + time + "ns, 结果: " + exists);
    }

    /**
     * 示例4：处理大文件 - 使用SAX
     */
    public void example4_LargeFileScenario() throws Exception {
        // 模拟大型XML文件
        StringBuilder largeXml = new StringBuilder("<?xml version=\"1.0\"?><root>");
        for (int i = 0; i < 10000; i++) {
            largeXml.append("<node").append(i).append(">value</node").append(i).append(">");
        }
        largeXml.append("<AlarmHeader>important</AlarmHeader>");
        largeXml.append("</root>");

        // SAX 适合处理大文件，内存占用最小
        boolean exists = SaxXmlParser.hasNodeIgnoreCase(largeXml.toString(), "alarmHeader");
        System.out.println("SAX 处理大文件结果: " + exists);
    }

    /**
     * 示例5：需要随机访问多个节点 - 使用DOM
     */
    public void example5_RandomAccessScenario() throws Exception {
        String xml = 
            "<?xml version=\"1.0\"?>" +
            "<root>" +
            "  <AlarmHeader>alarm</AlarmHeader>" +
            "  <timestamp>2026-01-13</timestamp>" +
            "  <level>high</level>" +
            "</root>";

        // 如果需要访问多个节点，DOM 更合适
        boolean hasAlarm = DomXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
        String alarmValue = DomXmlParser.getNodeValueIgnoreCase(xml, "alarmHeader");
        String timestamp = DomXmlParser.getNodeValueIgnoreCase(xml, "timestamp");
        String level = DomXmlParser.getNodeValueIgnoreCase(xml, "level");

        System.out.println("告警: " + alarmValue);
        System.out.println("时间: " + timestamp);
        System.out.println("级别: " + level);
    }

    /**
     * 示例6：复杂查询 - 使用XPath
     */
    public void example6_ComplexQueryScenario() throws Exception {
        String xml = 
            "<?xml version=\"1.0\"?>" +
            "<root>" +
            "  <alarms>" +
            "    <alarm id='1'><AlarmHeader>critical</AlarmHeader></alarm>" +
            "    <alarm id='2'><AlarmHeader>warning</AlarmHeader></alarm>" +
            "  </alarms>" +
            "</root>";

        // XPath 支持复杂查询
        String result = XPathXmlParser.queryByXPath(xml, "//alarm[@id='1']/AlarmHeader/text()");
        System.out.println("XPath 查询结果: " + result);
    }

    /**
     * 示例7：获取节点属性
     */
    public void example7_GetNodeAttributes() {
        String xml = 
            "<?xml version=\"1.0\"?>" +
            "<root>" +
            "  <AlarmHeader type=\"urgent\" priority=\"high\" source=\"server01\">" +
            "    严重告警" +
            "  </AlarmHeader>" +
            "</root>";

        // 获取属性
        java.util.Map<String, String> attributes = StaxXmlParser.getNodeAttributes(xml, "alarmHeader");
        System.out.println("类型: " + attributes.get("type"));
        System.out.println("优先级: " + attributes.get("priority"));
        System.out.println("来源: " + attributes.get("source"));

        // 获取节点值
        String value = StaxXmlParser.getNodeValueIgnoreCase(xml, "alarmHeader");
        System.out.println("内容: " + value);
    }

    /**
     * 示例8：实际业务场景 - 告警消息路由
     */
    public void example8_AlarmMessageRouting(String xmlMessage) {
        try {
            // 1. 首先快速检查是否包含告警节点
            if (!StaxXmlParser.hasNodeIgnoreCase(xmlMessage, "alarmHeader")) {
                System.out.println("非告警消息，忽略处理");
                return;
            }

            // 2. 获取告警信息
            String alarmHeader = StaxXmlParser.getNodeValueIgnoreCase(xmlMessage, "alarmHeader");
            
            // 3. 根据告警级别路由到不同的处理器
            if (alarmHeader.contains("CRITICAL") || alarmHeader.contains("critical")) {
                handleCriticalAlarm(alarmHeader);
            } else if (alarmHeader.contains("WARNING") || alarmHeader.contains("warning")) {
                handleWarningAlarm(alarmHeader);
            } else {
                handleNormalAlarm(alarmHeader);
            }

        } catch (Exception e) {
            System.err.println("处理告警消息失败: " + e.getMessage());
        }
    }

    private void handleCriticalAlarm(String alarm) {
        System.out.println("🚨 处理严重告警: " + alarm);
        // 发送短信、邮件通知
        // 记录到数据库
        // 触发自动处理流程
    }

    private void handleWarningAlarm(String alarm) {
        System.out.println("⚠️  处理警告告警: " + alarm);
        // 记录到日志
        // 发送邮件通知
    }

    private void handleNormalAlarm(String alarm) {
        System.out.println("ℹ️  处理普通告警: " + alarm);
        // 仅记录到日志
    }

    /**
     * 示例9：批量处理XML消息
     */
    public void example9_BatchProcessing() {
        String[] messages = {
            "<msg><AlarmHeader>alarm1</AlarmHeader></msg>",
            "<msg><ALARMHEADER>alarm2</ALARMHEADER></msg>",
            "<msg><data>no alarm</data></msg>",
            "<msg><alarmheader>alarm3</alarmheader></msg>"
        };

        int alarmCount = 0;
        for (String msg : messages) {
            if (StaxXmlParser.hasNodeIgnoreCase(msg, "alarmHeader")) {
                alarmCount++;
                String value = StaxXmlParser.getNodeValueIgnoreCase(msg, "alarmHeader");
                System.out.println("发现告警 #" + alarmCount + ": " + value);
            }
        }

        System.out.println("总共处理 " + messages.length + " 条消息，发现 " + alarmCount + " 条告警");
    }

    /**
     * 示例10：错误处理
     */
    public void example10_ErrorHandling() {
        String invalidXml = "<root><unclosed>test</root>";

        // StAX 会在内部处理异常
        boolean exists = StaxXmlParser.hasNodeIgnoreCase(invalidXml, "alarmHeader");
        System.out.println("解析结果: " + exists);

        // 对于严格的场景，可以使用 DOM 并捕获异常
        try {
            boolean existsStrict = DomXmlParser.hasNodeIgnoreCase(invalidXml, "alarmHeader");
            System.out.println("严格解析结果: " + existsStrict);
        } catch (Exception e) {
            System.err.println("XML格式错误: " + e.getMessage());
        }
    }
}
