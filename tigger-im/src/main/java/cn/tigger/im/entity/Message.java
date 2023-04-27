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
     * 发送ID
     */
    private Integer senderId;
    /**
     * 接收ID
     */
    private Integer receiverId;
    /**
     * 内容
     */
    private String content;
    /**
     * 消息类型
     */
    private Integer msgType;
    /**
     * 是否已读[0:未读，1:已读]
     */
    private Integer messageStatus;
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

