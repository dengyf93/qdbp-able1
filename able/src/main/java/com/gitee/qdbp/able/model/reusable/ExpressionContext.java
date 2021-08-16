package com.gitee.qdbp.able.model.reusable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.tools.parse.MethodParamItems;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 表达式上下文
 *
 * @author zhaohuihua
 * @version 20210808
 */
public class ExpressionContext {

    /** 预置环境变量, 通过#{xxx}取值 **/
    private final Map<String, Object> preset = new HashMap<>();
    /** 类的导入信息, key=&#64;类名简称, value=类名全称 **/
    private final Map<String, String> imports = new HashMap<>();
    /** 值栈包装类的构造函数 **/
    private Constructor<? extends StackWrapper> stackWrapperConstructor;
    /** 值栈函数的方法名 **/
    private final Map<String, ?> stackFunctions = new HashMap<>();
    /** 值栈函数的String类型的参数, key=method#0 **/
    private final Map<String, ?> stackMethodStringParams = new HashMap<>();

    /**
     * 获取预置环境变量容器
     *
     * @return 预置环境变量容器
     */
    public Map<String, Object> preset() {
        return preset;
    }

    /**
     * 增加类的导入信息
     * 
     * @param clazz 类名
     */
    public void addImportClass(Class<?> clazz) {
        String shortName = '@' + clazz.getSimpleName();
        String className = clazz.getName();
        String oldClassName = this.imports.get(shortName);
        if (className.equals(oldClassName)) {
            return;
        }
        this.imports.put(shortName, className);
    }

    /**
     * 增加类的导入信息
     * 
     * @param imports 类名全称, 如: com.qdbp.xxx.EntityTools
     */
    public void addImportClasses(Collection<String> imports) {
        for (String item : imports) {
            this.addImportClass(item);
        }
    }

    /**
     * 增加类的导入信息
     * 
     * @param classFullName 类名全称, 如: com.qdbp.xxx.EntityTools
     */
    public void addImportClass(String classFullName) {
        VerifyTools.requireNotBlank(classFullName, "classFullName");
        String shortName;
        int dotIndex = classFullName.lastIndexOf('.');
        if (dotIndex < 0) {
            shortName = '@' + classFullName;
        } else {
            shortName = '@' + classFullName.substring(dotIndex + 1);
        }
        String oldClassName = this.imports.get(shortName);
        if (classFullName.equals(oldClassName)) {
            return;
        }

        try {
            Class.forName(classFullName);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Class not found: " + classFullName);
        }
        this.imports.put(shortName, classFullName);
    }

    /**
     * 创建植栈包装对象
     * 
     * @param constructor 构造函数
     * @param map Map参数
     * @return StackWrapper对象
     */
    public StackWrapper createStackWrapperInstance(Map<String, Object> map) {
        return createStackWrapperInstance(stackWrapperConstructor, map);
    }

    /**
     * 设置值栈自定义函数
     * 
     * @param stackFunctions 自定义函数
     */
    public void setStackFunction(Class<? extends StackWrapper> clazz) {
        this.stackWrapperConstructor = parseStackWrapperConstructor(clazz);
        Collection<Method> stackFunctions = parseStackFunctions(clazz);
        this.addStackFunctions(stackFunctions);
    }

    /**
     * 设置值栈定自定义函数构造方法
     * 
     * @param constructor 构造方法
     */
    protected void setStackWrapperConstructor(Constructor<? extends StackWrapper> constructor) {
        this.stackWrapperConstructor = constructor;
    }

    /**
     * 设置值栈自定义函数
     * 
     * @param stackFunctions 自定义函数
     */
    protected void addStackFunctions(Collection<Method> stackFunctions) {
        for (Method item : stackFunctions) {
            addStackFunction(item);
        }
    }

    /**
     * 设置值栈自定义函数
     * 
     * @param stackFunctions 自定义函数
     */
    protected void addStackFunction(Method method) {
        this.stackFunctions.put(method.getName(), null);
        Class<?>[] params = method.getParameterTypes();
        for (int i = 0; i < params.length; i++) {
            if (params[i] == String.class) {
                String key = method.getName() + "#" + i;
                this.stackMethodStringParams.put(key, null);
            }
        }
    }

    /**
     * 获取类的导入信息列表
     * 
     * @return 导入信息列表
     */
    public Collection<String> getImportClasses() {
        return this.imports.values();
    }

