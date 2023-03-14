package cn.tigger.boot.core.druid.dynamic_ds.config;

import cn.tigger.boot.core.druid.dynamic_ds.DynamicDataSourceFactory;
import cn.tigger.boot.core.druid.dynamic_ds.DynamicDruidDataSource;
import cn.tigger.boot.core.druid.dynamic_ds.config.properties.DynamicDataSourceProperties;
import com.alibaba.druid.pool.DruidDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author hu
 * 2023/3/1 22:58
 **/
@Slf4j
@EnableConfigurationProperties(DynamicDataSourceProperties.class)
@Configuration
public class DynamicDataSourceConfig {


//    @Bean
    public DataSource dynamicDruidDataSource(DataSourceProperties dataSourceProperties, DynamicDataSourceProperties dynamicDataSourceProperties) throws SQLException {
        Map<Object, Object> dataSourceMap = new HashMap<>();
        DynamicDruidDataSource dataSource = new DynamicDruidDataSource();

        // 多数据源配置
        for (Map.Entry<String, DruidDataSource> entry : dynamicDataSourceProperties.datasource.entrySet()) {
            DruidDataSource druidDataSource = entry.getValue();
            druidDataSource.init();
            dataSourceMap.put(entry.getKey(), druidDataSource);
            log.info("create dynamic datasource [{}] success !!!", entry.getKey());
        }

        dataSource.setTargetDataSources(dataSourceMap);
        dataSource.setDefaultTargetDataSource(DynamicDataSourceFactory.build(dataSourceProperties));
        return dataSource;
    }
}
