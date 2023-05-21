package com.gitee.qdbp.json.test.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Father
 *
 * @author zhaohuihua
 * @version 20230129
 */
public class Father extends Person {

    private List<Child> children = new ArrayList<>();

    public List<Child> getChildren() {
        return children;
    }

    public void setChildren(List<Child> children) {
        this.children = children;
    }

    public void addChild(Child child) {
        this.children.add(child);
    }
}
