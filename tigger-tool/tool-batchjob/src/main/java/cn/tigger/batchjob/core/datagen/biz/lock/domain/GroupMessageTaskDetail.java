package cn.tigger.batchjob.core.datagen.biz.lock.domain;

import lombok.Data;

import java.util.Date;

/**
 * 消息群发任务明细
 *
 * @author: caigq
 * @version: 1.0
 * @date: 2017/5/16 14:59
 */
@Data
public class GroupMessageTaskDetail {
    /**
     * 群发任务ID
     */
    private Long taskId;
    /**
     * 微信号UIN
     */
    private String uin;
    /**
     * 接收人userName
     */
    private String toUserName;
    /**
     * 发送状态，0--未发送；1--正在发送；3--发送完成；4--取消发送
     */
    private Integer sendStatus;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;
    /**
     * 昵称
     */
    private String nickName;

    /**
     * 消息总数
     */
    private Integer totalNum;
    /**
     * 成功总数
     */
    private Integer successNum;
    /**
     * 失败总数
     */
    private Integer failureNum;

    /**
     * 联系人类型 1:外部 2:内部
     */
    private Integer contactType;
    /**
     * 群发异常code
     */
    private Integer errorCode;
    /**
     * 群发异常msg
     */
    private String errorMsg;

    /**
     * 极速群发创建群发任务的任务id
     */
    private Long createTaskId;
}
