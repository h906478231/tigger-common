package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户详情
 *
 * @author tigger
 * 2023/7/22 18:48
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {
    /**
     * 头像
     */
    protected String avatar;

    /**
     * 好友备注
     */
    protected String remark;
}
