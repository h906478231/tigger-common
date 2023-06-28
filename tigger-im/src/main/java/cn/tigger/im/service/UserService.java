package cn.tigger.im.service;

import cn.tigger.im.domain.friend.AddFriendReqVO;
import cn.tigger.im.domain.friend.AgreeAddFriendDTO;
import cn.tigger.im.domain.friend.ReqeustAddFriendDTO;
import cn.tigger.im.domain.friend.SearchDTO;
import cn.tigger.im.domain.user.UserRegisterDTO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.model.LoginUser;
import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.UserLoginDTO;
import cn.tigger.im.domain.vo.SearchFriendVO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.User;

import java.util.List;

/**
 * 用户信息表(User)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:48:01
 */
public interface UserService extends IService<User> {

    LoginUser login(UserLoginDTO loginDTO);

    UserInfoVO getInfoById();

    List<ContactVO> friendList();

    SearchFriendVO search(SearchDTO searchDTO);

    void requestAddFriend(ReqeustAddFriendDTO reqeustAddFriendDTO);

    List<AddFriendReqVO> getAddFriendReq();

    void agreeAddFriend(AgreeAddFriendDTO agreeAddFriendDTO);

    void refuseAddFriend(AgreeAddFriendDTO agreeAddFriendDTO);

    void deleteFriend(String contactId);


    void register(UserRegisterDTO registerDTO);


}

