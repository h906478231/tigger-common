package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.datagen.common.AbstractGenDataItemWriter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 11:20
 **/
@Slf4j
public class CheckOrderWriter extends AbstractGenDataItemWriter<CheckOrderDataSaveExecute, CheckOrderWrapper> {

    public CheckOrderWriter(CheckOrderDataSaveExecute execute) {
        super(execute);
    }

    @Override
    public void write(List<? extends CheckOrderWrapper> items) {
        log.info("write");
    }
}
