package cn.tigger.batchjob.autoconfigure.utils;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.changetype.container.ContainerElementChange;
import org.javers.core.diff.changetype.container.ElementValueChange;
import org.javers.core.diff.changetype.container.ListChange;
import org.javers.core.diff.changetype.map.EntryValueChange;
import org.javers.core.diff.changetype.map.MapChange;
import org.javers.core.diff.custom.CustomValueComparator;

import java.util.Date;
import java.util.List;

/**
 * @author tigger
 * 2024/4/18 19:38
 **/
@Slf4j
public class MatchUtil {
    private static final Javers javers = JaversBuilder.javers()
            // 默认使用的比较是==, 对象不能使用== 比较,需要单独写比较方法
            .registerValue(Date.class, new CustomValueComparator<Date>() {
                @Override
                public boolean equals(Date d1, Date d2) {
                    return DateUtil.compare(d1, d2) == 0;
                }

                @Override
                public String toString(Date date) {
                    return date.toString();
                }
            })
            .build();

    /**
     * 比较对象不同, 返回对应的不同的数据
     * @param sources 原数据
     * @param targets 需要调整的数据
     * @param clazz 返回数据对应的class类
     * @return 数据clazz 类, 如果没有不同则返回null
     * @param <T> 泛型数据
     */
    public static <T> T checkOrderDiff(Object sources, Object targets, Class<T> clazz) {
        // 创建一个JSONObject来存储变更数据
        JSONObject changeData = new JSONObject();
        DiffInput<String, Object> diffInputInvoker = changeData::put;

        // 使用JaversBuilder创建一个Javers实例
        // 使用Javers实例比较源和目标对象
        Diff compare = javers.compare(sources, targets);

        // 获取比较结果的变更部分
        Changes changes = compare.getChanges();
        // 遍历所有变更
        for (Change change : changes) {

            if (change instanceof ValueChange) {
                handleValueChange((ValueChange) change, diffInputInvoker);
            } else if (change instanceof MapChange) {
                handleMapChange((MapChange) change, diffInputInvoker);
            } else if (change instanceof ListChange) {
                // Handle other types of changes if needed
                handleListChange((ListChange) change, diffInputInvoker);
            }


        }
        // 打印变更数据
        log.debug("changedata: {}", changeData);
        return changeData.isEmpty() ? null : changeData.toJavaObject(clazz);

    }

    /**
     * 处理list数据
     * @param change 发生变化的list数据change对象
     * @param invoker 添加不同数据回调函数
     */
    private static void handleListChange(ListChange change, DiffInput<String, Object> invoker) {
        // 获取变更中的itemChanges
        List<ContainerElementChange> changes = change.getChanges();
        for (ContainerElementChange itemChange : changes) {
            if (itemChange instanceof ElementValueChange) {
                invoker.input(String.valueOf(itemChange.getIndex()), ((ElementValueChange) itemChange).getRightValue());
            }

        }
    }

    /**
     * 处理map数据
     * @param change 发生变化的map数据change对象
     * @param invoker 添加不同数据回调函数
     */
    private static void handleMapChange(MapChange change, DiffInput<String, Object> invoker) {
        // 获取变更中的entryChanges
        List<EntryValueChange> entryChanges = change.getEntryChanges();
        // 遍历所有entryChange
        for (EntryValueChange entryChange : entryChanges) {
            // 将entryChange中的key和rightValue添加到changeData中
            invoker.input(String.valueOf(entryChange.getKey()), entryChange.getRightValue());
        }
    }

    private static void handleValueChange(ValueChange change, DiffInput<String, Object> invoker) {
        log.debug("change: {}", change.toString());
        Object left = change.getLeft();
        invoker.input(change.getPropertyName(), left);
    }


    @FunctionalInterface
    public interface DiffInput<K, V> {

        /**
         * 将比较后不同的数据添加到容器中
         * @param key 字段名
         * @param value 字段值
         */
        void input(String key, Object value);
    }
}
