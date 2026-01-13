# XML Parser Project

一个完整的 Spring Boot XML 解析项目，对比了多种 XML 解析方案的性能和使用方式。

## 项目介绍

本项目实现了5种常见的 XML 解析方案，并提供了详细的性能测试对比：

### 支持的解析器

1. **DOM 解析器** (`DomXmlParser`)
   - 将整个 XML 加载到内存
   - 可以随机访问任意节点
   - 适用于需要频繁访问多个节点的场景

2. **SAX 解析器** (`SaxXmlParser`)
   - 事件驱动，流式处理
   - 内存占用最小
   - 适用于超大 XML 文件

3. **StAX 解析器** (`StaxXmlParser`) ⭐ **推荐**
   - 拉式解析，性能好
   - 代码简洁，易于维护
   - 适用于大多数场景

4. **正则表达式** (`RegexXmlParser`)
   - 速度最快
   - 不验证 XML 合法性
   - 适用于简单规范的 XML

5. **XPath 解析器** (`XPathXmlParser`)
   - 支持复杂查询
   - 功能强大
   - 适用于复杂的 XML 查询场景

## 核心功能

### 1. 不区分大小写的节点查找

所有解析器都支持不区分大小写查找节点，例如：
- `<alarmHeader>` ✅
- `<AlarmHeader>` ✅
- `<ALARMHEADER>` ✅
- `<aLaRmHeAdEr>` ✅

### 2. 性能测试

启动应用时会自动运行性能测试，对比不同解析器的性能。

### 3. REST API

提供 REST API 接口用于 XML 解析。

## 快速开始

### 1. 编译项目

```bash
mvn clean package
```

### 2. 运行应用

```bash
mvn spring-boot:run
```

或者：

```bash
java -jar target/xml-parser-1.0.0.jar
```

### 3. 查看性能测试结果

启动应用后，控制台会自动显示性能测试结果。

## API 使用示例

### 1. 检查节点是否存在

```bash
curl -X POST http://localhost:8080/api/xml/check-node \
  -H "Content-Type: application/json" \
  -d '{
    "xmlContent": "<root><AlarmHeader>test</AlarmHeader></root>",
    "nodeName": "alarmHeader"
  }'
```

响应：
```json
{
  "nodeName": "alarmHeader",
  "exists": true
}
```

### 2. 获取节点值

```bash
curl -X POST http://localhost:8080/api/xml/get-node-value \
  -H "Content-Type: application/json" \
  -d '{
    "xmlContent": "<root><AlarmHeader>告警信息</AlarmHeader></root>",
    "nodeName": "alarmHeader"
  }'
```

响应：
```json
{
  "nodeName": "alarmHeader",
  "value": "告警信息"
}
```

### 3. 对比所有解析器

```bash
curl -X POST http://localhost:8080/api/xml/check-node-all-parsers \
  -H "Content-Type: application/json" \
  -d '{
    "xmlContent": "<root><ALARMHEADER>test</ALARMHEADER></root>",
    "nodeName": "alarmHeader"
  }'
```

响应：
```json
{
  "nodeName": "alarmHeader",
  "dom": true,
  "sax": true,
  "stax": true,
  "regex": true,
  "xpath": true
}
```

## 代码使用示例

### 方式1：使用 Service 类（推荐）

```java
@Autowired
private XmlMessageService xmlMessageService;

public void processMessage(String xmlMessage) {
    // 检查节点是否存在
    if (xmlMessageService.hasAlarmHeader(xmlMessage)) {
        // 获取节点值
        String value = xmlMessageService.getAlarmHeaderValue(xmlMessage);
        System.out.println("告警信息: " + value);
    }
}
```

### 方式2：直接使用解析器

```java
// 使用 StAX（推荐）
boolean exists = StaxXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
String value = StaxXmlParser.getNodeValueIgnoreCase(xml, "alarmHeader");

// 使用正则（极速）
boolean exists = RegexXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");

// 使用 DOM（需要随机访问）
boolean exists = DomXmlParser.hasNodeIgnoreCase(xml, "alarmHeader");
```

## 性能测试结果示例

```
================================================================================
测试 100 个节点的XML
--------------------------------------------------------------------------------
性能排名（从快到慢）：
解析器           总耗时(ms)      平均耗时(μs)     相对速度
-----------------------------------------------------------------
正则表达式       156            15.60           1.00x
StAX解析器       289            28.90           1.85x
SAX解析器        412            41.20           2.64x
DOM解析器        856            85.60           5.49x
XPath解析器      1245           124.50          7.98x
================================================================================
```

## 项目结构

```
src/main/java/com/example/xmlparser/
├── XmlParserApplication.java          # 应用入口
├── parser/                             # 解析器实现
│   ├── DomXmlParser.java              # DOM解析器
│   ├── SaxXmlParser.java              # SAX解析器
│   ├── StaxXmlParser.java             # StAX解析器 ⭐
│   ├── RegexXmlParser.java            # 正则解析器
│   └── XPathXmlParser.java            # XPath解析器
├── service/                            # 服务层
│   └── XmlMessageService.java         # XML消息服务
├── controller/                         # 控制器
│   └── XmlParserController.java       # REST API
└── benchmark/                          # 性能测试
    └── PerformanceTest.java           # 性能对比测试

src/test/java/com/example/xmlparser/
└── XmlParserTest.java                 # 单元测试
```

## 选择建议

### 推荐方案：StAX 解析器

**优点：**
- ✅ 性能优秀（仅次于正则）
- ✅ 内存占用小
- ✅ 代码简洁易维护
- ✅ 验证 XML 合法性
- ✅ 适用于大多数场景

**使用场景：**
- 普通大小的 XML（< 10MB）
- 需要验证 XML 格式
- 生产环境推荐

### 备选方案1：正则表达式

**使用场景：**
- XML 格式非常规范且可信
- 对性能要求极高
- 不需要验证 XML 合法性

### 备选方案2：SAX 解析器

**使用场景：**
- 超大 XML 文件（> 100MB）
- 内存非常受限的环境
- 只需要顺序读取数据

## 运行单元测试

```bash
mvn test
```

## 技术栈

- Java 8
- Spring Boot 2.7.18
- JUnit 5
- Lombok
- Maven

## 许可证

MIT License
