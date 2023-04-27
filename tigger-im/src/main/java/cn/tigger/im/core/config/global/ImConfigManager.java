package cn.tigger.im.core.config.global;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.context.annotation.Configuration;

/**
 * 系统配置
 *
 * @author tigger
 * 2023/4/20 10:59
 **/
@Data
@Configuration
@AllArgsConstructor
public class ImConfigManager {

    private final ImLoginProperties login;

}
