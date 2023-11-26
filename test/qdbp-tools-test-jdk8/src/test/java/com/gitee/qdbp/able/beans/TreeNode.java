package com.gitee.qdbp.able.beans;

import java.util.List;
import java.util.Objects;
import com.gitee.qdbp.tools.utils.VerifyTools;

class TreeNode {

    private String code;

    private List<TreeNode> children;

    public TreeNode() {
    }

    public TreeNode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getParent() {
        return TreeNodesTest.codeTools.parent(code);
    }

    public List<TreeNode> getChildren() {
        return children;
    }

    public void setChildren(List<TreeNode> children) {
        this.children = children;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TreeNode && VerifyTools.equals(this.code, ((TreeNode) other).code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.code);
    }

    @Override
    public String toString() {
        return this.code;
    }

}
