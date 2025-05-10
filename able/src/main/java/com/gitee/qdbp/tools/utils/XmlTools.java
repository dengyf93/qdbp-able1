package com.gitee.qdbp.tools.utils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import com.gitee.qdbp.able.beans.KeyValue;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.result.IResultMessage;

/**
 * XML工具类
 *
 * @author zhaohuihua
 * @version 20210419
 */
public class XmlTools {

    /**
     * 将XML文本解析为JSON对象<br>
     * 建议使用 {@linkplain #xmlToJson(String, XmlToJsonOptions)}<br>
     * 例如: String xml = "&lt;node x='111' y='222'>333&lt;/node>"<br>
     * XmlTools.xmlToJson(xml, XmlToJsonOptions.recommend())<br>
     * 结果: { node: { x:"111", y:"222", text:"333" } }<br>
     * XmlTools.xmlToJson(xml, XmlToJsonOptions.defaults())<br>
     * 结果: { node: { "$attrs": { x:"111", y:"222" }, "$text":"333" } }<br>
     *
     * @param xml XML文本
     * @return JSON对象
     * @see XmlToJsonOptions#defaults()
     * @see XmlToJsonOptions#recommend()
     * @see XmlToJsonOptions#conservative()
     */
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
        KeyValue<?> result = doReadElement(root, o);
        return MapTools.create(result.getKey(), result.getValue());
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

    private static KeyValue<?> doReadElement(Node node, XmlToJsonOptions options) {
        String key = resolveMapKey(node.getNodeName(), options);
        if (node.getNodeType() == Node.TEXT_NODE || node.getNodeType() == Node.CDATA_SECTION_NODE) {
            return new KeyValue<>(key, node.getTextContent().trim());
        } else if (node.getNodeType() != Node.ELEMENT_NODE) {
            return new KeyValue<>(key, null);
        }

        Map<String, Object> attrs = doReadAttributes(node, options);

        List<NodeItem> items = doReadElements(node, options);

        if (items.isEmpty()) {
            // <array /> --> { array: null }
            // 这是一种错误格式, 不能作为数组使用, 因为没有下级KEY
            // 数组的正确格式是 <array> <item></item> <item></item> </array>
            if (attrs.isEmpty()) {
                // <node /> 既没有属性也没有子元素, 返回null
                return new KeyValue<>(key, null);
            } else {
                return new KeyValue<>(key, attrs);
            }
        }
        if (attrs.isEmpty() && items.size() == 1 && items.get(0).nodeType == Node.TEXT_NODE) {
            // <array>111</array> -->  { array: "111" }
            // 这是一种错误格式, 不能作为数组使用, 因为无法表示第二个节点
            // 数组的正确格式是 <array> <item>111</item> <item>222</item> </array>
            return new KeyValue<>(key, items.get(0).object);
        }

        // 没有属性, 且节点名称=array
        if (attrs.isEmpty() && options.isArrayNodeName(key)) {
            return doConvertToList(key, items);
        } else {
            KeyValue<?> data = doConvertToMap(key, items, attrs);
            FieldUseAttrValueMatcher fam = options.getFieldUseAttrValue();
            if (fam != null && VerifyTools.isNotBlank(key) && !attrs.isEmpty()) {
                String attrValue = fam.resolveAttrValue(key, attrs);
                if (VerifyTools.isNotBlank(attrValue)) {
                    String newKey = resolveMapKey(attrValue, options);
                    data.setKey(newKey);
                }
            }
            return data;
        }
    }

    private static List<NodeItem> doReadElements(Node node, XmlToJsonOptions options) {
        List<NodeItem> items = new ArrayList<>();
        NodeList children = node.getChildNodes();
        boolean lastIsText = false;
        for (int i = 0, z = children.getLength(); i < z; i++) {
            Node child = children.item(i);
            short nodeType = child.getNodeType();
            if (nodeType == Node.COMMENT_NODE) {
                continue;
            }
            if (nodeType == Node.ELEMENT_NODE) {
                KeyValue<?> item = doReadElement(child, options);
                items.add(new NodeItem(nodeType, item.getKey(), item.getValue()));
                lastIsText = false;
            } else if (nodeType == Node.TEXT_NODE || nodeType == Node.CDATA_SECTION_NODE) {
                String text = child.getTextContent();
                if (text != null && text.trim().length() > 0) {
                    if (lastIsText && !items.isEmpty()) {
                        items.get(items.size() - 1).appendString(text);
                    } else {
                        String nodeKey = options.getTextContentName();
                        items.add(new NodeItem(nodeType, nodeKey, text));
                    }
                }
                lastIsText = true;
            } else {
                lastIsText = false;
            }
        }
        if (options.isUseTextTrim()) {
            for (NodeItem item : items) {
                if (item.object instanceof String) {
                    item.object = StringTools.trim((String) item.object);
                }
            }
        }
        return items;
    }

