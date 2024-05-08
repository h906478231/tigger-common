package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import cn.tigger.batchjob.util.MatchUtil;
import lombok.extern.slf4j.Slf4j;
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
    public CheckOrderWrapper process(CheckOrderWrapper item) {
        // 这里执行数据对比
        log.info("process");
        List<MysqlOrder> sources = item.getSources();
        List<EsOrder> targets = item.getTargets();

        // 对比处理数据
        // 如果mysql存在, es不存在, 则说明mysql有数据, es没有数据, 需要新增
        // 如果mysql不存在, es需要删除

        MatchUtil.matchCheckOrder(sources, targets);
        return null;
    }


}
