package cn.tigger.batchjob.autoconfigure.write;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/12/1 16:39
 **/
@Data
@AllArgsConstructor
@Slf4j
public abstract class AbstractGenDataItemWriter<E extends DataSaveExecute, T> implements GenDataItemWriter<T> {

    public AbstractGenDataItemWriter(E execute) {
        this.execute = execute;
    }

    private final E execute;

    boolean inited = false;

    @Override
    public void initTable() {
        if (!inited) {
            execute.init();
            inited = true;
        }
    }

    protected void writeData(List<T> datas) {
        try {
            this.initTable();
            execute.save(datas);
        } catch (Exception e) {
            log.error("write data error: {}", ExceptionUtils.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }
}
