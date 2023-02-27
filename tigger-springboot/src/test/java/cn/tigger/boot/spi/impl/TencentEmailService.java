package cn.tigger.boot.spi.impl;

import cn.tigger.boot.spi.IEmailService;
import cn.tigger.boot.spi.emnus.EmailType;

/**
 * 腾讯邮箱
 *
 * @author tigger
 * 2023/2/23 18:58
 **/
public class TencentEmailService implements IEmailService {
    @Override
    public String getEmail() {
        return "腾讯";
    }

    @Override
    public EmailType getEmailType() {
        return null;
    }
}
