package cn.tigger.batchjob.autoconfigure;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 属性类
 * @author tigger
 * 2024/8/25 18:22
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = "batch-job")
public class BatchJobProperties {


    /**
     * 批处理框架默认db名称
     */
    private String batchJobDatabaseName = "master";


}
