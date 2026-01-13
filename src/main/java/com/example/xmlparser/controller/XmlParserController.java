package com.example.xmlparser.controller;

import com.example.xmlparser.service.XmlMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * XML解析REST控制器
 */
@RestController
@RequestMapping("/api/xml")
public class XmlParserController {

    @Autowired
    private XmlMessageService xmlMessageService;

    /**
     * 检查XML中是否存在指定节点
     * @param request 包含xmlContent和nodeName的请求体
     * @return 检查结果
     */
    @PostMapping("/check-node")
    public Map<String, Object> checkNode(@RequestBody Map<String, String> request) {
        String xmlContent = request.get("xmlContent");
        String nodeName = request.get("nodeName");
        
        Map<String, Object> result = new HashMap<>();
        result.put("nodeName", nodeName);
        result.put("exists", xmlMessageService.hasNodeByStax(xmlContent, nodeName));
        
        return result;
    }

    /**
     * 获取节点值
     * @param request 包含xmlContent和nodeName的请求体
     * @return 节点值
     */
    @PostMapping("/get-node-value")
    public Map<String, Object> getNodeValue(@RequestBody Map<String, String> request) {
        String xmlContent = request.get("xmlContent");
        String nodeName = request.get("nodeName");
        
        Map<String, Object> result = new HashMap<>();
        result.put("nodeName", nodeName);
        result.put("value", xmlMessageService.getNodeValue(xmlContent, nodeName));
        
        return result;
    }

    /**
     * 使用不同解析器检查节点（对比测试）
     */
    @PostMapping("/check-node-all-parsers")
    public Map<String, Object> checkNodeAllParsers(@RequestBody Map<String, String> request) {
        String xmlContent = request.get("xmlContent");
        String nodeName = request.get("nodeName");
        
        Map<String, Object> result = new HashMap<>();
        result.put("nodeName", nodeName);
        result.put("dom", xmlMessageService.hasNodeByDom(xmlContent, nodeName));
        result.put("sax", xmlMessageService.hasNodeBySax(xmlContent, nodeName));
        result.put("stax", xmlMessageService.hasNodeByStax(xmlContent, nodeName));
        result.put("regex", xmlMessageService.hasNodeByRegex(xmlContent, nodeName));
        result.put("xpath", xmlMessageService.hasNodeByXPath(xmlContent, nodeName));
        
        return result;
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "XML Parser Service");
        return result;
    }
}
