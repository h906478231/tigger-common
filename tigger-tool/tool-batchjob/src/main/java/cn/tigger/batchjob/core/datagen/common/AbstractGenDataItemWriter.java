package cn.tigger.batchjob.core.datagen.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/12/1 16:39
 **/
@Data
@AllArgsConstructor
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
            throw new RuntimeException(e);
        }
    }
}
