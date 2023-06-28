package cn.tigger.im.core.pipeline;

/**
 * 处理handler
 *
 * @author tigger
 * 2023/6/28 10:33
 **/
interface Handler<I, O> {
    /**
     * 处理函数
     *
     * @param input
     * @return
     */
    O process(I input);
}
