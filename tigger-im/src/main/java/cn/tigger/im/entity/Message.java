package cn.tigger.im.entity;

import cn.tigger.im.enums.MessageType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 单聊记录(Message)表实体类
 *
 * @author tigger
 * @since 2023-04-27 14:47:58
 */
@Builder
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
     * 额外信息,参考对应实现 Extra类
     */
    private String extra;
    /**
     * 消息状态 1(默认): 发送成功 0: 发送失败
     */
    private Integer status;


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

