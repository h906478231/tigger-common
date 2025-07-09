package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatContact;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @author tigger
 * 2023/12/14 21:39
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatContactWrapper {

    private Integer corpIndex;
    private Integer userIndex;
    /**
     * 联系人列表
     */
    List<WechatContact> contactList;
}
