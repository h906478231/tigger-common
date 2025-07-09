package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatworklabel;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.*;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 1.企微标签, 对每个企微号都生成一条分组 (实际共用共一个分组)
 * 2.企微标签, 对每个分组下的标签都建立对应的企微号标签数据 (实际共用同一个标签)
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatWorkLabelReader implements GenDataItemReader<WechatWorkLabelWrapper, LockContext> {

    private final AtomicInteger groupIncr = new AtomicInteger(1);
    private final AtomicInteger labelIncr = new AtomicInteger(1);
    private final LockContext context;

    public WechatWorkLabelReader(LockContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(LockContext context) {
        return context.getLabelGroupSize() < groupIncr.get();
    }

    @Override
    public WechatWorkLabelWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }

        int groupIndex = groupIncr.getAndIncrement();
        // 这里是标签组,每个企微号设置上, 标签组的标签id相同
        List<WechatWorkLabel> groupList = new ArrayList<>();
        String labelGroupId = "group_" + groupIndex;
        String labelGroupName = "groupName_" + groupIndex + "万";
        for (Integer i = 1; i <= context.getUinSize(); i++) {
            WechatWorkLabel group = new WechatWorkLabel();
            group.setLabelId(labelGroupId);
            group.setLabelName(labelGroupName);
            group.setUin(WechatUserReader.getUinUserName(1, i));
            groupList.add(group);
        }
        // 2.标签数据, 标签下多少人
        List<WechatWorkLabel> labelList = new ArrayList<>();
        int perGroupLabelSize = context.getPerGroupLabelSize();
        int labelPramyId = labelIncr.getAndIncrement();
        Set<String> labelIdSet = new HashSet<>();
        for (int labelIndex = 0; labelIndex < perGroupLabelSize; labelIndex++) {
            String labelId =/* "label_" + */IdUtil.fastSimpleUUID();
            String labelName = "labelName_" + IdUtil.fastSimpleUUID();
            for (Integer uinIndex = 1; uinIndex <= context.getUinSize(); uinIndex++) {
                WechatWorkLabel label = new WechatWorkLabel();
                // TODO: 2023/12/13 企业修改动态
                label.setUin(WechatUserReader.getUinUserName(context.getCorpSize(), uinIndex));
                label.setLabelId(labelId);
                label.setLabelName(labelName);
                label.setLabelType(1);
                label.setGroupId(labelGroupId);
                labelList.add(label);
                labelIdSet.add(labelId);
            }
        }

        // 3.标签关系
        // 3.1 标签组n循环处理, 不同分组不同关系数据
        List<WechatWorkLabelContactRef> refList = new ArrayList<>();
        // 标签联系人数量 = 组index * 10000, 目前固定5, 5W

        for (String labelId : labelIdSet) {
            Integer labelContactSize = context.getPerLabelContactSizeF().apply(groupIndex);
            Set<String> uinUserNameSet = new HashSet<>();
            boolean addFlag;
            do {

                int uinIndex = RandomUtil.randomInt(1, context.getUinSize() + 1);
                int contactIndex = RandomUtil.randomInt(1, context.getPerUinExternalContactSize() + 1);
                addFlag = uinUserNameSet.add(String.valueOf(uinIndex).concat("_").concat(String.valueOf(contactIndex)));

                // 不存在才添加关系
                if (addFlag) {
                    WechatWorkLabelContactRef labelContactRef = new WechatWorkLabelContactRef();
                    labelContactRef.setLabelId(labelId);
                    labelContactRef.setUin(WechatUserReader.getUinUserName(1, uinIndex));
                    labelContactRef.setUserName(WechatContactReader.getContactUserName(1, uinIndex, contactIndex));
                    refList.add(labelContactRef);
                }
            } while (!addFlag || uinUserNameSet.size() < labelContactSize);
        }

        log.info("WechatWorkLabelWrapper read, labelGroupId:{}", labelGroupId);
        return new WechatWorkLabelWrapper(groupList, labelList, refList);
    }

}
