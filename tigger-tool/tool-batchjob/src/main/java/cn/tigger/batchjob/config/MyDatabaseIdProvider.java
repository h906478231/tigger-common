package cn.tigger.batchjob.config;

import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 *
 * @author tigger
 * 2023/11/29 17:24
 **/
public class MyDatabaseIdProvider implements DatabaseIdProvider {
    @Override
    public String getDatabaseId(DataSource dataSource) {
        if(dataSource instanceof ShardingDataSource){
            return "biz";
//            return ((ShardingDataSource)dataSource).getDataSourceMap().get("biz");
        }
        return dataSource.getClass().getName();
    }
}
