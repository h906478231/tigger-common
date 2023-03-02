package cn.tigger.boot.core.druid.dynamic_ds;

import lombok.extern.slf4j.Slf4j;

import java.util.LinkedList;

/**
 * 数据源线程hodler
 *
 * @author hu
 * 2023/3/1 22:35
 **/
@Slf4j
public class DynamicDataSourceHolder {


    private static final ThreadLocal<LinkedList<String>> HOLDER = new InheritableThreadLocal<>();


    public static void put(String name) {
        LinkedList<String> dataSourceList = HOLDER.get();
        if (dataSourceList == null || dataSourceList.size() == 0) {
            dataSourceList = new LinkedList<>();
        }
        dataSourceList.addFirst(name);
        HOLDER.set(dataSourceList);
    }

    public static void clear() {
        if (get() != null) {
            HOLDER.get().removeFirst();
        } else {
            HOLDER.remove();
        }
        log.info("清除数据源: {}",HOLDER.get());
    }

    public static String get() {
        LinkedList<String> dataSourceList = HOLDER.get();
        if (dataSourceList == null || dataSourceList.size() == 0) {
            return null;
        }
        return dataSourceList.peek();
    }
}
