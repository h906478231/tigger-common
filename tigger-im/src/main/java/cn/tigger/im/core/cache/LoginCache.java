package cn.tigger.im.core.cache;

import java.util.Set;

/**
 * 登录缓存接口
 *
 * @author tigger
 * 2023/6/20 14:07
 **/
public interface LoginCache<T> {

    /**
     * 获取登录用户
     *
     * @return
     */
    T getLoginUser();


    void saveLoginUser(T t);


}
