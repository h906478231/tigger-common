package cn.tigger.im.service;

import cn.tigger.im.entity.Friend;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 好友(UserRef)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:48:03
 */
public interface FriendService extends IService<Friend> {

    /**
     * 添加对方为好友, 如果不存在则添加好友关系
     *
     * @param userId    当前用户id
     * @param contactId 好友id
     */
    void addFriend(Long userId, Long contactId);

    /**
     * 逻辑删除好友关系
     *
     * @param userId    当前用户id
     * @param contactId 好友id
     */
    void deleteFriend(Long userId, Long contactId);

    /**
     * 判断自己是否存在对方的通讯录中
     *
     * @param contactId 好友id
     * @return 单项判断如果不是对方的好友则返回false
     */
    boolean isNormalFriend(Long contactId);

    /**
     * 更新好友信息
     *
     * @param friend 好友信息
     */
    void saveOrUpdateFriend(Friend friend);
}

