package cn.tigger.im.core.loggger;

import cn.tigger.im.core.utils.UserUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 好友日志类
 *
 * @author tigger
 * 2023/6/15 13:47
 **/
@Slf4j
public class FriendLog {
    private static final String PREFIX = "friend: ";
    private static final String USER_INDEX = "userId: {}";


    public static void debug(String msg, Object... args) {
        log.debug(PREFIX + msg + USER_INDEX, args, UserUtil.getId());
    }

    public static void info(String msg, Object... args) {
        log.info(PREFIX + msg + USER_INDEX, args, UserUtil.getId());
    }

    public static void warn(String msg, Object... args) {
        log.warn(PREFIX + msg + USER_INDEX, args, UserUtil.getId());
    }

}
