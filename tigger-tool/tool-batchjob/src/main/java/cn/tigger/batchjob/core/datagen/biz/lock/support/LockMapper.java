package cn.tigger.batchjob.core.datagen.biz.lock.support;

import cn.tigger.batchjob.core.datagen.biz.lock.domain.*;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUser;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.wechatuser.WechatUserExtend;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wecahtcorp.WechatCorp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 */
@Mapper
public interface LockMapper {
    void initWechatCorpTable();
    void batchWechatCorp(@Param("list") List<WechatCorp> wechatCorps);

    void initUserTable();
    void batchWechatUser(@Param("list") List<WechatUser> list);
    void batchWechatUserExtend(@Param("list") List<WechatUserExtend> wechatUserExtends);

    void initWechatContactTable();
    void batchWechatContact(@Param("list") List<WechatContact> list);


    void initGroupTaskTable();
    void batchGroupTask(@Param("list") List<GroupMessageTask> groupMessageTasks);
    void initGroupTaskDetailTable();
    void batchGroupTaskDetail(@Param("list") List<GroupMessageTaskDetail> groupMessageTaskDetails);

    void initGroupTaskUinRefTable();
    void batchGroupTaskUinRef(@Param("list") List<GroupMessageTaskUinRef> groupMessageTaskUinRefs);


    void initWechatWorkLabelTable(@Param("tableName") String wechatWorkLabelTableName);
    void batchLabelGroupOrLabel(@Param("list") List<WechatWorkLabel> wechatWorkLabels, @Param("tableName") String wechatWorkLabelTableName);

    void initWechatWorkLabelRefTable(@Param("tableName") String wechatWorkLabelContactRefTableName);

    void batchLabelRef(@Param("list") List<WechatWorkLabelContactRef> wechatWorkLabelContactRefs, @Param("tableName") String wechatWorkLabelContactRefTableName);


}
