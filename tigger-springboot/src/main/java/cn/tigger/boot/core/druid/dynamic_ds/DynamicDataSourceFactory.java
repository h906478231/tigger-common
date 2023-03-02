package cn.tigger.boot.core.druid.dynamic_ds;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import java.sql.SQLException;

/**
 * 动态数据源数据源工厂'
 *
 * @author hu
 * 2023/3/1 23:07
 **/
public class DynamicDataSourceFactory {

    public static DruidDataSource build(DataSourceProperties properties) throws SQLException {
        DruidDataSource druidDataSource = new DruidDataSource();
        druidDataSource.setUsername(properties.getUsername());
        druidDataSource.setPassword(properties.getPassword());
        druidDataSource.setDriverClassName(properties.getDriverClassName());
        druidDataSource.setUrl(properties.getUrl());
        druidDataSource.init();
        return druidDataSource;
    }
}
