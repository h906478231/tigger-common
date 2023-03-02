package cn.tigger.boot.core.druid.dynamic_ds;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 动态德鲁伊数据源
 *
 * @author hu
 * 2023/3/1 22:34
 **/
public class DynamicDruidDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        return DynamicDataSourceHolder.get();
    }
}
