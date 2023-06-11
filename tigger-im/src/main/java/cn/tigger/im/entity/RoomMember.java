package cn.tigger.im.entity;

import cn.tigger.im.enums.RoomMemberType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 聊天群成员(GroupMemberRef)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:52
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_room_member")
public class RoomMember extends Model<RoomMember> {
    /**
     * id
     */
    private Integer id;
    /**
     * 群id
     */
    private Integer roomId;
    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户在本群的备注昵称
     */
    private String remarkName;
    /**
     * // TODO: 2023/6/8 [feat]后续可以加入用户类型, 如 : 1.im普通用户 2.机器人
     * 群成员类型 1:群成员 2:管理员 3:群主
     * {@link RoomMemberType}
     */
    private Integer memberType;
    /**
     * 用户状态[0:未审核，1:审核通过，2:禁言]
     */
    private Integer userStatus;
    /**
     * 审核用户id
     */
    private Long verifyUserId;
    /**
     * 入群时间
     */
    private Date joinDate;
    /**
     * 是否启用[0:未删除，1:已删除]
     */
    private Integer deleteFlag;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}

