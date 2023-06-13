package cn.tigger.im.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.im.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

/**
 * 用户详情VO
 *
 * @author tigger
 * 2023/4/30 15:56
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class UserInfoVO extends User {


    /**
     * id
     */
    private String userId;

    public UserInfoVO(User user) {
        BeanUtil.copyProperties(user, this);
        this.setPassword(null);
        this.userId = user.getId().toString();
    }
}
