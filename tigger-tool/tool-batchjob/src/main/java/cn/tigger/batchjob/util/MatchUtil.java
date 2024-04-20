package cn.tigger.batchjob.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.map.EntryValueChange;
import org.javers.core.diff.changetype.map.MapChange;

import java.util.List;

/**
 * @author tigger
 * 2024/4/18 19:38
 **/
@Slf4j
public class MatchUtil {
//    private static final Javers javers = JaversBuilder.javers()
//            .build();


    public static void match(Object sources, Object targets) {
        JSONObject changeData = new JSONObject();
        Javers javers = JaversBuilder.javers()
                .build();
        Diff compare = javers.compare(sources, targets);
        Changes changes = compare.getChanges();
        for (Change change : changes) {
            List<EntryValueChange> entryChanges = ((MapChange) change).getEntryChanges();
            for (EntryValueChange entryChange : entryChanges) {

                changeData.put(String.valueOf(entryChange.getKey()), entryChange.getRightValue());
            }
        }
        log.info("changedata: {}", changeData);

    }
}
