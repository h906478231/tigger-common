package cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order;

import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskDataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask.GroupTaskWrapper;
import cn.tigger.batchjob.core.datagen.common.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class OrderWriter extends AbstractGenDataItemWriter<OrderDataSaveExecute, OrderWrapper> {

    public OrderWriter(OrderDataSaveExecute execute) {
        super(execute);
    }


    @Override
    public void write(List<? extends OrderWrapper> items) {
        super.writeData((List<OrderWrapper>) items);
        log.info("GroupTaskWrapper write, paramsSize: {}", items.size());
    }
}
