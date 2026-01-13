package com.example.xmlparser.benchmark;

import com.example.xmlparser.parser.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 性能测试对比
 * 启动时自动运行性能测试
 */
@Slf4j
@Component
public class PerformanceTest implements CommandLineRunner {

    @Override
    public void run(String... args) {
        log.info("=".repeat(80));
        log.info("开始XML解析器性能测试");
        log.info("=".repeat(80));
        
        // 运行性能测试
        runPerformanceTests();
    }

    /**
     * 运行性能测试
     */
    public void runPerformanceTests() {
        // 测试不同大小的XML
        int[] nodeCounts = {10, 100, 500, 1000};
        
        for (int nodeCount : nodeCounts) {
            log.info("\n" + "-".repeat(80));
            log.info("测试 {} 个节点的XML", nodeCount);
            log.info("-".repeat(80));
            
            String xml = generateLargeXml(nodeCount);
            String nodeName = "alarmHeader";
            int iterations = nodeCount <= 100 ? 10000 : 1000;
            
            testAllParsers(xml, nodeName, iterations);
        }
        
        log.info("\n" + "=".repeat(80));
        log.info("性能测试完成");
        log.info("=".repeat(80));
    }

    /**
     * 测试所有解析器
     */
    private void testAllParsers(String xml, String nodeName, int iterations) {
        List<TestResult> results = new ArrayList<>();
        
        // 预热JVM
        warmup(xml, nodeName);
        
        // 测试正则表达式方式
        results.add(testParser("正则表达式", () -> {
            try {
                return RegexXmlParser.hasNodeIgnoreCase(xml, nodeName);
            } catch (Exception e) {
                return false;
            }
        }, iterations));
        
        // 测试StAX方式
        results.add(testParser("StAX解析器", () -> {
            try {
                return StaxXmlParser.hasNodeIgnoreCase(xml, nodeName);
            } catch (Exception e) {
                return false;
            }
        }, iterations));
        
        // 测试SAX方式
        results.add(testParser("SAX解析器", () -> {
            try {
                return SaxXmlParser.hasNodeIgnoreCase(xml, nodeName);
            } catch (Exception e) {
                return false;
            }
        }, iterations));
        
        // 测试DOM方式
        results.add(testParser("DOM解析器", () -> {
            try {
                return DomXmlParser.hasNodeIgnoreCase(xml, nodeName);
            } catch (Exception e) {
                return false;
            }
        }, iterations));
        
        // 测试XPath方式
        results.add(testParser("XPath解析器", () -> {
            try {
                return XPathXmlParser.hasNodeIgnoreCaseXPath(xml, nodeName);
            } catch (Exception e) {
                return false;
            }
        }, iterations));
        
        // 排序并输出结果
        results.sort((a, b) -> Long.compare(a.totalTime, b.totalTime));
        
        log.info("\n性能排名（从快到慢）：");
        log.info(String.format("%-15s %-15s %-15s %-15s", "解析器", "总耗时(ms)", "平均耗时(μs)", "相对速度"));
        log.info("-".repeat(65));
        
        long fastestTime = results.get(0).totalTime;
        for (TestResult result : results) {
            double relative = (double) result.totalTime / fastestTime;
            log.info(String.format("%-15s %-15d %-15.2f %-15s", 
                result.parserName, 
                result.totalTime,
                result.avgTime,
                String.format("%.2fx", relative)));
        }
    }

    /**
     * 测试单个解析器
     */
    private TestResult testParser(String name, ParserFunction parser, int iterations) {
        long startTime = System.nanoTime();
        
        for (int i = 0; i < iterations; i++) {
            parser.parse();
        }
        
        long endTime = System.nanoTime();
        long totalTime = (endTime - startTime) / 1_000_000; // 转换为毫秒
        double avgTime = (double) (endTime - startTime) / iterations / 1000; // 转换为微秒
        
        return new TestResult(name, totalTime, avgTime);
    }

    /**
     * JVM预热
     */
    private void warmup(String xml, String nodeName) {
        for (int i = 0; i < 100; i++) {
            try {
                RegexXmlParser.hasNodeIgnoreCase(xml, nodeName);
                StaxXmlParser.hasNodeIgnoreCase(xml, nodeName);
                SaxXmlParser.hasNodeIgnoreCase(xml, nodeName);
                DomXmlParser.hasNodeIgnoreCase(xml, nodeName);
            } catch (Exception e) {
                // 忽略
            }
        }
    }

    /**
     * 生成大型XML用于测试
     */
    private String generateLargeXml(int nodeCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<root>");
        
        for (int i = 0; i < nodeCount; i++) {
            sb.append("<node").append(i).append(">");
            sb.append("value").append(i);
            sb.append("</node").append(i).append(">");
        }
        
        // 添加目标节点（大写）
        sb.append("<AlarmHeader>测试告警信息</AlarmHeader>");
        
        // 添加更多节点
        for (int i = 0; i < 10; i++) {
            sb.append("<extraNode").append(i).append(">");
            sb.append("extraValue").append(i);
            sb.append("</extraNode").append(i).append(">");
        }
        
        sb.append("</root>");
        return sb.toString();
    }

    /**
     * 函数式接口
     */
    @FunctionalInterface
    interface ParserFunction {
        boolean parse();
    }

    /**
     * 测试结果
     */
    static class TestResult {
        String parserName;
        long totalTime;
        double avgTime;

        TestResult(String parserName, long totalTime, double avgTime) {
            this.parserName = parserName;
            this.totalTime = totalTime;
            this.avgTime = avgTime;
        }
    }
}
