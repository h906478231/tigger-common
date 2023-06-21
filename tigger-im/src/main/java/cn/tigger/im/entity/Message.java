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
 * 单聊记录(Message)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:58
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_message")
public class Message extends Model<Message> {
    /**
     * id
     */
    private Long id;
    /**
     * 消息发送者id
     */
    private Long sender;
    /**
     * 内容
     */
    private String content;
    /**
     * 消息类型
     */
    private Integer messageType;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 会话id
     */
    private Long sessionId;
    /**
     * 已读标志, 默认0: 未读
     */
    private Integer readFlag;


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

