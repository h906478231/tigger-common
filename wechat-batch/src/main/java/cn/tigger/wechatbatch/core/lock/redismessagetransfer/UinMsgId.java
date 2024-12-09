package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.Value;

@Value(staticConstructor = "of")
public class UinMsgId {
    String uin;
    String msgId;
}