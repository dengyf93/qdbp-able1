package com.gitee.qdbp.able.beans;

/** JDK8中的Function在7中的替换接口 **/
public interface Callable<T, R> {

    R call(T t);
}
