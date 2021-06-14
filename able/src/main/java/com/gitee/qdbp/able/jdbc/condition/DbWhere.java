package com.gitee.qdbp.able.jdbc.condition;

import java.util.Iterator;
import java.util.List;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.jdbc.base.DbCondition;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 数据库Where条件容器<br>
 * <pre>
    DbWhere where = new DbWhere();
    // [SQL] AND ID = :$1
    where.on("id").equals(entity.getId());
    // [SQL] AND ID != :$1
    where.on("id").notEquals(entity.getId());
    // [SQL] AND CREATE_TIME > :$1
    where.on("createTime").greaterThen(new Date());
    // [SQL] AND CREATE_TIME >= :$1
    where.on("createTime").greaterEqualsThen(new Date());
    // [SQL] AND CREATE_TIME < :$1
    where.on("createTime").lessThen(new Date());
    // [SQL] AND CREATE_TIME <= :$1
    where.on("createTime").lessEqualsThen(new Date());
    // [SQL] AND USER_STATE IS NULL
    where.on("userState").isNull();
    // [SQL] AND USER_STATE IS NOT NULL
    where.on("userState").isNotNull();
    // [ORACLE/DB2] AND USER_NAME LIKE('%'||:$1||'%')
    // [MYSQL] AND USER_NAME LIKE CONCAT('%',:$1,'%')
    where.on("userName").like(entity.getUserName());
    // [ORACLE/DB2] AND USER_NAME NOT LIKE('%'||:$1||'%')
    // [MYSQL] AND USER_NAME NOT LIKE CONCAT('%',:$1,'%')
    where.on("userName").notLkie(entity.getUserName());
    // [ORACLE/DB2] AND PHONE LIKE(:$1||'%')
    // [MYSQL] AND PHONE LIKE CONCAT(:$1,'%')
    where.on("phone").startsWith("139");
    // [ORACLE/DB2] AND PHONE LIKE('%'||:$1)
    // [MYSQL] AND PHONE LIKE CONCAT('%',:$1)
    where.on("phone").endsWith("8888");
    // [SQL] AND USER_STATE IN (:$1, :$2, ...)
    where.on("userState").in(UserState.NORMAL, UserState.LOCKED, ...);
    // [SQL] AND USER_STATE NOT IN (:$1, :$2, ...)
    where.on("userState").notIn(UserState.NORMAL, UserState.LOCKED, ...);
    // [SQL] AND CREATE_TIME BETWEEN :$1 AND :$2
    where.on("createTime").between(entity.getStartTime(), entity.getEndTime());
    // [SQL] AND ( USER_NAME LIKE '%'||:$1||'%' OR REAL_NAME LIKE '%'||:$2||'%' )
    where.on().subCondition(new SubCondition() { // 子条件
        public void build(DbWhere w) {
            w.on("userName").like(entity.getKeyword())
             .or("realName").like(entity.getKeyword());
        }
    });
    // JDK8
    where.on().subCondition((w) -> { // 子条件
        w.on("userName").like(entity.getKeyword())
         .or("realName").like(entity.getKeyword());
    });
 * </pre>
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhere extends DbItems implements Copyable {

    /** SerialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 没有查询条件的空Where **/
    public static final DbWhere NONE = new ReadonlyWhere();

    public DbWhere() {
        super();
    }

    protected DbWhere(List<DbCondition> conditions) {
        super(conditions);
    }

    /**
     * 查询条件
     * 
     * @param fieldName 字段名称
     * @return 返回后续流式操作对象
     */
    public DbWhereForFieldCore<DbWhere> on(String fieldName) {
        DbWhereForStartCore<DbWhere> start = new DbWhereForStartCore<>(this, this);
        return new DbWhereForFieldCore<>(start, SkipType.NONE, LogicType.AND, fieldName);
    }

    /**
     * 查询条件
     * 
     * @return 返回后续流式操作对象
     */
    public DbWhereForOnFieldless<DbWhere> on() {
        DbWhereForStartCore<DbWhere> start = new DbWhereForStartCore<>(this, this);
        return new DbWhereForOnFieldless<>(start, SkipType.NONE);
    }

    /**
     * 克隆为新对象(如果子类有新增字段或没有默认构造函数就应该覆盖该方法)
     * 
     * @return 新对象
     * @since 5.0.0
     */
    @Override
    public DbWhere copy() {
        DbWhere copies = newCopies();
        this.copyTo(copies);
        return copies;
    }

    protected void copyTo(DbWhere copies) {
        Iterator<DbCondition> iterator = this.iterator();
        while (iterator.hasNext()) {
            DbCondition item = iterator.next();
            if (item instanceof LogicField) {
                copies.put(((LogicField) item).copy());
            } else if (item instanceof DbField) {
                copies.put(((DbField) item).copy());
            } else if (item instanceof SubWhere) {
                copies.put(((SubWhere) item).copy());
            } else if (item instanceof DbWhere) {
                copies.put(((DbWhere) item).copy());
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
    protected DbWhere newCopies() {
        if (this.getClass() == DbWhere.class) { // 当前类
            return new DbWhere();
        } else { // 子类
            try {
                return this.getClass().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("CloneNotSupported, FailedToInvokeDefaultConstructor.");
            }
        }
    }

    /**
     * 通过字段对象列表构造DbWhere对象
     * 
     * @param <T> DbWhere泛型
     * @param fields 字段对象
     * @param instanceType 实例类型
     * @return DbWhere对象
     */
    public static <T extends DbWhere> T ofFields(List<DbField> fields, Class<T> instanceType) {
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

    public static interface SubCondition {

        void build(DbWhere where);
    }

    /**
     * 允许为空的查询条件
     *
     * @author zhaohuihua
     * @version 20200206
     */
    public static class EmptiableWhere extends DbWhere {

        /** serialVersionUID **/
        private static final long serialVersionUID = 1L;
    }

    /**
     * 只读Where条件
     *
     * @author zhaohuihua
     * @version 190310
     */
    private static class ReadonlyWhere extends EmptiableWhere {

        /** serialVersionUID **/
        private static final long serialVersionUID = 1L;

        private ReadonlyWhere() {
        }

        @Override
        public ReadonlyWhere copy() {
            return this;
        }

        @Override
        protected void put(String fieldName, Object fieldValue) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        protected void put(String operateType, String fieldName, Object fieldValue) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        protected void put(DbField condition) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        protected void put(DbConditions fields) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        protected void put(DbCondition condition) {
            throw new UnsupportedOperationException("read only");
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException("read only");
        }
    }
}
