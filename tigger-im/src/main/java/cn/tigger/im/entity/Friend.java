package cn.tigger.im.entity;


import cn.tigger.im.enums.FriendStatus;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

/**
 * 好友关系
 *
 * @author tigger
 * @since 2023-04-27 14:48:02
 */
@Builder
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_friend")
public class Friend extends Model<Friend> {
    /**
     * id
     */
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 好友ID
     */
    private Long friendId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 好友状态
     * {@link FriendStatus}
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 创建时间
     */
    private Date updateTime;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    public boolean isDelete() {

        return FriendStatus.DELETE.getCode().equals(this.status);
    }

    public boolean isBlack() {

        return FriendStatus.BLACK.getCode().equals(this.status);
    }
}

