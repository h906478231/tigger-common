package cn.tigger.batchjob.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.changetype.map.EntryValueChange;
import org.javers.core.diff.changetype.map.MapChange;

import java.util.List;

/**
 * @author tigger
 * 2024/4/18 19:38
 **/
@Slf4j
public class MatchUtil {
    private static final Javers javers = JaversBuilder.javers()
            .build();

    public static void matchCheckOrder(Object sources, Object targets) {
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
            } else {
                // Handle other types of changes if needed
            }



        }
        // 打印变更数据
        log.info("changedata: {}", changeData);

    }

    private static void handleMapChange(MapChange change, DiffInput<String, Object> invoker) {
        // 获取变更中的entryChanges
        List<EntryValueChange> entryChanges = ((MapChange) change).getEntryChanges();
        // 遍历所有entryChange
        for (EntryValueChange entryChange : entryChanges) {
            // 将entryChange中的key和rightValue添加到changeData中
            invoker.input(String.valueOf(entryChange.getKey()), entryChange.getRightValue());
        }
    }

    private static void handleValueChange(ValueChange change, DiffInput<String, Object> invoker) {
        Object right = change.getRight();
        invoker.input(change.getPropertyName(), right);
    }


    @FunctionalInterface
    public interface DiffInput<K,V>{

        void input(String key,Object value);
    }
}
