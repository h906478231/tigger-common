package cn.tigger.batchjob.core.datagen.biz.lock.domain;

import cn.hutool.core.util.IdUtil;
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
public class WechatWorkLabel {

    private Integer id;
    private String uin;
    private String labelId;
    private String labelName = "name_" + IdUtil.fastSimpleUUID();
    private Integer labelType = 1;
    private String groupId = "0";

}
