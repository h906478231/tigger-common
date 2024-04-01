package cn.tigger.datatransfer.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.xml.namespace.NamespaceContext;

import static cn.tigger.datatransfer.config.CheckpointProperties.StorageType.FILE;

/**
 *
 * @author tigger
 * 2024/3/10 17:31
 **/
@Component
@ConfigurationProperties(prefix = "flink.config.checkpoint")
@Data
public class CheckpointProperties {
    private String saveDir = "D:\\flink";
    private long interval = 3000;
    private StorageType storageType = FILE;


    @Getter
    public enum StorageType {
        /**
         * 文件,默认方式
         */
        FILE("file:///"),
        ;

        StorageType(String prefix) {
            this.prefix = prefix;
        }

        private String prefix;
    }

}
