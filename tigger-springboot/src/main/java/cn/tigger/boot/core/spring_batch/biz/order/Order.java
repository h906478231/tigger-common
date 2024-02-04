package cn.tigger.boot.core.spring_batch.biz.order;

import com.baomidou.mybatisplus.annotation.TableName;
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
    private String id;
    private String networkId;
    private String expressNum;
    private String customerId;
    private String customerName;
    private Integer level;
    private Integer type;
    private Integer status;
    private String urgency;
    private Integer handleType;
    private String handleUserId;
    private String handleUserName;
    private Date createTime;
    private String finishUserId;
    private String finishUserName;
    private Date finishTime;
    private String updateBy;
    private Date updateTime;
    private Boolean isArbitration;
    private Integer arbitrateType;
    private Integer feedbackType;
    private Integer version;
    private Integer feedbackCnt;
    private String hitMsg;
    private Integer orderSource;
    private Integer closeReason;



}
