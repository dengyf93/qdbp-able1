package com.gitee.qdbp.tools.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * XML工具类
 *
 * @author zhaohuihua
 * @version 20210419
 */
public class XmlTools {

    /** 静态工具类私有构造方法 **/
    private XmlTools() {
    }

    public static Map<String, Object> xmlToJson(String xml) {
        String charset = getCharset(xml);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document document;
        try (InputStream is = new ByteArrayInputStream(xml.getBytes(charset));) {
            DocumentBuilder builder = factory.newDocumentBuilder();
            document = builder.parse(is);
        } catch (ParserConfigurationException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (SAXException e) {
            throw new ServiceException(XmlErrorCode.XML_PARSE_ERROR, e);
        } catch (IOException e) {
            throw new ServiceException(XmlErrorCode.XML_READ_ERROR, e);
        }

        // 获取xml根元素
        Element root = document.getDocumentElement();
        Map<String, Object> container = new LinkedHashMap<>();
        container.put(root.getNodeName(), doReadElement(root));
        return container;
    }

    private static Object doReadElement(Element element) {
        if (element.getNodeType() == Node.TEXT_NODE) {
            return StringTools.trim(element.getTextContent());
        } else if (element.getNodeType() != Node.ELEMENT_NODE) {
            return null;
        }

        Map<String, Object> content = new LinkedHashMap<>();
        // 所有属性保存在$attrs中
        NamedNodeMap attrs = element.getAttributes();
        if (attrs != null && attrs.getLength() > 0) {
            Map<String, String> maps = new LinkedHashMap<>();
            content.put("$attrs", maps);
            for (int i = 0; i < attrs.getLength(); i++) {
                Node node = attrs.item(i);
                String name = node.getNodeName();
                String value = node.getNodeValue();
                maps.put(name, value);
            }
        }

        int textNodes = 0;
        int elemNodes = 0;
        List<Node> nodes = new ArrayList<>();
        NodeList nodeList = element.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                elemNodes++;
                nodes.add(node);
            } else if (node.getNodeType() == Node.TEXT_NODE) {
                String string = node.getTextContent();
                if (string == null || string.length() == 0) {
                    continue;
                }
                nodes.add(node);
                if (StringTools.trim(string).length() > 0) {
                    textNodes++;
                }
            }
        }
        // 清除两element之间的空白的文本节点
        for (int z = nodes.size() - 1, i = z; i >= 0; i--) {
            if (i == z || i == 0) {
                continue;
            }
            Node node = nodes.get(i);
            if (node.getNodeType() != Node.TEXT_NODE) {
                continue;
            }
            Node prev = nodes.get(i - 1);
            if (prev.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Node next = nodes.get(i + 1);
            if (next.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            String string = node.getTextContent();
            if (string == null || StringTools.trim(string).length() == 0) {
                nodes.remove(i);
            }
        }
        // 连续同名节点解析为数组, 非连续的同名节点增加$2序号
        // 如: <parent> <aa>1</aa><aa>2</aa> <bb>3</bb> <aa>4</aa> <bb>5</bb> <aa>6</aa> </parent>
        // --> parent: { aa:[1,2], bb:3, aa$2:4, bb$2:5, aa$3:6 }
        // 如: <parent> 111 <aa>2</aa> 333 <bb>4</bb> </parent>
        // --> parent: { text:111, aa:2, text$2:333, bb:4 }
        if (elemNodes == 0 && textNodes == 0) { // 节点内容为空
            if (content.isEmpty()) {
                // <node /> --> { node:null } 
                return null;
            } else {
                // <node x="111" y="222" /> --> { node:{ $attrs:{ x:111, y:222 } } } 
                return content;
            }
        } else if (elemNodes == 0 && textNodes > 0) { // 只有文本节点
            StringBuilder buffer = new StringBuilder();
            for (Node node : nodes) {
                buffer.append(node.getTextContent());
            }
            if (content.isEmpty()) {
                // <node>111</node> --> { node:111 } 
                return StringTools.trim(buffer.toString());
            } else {
                // <node x="111" y="222">333</node> --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } } 
                content.put("$text", StringTools.trim(buffer.toString()));
                return content;
            }
        } else { // 存在element节点
            String lastName = null;
            String lastType = null;
            List<Node> sameTypeNodes = new ArrayList<>();
            Map<String, Integer> nodeTypeMaps = new LinkedHashMap<>();
            for (Node node : nodes) {
                String nodeType;
                String nodeName;
                if (node.getNodeType() == Node.TEXT_NODE) {
                    nodeName = nodeType = "$text";
                } else {
                    nodeName = node.getNodeName();
                    nodeType = "$element$" + node.getNodeName();
                }
                if (lastType == null || lastType.equals(nodeType)) {
                    sameTypeNodes.add(node);
                    lastName = nodeName;
                    lastType = nodeType;
                } else {
                    doReadElements(content, sameTypeNodes, lastName, lastType, nodeTypeMaps);
                    sameTypeNodes.clear();
                    sameTypeNodes.add(node);
                    lastName = nodeName;
                    lastType = nodeType;
                }
            }
            if (!sameTypeNodes.isEmpty()) {
                doReadElements(content, sameTypeNodes, lastName, lastType, nodeTypeMaps);
                sameTypeNodes.clear();
            }
            return content;
        }
    }

    private static void doReadElements(Map<String, Object> content, List<Node> nodes, String lastName, String lastType,
            Map<String, Integer> nodeTypeMaps) {
        if ("$text".equals(lastType)) {
            StringBuilder buffer = new StringBuilder();
            for (Node temp : nodes) {
                buffer.append(temp.getTextContent());
            }
            String string = StringTools.trim(buffer.toString());
            if (string.length() > 0) {
                putToContent(content, string, lastName, lastType, nodeTypeMaps);
            }
        } else {
            List<Object> items = new ArrayList<>();
            for (Node temp : nodes) {
                Object item = doReadElement((Element) temp);
                if (item != null) {
                    items.add(item);
                }
            }
            if (items.size() == 1) {
                Object item = items.get(0);
                putToContent(content, item, lastName, lastType, nodeTypeMaps);
            } else if (items.size() > 0) {
                putToContent(content, items, lastName, lastType, nodeTypeMaps);
            }
        }
    }

    private static void putToContent(Map<String, Object> content, Object item, String lastName, String lastType,
            Map<String, Integer> nodeTypeMaps) {
        if (!nodeTypeMaps.containsKey(lastType)) {
            content.put(lastName, item);
            nodeTypeMaps.put(lastType, 1);
        } else {
            int nextIndex = nodeTypeMaps.get(lastType) + 1;
            content.put(lastName + '$' + nextIndex, item);
            nodeTypeMaps.put(lastType, nextIndex);
        }
    }

    private static String getCharset(String xml) {
        return "UTF-8";
    }

    /**
     * XML错误码
     *
     * @author zhaohuihua
     * @version 20210421
     */
    private enum XmlErrorCode implements IResultMessage {

        /** XML解析错误 **/
        XML_PARSE_ERROR("XML解析错误"),
        /** 文件读取失败 **/
        XML_READ_ERROR("XML读取失败");

        /** 返回码描述 **/
        private final String message;

        /**
         * 构造函数
         *
         * @param message 返回码描述
         */
        private XmlErrorCode(String message) {
            this.message = message;
        }

        /** {@inheritDoc} **/
        @Override
        public String getCode() {
            return this.name();
        }

        /** {@inheritDoc} **/
        @Override
        public String getMessage() {
            return message;
        }
    }
}
