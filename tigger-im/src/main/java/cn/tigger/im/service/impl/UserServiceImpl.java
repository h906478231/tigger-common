package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import cn.tigger.im.common.ErrorEnums;
import cn.tigger.im.core.exception.LoginException;
import cn.tigger.im.core.exception.ResException;
import cn.tigger.im.core.loggger.FriendLog;
import cn.tigger.im.core.utils.MessageUtil;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.core.ws.SocketClient;
import cn.tigger.im.dao.RequestFriendRecordDao;
import cn.tigger.im.dao.UserDao;
import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.UserLoginDTO;
import cn.tigger.im.domain.friend.AddFriendReqVO;
import cn.tigger.im.domain.friend.AgreeAddFriendDTO;
import cn.tigger.im.domain.friend.ReqeustAddFriendDTO;
import cn.tigger.im.domain.friend.SearchDTO;
import cn.tigger.im.domain.model.LoginUser;
import cn.tigger.im.domain.user.UserRegisterDTO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.SearchFriendVO;
import cn.tigger.im.entity.Friend;
import cn.tigger.im.entity.RequestFriendRecord;
import cn.tigger.im.entity.Session;
import cn.tigger.im.entity.User;
import cn.tigger.im.enums.AddFriendReqStatus;
import cn.tigger.im.enums.FriendStatus;
import cn.tigger.im.enums.SessionType;
import cn.tigger.im.service.FriendService;
import cn.tigger.im.service.MessageService;
import cn.tigger.im.service.SessionService;
import cn.tigger.im.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 用户信息表(User)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:48:01
 */
