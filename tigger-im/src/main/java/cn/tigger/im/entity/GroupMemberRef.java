package cn.tigger.im.entity;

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
@TableName("im_group_member_ref")
public class GroupMemberRef extends Model<GroupMemberRef> {
    /**
     * id
     */
    private Integer id;
    /**
     * 群ID
     */
    private Integer groupId;
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 审核用户ID
     */
    private Integer verifyUserId;
    /**
     * 用户的群备注昵称
     */
    private String remarkName;
    /**
     * 群用户类型 1:群成员 2:管理员 3:群主
     */
    private Integer groupUserType;
    /**
     * 用户状态[0:未审核，1:审核通过，2:禁言]
     */
    private Integer userStatus;
    /**
     * 创建时间
     */
    private Date createTime;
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

