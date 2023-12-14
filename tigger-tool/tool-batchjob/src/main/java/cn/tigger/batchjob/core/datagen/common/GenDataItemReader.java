package cn.tigger.batchjob.core.datagen.common;

import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import org.springframework.batch.item.ItemReader;

/**
 *
 * @author tigger
 * 2023/11/29 15:07
 **/
public interface GenDataItemReader<T> extends ItemReader<T> {
    boolean isExist(LockContext context);

}
