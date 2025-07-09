package cn.tigger.batchjob.core.datagen.biz.lock.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 络客业务配置
 * @author tigger
 * 2025/6/12 9:58
 **/
@Configuration
public class LockBizConfig {

    @Component
    @ConfigurationProperties(prefix = "biz.batch-job.bot")
    public static class LockBizProperties {
        private String beginId = "2288800000000001";
        private String nickNamePrefix = "";
        private String nickNameSuffix = "";
    }
}
