package com.gitee.qdbp.able.jdbc.condition;

import java.util.Iterator;
import java.util.List;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.jdbc.base.DbCondition;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 数据库更新条件容器<br>
 * 支持Set,Add,ToNull操作<br>
 * <pre>
    DbUpdate ud = new DbUpdate();
    // 用户名修改为指定值
    // SQL> SET USER_NAME = :$1
    ud.set("userName").to("zhaohuihua");
    
    // 会员积分增加100
    // SQL> SET MEMBER_SCORE = MEMBER_SCORE + :$1
    ud.set("memberScore").add(+100);
    
    // 会员积分减少100
    // SQL> SET MEMBER_SCORE = MEMBER_SCORE - :$1
    ud.set("memberScore").add(-100);
    
    // 用户状态修改为空
    // SQL> SET USER_STATE = NULL
    ud.set("userState").toNull();
 * </pre>
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbUpdate extends DbItems implements Copyable {

    /** SerialVersionUID **/
    private static final long serialVersionUID = 1L;

    public DbUpdateForFieldCore<DbUpdate> set(String fieldName) {
        DbUpdateForStartCore<DbUpdate> start = new DbUpdateForStartCore<>(this, this);
        return new DbUpdateForFieldCore<>(start, fieldName);
    }

    /**
     * 只有当判断条件为true时才添加查询条件
     * 
     * @param ifValue 判断条件
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartBase<DbUpdate> ifTrue(boolean ifValue) {
        DbUpdateForStartCore<DbUpdate> start = new DbUpdateForStartCore<>(this, this);
        return new DbUpdateForStartBase<>(start, ifValue ? SkipType.NONE : SkipType.SKIP);
    }

    /**
     * 只有当目标值不为空时才添加查询条件
     * 
     * @param value 目标值
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartBase<DbUpdate> ifHasValue(Object value) {
        DbUpdateForStartCore<DbUpdate> start = new DbUpdateForStartCore<>(this, this);
        return new DbUpdateForStartBase<>(start, InnerUtils.isBlank(value) ? SkipType.SKIP : SkipType.NONE);
    }

    /**
     * 只有当字段值不为空时才添加查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbUpdateForStartByField<DbUpdate> ifHasValue() {
        DbUpdateForStartCore<DbUpdate> start = new DbUpdateForStartCore<>(this, this);
        return new DbUpdateForStartByField<>(start, SkipType.BLANK_VALUE);
    }

    @Override
    protected void put(DbConditions fields) {
        throw new UnsupportedOperationException("DbUpdate can't supported put(DbConditions)");
    }

    /**
     * 克隆为新对象(如果子类有新增字段或没有默认构造函数就应该覆盖该方法)
     * 
     * @return 新对象
     * @since 5.0.0
     */
    @Override
    public DbUpdate copy() {
        DbUpdate copies = newCopies();
        this.copyTo(copies);
        return copies;
    }

    protected void copyTo(DbUpdate copies) {
        Iterator<DbCondition> iterator = this.iterator();
        while (iterator.hasNext()) {
            DbCondition item = iterator.next();
            if (item instanceof DbField) {
                copies.put(((DbField) item).copy());
            } else if (item instanceof DbUpdate) {
                copies.put(((DbUpdate) item).copy());
            } else if (item instanceof Copyable) {
                DbCondition newer = (DbCondition) ((Copyable) item).copy();
                copies.put(newer);
            } else { // DbCondition/DbConditions
                copies.put(item); // 无法克隆为副本
            }
        }
    }

    /**
     * 创建副本对象(如果子类没有默认构造函数就应该覆盖该方法)
     * 
     * @return 副本对象
     * @since 5.0.0
     */
    protected DbUpdate newCopies() {
        if (this.getClass() == DbUpdate.class) { // 当前类
            return new DbUpdate();
        } else { // 子类
            try {
                return this.getClass().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("CloneNotSupported, FailedToInvokeDefaultConstructor.");
            }
        }
    }

    /**
     * 通过字段对象列表构造DbUpdate对象
     * 
     * @param <T> DbUpdate泛型
     * @param fields 字段对象
     * @param instanceType 实例类型
     * @return DbUpdate对象
     */
    public static <T extends DbUpdate> T ofFields(List<DbField> fields, Class<T> instanceType) {
        VerifyTools.requireNonNull(instanceType, "class");
        T instance;
        try {
            instance = instanceType.newInstance();
        } catch (InstantiationException e) {
            throw new IllegalStateException("Failed to new instance for " + instanceType.getName(), e);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Failed to new instance for " + instanceType.getName(), e);
        }
        if (fields != null && !fields.isEmpty()) {
            for (DbField field : fields) {
                instance.put(field);
            }
        }
        return instance;
    }

}
