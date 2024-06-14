package cn.tigger.batchjob.core.dataaudit.biz.order.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 数据迁移properties
 * @author tigger
 * 2024/3/27 14:32
 **/
@Data
@Component
@ConfigurationProperties(prefix = "data-migrate")
public class DataMigrateProperties {


    /**
     *  每次获取数据数量
     */
    private final Integer fetchSize = 500;

    /**
     * 每次处理数量
     */
    private final Integer chunkSize = 500;

    /**
     * 用户迁移步长
     */
    private Integer userMigrateStep = 1000;
}
