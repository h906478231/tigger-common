package cn.tigger.batchjob.core.datagen.biz.lock.domain;

import cn.hutool.core.util.IdUtil;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class GroupMessageTask implements Serializable {

    private Long taskId;

    private String taskName = IdUtil.fastSimpleUUID();


    private Date taskTime = new Date();

    private Date createTime = new Date();

    private Date taskCompleteTime = new Date();

    private Long adminUserId = 1L;

    private String wechatContactUserNames = "";

    private Integer isImmediately = 1;


    private Integer sendStatus = 0;


    private Integer isStop = 0;

    private Integer auditStatus = 4;
    private String sendWechatUserInfo = IdUtil.fastSimpleUUID();


    private String sendTarget = IdUtil.fastSimpleUUID();


    private Integer isNeedNick = 1;


    private String msgList = "[{\"content\":{\"text\":\"快速-[微笑]\"},\"msgType\":1,\"type\":1}]";


    private Integer intervalTime = 5;

    /**
     * 发送联系人类型 {@link GroupSendContactType}
     */
    private Integer sendContactType = 1;
    /**
     * 发送范围类型 {@link GroupSendScopeType}
     */
    private Integer sendScopeType = 1;

    /**
     * 群发配置json
     */
    private String taskConfig = "{\"friendType\":1,\"groupIncludeType\":1,\"groupType\":0,\"tagFilterModeType\":1}";

    /**
     * uin jsonArray
     */
    private String uins = IdUtil.fastSimpleUUID();

    /**
     * 群发类型 0:无限群发 1:极速群发
     */
    private Integer taskType = 0;

    /**
     * 群发总人数
     */
    private Integer totalCnt = 0;

}
