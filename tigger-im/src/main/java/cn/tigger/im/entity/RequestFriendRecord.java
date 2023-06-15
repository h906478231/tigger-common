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

    private Long id;

    private Long userId;

    private Long friendId;

    /**
     * {@link cn.tigger.im.enums.AddFriendReqStatus}
     */
    private Integer status;

    private String verifiy;

    private Date createTime;

    private Date updateTime;


}
