package cn.tigger.boot.core.spring_batch.biz.lastcontact;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author tigger
 * 2023/8/30 16:34
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LastContactModel {

    /**
     * 微信号uin
     */
    private String wechatUserUin;
    private String wechatUserName;
    /**
     * 联系人
     */
    private String userName;
}