    /**
     * 获取类的导入信息
     * 
     * @param shortName &#64;类名简称, 如: &#64;EntityTools
     * @return fullName 类名全称, 如: com.qdbp.xxx.EntityTools
     */
    public String getImportClass(String shortName) {
        return this.imports.get(shortName);
    }

    /**
     * 判断是否存在类的导入信息
     * 
     * @param shortName &#64;类名简称, 如: &#64;EntityTools
     * @return 是否存在
     */
    public boolean containsImportClass(String shortName) {
        return this.imports.containsKey(shortName);
    }

    public String replaceCustomizedFunctions(String expression) {
        StringBuilder buffer = new StringBuilder();
        int index = 0;
        boolean changed = false;
        while (true) {
            // 查找@符号
            int nextIndex = expression.indexOf('@', index);
            if (nextIndex < 0) {
                break;
            }
            // 从@符号后面查找类名和方法名
            String functionName = getNextFunctionName(expression, nextIndex + 1);
            if (functionName == null) {
                if (index < nextIndex) {
                    buffer.append(expression.substring(index, nextIndex));
                }
                buffer.append('@');
                index = nextIndex + 1;
                continue;
            }
            if (index < nextIndex) {
                buffer.append(expression.substring(index, nextIndex));
            }
            index = nextIndex + 1 + functionName.length();
            if (stackFunctions.containsKey(functionName)) {
                // 值栈函数
                MethodParamItems params = StringParser.parseMethodParams(expression, index);
                if (params == null) {
                    // 没找到, 就原样输出
                    buffer.append('@').append(functionName);
                } else {
                    // 有找到, 替换为ThisStack@方法名(参数列表)
                    changed = true;
                    index = params.getEndIndex();
                    String functionString = parseStackFunction(functionName, params);
                    buffer.append(functionString);
                }
            } else {
                // 根据importClass查找类名全称
                String realClass = parseImportClass(functionName);
                if (realClass == null) {
                    // 没找到, 就原样输出
                    buffer.append('@').append(functionName);
                } else {
                    // 有找到, 替换为类名全称@方法名
                    changed = true;
                    buffer.append(realClass);
                }
            }
        }
        if (!changed) {
            return expression;
        }
        if (index < expression.length()) {
            buffer.append(expression.substring(index));
        }
        return buffer.toString();
    }