    private static Map<String, Object> doReadAttributes(Node node, XmlToJsonOptions options) {
        NamedNodeMap attrs = node.getAttributes();
        Map<String, Object> result = new LinkedHashMap<>();
        if (attrs != null && attrs.getLength() > 0) {
            // useAttrContainer: 是否使用属性容器
            // 如果为true, 属性都集中放在一个容器中;
            // 如果为false则不加容器, 与子元素放在一起; 此时如果属性名与子节点名相同, 子节点会覆盖属性名
            // <node x="111" y="222">333</node>
            // true  --> { node:{ $attrs:{ x:111, y:222 }, $text:333 } }
            // false --> { node:{ x:111, y:222, $text:333 } }
            Map<String, Object> maps = result;
            if (options.isUseAttrContainer()) {
                maps = new LinkedHashMap<>();
                // 所有属性保存在$attrs中
                result.put(options.getAttrContainerName(), maps);
            }
            for (int i = 0; i < attrs.getLength(); i++) {
                Node attr = attrs.item(i);
                String nodeValue = attr.getNodeValue();
                if (options.isUseTextTrim()) {
                    nodeValue = StringTools.trim(nodeValue);
                }
                maps.put(resolveMapKey(attr.getNodeName(), options), nodeValue);
            }
        }
        return result;
    }

