package cn.tigger.batchjob.config;

import cn.tigger.batchjob.exception.BatchDatasourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.batch.BasicBatchConfigurer;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

/**
 * batch 数据源配置
 * 如果使用了sharding的多数据源, 则需要配置batch表相关读取的数据源,使用master数据源
 * @author tigger
 * 2023/11/29 13:34
 **/
@Data
@Configuration
public class BatchDatasourceConfig {
    @Bean
    BasicBatchConfigurer batchConfigurer(BatchProperties properties, DataSource dataSource,
                                         ObjectProvider<TransactionManagerCustomizers> transactionManagerCustomizers) {
        DataSource target;
        if (dataSource instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) dataSource).getDataSourceMap();
            target = dataSourceMap.get("master");
            if (target == null) {
                throw new BatchDatasourceNotFoundException("not found [master] datasource name");
            }
        } else {
            target = dataSource;
        }
        return new MyBatchConfigurer(properties, target,
                transactionManagerCustomizers.getIfAvailable());
    }
}
