package cn.tigger.batchjob.core.dataaudit.biz.order.domain;

import cn.tigger.batchjob.common.EsEntity;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 数据库的order
 * @author tigger
 * 2024/3/27 11:38
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MysqlOrder implements EsEntity {


    /**
     * 工单id
     */
    @JsonAlias("id")
    private String id;

    /**
     * 网点ID
     */
    @JsonAlias("network_id")
    private String networkId;

    /**
     * 快递单号，多个则用，号隔开
     */
    @JsonAlias("express_num")
    private String expressNum;


    /**
     * 客户id
     */
    @JsonAlias("customer_id")
    private String customerId;

    /**
     * 客户名称
     */
    @JsonAlias("customer_name")
    private String customerName;

    /**
     * 是否是重点客户的工单
     */
    private Integer level;

    /**
     * 工单类型
     */
    private Integer type;

    /**
     * 工单状态
     */
    private Integer status;

    /**
     * 紧急程度（可延后，一般，紧急）
     */
    private String urgency;

    /**
     * 处理方式（0未知1自动处理2人工处理）
     */
    @JsonAlias("handle_type")
    private Integer handleType;

    /**
     * 跟进客服id,如有多个用逗号隔开
     */
    @JsonAlias("handle_user_id")
    private String handleUserId;

    /**
     * 跟进客服姓名，如有多个用逗号隔开
     */
    @JsonAlias("handle_user_name")
    private String handleUserName;

    /**
     * 创建时间
     */
    @JsonAlias("create_time")
    private Date createTime;

    /**
     * 完结客服id
     */
    @JsonAlias("finish_user_id")
    private String finishUserId;

    /**
     * 完结客服id
     */
    @JsonAlias("finish_user_name")
    private String finishUserName;

    /**
     * 完结时间
     */
    @JsonAlias("finish_time")
    private Date finishTime;

    /**
     * 更新人
     */
    @JsonAlias("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonAlias("update_time")
    private Date updateTime;

    /**
     * 是否为仲裁工单 true是，false否
     */
    @JsonAlias("is_arbitration")
    private Boolean isArbitration;

    /**
     * 仲裁类型（0无需仲裁 1破损  2短少 3空包 4遗失）
     */
    @JsonAlias("arbitrate_type")
    private Integer arbitrateType;

    /**
     * 反馈的类型（0未知1企微2qq3个微4钉钉5客服发起)
     */
    @JsonAlias("feedback_type")
    private Integer feedbackType;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 反馈次数
     */
    @JsonAlias("feedback_cnt")
    private Integer feedbackCnt;

    /**
     * 触发创建工单的消息内容
     */
    @JsonAlias("hit_msg")
    private String hitMsg;




    /**
     * 工单来源 1:正常工单生成 2:导入生成
     */
    @JsonAlias("order_source")
    private Integer orderSource;

    /**
     * 工单关闭原因
     */
    @JsonAlias("close_reason")
    private Integer closeReason;

    @JsonIgnore
    @Override
    public String getEsId() {
        return this.getNetworkId().concat("_").concat(this.getId());
    }
}
