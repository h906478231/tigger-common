package cn.tigger.batchjob.core.datagen.common;

/**
 * 字段生成
 * @author tigger
 * 2023/11/29 14:21
 **/
public interface FiledGen<I, O> {

    O getFiled(I input);
}
