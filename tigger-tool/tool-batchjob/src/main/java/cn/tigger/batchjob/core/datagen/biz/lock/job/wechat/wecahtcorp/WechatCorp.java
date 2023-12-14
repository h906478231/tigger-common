package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("wechat_corp")
@NoArgsConstructor
@AllArgsConstructor
public class WechatCorp {
    /**
     * 企业ID
     */
    private String corpId;
    /**
     * 企业简称
     */
    private String corpName;
    /**
     * 企业全称
     */
    private String corpFullName;
}