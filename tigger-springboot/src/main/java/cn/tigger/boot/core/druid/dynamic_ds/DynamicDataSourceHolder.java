package cn.tigger.boot.core.druid.dynamic_ds;

/**
 * 数据源线程hodler
 *
 * @author hu
 * 2023/3/1 22:35
 **/
public class DynamicDataSourceHolder {


    private static final ThreadLocal<String> HOLDER = new InheritableThreadLocal<>();


    public static void put(String name) {
        HOLDER.set(name);
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static String get() {
        return HOLDER.get();
    }
}