    // 从指定位置开始, 获取函数名
    // 如 @EntityTools.buildOrgDataPermission(xxx, yyy)
    // --> EntityTools.buildOrgDataPermission
    private String getNextFunctionName(String string, int index) {
        StringBuilder buffer = new StringBuilder();
        for (int i = index; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9'
            // _$是class名称中允许的特殊字符, .是包名分隔符, @是方法名前缀
                    || c == '_' || c == '$' || c == '.' || c == '@') {
                buffer.append(c);
            } else {
                break;
            }
        }
        return buffer.length() == 0 ? null : buffer.toString();
    }

    /**
     * 解析导入类
     * 
     * @param importClass 类名简称.方法名 EntityTools.buildOrgDataPermission
     * @return &#64;类名全称&#64;方法名, 如: &#64;com.qdbp.xxx.EntityTools&#64;buildOrgDataPermission
     */
    protected String parseImportClass(String importClass) {
        if (importClass.indexOf('@') >= 0) {
            // 类名简称已经去掉第1个@了, 如果还有@符号, 则:
            // @@round 是ognl支持的java.lang.Math.round写法, 不需要转换
            // @com.qdbp.xxx.EntityTools@buildOrgDataPermission 是ognl支持的写法, 不需要转换
            return null;
        }

        int dotIndex = importClass.indexOf('.');
        if (dotIndex < 0) { // 只有类名
            String classShortName = '@' + importClass;
            if (!containsImportClass(classShortName)) {
                // 类名简称未注册, 不做转换
                return null;
            }
            String classFullName = getImportClass(classShortName);
            return '@' + classFullName;
        } else { // 类名.方法名
            String classShortName = '@' + importClass.substring(0, dotIndex);
            String methodName = importClass.substring(dotIndex + 1);
            if (!containsImportClass(classShortName)) {
                // 类名简称未注册, 不做转换
                return null;
            }
            String classFullName = getImportClass(classShortName);
            return '@' + classFullName + '@' + methodName;
        }
    }

    protected String parseStackFunction(String methodName, MethodParamItems params) {
        // 实现在业务侧自定义值栈自身的函数
        // 将@xxx(user.name)之类的函数替换为ThisStack.xxx('user.name')
        // BaseTag.refreshStack方法已将stack用ThisStack变量名保存到stack中
        StringBuilder buffer = new StringBuilder();
        buffer.append("ThisStack").append('.').append(methodName);
        buffer.append('(');
        if (!params.getItems().isEmpty()) {
            buffer.append(parseStackMethodParams(methodName, params.getItems()));
        }
        buffer.append(')');
        return buffer.toString();
    }

    protected String parseStackMethodParams(String methodName, List<String> params) {
        StringBuilder buffer = new StringBuilder();
        for (int i = 0, z = params.size(); i < z; i++) {
            if (buffer.length() > 0) {
                buffer.append(", ");
            }
            String item = params.get(i);
            if ("null".equals(item) || "true".equals(item) || "false".equals(item)) {
                buffer.append(item);
            } else if (StringParser.isWrappedBySingleQuotationMark(item)) {
                buffer.append(item);
            } else if (StringParser.isWrappedByDoubleQuotationMark(item)) {
                buffer.append(item);
            } else if (item.indexOf('\'') >= 0) {
                buffer.append(item);
            } else if (stackMethodStringParams.containsKey(methodName + '#' + i) && StringTools.isFieldNames(item)) {
                // 如果方法中的参数是字符串, 而实际参数没有用引号包起来, 则自动添加单引号
                // 例如 StackWrapper.contains(String key) // 方法声明中的参数是string
                // 遇到 @contains( user.name )            // 实际参数没有用引号包起来
                // 返回 @contains( 'user.name' )          // 自动添加单引号
                buffer.append("'").append(item).append("'");
            } else {
                buffer.append(item);
            }
        }
        return buffer.toString();
    }

    /**
     * 创建植栈包装对象
     * 
     * @param constructor 构造函数
     * @param map Map参数
     * @return StackWrapper对象
     */
    public static StackWrapper createStackWrapperInstance(Constructor<? extends StackWrapper> constructor,
            Map<String, Object> map) {
        if (constructor == null) {
            return new StackWrapper(map);
        } else {
            try {
                return constructor.newInstance(map);
            } catch (Exception e) {
                String name = constructor.getDeclaringClass().getSimpleName();
                String msg = String.format("Failed to create instance: %s.class.newInstance(Map<String, Object)", name);
                throw new IllegalStateException(msg);
            }
        }
    }

    /** 解析StackWrapper类 **/
    @SuppressWarnings("unchecked")
    public static <T extends StackWrapper> Class<T> parseStackWrapperClass(String className) {
        VerifyTools.requireNotBlank(className, "className");
        Class<?> clazz;
        try {
            clazz = Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("The class did not found: " + className);
        }
        if (clazz != StackWrapper.class && !StackWrapper.class.isAssignableFrom(clazz)) {
            String fmt = "The class is not assignable from %s: %s";
            String msg = String.format(fmt, StackWrapper.class.getSimpleName(), className);
            throw new IllegalArgumentException(msg);
        }
        return (Class<T>) clazz;
    }

    /** 解析StackWrapper的构造函数 **/
    public static <T extends StackWrapper> Constructor<T> parseStackWrapperConstructor(Class<T> clazz) {
        String className = clazz.getName();
        Constructor<T> constructor;
        try {
            constructor = clazz.getConstructor(Map.class);
        } catch (NoSuchMethodException e) {
            String fmt = "The class did not find the constructor for %s(Map<String, Object>): %s";
            String msg = String.format(fmt, clazz.getSimpleName(), className);
            throw new IllegalArgumentException(msg);
        }
        if (!Modifier.isPublic(constructor.getModifiers())) {
            String fmt = "The class constructor %s(Map<String, Object>) is not a public method.";
            String msg = String.format(fmt, clazz.getSimpleName());
            throw new IllegalArgumentException(msg);
        }
        return constructor;
    }

    /** 从StackWrapper对象上获取有返回值的方法 **/
    public static <T extends StackWrapper> Set<Method> parseStackFunctions(Class<T> clazz) {
        // 值栈函数的方法名
        Set<Method> stackFunctions = new HashSet<>();
        Method[] methods = clazz.getMethods();
        for (Method method : methods) {
            // 去掉静态方法
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            // 去掉非公开方法
            if (!Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            // 去掉没有返回类型的
            if (method.getReturnType() == void.class) {
                continue;
            }
            // 去掉没有参数的
            if (method.getParameterTypes().length == 0) {
                continue;
            }
            stackFunctions.add(method);
        }
        return stackFunctions;
    }
}
