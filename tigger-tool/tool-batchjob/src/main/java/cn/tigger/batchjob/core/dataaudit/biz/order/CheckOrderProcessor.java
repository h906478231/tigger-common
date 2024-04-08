package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import org.springframework.batch.item.ItemProcessor;

/**
 *
 * @author tigger
 * 2024/3/27 11:12
 **/
public class CheckOrderProcessor implements ItemProcessor<CheckOrderWrapper, String> {
    @Override
    public String process(CheckOrderWrapper item) throws Exception {
        // 这里执行数据对比
        return null;
    }
}
