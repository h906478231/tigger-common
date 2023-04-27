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
 * 群聊记录(GroupMessage)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_group_message")
public class GroupMessage extends Model<GroupMessage> {
    /**
     * id
     */
    private Long id;
    /**
     * 群ID
     */
    private Integer groupId;
    /**
     * 发送ID
     */
    private Integer fromId;
    /**
     * 接收ID
     */
    private Integer toId;
    /**
     * 内容
     */
    private String content;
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

