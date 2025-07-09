package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接收者info
 *
 * @author tigger
 * 2022/6/6 10:02
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ToInfo {

    private String toUserNickName;
    private String toUserRemarkName;
}