    private static KeyValue<?> doConvertToMap(String key, List<NodeItem> items, Map<String, Object> attrs) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (VerifyTools.isNotBlank(attrs)) {
            result.putAll(attrs);
        }
        // 连续同名节点解析为数组, 非连续的同名节点增加$2序号
        // 如: <parent> <aa>1</aa><aa>2</aa> <bb>3</bb> <aa>4</aa> <bb>5</bb> <aa>6</aa> <aa>7</aa> </parent>
        // --> parent: { aa:["1","2"], bb:"3", aa$2:"4", bb$2:"5", aa$3:["6","7"] }
        // 如: <parent> 111 <aa>2</aa> 333 <bb>4</bb> </parent>
        // --> parent: { text:"111", aa:"2", text$2:"333", bb:"4" }
        // 如: <parent> <array> <aa>1</aa> <aa>2</aa> </array> </parent>
        // --> parent: { aa:["1","2"] }
        // 如: <parent> <aa>1</aa> <array> <bb>2</bb> <bb>3</bb> <cc>4</cc> </array> </parent>
        // --> parent: { aa:"1", array:[ {bb:"2"}, {bb:"3"}, {cc:"4"} ] }
        String lastKey = null;
        String lastName = null;
        // 连续同名节点, 合并为一组
        Map<String, Integer> nodeNameMaps = new HashMap<>();
        for (NodeItem item : items) {
            String itemKey = "$" + item.nodeType + ":" + item.nodeName;
            String fieldName;
            if (!nodeNameMaps.containsKey(itemKey)) {
                // 新的节点
                fieldName = item.nodeName;
                nodeNameMaps.put(itemKey, 1);
                result.put(fieldName, item.object);
            } else if (itemKey.equals(lastKey)) {
                // 已存在且与前一个相同, 就是连续节点
                fieldName = lastName;
                List<Object> list = ConvertTools.parseList(result.get(fieldName));
                list.add(item.object);
                result.put(fieldName, list);
            } else {
                // 已存在但与前一个不同, 就是非连续节点, index累加
                int index = nodeNameMaps.get(itemKey);
                index ++;
                fieldName = item.nodeName + '$' + index;
                nodeNameMaps.put(itemKey, index);
                result.put(fieldName, item.object);
            }
            lastKey = itemKey;
            lastName = fieldName;
        }
        return new KeyValue<>(key, result);
    }

    private static KeyValue<?> doConvertToList(String key, List<NodeItem> items) {
        // 如果数组中的元素都是map且都只有一个key且这个key相同, 则提升为数组
        // <array> <user> </user> <user> </user> </array> --> { user: [ {}, {} ] }
        List<Object> childValues = new ArrayList<>();
        Map<Short, Set<String>> maps = new HashMap<>();
        for (NodeItem item : items) {
            childValues.add(item.object);
            if (maps.containsKey(item.nodeType)) {
                maps.get(item.nodeType).add(item.nodeName);
            } else {
                Set<String> nodeNames = new LinkedHashSet<>();
                nodeNames.add(item.nodeName);
                maps.put(item.nodeType, nodeNames);
            }
        }
        if (maps.size() == 1) {
            List<String> fieldNames = findValues(maps);
            if (fieldNames.size() == 1) {
                // 满足条件, 提升为数组
                // <array> <user> </user> <user> </user> </array> --> { user: [ {}, {} ] }
                String childKey = fieldNames.get(0);
                return new KeyValue<>(childKey, childValues);
            }
        }
        // 不满足条件, 无法提升为数组
        // <array> <user></user> <user></user> 111 <other></other> 222 </array>
        // --> { array: { user:{}, user$2:{}, $text:"111", other:{}, $text$2:"222" }
        return doConvertToMap(key, items, null);
    }

    private static <K, V, C extends Collection<V>> List<V> findValues(Map<K, C> maps) {
        List<V> values = new ArrayList<>();
        for (C item : maps.values()) {
            values.addAll(item);
        }
        return values;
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
         *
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
        /** 是否文本trim方法 **/
        private boolean useTextTrim = true;
        /** 使用节点的属性值作为字段名 **/
        // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
        private FieldUseAttrValueMatcher fieldUseAttrValue;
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

        /** 是否文本trim方法 **/
        public boolean isUseTextTrim() {
            return useTextTrim;
        }

        /** 是否文本trim方法 **/
        public XmlToJsonOptions setUseTextTrim(boolean useTextTrim) {
            this.useTextTrim = useTextTrim;
            return this;
        }

        /** 使用节点的属性值作为字段名 **/
        // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
        public FieldUseAttrValueMatcher getFieldUseAttrValue() {
            return fieldUseAttrValue;
        }

        /** 使用节点的属性值作为字段名 **/
        // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
        public XmlToJsonOptions setFieldUseAttrValue(FieldUseAttrValueMatcher fieldUseAttrValue) {
            this.fieldUseAttrValue = fieldUseAttrValue;
            return this;
        }

        /** 使用节点的属性值作为字段名 **/
        // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
        public XmlToJsonOptions setFieldUseAttrValue(List<String> nodeNames, String attrName) {
            this.fieldUseAttrValue = new SimpleFieldUseAttrValueMatcher(nodeNames, attrName);
            return this;
        }

        /** 使用节点的属性值作为字段名 **/
        // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
        public XmlToJsonOptions setFieldUseAttrValue(String nodeName, String attrName) {
            List<String> nodeNames = ConvertTools.toList(nodeName);
            this.fieldUseAttrValue = new SimpleFieldUseAttrValueMatcher(nodeNames, attrName);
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

    private static class NodeItem {

        private final short nodeType;

        private final String nodeName;

        private Object object;

        public NodeItem(short nodeType, String nodeKey, Object object) {
            this.nodeType = nodeType;
            this.nodeName = nodeKey;
            this.object = object;
        }

        public void appendString(String string) {
            this.object = this.object + string;
        }
    }

    /** 使用节点的属性值作为字段名 **/
    // <data name="TRAN_CODE">A001</data> --> { tranCode: "A001" }
    public interface FieldUseAttrValueMatcher {

        /** 获取作为字段名的属性值 **/
        String resolveAttrValue(String nodeName, Map<String, Object> attrs);
    }

    /** FieldUseAttrNameMatcher的简单实现类 **/
    private static class SimpleFieldUseAttrValueMatcher implements FieldUseAttrValueMatcher {

        /** 应用于哪些节点上 **/
        private final List<String> nodeNames;

        /** 使用哪个属性名作为字段名 **/
        private final String attrName;

        /** 构造函数 **/
        public SimpleFieldUseAttrValueMatcher(List<String> nodeNames, String attrName) {
            this.nodeNames = nodeNames;
            this.attrName = attrName;
        }

        @Override
        public String resolveAttrValue(String nodeName, Map<String, Object> attrs) {
            if (VerifyTools.isBlank(nodeNames) || !nodeNames.contains(nodeName)) {
                return null;
            }
            if (VerifyTools.isBlank(attrName) || !attrs.containsKey(attrName)) {
                return null;
            }
            return MapTools.getString(attrs, attrName);
        }
    }
}
