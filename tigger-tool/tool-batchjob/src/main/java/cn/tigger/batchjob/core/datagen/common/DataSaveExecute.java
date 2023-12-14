package cn.tigger.batchjob.core.datagen.common;

import lombok.extern.slf4j.Slf4j;

/**
 * 数据执行
 * @author tigger
 * 2023/11/29 14:28
 **/
public interface DataSaveExecute<DATA> {


    void save(DATA data) ;

    Runnable init();

}