@Slf4j
@Service("userService")
@AllArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    private final RequestFriendRecordDao recordDao;
    private final FriendService friendService;
    private final SessionService sessionService;
    private final MessageUtil messageUtil;
    private final MessageService messageService;


    @Override
    public LoginUser login(UserLoginDTO loginDTO) {
        User user = this.baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getAccount())
        );
        if (null == user) {
            throw new LoginException("用户不存在");
        }
        String md5Pwd = DigestUtil.md5Hex(loginDTO.getPassword());
        String dbMd5Pwd = user.getPassword();
        if (!StringUtils.equals(dbMd5Pwd, md5Pwd)) {
            throw new LoginException("密码错误,请重新输入");
        }
        LoginUser loginUser = new LoginUser();
        BeanUtil.copyProperties(user, loginUser);

        String token = UserUtil.createToken(loginUser);
        loginUser.setToken(token);
        log.debug("token : {}", token);
        loginUser.setPassword(null);
        return loginUser;
    }

    @Override
    public UserInfoVO getInfoById() {
        log.debug("开始获取用户信息");
        LoginUser loginUser = UserUtil.getLoginUser();
        if (null == loginUser) {
            log.warn("token解析用户失败");
            throw new LoginException("请先登录");
        }
        User user = this.baseMapper.selectById(loginUser.getId());
        log.debug("获取到得用户信息, user: {}", JSONUtil.toJsonStr(user));
        return new UserInfoVO(user);
    }

    @Override
    public List<ContactVO> friendList() {
        Long userId = UserUtil.getId();
        return baseMapper.selectFriendsByUserId(userId);
    }

    @Override
    public SearchFriendVO search(SearchDTO searchDTO) {
        User user = this.baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhoneNumber, searchDTO.getPhoneNumber()));
        if (null == user) {
            throw new ResException(ErrorEnums.USER_NOT_EXIST);
        }
        return new SearchFriendVO(user);
    }

    @Override
    public void requestAddFriend(ReqeustAddFriendDTO reqeustAddFriendDTO) {

        // 1.判断是否存在对方通讯录
        boolean normalFriendFlag = friendService.isNormalFriend(Long.valueOf(reqeustAddFriendDTO.getContactId()));
        if (normalFriendFlag) {
            FriendLog.debug("[添加好友请求] 我还是对方的通讯录好友,无需生成添加好友请求");
            // 我在对方通讯录,则更新自己对好友的关系记录,无需生成添加好友请求
            Friend updatedFriend = Friend.builder()
                    .userId(UserUtil.getId())
                    .friendId(Long.valueOf(reqeustAddFriendDTO.getContactId()))
                    .status(FriendStatus.NORMAL.getCode())
                    .build();
            friendService.saveOrUpdateFriend(updatedFriend);
            return;
        }
        // 我不是对方的正常好友,则发起好友申请
        RequestFriendRecord requestFriendRecord = new RequestFriendRecord();
        requestFriendRecord.setUserId(UserUtil.getId());
        requestFriendRecord.setAvatar(UserUtil.getLoginUser().getAvatar());
        requestFriendRecord.setFriendId(Long.valueOf(reqeustAddFriendDTO.getContactId()));
        requestFriendRecord.setStatus(AddFriendReqStatus.UN_HANDLE.getStatus());
        requestFriendRecord.setVerifiy(reqeustAddFriendDTO.getVerifiy());
        requestFriendRecord.setCreateTime(new Date());
        recordDao.insert(requestFriendRecord);
        // 推送socket请求
        SocketClient.addFriendRequestPush(reqeustAddFriendDTO.getContactId(), requestFriendRecord);
    }

    @Override
    public List<AddFriendReqVO> getAddFriendReq() {
        return recordDao.selectAddFriendReqs(UserUtil.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void agreeAddFriend(AgreeAddFriendDTO agreeAddFriendDTO) {
        // 1.修改请求记录状态
        RequestFriendRecord requestFriendRecord = recordDao.selectOne(new LambdaQueryWrapper<RequestFriendRecord>()
                .eq(RequestFriendRecord::getFriendId, UserUtil.getId())
                .eq(RequestFriendRecord::getId, agreeAddFriendDTO.getId())
        );
        if (null == requestFriendRecord) {
            throw new ResException("请求不存在");
        }
        requestFriendRecord.setStatus(AddFriendReqStatus.AGREE.getStatus());
        recordDao.updateById(requestFriendRecord);


        // 2.添加对方为好友
        friendService.addFriend(requestFriendRecord.getUserId(), requestFriendRecord.getFriendId());

        // 3.推送验证消息
        // 3.1 保存消息

        // 3.2 推送
        List<Session> sessions = sessionService.list(
                new LambdaQueryWrapper<Session>()
                        .and(i -> i.eq(Session::getSessionType, SessionType.FRIEND.getCode()))
                        .and(i -> i.eq(Session::getUserId, requestFriendRecord.getUserId())
                                .eq(Session::getContactId, requestFriendRecord.getFriendId())
                                .or(j -> j.eq(Session::getUserId, requestFriendRecord.getFriendId())
                                        .eq(Session::getContactId, requestFriendRecord.getUserId()))
                        )
        );
        if (CollectionUtils.isEmpty(sessions) || sessions.size() != 2) {
            throw new ResException(ErrorEnums.SESSION_ERROR);
        }
        SocketClient.agreeAddFriendPush(requestFriendRecord.getFriendId(),requestFriendRecord.getUserId(), sessions);
    }


    @Override
    public void refuseAddFriend(AgreeAddFriendDTO agreeAddFriendDTO) {
        RequestFriendRecord requestFriendRecord = new RequestFriendRecord();
        requestFriendRecord.setId(agreeAddFriendDTO.getId());
        requestFriendRecord.setStatus(AddFriendReqStatus.REJECT.getStatus());
        recordDao.updateById(requestFriendRecord);
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteFriend(String contactId) {
        // 1.删除好友关系
        friendService.deleteFriend(UserUtil.getId(), Long.valueOf(contactId));
        // 2.删除会话关系
        sessionService.deleteSession(UserUtil.getId(), Long.valueOf(contactId));
        // 4.删除未读
        messageUtil.activeSession(Long.valueOf(contactId), UserUtil.getId(), SessionType.CHAT_ROOM.getCode());
    }

    @Override
    public void register(UserRegisterDTO registerDTO) {
        User user = this.baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhoneNumber, registerDTO.getPhoneNumber())
        );
        if (null != user) {
            throw new ResException("该手机号已注册");
        }
        User newUser = new User();
        newUser.setPhoneNumber(registerDTO.getPhoneNumber());
        newUser.setUsername(registerDTO.getUsername());
        newUser.setPassword(DigestUtil.md5Hex(registerDTO.getPassword()));
        newUser.setAvatar(registerDTO.getAvatar());
        this.baseMapper.insert(newUser);
    }

}

