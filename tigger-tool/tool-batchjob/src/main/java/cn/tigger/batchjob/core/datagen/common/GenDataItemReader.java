package cn.tigger.batchjob.core.datagen.common;

import org.springframework.batch.item.ItemReader;

/**
 *
 * @author tigger
 * 2023/11/29 15:07
 **/
public interface GenDataItemReader<T, CONTEXT> extends ItemReader<T> {
    boolean isExist(CONTEXT context);

}
