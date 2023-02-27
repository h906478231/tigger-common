package cn.tigger.boot.spi;

import cn.tigger.boot.spi.emnus.EmailType;

/**
 * 邮箱服务
 *
 * @author tigger
 * 2023/2/23 18:55
 **/
public interface IEmailService {

    /**
     * @return 获取邮箱
     */
    String getEmail();

    /**
     * @return 邮箱类型
     */
    EmailType getEmailType();

}
