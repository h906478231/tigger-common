package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatWorkLabel;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.WechatWorkLabelContactRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 企微标签包装类
 * @author tigger
 * 2023/12/13 16:34
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WechatWorkLabelWrapper {


    private List<WechatWorkLabel> labelGroupList;
    private List<WechatWorkLabel> labelList;
    private List<WechatWorkLabelContactRef> labelRefList;

}
