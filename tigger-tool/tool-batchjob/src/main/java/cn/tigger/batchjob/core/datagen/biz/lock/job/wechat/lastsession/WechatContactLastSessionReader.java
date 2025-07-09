package cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.lastsession;

import cn.tigger.batchjob.autoconfigure.reader.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.lock.LockContext;
import cn.tigger.batchjob.core.datagen.biz.lock.domain.lastsession.LastContact;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatcontact.WechatContactReader;
import cn.tigger.batchjob.core.datagen.biz.lock.job.wechat.wechatuser.WechatUserReader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class WechatContactLastSessionReader implements GenDataItemReader<WechatContactLastSessionWrapper, LockContext> {

    private final AtomicInteger corpIncr = new AtomicInteger(1);
    private final AtomicInteger userIncr = new AtomicInteger(1);

    private final LockContext context;

    public WechatContactLastSessionReader(LockContext context) {
        this.context = context;
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 30; i++) {
            Integer externalMin = new WechatContactLastSessionReader(null).getMinFunction(i, 150, 4000, 0);
            Integer externalMax = new WechatContactLastSessionReader(null).getMaxFunction(i, 150, 4000, 0);
            log.info("uin: {},  外部范围 -> {} - {}", i, externalMin, externalMax);

            Integer innerMin = new WechatContactLastSessionReader(null).getMinFunction(i, 4050, 100, 4000);
            Integer innerMax = new WechatContactLastSessionReader(null).getMaxFunction(i, 4050, 100, 4000);
            log.info("uin: {},  内部范围 -> {} - {}", i, innerMin, innerMax);

            Integer roomMin = new WechatContactLastSessionReader(null).getMinFunction(i, 4100, 50, 4100);
            Integer roomMax = new WechatContactLastSessionReader(null).getMaxFunction(i, 4100, 50, 4100);
            log.info("uin: {},  群聊范围 -> {} - {}", i, roomMin, roomMax);
        }
        int contactIndex = 610134;
        LockContext lockContext = new LockContext();
        lockContext.setPerCorpUinSize(30);
        lockContext.setPerUinRoomSize(50);
        lockContext.setPerUinExternalContactSize(20000);
        lockContext.setPerUinInnerContactSize(1000);
        lockContext.setPerUinTotalContactSize(21050);

        boolean isExternalIndex = new WechatContactLastSessionReader(lockContext).isExternalIndex(contactIndex);
        boolean isInnerIndex = new WechatContactLastSessionReader(lockContext).isInnerIndex(contactIndex);
        boolean isRoomIndex = new WechatContactLastSessionReader(lockContext).isRoomIndex(contactIndex);
        log.info("isExternalIndex: {}, isInnerIndex: {}, isRoomIndex: {}", isExternalIndex, isInnerIndex, isRoomIndex);

    }

    @Override
    public boolean isExist(LockContext context) {
        if (context.getCorpSize() < corpIncr.get()) {
            return true;
        }
        return context.getUinSize() < userIncr.get();
    }

    /**
     * 处理, 某个托管账号uin 下的联系人会话列表
     *
     * @return
     */
    @Override
    public WechatContactLastSessionWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }
        int corpIndex = corpIncr.get();
        int userIndex = this.userIncr.getAndIncrement();
        List<LastContact> externals = new ArrayList<>();        // 外部联系人
        List<LastContact> inners = new ArrayList<>();        // 内部联系人
        List<LastContact> rooms = new ArrayList<>();       // 群聊

        int perUinContactSessionLimitSize = context.getPerUinContactSessionLimitSize();
        int perUinRoomSessionLimitSize = context.getPerUinRoomSessionLimitSize();

        Set<Integer> contactIndexSet = new HashSet<>();
        // 每个托管账号的区间计算, (0 - 4000] (4000, 8000]
        //        Integer min = (userIndex - 1) * context.getPerUinTotalContactSize();
        //        Integer max = userIndex * context.getPerUinTotalContactSize();
        int min = 0;
        int max = context.getPerUinExternalContactSize() + context.getPerUinInnerContactSize();
        log.info("uin: {},  {} - {}", userIndex, min, max);
        // 随机选取100个最近会话
        while (contactIndexSet.size() < perUinContactSessionLimitSize) {
            int contactIndex = RandomUtils.nextInt(min + 1, max + 1);
            contactIndexSet.add(contactIndex);
        }
        // 根据外部联系人和内部联系人的数量, 确定随机数归属的类型, 然后创建对应的LastContact对象, 添加到对应的externals, inners, rooms中
        for (Integer contactIndex : contactIndexSet) {
            if (isExternalIndex(contactIndex)) {
                externals.add(getExternalLastSession(corpIndex, userIndex, contactIndex));
            } else if (isInnerIndex(contactIndex)) {
                inners.add(getInnerLastSession(corpIndex, userIndex, contactIndex));
            } else {
                log.error("未知的联系人会话索引, corpIndex: {}, userIndex: {}, contactIndex: {}", corpIndex, userIndex, contactIndex);
            }
        }

        Set<Integer> roomIndexSet = new HashSet<>();
        Integer roomMin = 0;
        Integer roomMax = context.getPerUinRoomSize();
        while (roomIndexSet.size() < perUinRoomSessionLimitSize) {
            int roomIndex = RandomUtils.nextInt(roomMin + 1, roomMax + 1);
            roomIndexSet.add(roomIndex);
        }

        for (Integer roomIndex : roomIndexSet) {
            rooms.add(getRoomLastSession(corpIndex, userIndex, roomIndex));
        }

        return new WechatContactLastSessionWrapper(
                userIndex,
                externals,
                inners,
                rooms
        );
    }

    private boolean isRoomIndex(Integer contactIndex) {
        Integer uinSize = context.getPerCorpUinSize();
        Integer gapSize = context.getPerUinExternalContactSize() + context.getPerUinInnerContactSize();
        Integer rangeSize = context.getPerUinRoomSize();
        Integer subSize = context.getPerUinExternalContactSize() + context.getPerUinInnerContactSize();
        for (int x = 1; x <= uinSize; x++) {
            if (contactIndex > getMinFunction(x, gapSize, rangeSize, subSize) && contactIndex <= getMaxFunction(x, gapSize, rangeSize, subSize)) {
                return true;
            }
        }
        return false;
    }

    private boolean isInnerIndex(Integer contactIndex) {
        return contactIndex > context.getPerUinExternalContactSize() && contactIndex <= context.getPerUinExternalContactSize() + context.getPerUinInnerContactSize();
//        Integer uinSize = context.getPerCorpUinSize();
//        Integer gapSize = context.getPerUinExternalContactSize() + context.getPerUinRoomSize();
//        Integer rangeSize = context.getPerUinInnerContactSize();
//        Integer subSize = context.getPerUinExternalContactSize();
//        for (int x = 1; x <= uinSize; x++) {
//            if (contactIndex > getMinFunction(x, gapSize, rangeSize, subSize) && contactIndex <= getMaxFunction(x, gapSize, rangeSize, subSize)) {
//                return true;
//            }
//        }
//        return false;
    }

    private boolean isExternalIndex(Integer contactIndex) {
        return contactIndex <= context.getPerUinExternalContactSize();
        //        Integer uinSize = context.getPerCorpUinSize();
        //        Integer gapSize = context.getPerUinInnerContactSize() + context.getPerUinRoomSize();
        //        Integer rangeSize = context.getPerUinExternalContactSize();
        //        Integer subSize = 0;
        //        for (Integer x = 1; x <= uinSize; x++) {
        //            if (contactIndex > getMinFunction(x, gapSize, rangeSize, subSize) && contactIndex <= getMaxFunction(x, gapSize, rangeSize, subSize)) {
        //                return true;
        //            }
        //        }
        //        return false;
    }

    /**
     * 计算minx值,
     *
     * @param uinSize   uinSize 从0开始
     * @param gapSize
     * @param rangeSize
     * @param subSize
     * @return
     */
    private Integer getMinFunction(Integer uinSize, Integer gapSize, Integer rangeSize, Integer subSize) {
        if (uinSize == 1) {
            return subSize;
        }
        return (uinSize - 1) * (gapSize + rangeSize) + subSize;
    }

    /**
     * 计算max值, uinSize 从0开始
     *
     * @param uinSize   uinSize 从0开始
     * @param gapSize   每项的跨度步长
     * @param rangeSize 最大最小值的差值
     * @return
     */
    private Integer getMaxFunction(Integer uinSize, Integer gapSize, Integer rangeSize, Integer subSize) {
        return getMinFunction(uinSize, gapSize, rangeSize, subSize) + rangeSize;
    }

    private LastContact getRoomLastSession(int corpIndex, int userIndex, int contactIndex) {
        return new LastContact(
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatContactReader.getRoomUserName(corpIndex, userIndex, contactIndex),
                new Date(System.currentTimeMillis())
        );
    }

    private LastContact getInnerLastSession(int corpIndex, int userIndex, int contactIndex) {
        return new LastContact(
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatContactReader.getContactUserName(corpIndex, userIndex, contactIndex),
                new Date(System.currentTimeMillis())
        );
    }

    private LastContact getExternalLastSession(int corpIndex, int userIndex, int contactIndex) {
        return new LastContact(
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatUserReader.getUinUserName(corpIndex, userIndex),
                WechatContactReader.getContactUserName(corpIndex, userIndex, contactIndex),
                new Date(System.currentTimeMillis())
        );
    }
}
