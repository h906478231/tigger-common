package cn.tigger.boot.core.env_listener;

import cn.tigger.boot.core.env_listener.thread.ThreadPoolListenerParam;
import lombok.Data;

/**
 * 基础DTO
 *
 * @author tigger
 * 2023/3/2 16:54
 **/
@Data
public class ChangeEnvParamDTO {
    /**
     * env类型,需要定义
     */
    private Integer type;

    /**
     * 线程池变化参数
     */
    private ThreadPoolListenerParam threadPoolParam;

}
