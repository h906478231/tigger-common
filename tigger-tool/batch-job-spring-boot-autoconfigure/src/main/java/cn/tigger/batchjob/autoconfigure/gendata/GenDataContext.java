package cn.tigger.batchjob.autoconfigure.gendata;

/**
 * 数据上下文
 * @author tigger
 * 2023/11/29 14:31
 **/
public interface GenDataContext {


    /**
     * 校验
     * @return
     */
    boolean passCheck(boolean errorThrowException);
}
