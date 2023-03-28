package cn.tigger.boot.domin.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 类名: 工单创建记录实体
 *
 * @author : wangzimo
 * @date : 2021/12/15 18:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreateRecord {

    @TableField("order_id")
    private String orderId;

    @TableField("network_id")
    private String networkId;

    @TableField("customer_id")
    private String customerId;

    @TableField("order_num")
    private String orderNum;

    @TableField("message_id")
    private Long messageId;

    @TableField("order_status")
    private String orderStatus;

    @TableField("type")
    private String type;

    @TableField("chat_id")
    private String chatId;

    @TableField("user_id")
    private String userId;

    @TableField("robot_user_id")
    private String robotUserId;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;


}
