package cn.tigger.batchjob.core.dataaudit.biz.order;

import org.springframework.batch.item.ItemReader;

import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 13:40
 **/
public abstract class AbstractAuditReader<T,I,O> implements ItemReader<T> {

    protected abstract List<I> getSource();
    protected abstract List<O> getTarget(List<I> inputs);
}
