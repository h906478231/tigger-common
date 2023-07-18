package cn.tigger.boot.core.spring_batch.biz.grouptask;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息群发任务
 *
 * @author: caigq
 * @version: 1.0
 * @date: 2017/3/21 19:12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMessageTask implements Serializable {
    private static final long serialVersionUID = 280974114098008801L;

    private Long taskId;// 任务ID

    private String taskName;// 任务名称

    private String content;// 内容

    private String filePath;// 文件路径----上传文件后的文件路径


    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private Date taskTime;// 任务执行时间


    private Date createTime;// 创建时间


    private Date taskCompleteTime;// 任务完成时间


    private Long adminUserId;// 操作人ID


    private String wechatContactUserNames;// 接收者ID


    private String mediaId;// 媒体ID


    private Integer msgType;// 消息类型


    private Integer isImmediately;


    private String successIds;


    private String failedIds;


    private Integer sendStatus;


    private Integer isStop;


    private String sendWechatUserInfo;


    private String sendTarget;


    private Integer taskTypeCd;


    private Integer timeSpan;


    private Integer isNeedNick;


    private String qnFilePath;

    private Integer auditStatus;

    private String auditReason;

    private Date auditTime;

    private String stopTime;


    private String graphicContent;
    /**
     * 发送联系人类型 {@link GroupSendContactType}
     */
    private Integer sendContactType;
    /**
     * 发送范围类型 {@link GroupSendScopeType}
     */
    private Integer sendScopeType;

    /**
     * 群发配置json
     */
    private String taskConfig;

    /**
     * uin jsonArray
     */
    private String uins;

}
