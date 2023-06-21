package cn.tigger.im.core.cache;

import cn.tigger.im.domain.model.LoginUser;

/**
 * 登录用户本地缓存
 *
 * @author tigger
 * 2023/6/20 14:06
 **/
public class LocalLoginCache implements LoginCache<LoginUser> {


    @Override
    public LoginUser getLoginUser() {
        return null;
    }

    @Override
    public void saveLoginUser(LoginUser loginUser) {

    }
}
