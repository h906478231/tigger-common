package cn.tigger.im.core.config.global;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录配置
 *
 * @author tigger
 * 2023/4/20 10:56
 **/
@Data
@Component
@ConfigurationProperties(prefix = "im.login")
public class ImLoginProperties {

    /**
     * 公钥
     */
    private String publicKey;
    /**
     * 私钥
     */
    private String privateKey;
    /**
     * 接口匿名访问uri
     */
    private String[] anonUris;

    /**
     * jwt加密 secret
     */
    private String jwtSecret;
    /**
     * 过期时间
     */
    private Long expireTime;

}
