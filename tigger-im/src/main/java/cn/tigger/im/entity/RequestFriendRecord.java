package cn.tigger.im.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 加粉请求记录(RequestFriendRecord)表实体类
 *
 * @author tigger
 * @since 2023/6/14 0:10:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_request_friend_record")
public class RequestFriendRecord extends Model<RequestFriendRecord> {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 申请用户id
     */
    private Long userId;
    /**
     * 申请人头像
     */
    private String avatar;
    /**
     * 被申请用户id
     */
    private Long friendId;

    /**
     * 申请状态
     * {@link cn.tigger.im.enums.AddFriendReqStatus}
     */
    private Integer status;
    /**
     * 验证消息
     */
    private String verifiy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


}
