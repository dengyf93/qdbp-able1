package com.gitee.qdbp.tools.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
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
import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.result.IResultMessage;

/**
 * XML工具类
 *
 * @author zhaohuihua
 * @version 20210419
 */
public class XmlTools {

    public static Map<String, Object> xmlToJson(String xml) {
        XmlToJsonOptions options = new XmlToJsonOptions();

        // 是否使用驼峰命名
        // 如果为true, 则XML中的<USER_LIST>将会转换为userList
        options.setUseCamelNaming(true);

        // 是否使用属性容器: 
        // 如果为true, 属性都集中放在一个容器中; 
        // 如果为false则不加容器, 与子元素放在一起; 此时如果属性名与子节点名相同, 子节点会覆盖属性名
        options.setUseAttrContainer(false);
        // options.setAttrContainerName("$attrs"); // useAttrContainer=false时无效

        // 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称
        // <node x="111" y="222">333</node> --> { node:{ x:111, y:222, text:333 } }
        // 此例, 由于node有属性, 于是node变成了一个map节点, 那么这里的333必须要有字段名, 否则无法保存
        options.setTextContentName("text");

        return xmlToJson(xml, options);
    }

    public static Map<String, Object> xmlToJson(String xml, XmlToJsonOptions options) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document document;
        try (InputStream is = new ByteArrayInputStream(xml.getBytes(UTF8))) {
            DocumentBuilder builder = factory.newDocumentBuilder();
            document = builder.parse(is);
        } catch (ParserConfigurationException e) {
            throw new ServiceException(XmlErrorCode.XML_PARSE_ERROR, e);
        } catch (SAXException e) {
            throw new ServiceException(XmlErrorCode.XML_PARSE_ERROR, e);
        } catch (IOException e) {
            throw new ServiceException(XmlErrorCode.XML_READ_ERROR, e);
        }

