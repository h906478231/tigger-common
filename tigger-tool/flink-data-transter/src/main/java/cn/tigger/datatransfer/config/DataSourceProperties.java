package cn.tigger.datatransfer.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import static cn.tigger.datatransfer.config.DataSourceProperties.DataSourceType.MYSQL;

/**
 *
 * @author tigger
 * 2024/3/10 17:27
 **/
@Component
@ConfigurationProperties(prefix = "flink.config.datasource")
@Data
public class DataSourceProperties {


    private DataSourceType type = MYSQL;

    @Getter
    public enum DataSourceType {
        MYSQL
    }
}
