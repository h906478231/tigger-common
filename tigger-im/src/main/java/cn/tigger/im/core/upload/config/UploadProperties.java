package cn.tigger.im.core.upload.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 上传属性类
 *
 * @author tigger
 * 2023/7/20 13:40
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
@ConfigurationProperties(prefix = "im.upload")
public class UploadProperties {

    /**
     * 七牛云配置
     */
    private Configuration qiniu = new Configuration("F0s8nNbhUVTHltsPOFglngxgYDmJrUWCMCulvjJh", "pw2UiORPBV8bx4mU7g6NVR8sjTUZhnEEIuOEtu3u", "tiggerhu", "http://rxzh05qmc.hn-bkt.clouddn.com/");


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Configuration {
        private String accessKey;
        private String secretKey;
        private String bucket;
        private String domain;
    }


}
