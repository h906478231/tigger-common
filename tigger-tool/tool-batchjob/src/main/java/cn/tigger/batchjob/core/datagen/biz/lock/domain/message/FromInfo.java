package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发送者info
 *
 * @author hu
 * 2022/6/6 10:06
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FromInfo {

    private String fromUserNickName;
    private String fromUserRemarkName;
}
