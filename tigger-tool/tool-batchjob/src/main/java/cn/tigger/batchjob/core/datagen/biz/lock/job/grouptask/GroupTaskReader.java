package cn.tigger.batchjob.core.datagen.biz.lock.job.grouptask;

import java.util.Date;

import cn.hutool.core.util.RandomUtil;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTask;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskDetail;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.GroupMessageTaskUinRef;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import cn.tigger.batchjob.core.datagen.common.GenDataItemReader;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class GroupTaskReader implements GenDataItemReader<GroupTaskWrapper, LockContext> {

    private final AtomicLong primary = new AtomicLong(1005);
    private final LockContext context;

    public GroupTaskReader(LockContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(LockContext context) {
        return context.getGroupTaskSize() < primary.get();
    }

    @Override
    public GroupTaskWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }
        long primaryId = primary.getAndIncrement();

        GroupMessageTask task = callSetterTask(primaryId);
        List<GroupMessageTaskDetail> detailList = callSetterTaskDetail(task);
        List<GroupMessageTaskUinRef> uinRefList = callSetterTaskUinRef(task.getTaskId(), task.getUins());

        log.info("GroupTaskWrapper read, data: {}", task);
        return new GroupTaskWrapper(task, detailList, uinRefList);
    }

    private List<GroupMessageTaskUinRef> callSetterTaskUinRef(Long taskId, String uins) {
        List<GroupMessageTaskUinRef> refs = new ArrayList<>();
        String[] split = uins.split(",");
        for (String uin : split) {
            refs.add(new GroupMessageTaskUinRef(taskId, uin));
        }

        return refs;
    }

    private List<GroupMessageTaskDetail> callSetterTaskDetail(GroupMessageTask task) {
        Long taskId = task.getTaskId();
        String[] uinList = task.getUins().split(",");
        List<GroupMessageTaskDetail> details = new ArrayList<>();
        // 每个群发企微号发送的联系人数量,也就是详情的数量
        int perGroupTaskUinContactSize = context.getPerGroupTaskUinContactSize();
        Integer perUinContactSize = context.getPerUinContactSize();

        // 企微号的详情数据处理
        for (String uin : uinList) {
            // 处理指定数量的群发详情
            Set<String> contactRepectSet = new HashSet<>();
            boolean addFlag;
            do {
                String contactUserName = WechatContactReader.getContactUserName(1, WechatUserReader.unBoxUinUserName(uin), RandomUtil.randomInt(1, perUinContactSize + 1));
                addFlag = contactRepectSet.add(contactUserName);
            } while (!addFlag || contactRepectSet.size() < perGroupTaskUinContactSize);

            for (String contactUserName : contactRepectSet) {
                GroupMessageTaskDetail detail = new GroupMessageTaskDetail();
                detail.setTaskId(taskId);
                detail.setUin(uin);
                detail.setToUserName(contactUserName);
                detail.setSendStatus(0);
                detail.setStartTime(new Date());
                detail.setEndTime(new Date());
                detail.setNickName("");
                detail.setTotalNum(0);
                detail.setSuccessNum(0);
                detail.setFailureNum(0);
                detail.setContactType(1);
                detail.setErrorCode(0);
                detail.setErrorMsg("");
                detail.setCreateTaskId(0L);

                details.add(detail);
            }
            contactRepectSet.clear();
        }

        return details;
    }

    private GroupMessageTask callSetterTask(long primaryId) {
        GroupMessageTask task = new GroupMessageTask();
        task.setTaskId(primaryId);
        setUins(task, context);
        return task;
    }

    private void setUins(GroupMessageTask task, LockContext context) {
        int uinRandomSize = RandomUtil.randomInt(context.getPerGroupTaskUinMin(), context.getPerGroupTaskUinMax());

        Integer uinSize = context.getUinSize();
        Set<String> uinRepectSet = new HashSet<>();
        String randomUinUserName = null;
        boolean addFlag;
        do {
            // 初始化
            addFlag = false;
            // TODO: 2023/12/13 这里企业读取第一个,后续需要修改
            randomUinUserName = WechatUserReader.getUinUserName(context.getCorpSize(), RandomUtil.randomInt(1, uinSize + 1));
            addFlag = uinRepectSet.add(randomUinUserName);
            // 退出条件
        } while (!addFlag || uinRepectSet.size() < uinRandomSize);
        task.setUins(String.join(",", uinRepectSet));
        uinRepectSet.clear();
    }

}
