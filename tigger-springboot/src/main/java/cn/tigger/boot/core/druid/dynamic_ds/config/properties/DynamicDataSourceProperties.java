package cn.tigger.boot.core.druid.dynamic_ds.config.properties;

import com.alibaba.druid.pool.DruidDataSource;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源属性配置类
 *
 * @author hu
 * 2023/3/1 23:00
 **/
@Data
@ConfigurationProperties(prefix = "dynamic.jdbc")
public class DynamicDataSourceProperties {

    public Map<String, DruidDataSource> datasource = new HashMap<>();

}
