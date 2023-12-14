package cn.tigger.batchjob.core.datagen.common;

import org.springframework.batch.item.ItemWriter;

/**
 *
 * @author tigger
 * 2023/11/29 15:07
 **/
public interface GenDataItemWriter<T> extends ItemWriter<T> {

    void initTable();
}
