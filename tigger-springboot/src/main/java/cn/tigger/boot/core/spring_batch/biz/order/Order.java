package cn.tigger.boot.core.spring_batch.biz.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * ClassName： Order
 *
 * @author wx
 * @date 2022/9/6 16:51
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("ts_order_")
public class Order {

    private static final long serialVersionUID = 1L;

    @TableField("id")
    @TableId
    private String id ;

    private Long networkId ;

    @TableField("express_num")
    private String expressNum;

    @TableField("customer_id")
    private String customerId;

    @TableField("customer_name")
    private String customerName;

    @TableField("type")
    private Integer type;

    @TableField("status")
    private Integer status;

    @TableField("urgency")
    private String urgency;

    @TableField("handle_type")
    private Integer handleType;

    @TableField("handle_user_id")
    private String handleUserId;

    @TableField("handle_user_name")
    private String handleUserName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    @TableField("finish_user_id")
    private String finishUserId;

    @TableField("finish_user_name")
    private String finishUserName;

    @TableField("finish_time")
    private Date finishTime;

    @TableField("update_by")
    private String updateBy;

    @TableField("update_time")
    private Date updateTime;

    @TableField("is_arbitration")
    private Boolean isArbitration;

    @TableField("arbitrate_type")
    private Integer arbitrateType;

    @TableField("feedback_type")
    private Integer feedbackType;

    @TableField("version")
    private Integer version;

    @TableField("feedback_cnt")
    private Integer feedbackCnt;

    @TableField("hit_msg")
    private String hitMsg;

    @TableField(exist = false)
    private String knowledgeReply;

    @TableField("level")
    private Integer level;

    /**
     */
    @TableField("order_source")
    private Integer orderSource;
    /**
     * 重复的工单
     */
    @TableField(exist = false)
    private String repeatExpressNum;

}
