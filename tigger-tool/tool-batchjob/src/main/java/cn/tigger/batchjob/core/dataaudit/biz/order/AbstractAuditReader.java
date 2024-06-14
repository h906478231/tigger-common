package cn.tigger.batchjob.core.dataaudit.biz.order;

import org.springframework.batch.item.ItemReader;

import java.util.List;

/**
 * 抽象的数据审计读取器
 * T: 传输到 processor的数据类型
 * I: 输入源的数据类型
 * O: 目标源的数据类型
 * @author tigger
 * 2024/3/27 13:40
 **/
public abstract class AbstractAuditReader<T, I, O> implements ItemReader<T> {

    /**
     * get审计的源数据
     * @return 源数据
     */
    protected abstract List<I> getSource();

    /**
     * get待审计的目标数据
     * @param inputs 审计的源数据
     * @return 待审计的目标数据
     */
    protected abstract List<O> getTarget(List<I> inputs);
}
