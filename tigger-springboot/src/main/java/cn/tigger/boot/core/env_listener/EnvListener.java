package cn.tigger.boot.core.env_listener;

/**
 * @author tigger
 * 2023/3/2 16:22
 **/
public interface EnvListener {


    /**
     * 通知
     */
    void notice(ListenerParam param);


    /**
     * 通知
     */
    boolean support(ListenerParam param);

}
