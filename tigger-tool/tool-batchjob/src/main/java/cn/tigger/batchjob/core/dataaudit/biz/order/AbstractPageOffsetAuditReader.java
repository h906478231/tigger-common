package cn.tigger.batchjob.core.dataaudit.biz.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

/**
 * 抽象的数据审计读取器
 * T: 传输到 processor的数据类型
 * I: 输入源的数据类型
 * O: 目标源的数据类型
 * @author tigger
 * 2024/3/27 13:40
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractPageOffsetAuditReader<T, I, O> implements AuditReader<T, I, O> {

    /**
     * 偏移
     */
    @Value("#{jobParameters[offset]}")
    public Long offset;
    /**
     * 分页大小
     */
    @Value("#{jobParameters[limit]}")
    public Long limit;

    @Override
    public List<I> getSource() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<O> getTarget(List<I> inputs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public T read() throws Exception {
        throw new UnsupportedOperationException();
    }

}
