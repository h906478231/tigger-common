package cn.tigger.im.service;

import cn.tigger.im.domain.LoginUser;
import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.UserLoginDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.User;

/**
 * 用户信息表(User)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:48:01
 */
public interface UserService extends IService<User> {

    LoginUser login(UserLoginDTO loginDTO);

    UserInfoVO getInfoById();
}

