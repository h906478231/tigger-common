package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 *
 * @author tigger
 * 2024/9/19 17:51
 **/
@Data
public class MsgCreateTimeFilterContextHolder {

    public  static AtomicReference<Date> now = new AtomicReference<>();

    public static void setTime(Date now) {
        MsgCreateTimeFilterContextHolder.now.set(now);
    }

    public static Long getTime() {
        return MsgCreateTimeFilterContextHolder.now.get().getTime();
    }
}
