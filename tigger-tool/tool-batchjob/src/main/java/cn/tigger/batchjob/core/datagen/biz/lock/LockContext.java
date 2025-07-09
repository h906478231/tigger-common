package cn.tigger.batchjob.core.datagen.biz.lock;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.function.Function;

/**
 * 络客上下文
 *
 * @author tigger
 * 2023/11/29 14:33
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
//@SuperBuilder(builderMethodName = "stepBuilder", toBuilder = true)
public class LockContext implements GenDataContext {

    // 系统账号admin_user相关
    /**
     * 所属成员账号id
     */
    private Integer adminUserId = -1;
    /**
     * 系统账号数量
     */
    private Integer adminUserSize = 1;


    // 企业相关
    /**
     * 企业数量
     */
    private Integer corpSize = 1;

    // 托管账号相关
    /**
     * 每个企业下多少个托管账号
     */
    private Integer perCorpUinSize = 30;

    /**
     * 托管账号数量
     */
    private Integer uinSize = corpSize * perCorpUinSize;

    /**
     * 每个托管账号对应的外部联系人数量(客户)
     */
    private Integer perUinExternalContactSize = 20000;
    /**
     * 每个托管账号对应的内部联系人数量
     */
    private Integer perUinInnerContactSize = 1000;
    /**
     * 每个托管账号对应的群聊数量
     */
    private Integer perUinRoomSize = 50;
    /**
     * 每个托管账号对应的联系人数量 (内部 + 外部)
     */
    private Integer perUinTotalContactSize = perUinExternalContactSize + perUinInnerContactSize + perUinRoomSize;


    //最近会话
    private int perUinContactSessionLimitSize = 90;
    private int perUinRoomSessionLimitSize = 10;

    //消息相关
    private int perUinContactMessageLimitSize = 100;
    private int perUinContactRoomMessageLimitSize = 10000;



    // 群发相关
    /**
     * 群发数量
     */
    private Integer groupTaskSize = 1005;
    private Integer perGroupTaskUinMin = 20;
    private Integer perGroupTaskUinMax = 30;
    /**
     * 每个群发任务每个企微号对应的联系人大小
     */
    private int perGroupTaskUinContactSize = 2000;

    // 企微标签相关
    /**
     * 标签组数量
     */
    private int labelGroupSize = 50;
    /**
     * 每个标签组下的标签数量
     */
    private int perGroupLabelSize = 10;
    /**
     * 标签总数量
     */
    private Function<Integer, Integer> perLabelContactSizeF = (it -> 100);

    @Override
    public boolean passCheck(boolean errorThrowException) {
        boolean errored = false;
        StringBuilder errorMessage = new StringBuilder();

        if (corpSize == null) {
            errored = true;
            errorMessage.append("企业数量不能为空");
        }

        // 检查必要参数是否为 null
        if (uinSize == null) {
            errored = true;
            errorMessage.append("企微号数量（uinSize）不能为 null；");
        }


        if (perUinExternalContactSize == null && perUinInnerContactSize == null) {
            errored = true;
            errorMessage.append("每个企微号对应的内部联系人或者外部联系人数量不能同时为空");
        }
        if (perUinTotalContactSize != null && perUinTotalContactSize <= 0) {
            errored = true;
            errorMessage.append("每个企微号对应的联系人数量（perUinContactSize）必须为正数；");
        }


        if (corpSize == null) {
            errored = true;
            errorMessage.append("企业数量（corpSize）不能为 null；");
        }

        // 检查参数是否为正数
        if (corpSize != null && corpSize <= 0) {
            errored = true;
            errorMessage.append("企业数量（corpSize）必须为正数；");
        }
        if (perCorpUinSize != null && perCorpUinSize <= 0) {
            errored = true;
            errorMessage.append("每个企业下的企微号数量（perCorpUinSize）必须为正数；");
        }

        if (groupTaskSize != null && groupTaskSize <= 0) {
            errored = true;
            errorMessage.append("群发数量（groupTaskSize）必须为正数；");
        }
        if (perGroupTaskUinMin != null && perGroupTaskUinMin <= 0) {
            errored = true;
            errorMessage.append("每个群发任务的最小企微号数量（perGroupTaskUinMin）必须为正数；");
        }
        if (perGroupTaskUinMax != null && perGroupTaskUinMax <= 0) {
            errored = true;
            errorMessage.append("每个群发任务的最大企微号数量（perGroupTaskUinMax）必须为正数；");
        }
        if (perGroupTaskUinContactSize <= 0) {
            errored = true;
            errorMessage.append("每个群发任务每个企微号对应的联系人大小（perGroupTaskUinContactSize）必须为正数；");
        }
        if (labelGroupSize <= 0) {
            errored = true;
            errorMessage.append("标签组数量（labelGroupSize）必须为正数；");
        }
        if (perGroupLabelSize <= 0) {
            errored = true;
            errorMessage.append("每个标签组下的标签数量（perGroupLabelSize）必须为正数；");
        }

        // 检查群发任务企微号数量范围
        if (perGroupTaskUinMin != null && perGroupTaskUinMax != null && perGroupTaskUinMin > perGroupTaskUinMax) {
            errored = true;
            errorMessage.append("每个群发任务的最小企微号数量（perGroupTaskUinMin）不能大于最大企微号数量（perGroupTaskUinMax）；");
        }

        // 检查标签数量和每个联系人打标签数量的关系
        int totalLabels = labelGroupSize * perGroupLabelSize;
        int perContactLabels = perLabelContactSizeF.apply(0);
        if (perContactLabels > totalLabels) {
            errored = true;
            errorMessage.append("每个联系人打标签的数量不能超过总标签数量；");
        }

        if (errored && errorThrowException) {
            throw new RuntimeException("context check error: " + errorMessage);
        }
        return !errored;
    }

//    public static abstract class LockContextBuilder {
//        public LockContext build() {
//            LockContext context = new LockContext();
//            context.corpSize = this.corpSize;
//            context.perCorpUinSize = this.perCorpUinSize;
//            context.uinSize = this.corpSize * this.perCorpUinSize;
//            context.perUinExternalContactSize = this.perUinExternalContactSize;
//            context.perUinInnerContactSize = this.perUinInnerContactSize;
//            context.perUinRoomSize = this.perUinRoomSize;
//            context.perUinTotalContactSize = this.perUinTotalContactSize;
//            context.adminUserId = this.adminUserId;
//            context.groupTaskSize = this.groupTaskSize;
//            context.perGroupTaskUinMin = this.perGroupTaskUinMin;
//            context.perGroupTaskUinMax = this.perGroupTaskUinMax;
//            context.perGroupTaskUinContactSize = this.perGroupTaskUinContactSize;
//            context.labelGroupSize = this.labelGroupSize;
//            context.perGroupLabelSize = this.perGroupLabelSize;
//            context.perLabelContactSizeF = this.perLabelContactSizeF;
//
//            // 校验参数
//            if (!context.passCheck(true)) {
//                throw new IllegalArgumentException("参数校验失败，无法构建 LockContext 对象");
//            }
//            return context;
//        }
//    }
}
