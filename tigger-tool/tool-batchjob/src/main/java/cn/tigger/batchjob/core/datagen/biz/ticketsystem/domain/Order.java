package cn.tigger.batchjob.core.datagen.biz.ticketsystem.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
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
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    private String id;

    /**
     * 网点ID
     */
    private String networkId;

    /**
     * 快递单号，多个则用，号隔开
     */
    private String expressNum;


    /**
     * 客户id
     */
    private String customerId;

    /**
     * 客户名称
     */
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
    private Integer handleType;

    /**
     * 跟进客服id,如有多个用逗号隔开
     */
    private String handleUserId;

    /**
     * 跟进客服姓名，如有多个用逗号隔开
     */
    private String handleUserName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 完结客服id
     */
    private String finishUserId;

    /**
     * 完结客服id
     */
    private String finishUserName;

    /**
     * 完结时间
     */
    private Date finishTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否为仲裁工单 true是，false否
     */
    private Boolean isArbitration;

    /**
     * 仲裁类型（0无需仲裁 1破损  2短少 3空包 4遗失）
     */
    private Integer arbitrateType;

    /**
     * 反馈的类型（0未知1企微2qq3个微4钉钉5客服发起)
     */
    private Integer feedbackType;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 反馈次数
     */
    private Integer feedbackCnt;

    /**
     * 触发创建工单的消息内容
     */
    private String hitMsg;




    /**
     * 工单来源 1:正常工单生成 2:导入生成
     */
    private Integer orderSource;

    /**
     * 工单关闭原因
     */
    private Integer closeReason;

}
