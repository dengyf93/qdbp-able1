package com.gitee.qdbp.tools.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.result.IResultMessage;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * XML工具类
 *
 * @author zhaohuihua
 * @version 20210419
 */
public class XmlTools {

    public static Map<String, Object> xmlToJson(String xml) {
        return xmlToJson(xml, ARRAY_NAME);
    }

    public static Map<String, Object> xmlToJson(String xml, String arrayNodeNames) {
        XmlToJsonOptions options = XmlToJsonOptions.defaults().setArrayNodeName(arrayNodeNames);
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
        // 提升数组元素下相同的子节点
        upgradeArraySameNodes(container, o);
        return container;
    }

    // { parent: { array: [ {aa:1},{aa:2} ] } } 提升为 { parent: { aa:[1,2] } }
    @SuppressWarnings("unchecked")
    private static void upgradeArraySameNodes(Map<String, Object> map, XmlToJsonOptions o) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String nodeName = entry.getKey();
            Object nodeValue = entry.getValue();
            if (nodeValue instanceof Map) {
                upgradeArraySameNodes((Map<String, Object>) nodeValue, o);
            } else if (nodeValue instanceof List) {
                List<Object> list = (List<Object>) nodeValue;
                if (!o.isArrayNodeName(nodeName)) {
                    upgradeArraySameNodes(list, o);
                } else {
                    // 遇到数组节点
                    // 统计是否都是同名节点
                    boolean isSameNodes = true;
                    Set<Object> childNames = new HashSet<>();
                    List<Object> childValues = new ArrayList<>();
                    for (Object item : list) {
                        if (item instanceof Map) {
                            Map<?, ?> child = (Map<?, ?>) item;
                            if (child.size() != 1) {
                                isSameNodes = false;
                                break;
                            }
                            childNames.addAll(child.keySet());
                            childValues.addAll(child.values());
                        } else {
                            isSameNodes = false;
                            break;
                        }
                    }
                    // 只有一个节点
                    if (isSameNodes && childNames.size() == 1) {
                        Object childName = null;
                        for (Object item : childNames) {
                            childName = item;
                        }
                        upgradeArraySameNodes(childValues, o);
                        map.remove(nodeName);
                        map.put(childName.toString(), childValues);
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void upgradeArraySameNodes(List<Object> list, XmlToJsonOptions o) {
        for (Object item : list) {
            if (item instanceof Map) {
                upgradeArraySameNodes((Map<String, Object>) item, o);
            }
        }
    }

    private static String resolveMapKey(String nodeName, XmlToJsonOptions options) {
        if (options == null) {
            return nodeName;
        } else if (!options.isUseCamelNaming()) {
            return handleNamespacePrefix(nodeName, options);
        } else {
            return NamingTools.toCamelString(handleNamespacePrefix(nodeName, options));
        }
    }

    private static String handleNamespacePrefix(String nodeName, XmlToJsonOptions options) {
        NamespacePrefixStrategy strategy = options == null ? null : options.getNamespacePrefixStrategy();
        if (strategy == null) {
            return nodeName;
        }
        switch (strategy) {
            case REMOVE:
                return StringTools.removePrefixAt(nodeName, ":");
            case NORMALIZING:
                return StringTools.replace(nodeName, ":", "_");
            case DOLLAR_SEPARATOR:
                return StringTools.replace(nodeName, ":", "$");
            default:
                return nodeName;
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
        // 没有属性, 且节点名称=array
        if (content.isEmpty() && options.isArrayNodeName(element.getNodeName())) {
            if (elemNodes == 0 && textNodes == 0) { // 节点内容为空
                // <array /> --> []
                return new ArrayList<>();
            } else if (elemNodes == 0 && textNodes > 0) { // 只有文本节点
                StringBuilder buffer = new StringBuilder();
                for (Node node : nodes) {
                    buffer.append(node.getTextContent());
                }
                // <array>111</array> --> { node:111 }
                List<String> list = new ArrayList<>();
                list.add(buffer.toString().trim());
                return list;
            } else { // 存在element节点
                List<Object> list = new ArrayList<>();
                StringBuilder buffer = new StringBuilder();
                boolean lastIsText = false;
                for (Node node : nodes) {
                    if (node.getNodeType() == Node.TEXT_NODE) {
                        buffer.append(node.getTextContent().trim());
                        lastIsText = true;
                    } else if (node.getNodeType() == Node.ELEMENT_NODE) {
                        if (lastIsText) {
                            lastIsText = false;
                            String text = buffer.toString().trim();
                            buffer.setLength(0);
                            if (text.length() > 0) {
                                list.add(text);
                            }
                        }
                        Object nodeValue = doReadElement((Element) node, options);
                        Map<String, Object> map = new HashMap<>();
                        map.put(resolveMapKey(node.getNodeName(), options), nodeValue);
                        list.add(map);
                    }
                }
                if (lastIsText) {
                    String text = buffer.toString().trim();
                    if (text.length() > 0) {
                        list.add(text);
                    }
                }
                return list;
            }
        } else {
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
            } else { // 存在element节点
                String lastName = null;
                String lastType = null;
                List<Node> sameTypeNodes = new ArrayList<>();
                // 连续同名节点, 合并为一组
                Map<String, Integer> nodeTypeMaps = new LinkedHashMap<>();
                for (Node node : nodes) {
                    String nodeType;
                    String nodeName;
                    if (node.getNodeType() == Node.TEXT_NODE) {
                        nodeName = options.getTextContentName();
                        nodeType = TEXT_NAME;
                    } else if (node.getNodeType() == Node.ELEMENT_NODE) {
                        nodeName = resolveMapKey(node.getNodeName(), options);
                        nodeType = "$element$" + nodeName;
                    } else {
                        continue;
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
    }

    private static void doReadElements(Map<String, Object> content, List<Node> nodes, String nodeName, String nodeType,
            Map<String, Integer> nodeTypeMaps, XmlToJsonOptions options) {
        if (TEXT_NAME.equals(nodeType)) {
            StringBuilder buffer = new StringBuilder();
            for (Node temp : nodes) {
                buffer.append(temp.getTextContent());
            }
            String string = buffer.toString().trim();
            if (string.length() > 0) {
                putToContent(content, string, nodeName, nodeType, nodeTypeMaps);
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
                putToContent(content, item, nodeName, nodeType, nodeTypeMaps);
            } else if (items.size() > 0) {
                putToContent(content, items, nodeName, nodeType, nodeTypeMaps);
            }
        }
    }

    private static void putToContent(Map<String, Object> content, Object item, String nodeName, String nodeType,
            Map<String, Integer> nodeTypeMaps) {
        if (!nodeTypeMaps.containsKey(nodeType)) {
            content.put(nodeName, item);
            nodeTypeMaps.put(nodeType, 1);
        } else {
            int nextIndex = nodeTypeMaps.get(nodeType) + 1;
            content.put(nodeName + '$' + nextIndex, item);
            nodeTypeMaps.put(nodeType, nextIndex);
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

        /**
         * 推荐选项 (解析结果有可能与旧版本不一致)<br>
         * 1. 字段使用驼峰命名<br>
         * -- &lt;USER_LIST>将会转换为userList<br>
         * 2. 属性不使用容器, 属性与子元素放在一起<br>
         * -- 如果属性名与子节点名相同, 子节点会覆盖属性名<br>
         * 3. 文本内容的字段名称为text (如果节点有属性, 则节点中的文本内容需要有字段名称)<br>
         * -- &lt;node x="111" y="222">333&lt;/node> --> { node:{ x:111, y:222, text:333 } }<br>
         * 4. 数组节点名称为array,list<br>
         * -- &lt;array> &lt;aa>1&lt;/aa> &lt;aa>2&lt;/aa> &lt;/array> --> { aa:[1,2] }<br>
         * 5. 命名空间前缀处理策略为移除<br>
         * -- &lt;soap:Body>转换为为body
         * @return 推荐选项
         * @since 5.5.10
         */
        public static XmlToJsonOptions recommend() {
            XmlToJsonOptions options = defaults();
            // REMOTE: 移除, <soap:Body>转换为body
            options.setNamespacePrefixStrategy(NamespacePrefixStrategy.REMOVE);
            return options;
        }

        /**
         * 默认选项 (与旧版本保持一致)<br>
         * 1. 字段使用驼峰命名<br>
         * -- &lt;USER_LIST>将会转换为userList<br>
         * 2. 属性不使用容器, 属性与子元素放在一起<br>
         * -- 如果属性名与子节点名相同, 子节点会覆盖属性名<br>
         * 3. 文本内容的字段名称为text (如果节点有属性, 则节点中的文本内容需要有字段名称)<br>
         * -- &lt;node x="111" y="222">333&lt;/node> --> { node:{ x:111, y:222, text:333 } }<br>
         * 4. 数组节点名称为array,list<br>
         * -- &lt;array> &lt;aa>1&lt;/aa> &lt;aa>2&lt;/aa> &lt;/array> --> { aa:[1,2] }<br>
         * 5. 命名空间前缀处理策略为不处理<br>
         * -- &lt;soap:Body>转换为为soap:body
         *
         * @return 默认选项
         * @since 5.5.10
         */
        public static XmlToJsonOptions defaults() {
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
            // 上例, 由于node有属性, 于是node变成了一个map节点, 那么这里的333必须要有字段名, 否则无法保存
            options.setTextContentName("text");

            // 数组节点名称
            // <array> <aa>1</aa> <aa>2</aa> </array>
            // 上例: array下全是同名节点, 将会合并为数组 { aa:[1,2] }
            // <array> <aa>1</aa> </array>
            // 上例: array下只有一个节点, 也会合并为数组 { aa:[1] }
            // <array> <aa>1</aa> <aa>2</aa> <bb>3</bb> 444 </array>
            // 上例: array下存在不同名的节点, 将会包装为数组 { array:[ {aa:1}, {aa:2}, {bb:3}, 444 ] }
            // <array> 1 </array>
            // 上例: array下只有一个文本节点, 也会包装为数组 { array:[1] }
            options.setArrayNodeName(ARRAY_NAME);

            // NONE: 不处理, <soap:Body>转换为soap:body
            // REMOTE: 移除, <soap:Body>转换为body
            // NORMALIZING: 标准化处理, <soap:Body>转换为soapBody
            // DOLLAR_SEPARATOR: 使用$分隔符, <soap:Body>转换为soap$Body
            options.setNamespacePrefixStrategy(NamespacePrefixStrategy.NONE);

            return options;
        }

        /**
         * 保守选项 (尽量少转换多保留)<br>
         * 1. 字段不使用驼峰命名<br>
         * -- &lt;USER_LIST>将会转换为USER_LIST<br>
         * 2. 属性使用容器, 容器名为'$attrs'<br>
         * -- 如果属性名与子节点名相同, 子节点会覆盖属性名<br>
         * 3. 文本内容的字段名称为$text (如果节点有属性, 则节点中的文本内容需要有字段名称)<br>
         * -- &lt;node x="111" y="222">333&lt;/node> --> { node:{ x:111, y:222, $text:333 } }<br>
         * 4. 数组节点名称为array,list<br>
         * -- &lt;array> &lt;aa>1&lt;/aa> &lt;aa>2&lt;/aa> &lt;/array> --> { aa:[1,2] }<br>
         * 5. 命名空间前缀处理策略为不处理<br>
         * -- &lt;soap:Body>转换为为soap:body
         *
         * @return 保守选项
         * @since 5.5.10
         */
        public static XmlToJsonOptions conservative() {
            XmlToJsonOptions options = new XmlToJsonOptions();

            // 是否使用驼峰命名
            // 如果为true, 则XML中的<USER_LIST>将会转换为userList
            options.setUseCamelNaming(false);

            // 是否使用属性容器:
            // 如果为true, 属性都集中放在一个容器中;
            // 如果为false则不加容器, 与子元素放在一起; 此时如果属性名与子节点名相同, 子节点会覆盖属性名
            options.setUseAttrContainer(true);
            options.setAttrContainerName(ATTR_NAME);

            // 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称
            // <node x="111" y="222">333</node> --> { node:{ x:111, y:222, text:333 } }
            // 上例, 由于node有属性, 于是node变成了一个map节点, 那么这里的333必须要有字段名, 否则无法保存
            options.setTextContentName(TEXT_NAME);

            // 数组节点名称
            // <array> <aa>1</aa> <aa>2</aa> </array>
            // 上例: array下全是同名节点, 将会合并为数组 { aa:[1,2] }
            // <array> <aa>1</aa> </array>
            // 上例: array下只有一个节点, 也会合并为数组 { aa:[1] }
            // <array> <aa>1</aa> <aa>2</aa> <bb>3</bb> 444 </array>
            // 上例: array下存在不同名的节点, 将会包装为数组 { array:[ {aa:1}, {aa:2}, {bb:3}, 444 ] }
            // <array> 1 </array>
            // 上例: array下只有一个文本节点, 也会包装为数组 { array:[1] }
            options.setArrayNodeName(ARRAY_NAME);

            // NONE: 不处理, <soap:Body>转换为soap:body
            // REMOTE: 移除, <soap:Body>转换为body
            // NORMALIZING: 标准化处理, <soap:Body>转换为soapBody
            // DOLLAR_SEPARATOR: 使用$分隔符, <soap:Body>转换为soap$Body
            options.setNamespacePrefixStrategy(NamespacePrefixStrategy.NONE);

            return options;
        }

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
        /** 数组节点匹配接口 **/
        private StringMatcher arrayNodeMatcher;
        /** 命名空间前缀处理策略 **/
        private NamespacePrefixStrategy namespacePrefixStrategy = NamespacePrefixStrategy.NONE;

        /** 是否使用驼峰命名 **/
        public boolean isUseCamelNaming() {
            return useCamelNaming;
        }

        /** 是否使用驼峰命名 **/
        public XmlToJsonOptions setUseCamelNaming(boolean useCamelNaming) {
            this.useCamelNaming = useCamelNaming;
            return this;
        }

        /** 是否使用属性容器: 如果为true, 属性都集中放在一个容器中; 如果为false则不加容器, 与子元素放在一起 **/
        // <node x="111" y="222">333</node>
        // true  --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } }
        // false --> { node:{ x:111, y:222, $text:333 } }
        public boolean isUseAttrContainer() {
            return useAttrContainer;
        }

        /** 是否使用属性容器: 如果为true, 属性都集中放在一个容器中; 如果为false则不加容器, 与子元素放在一起 **/
        public XmlToJsonOptions setUseAttrContainer(boolean useAttrContainer) {
            this.useAttrContainer = useAttrContainer;
            return this;
        }

        /** 属性容器名称 **/
        public String getAttrContainerName() {
            return attrContainerName;
        }

        /** 属性容器名称 **/
        public XmlToJsonOptions setAttrContainerName(String attrContainerName) {
            this.attrContainerName = VerifyTools.nvl(attrContainerName, ATTR_NAME);
            return this;
        }

        /** 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称 **/
        // <node x="111" y="222">333</node> --> { node:{ x:111, y:222, $text:333 } }
        // 此例, 由于node有属性, 于是node变成了一个map节点, 那么这里的333必须要有字段名, 否则无法保存
        public String getTextContentName() {
            return textContentName;
        }

        /** 文本内容的字段名称, 如果节点有属性, 则节点中的文本内容需要有字段名称 **/
        public XmlToJsonOptions setTextContentName(String textContentName) {
            this.textContentName = VerifyTools.nvl(textContentName, TEXT_NAME);
            return this;
        }

        /** 数组节点名称 (不区分大小写) **/
        public String getArrayNodeName() {
            return arrayNodeName;
        }

        /** 数组节点名称 (不区分大小写) **/
        public XmlToJsonOptions setArrayNodeName(String arrayNodeName) {
            this.arrayNodeName = arrayNodeName;
            return this;
        }

        /** 数组节点名称 (不区分大小写) **/
        public XmlToJsonOptions addArrayNodeName(String arrayNodeName) {
            this.arrayNodeName = StringTools.concat(',', this.arrayNodeName, arrayNodeName);
            return this;
        }

        /** 数组节点匹配接口 **/
        public StringMatcher getArrayNodeMatcher() {
            return arrayNodeMatcher;
        }

        /** 数组节点匹配接口 **/
        public XmlToJsonOptions setArrayNodeMatcher(StringMatcher arrayNodeMatcher) {
            this.arrayNodeMatcher = arrayNodeMatcher;
            return this;
        }

        /** 判断是不是数组节点名称 (不区分大小写) **/
        public boolean isArrayNodeName(String nodeName) {
            List<String> arrayNodeNames = StringTools.splits(this.arrayNodeName, ',');
            for (String item : arrayNodeNames) {
                if (item.equalsIgnoreCase(nodeName)) {
                    return true;
                }
            }
            return arrayNodeMatcher != null && arrayNodeMatcher.matches(nodeName);
        }

        /** 命名空间前缀处理策略 **/
        public NamespacePrefixStrategy getNamespacePrefixStrategy() {
            return namespacePrefixStrategy;
        }

        /** 命名空间前缀处理策略 **/
        public XmlToJsonOptions setNamespacePrefixStrategy(NamespacePrefixStrategy namespacePrefixStrategy) {
            this.namespacePrefixStrategy = namespacePrefixStrategy;
            return this;
        }
    }

    private final static Charset UTF8 = StandardCharsets.UTF_8;
    private final static String ATTR_NAME = "$attrs";
    private final static String TEXT_NAME = "$text";
    private final static String ARRAY_NAME = "array,list";

    /** 静态工具类私有构造方法 **/
    private XmlTools() {
    }

    /** 命名空间前缀处理策略 **/
    public enum NamespacePrefixStrategy {
        /** 不处理, <soap:Body>转换为soap:body **/
        NONE,
        /** 移除, <soap:Body>转换为body **/
        REMOVE,
        /** 标准化处理, <soap:Body>转换为soapBody **/
        NORMALIZING,
        /** 使用$分隔符, <soap:Body>转换为soap$Body **/
        DOLLAR_SEPARATOR
    }
}
