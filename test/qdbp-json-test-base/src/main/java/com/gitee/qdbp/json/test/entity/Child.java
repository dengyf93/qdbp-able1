package com.gitee.qdbp.json.test.entity;

/**
 * Child
 *
 * @author zhaohuihua
 * @version 20230129
 */
public class Child extends Person {

    private Father father;

    public Father getFather() {
        return father;
    }

    public void setFather(Father father) {
        this.father = father;
    }
}
