package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.lastsession.LastContact;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 联系人以及群聊最近会话 读取 包装类
 *
 * @author tigger
 * 2025/6/16 13:51
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatContactLastSessionWrapper {

    private Integer userIndex;
    private List<LastContact> externalList;
    private List<LastContact> innerList;
    private List<LastContact> roomList;
}
