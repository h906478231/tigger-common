package cn.tigger.im.entity;


import cn.tigger.im.enums.SessionType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * (ImSession)表实体类
 *
 * @author tigger
 * @since 2023-06-08 16:09:38
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_session")
public class Session extends Model<Session> {
    /**
     * 主键id
     */
    private Integer id;
    /**
     * 1:联系人会话 2:群聊会话
     * {@link SessionType}
     */
    private Integer sessionType;
    /**
     * 会话发起者id
     */
    private Long userId;
    /**
     * 联系人id
     */
    private Long contactId;
    /**
     * 最近一条的消息id
     */
    private Long lastMsgId;
    /**
     * 是否删除
     */
    private Integer deleteFlag;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 最终修改时间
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
}

