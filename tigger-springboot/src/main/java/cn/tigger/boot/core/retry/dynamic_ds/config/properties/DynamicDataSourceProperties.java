package cn.tigger.boot.core.retry.dynamic_ds.config.properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源属性配置类
 *
 * @author hu
 * 2023/3/1 23:00
 **/

@ConfigurationProperties(prefix = "dynamic")
public class DynamicDataSourceProperties {

    public Map<String, DataSourceProperties> datasource = new HashMap<>();

}
