package cn.tigger.batchjob.core.datagen.biz.lock.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 企微标签
 * @author tigger
 * 2023/12/13 16:09
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatWorkLabelContactRef {

    private String uin;
    private String userName;
    private String labelId;
}