        XmlToJsonOptions o = options != null ? options : new XmlToJsonOptions();
        // 获取xml根元素
        Element root = document.getDocumentElement();
        Map<String, Object> container = new LinkedHashMap<>();
        container.put(resolveMapKey(root.getNodeName(), o), doReadElement(root, o));
        return container;
    }

    private static String resolveMapKey(String nodeName, XmlToJsonOptions options) {
        if (options == null || !options.isUseCamelNaming()) {
            return nodeName;
        } else {
            return NamingTools.toCamelString(nodeName);
        }
    }

    private static Object doReadElement(Element element, XmlToJsonOptions options) {
        if (element.getNodeType() == Node.TEXT_NODE) {
            return element.getTextContent().trim();
        } else if (element.getNodeType() != Node.ELEMENT_NODE) {
            return null;
        }

        Map<String, Object> content = new LinkedHashMap<>();

        NamedNodeMap attrs = element.getAttributes();
        // 所有属性保存在$attrs中
        if (attrs != null && attrs.getLength() > 0) {
            // useAttrContainer: 是否使用属性容器
            // 如果为true, 属性都集中放在一个容器中;
            // 如果为false则不加容器, 与子元素放在一起; 此时如果属性名与子节点名相同, 子节点会覆盖属性名
            // <node x="111" y="222">333</node>
            // true  --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } }
            // false --> { node:{ x:111, y:222, $text:333 } }
            Map<String, Object> maps = content;
            if (options.isUseAttrContainer()) {
                maps = new LinkedHashMap<>();
                content.put(options.getAttrContainerName(), maps);
            }
            for (int i = 0; i < attrs.getLength(); i++) {
                Node node = attrs.item(i);
                maps.put(resolveMapKey(node.getNodeName(), options), node.getNodeValue());
            }
        }

        int textNodes = 0;
        int elemNodes = 0;
        List<Node> nodes = new ArrayList<>();
        NodeList nodeList = element.getChildNodes();
        for (int i = 0, z = nodeList == null ? 0 : nodeList.getLength(); i < z; i++) {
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
                if (string.trim().length() > 0) {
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
            if (string == null || string.trim().length() == 0) {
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
                return buffer.toString().trim();
            } else {
                // <node x="111" y="222">333</node> --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } } 
                content.put(options.getTextContentName(), buffer.toString().trim());
                return content;
            }
        } else if (elemNodes == 1 && textNodes == 0) {
            Node arrayNode = null;
            for (Node node : nodes) {
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    arrayNode = node;
                    break;
                }
            }
            if (arrayNode != null) {
                NamedNodeMap arrayAttrs = arrayNode.getAttributes();
                int arrayAttrSize = arrayAttrs == null ? 0 : arrayAttrs.getLength();
                // 没有属性, 且节点名称=array
                if (arrayAttrSize == 0 && arrayNode.getNodeName().equalsIgnoreCase(options.getArrayNodeName())) {
                    return doReadArray(arrayNode.getChildNodes(), options);
                }
            }
        }

        { // 存在element节点
            String lastName = null;
            String lastType = null;
            List<Node> sameTypeNodes = new ArrayList<>();
            Map<String, Integer> nodeTypeMaps = new LinkedHashMap<>();
            for (Node node : nodes) {
                String nodeType;
                String nodeName;
                if (node.getNodeType() == Node.TEXT_NODE) {
                    nodeName = options.getTextContentName();
                    nodeType = TEXT_NAME;
                } else {
                    nodeName = resolveMapKey(node.getNodeName(), options);
                    nodeType = "$element$" + nodeName;
                }
                if (lastType == null || lastType.equals(nodeType)) {
                    sameTypeNodes.add(node);
                    lastName = nodeName;
                    lastType = nodeType;
                } else {
                    doReadElements(content, sameTypeNodes, lastName, lastType, nodeTypeMaps, options);
                    sameTypeNodes.clear();
                    sameTypeNodes.add(node);
                    lastName = nodeName;
                    lastType = nodeType;
                }
            }
            if (!sameTypeNodes.isEmpty()) {
                doReadElements(content, sameTypeNodes, lastName, lastType, nodeTypeMaps, options);
                sameTypeNodes.clear();
            }
            return content;
        }
    }

    private static Object doReadArray(NodeList nodeList, XmlToJsonOptions options) {
        List<Object> list = new ArrayList<>();
        int nodeSize = nodeList == null ? 0 : nodeList.getLength();
        for (int i = 0; i < nodeSize; i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.TEXT_NODE) {
                String text = node.getTextContent().trim();
                if (text.length() > 0) {
                    list.add(text);
                }
            } else if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                Map<String, Object> map = new LinkedHashMap<>();
                map.put(resolveMapKey(element.getNodeName(), options), doReadElement(element, options));
                list.add(map);
            }
        }
        return list;
    }

    private static void doReadElements(Map<String, Object> content, List<Node> nodes, String lastName, String lastType,
            Map<String, Integer> nodeTypeMaps, XmlToJsonOptions options) {
        if (TEXT_NAME.equals(lastType)) {
            StringBuilder buffer = new StringBuilder();
            for (Node temp : nodes) {
                buffer.append(temp.getTextContent());
            }
            String string = buffer.toString().trim();
            if (string.length() > 0) {
                putToContent(content, string, lastName, lastType, nodeTypeMaps);
            }
        } else {
            List<Object> items = new ArrayList<>();
            for (Node temp : nodes) {
                Object item = doReadElement((Element) temp, options);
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

    /**
     * XML错误码
     *
     * @author zhaohuihua
     * @version 20210421
     */
    private enum XmlErrorCode implements IResultMessage {

        /** XML解析错误 **/
        XML_PARSE_ERROR,
        /** 文件读取失败 **/
        XML_READ_ERROR;

        /** {@inheritDoc} **/
        @Override
        public String getCode() {
            return this.name();
        }

        /** {@inheritDoc} **/
        @Override
        public String getMessage() {
            return LocaleTools.getMessage(this);
        }
    }

    public static class XmlToJsonOptions {

        /** 是否使用驼峰命名 **/
        private boolean useCamelNaming = true;
        /** 是否使用属性容器: 如果为true, 属性都集中放在一个容器中; 如果为false则不加容器, 与子元素放在一起 **/
        private boolean useAttrContainer = false;
        /** 属性容器名称 **/
        private String attrContainerName = ATTR_NAME;
        /** 文本内容的字段名称 **/
        private String textContentName = TEXT_NAME;
        /** 数组节点名称 (不区分大小写) **/
        private String arrayNodeName = ARRAY_NAME;

        /** 是否使用驼峰命名 **/
        public boolean isUseCamelNaming() {
            return useCamelNaming;
        }

        /** 是否使用驼峰命名 **/
        public void setUseCamelNaming(boolean useCamelNaming) {
            this.useCamelNaming = useCamelNaming;
        }

        /** 是否使用属性容器: 如果为true, 属性都集中放在一个容器中; 如果为false则不加容器, 与子元素放在一起 **/
        // <node x="111" y="222">333</node>
        // true  --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } }
        // false --> { node:{ x:111, y:222, $text:333 } }
        public boolean isUseAttrContainer() {
            return useAttrContainer;
        }

        /** 是否使用属性容器: 如果为true, 属性都集中放在一个容器中; 如果为false则不加容器, 与子元素放在一起 **/
        public void setUseAttrContainer(boolean useAttrContainer) {
            this.useAttrContainer = useAttrContainer;
        }

        /** 属性容器名称 **/
        public String getAttrContainerName() {
            return attrContainerName;
        }

        /** 属性容器名称 **/
        public void setAttrContainerName(String attrContainerName) {
            this.attrContainerName = VerifyTools.nvl(attrContainerName, ATTR_NAME);
        }

        /** 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称 **/
        // <node x="111" y="222">333</node> --> { node:{ x:111, y:222, $text:333 } }
        // 此例, 由于node有属性, 于是node变成了一个map节点, 那么这里的333必须要有字段名, 否则无法保存
        public String getTextContentName() {
            return textContentName;
        }

        /** 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称 **/
        public void setTextContentName(String textContentName) {
            this.textContentName = VerifyTools.nvl(textContentName, TEXT_NAME);
        }

        /** 数组节点名称 (不区分大小写) **/
        public String getArrayNodeName() {
            return arrayNodeName;
        }

        /** 数组节点名称 (不区分大小写) **/
        public void setArrayNodeName(String arrayNodeName) {
            this.arrayNodeName = arrayNodeName;
        }

    }

    private final static Charset UTF8 = StandardCharsets.UTF_8;
    private final static String ATTR_NAME = "$attrs";
    private final static String TEXT_NAME = "$text";
    private final static String ARRAY_NAME = "array";

    /** 静态工具类私有构造方法 **/
    private XmlTools() {
    }
}
