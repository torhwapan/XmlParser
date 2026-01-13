package com.example.xmlparser;

import com.example.xmlparser.parser.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * XML解析器单元测试
 */
public class XmlParserTest {

    // 测试用的XML字符串 - 小写节点
    private static final String XML_LOWERCASE = 
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<root>" +
        "  <header>Test Header</header>" +
        "  <alarmheader>小写告警信息</alarmheader>" +
        "  <body>Test Body</body>" +
        "</root>";

    // 测试用的XML字符串 - 大写节点
    private static final String XML_UPPERCASE = 
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<root>" +
        "  <header>Test Header</header>" +
        "  <ALARMHEADER>大写告警信息</ALARMHEADER>" +
        "  <body>Test Body</body>" +
        "</root>";

    // 测试用的XML字符串 - 混合大小写节点
    private static final String XML_MIXEDCASE = 
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<root>" +
        "  <header>Test Header</header>" +
        "  <AlarmHeader>混合大小写告警信息</AlarmHeader>" +
        "  <body>Test Body</body>" +
        "</root>";

    // 测试用的XML字符串 - 没有目标节点
    private static final String XML_NO_TARGET = 
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<root>" +
        "  <header>Test Header</header>" +
        "  <body>Test Body</body>" +
        "</root>";

    @Test
    @DisplayName("DOM解析器 - 检查小写节点")
    public void testDomParserLowercase() throws Exception {
        assertTrue(DomXmlParser.hasNodeIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertEquals("小写告警信息", DomXmlParser.getNodeValueIgnoreCase(XML_LOWERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("DOM解析器 - 检查大写节点")
    public void testDomParserUppercase() throws Exception {
        assertTrue(DomXmlParser.hasNodeIgnoreCase(XML_UPPERCASE, "alarmHeader"));
        assertEquals("大写告警信息", DomXmlParser.getNodeValueIgnoreCase(XML_UPPERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("DOM解析器 - 检查混合大小写节点")
    public void testDomParserMixedcase() throws Exception {
        assertTrue(DomXmlParser.hasNodeIgnoreCase(XML_MIXEDCASE, "alarmHeader"));
        assertEquals("混合大小写告警信息", DomXmlParser.getNodeValueIgnoreCase(XML_MIXEDCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("DOM解析器 - 节点不存在")
    public void testDomParserNotFound() throws Exception {
        assertFalse(DomXmlParser.hasNodeIgnoreCase(XML_NO_TARGET, "alarmHeader"));
        assertNull(DomXmlParser.getNodeValueIgnoreCase(XML_NO_TARGET, "alarmHeader"));
    }

    @Test
    @DisplayName("SAX解析器 - 检查所有情况")
    public void testSaxParser() throws Exception {
        assertTrue(SaxXmlParser.hasNodeIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertTrue(SaxXmlParser.hasNodeIgnoreCase(XML_UPPERCASE, "alarmHeader"));
        assertTrue(SaxXmlParser.hasNodeIgnoreCase(XML_MIXEDCASE, "alarmHeader"));
        assertFalse(SaxXmlParser.hasNodeIgnoreCase(XML_NO_TARGET, "alarmHeader"));
        
        assertEquals("小写告警信息", SaxXmlParser.getNodeValueIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertEquals("大写告警信息", SaxXmlParser.getNodeValueIgnoreCase(XML_UPPERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("StAX解析器 - 检查所有情况")
    public void testStaxParser() {
        assertTrue(StaxXmlParser.hasNodeIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertTrue(StaxXmlParser.hasNodeIgnoreCase(XML_UPPERCASE, "alarmHeader"));
        assertTrue(StaxXmlParser.hasNodeIgnoreCase(XML_MIXEDCASE, "alarmHeader"));
        assertFalse(StaxXmlParser.hasNodeIgnoreCase(XML_NO_TARGET, "alarmHeader"));
        
        assertEquals("小写告警信息", StaxXmlParser.getNodeValueIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertEquals("大写告警信息", StaxXmlParser.getNodeValueIgnoreCase(XML_UPPERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("正则表达式解析器 - 检查所有情况")
    public void testRegexParser() {
        assertTrue(RegexXmlParser.hasNodeIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertTrue(RegexXmlParser.hasNodeIgnoreCase(XML_UPPERCASE, "alarmHeader"));
        assertTrue(RegexXmlParser.hasNodeIgnoreCase(XML_MIXEDCASE, "alarmHeader"));
        assertFalse(RegexXmlParser.hasNodeIgnoreCase(XML_NO_TARGET, "alarmHeader"));
        
        assertEquals("小写告警信息", RegexXmlParser.getNodeValueIgnoreCase(XML_LOWERCASE, "alarmHeader"));
        assertEquals("大写告警信息", RegexXmlParser.getNodeValueIgnoreCase(XML_UPPERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("XPath解析器 - 检查所有情况")
    public void testXPathParser() throws Exception {
        assertTrue(XPathXmlParser.hasNodeIgnoreCaseXPath(XML_LOWERCASE, "alarmHeader"));
        assertTrue(XPathXmlParser.hasNodeIgnoreCaseXPath(XML_UPPERCASE, "alarmHeader"));
        assertTrue(XPathXmlParser.hasNodeIgnoreCaseXPath(XML_MIXEDCASE, "alarmHeader"));
        assertFalse(XPathXmlParser.hasNodeIgnoreCaseXPath(XML_NO_TARGET, "alarmHeader"));
        
        assertEquals("小写告警信息", XPathXmlParser.getNodeValueXPath(XML_LOWERCASE, "alarmHeader"));
        assertEquals("大写告警信息", XPathXmlParser.getNodeValueXPath(XML_UPPERCASE, "alarmHeader"));
    }

    @Test
    @DisplayName("所有解析器结果一致性测试")
    public void testAllParsersConsistency() throws Exception {
        String[] xmls = {XML_LOWERCASE, XML_UPPERCASE, XML_MIXEDCASE, XML_NO_TARGET};
        
        for (String xml : xmls) {
            boolean domResult = DomXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
            boolean saxResult = SaxXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
            boolean staxResult = StaxXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
            boolean regexResult = RegexXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
            boolean xpathResult = XPathXmlParser.hasNodeIgnoreCaseXPath(xml, "alarmHeader");
            
            // 所有解析器的结果应该一致
            assertEquals(domResult, saxResult, "DOM和SAX结果不一致");
            assertEquals(domResult, staxResult, "DOM和StAX结果不一致");
            assertEquals(domResult, regexResult, "DOM和Regex结果不一致");
            assertEquals(domResult, xpathResult, "DOM和XPath结果不一致");
        }
    }

    @Test
    @DisplayName("测试复杂XML结构")
    public void testComplexXml() throws Exception {
        String complexXml = 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<root>" +
            "  <level1>" +
            "    <level2>" +
            "      <AlarmHeader>嵌套告警</AlarmHeader>" +
            "    </level2>" +
            "  </level1>" +
            "</root>";
        
        assertTrue(DomXmlParser.hasNodeIgnoreCase(complexXml, "alarmHeader"));
        assertTrue(SaxXmlParser.hasNodeIgnoreCase(complexXml, "alarmHeader"));
        assertTrue(StaxXmlParser.hasNodeIgnoreCase(complexXml, "alarmHeader"));
        assertTrue(RegexXmlParser.hasNodeIgnoreCase(complexXml, "alarmHeader"));
    }

    @Test
    @DisplayName("测试带属性的节点")
    public void testNodeWithAttributes() throws Exception {
        String xmlWithAttr = 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<root>" +
            "  <AlarmHeader type=\"urgent\" level=\"high\">重要告警</AlarmHeader>" +
            "</root>";
        
        assertTrue(StaxXmlParser.hasNodeIgnoreCase(xmlWithAttr, "alarmHeader"));
        assertEquals("重要告警", StaxXmlParser.getNodeValueIgnoreCase(xmlWithAttr, "alarmHeader"));
        
        java.util.Map<String, String> attributes = StaxXmlParser.getNodeAttributes(xmlWithAttr, "alarmHeader");
        assertEquals("urgent", attributes.get("type"));
        assertEquals("high", attributes.get("level"));
    }
}
