package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * redis中消息model
 * @author tigger
 * 2024/9/19 15:57
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedisMessageModel {

    private String uin;

    private String msgId;

    private String content;
}
