package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import cn.tigger.batchjob.util.MatchUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.map.EntryValueChange;
import org.javers.core.diff.changetype.map.MapChange;
import org.springframework.batch.item.ItemProcessor;

import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 11:12
 **/
@Slf4j
public class CheckOrderProcessor implements ItemProcessor<CheckOrderWrapper, CheckOrderWrapper> {

    @Override
    public CheckOrderWrapper process(CheckOrderWrapper item) throws Exception {
        // 这里执行数据对比
        log.info("process");
        List<MysqlOrder> sources = item.getSources();
        List<EsOrder> targets = item.getTargets();
        MatchUtil.match(sources, targets);
        return null;
    }
}
