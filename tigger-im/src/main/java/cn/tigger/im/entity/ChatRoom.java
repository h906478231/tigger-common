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
 * 聊天群(Group)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_chat_Room")
public class ChatRoom extends Model<ChatRoom> {
    /**
     * id
     */
    private Long id;
    /**
     * 群名称
     */
    private String groupName;
    /**
     * 群头像
     */
    private String avatar;
    /**
     * 群主用户ID
     */
    private Long masterId;
    /**
     * 简介
     */
    private String introduction;
    /**
     * 公告
     */
    private String announcement;
    /**
     * 进入方式[0:无需验证，1:需要群主或管理员同意]
     */
    private Integer inType;
    /**
     * 类型[1:聊天群，2:话题]
     */
    private Integer groupType;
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

