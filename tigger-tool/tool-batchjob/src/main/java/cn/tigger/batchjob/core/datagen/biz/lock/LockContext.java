package cn.tigger.batchjob.core.datagen.biz.lock;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.function.Function;

/**
 * 络客上下文
 * @author tigger
 * 2023/11/29 14:33
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class LockContext implements GenDataContext {
    /**
     * 企业id
     */
    private Integer corpSize = 1;
    /**
     * 每个企业下多少个企微号
     */
    private Integer perCorpUinSize = 100;

    /**
     * 企微号数据
     */
    private Integer uinSize = corpSize * perCorpUinSize;
    /**
     * 每个企微号对应的联系人数量
     */
    private Integer perUinContactSize = 20000;

    /**
     * 账号id
     */
    private Integer adminUserId = 1;

    // ----------------------------------------------------------------------群发相关
    /**
     * 群发数量
     */
    private Integer groupTaskSize = 1005;
    private Integer perGroupTaskUinMin = 20;
    private Integer perGroupTaskUinMax = 30;
    /**
     * 每个群发任务每个企微号对应的联系人大小
     */
    private int perGroupTaskUinContactSize = 2000;

    // ----------------------------------------------------------------------企微标签相关

    private int labelGroupSize = 5;
    private int perGroupLabelSize = 10;
    private Function<Integer, Integer> perLabelContactSizeF = (it -> it * 10000);


    @Override
    public boolean passCheck(boolean errorThrowException) {
        boolean errored = false;


        if (uinSize == null) {
            errored = true;
        }
        if (perUinContactSize == null) {
            errored = true;
        }
        if (corpSize == null) {
            errored = true;
        }


        if (errored && errorThrowException) {
            throw new RuntimeException("context check error");
        }
        return !errored;
    }
}
