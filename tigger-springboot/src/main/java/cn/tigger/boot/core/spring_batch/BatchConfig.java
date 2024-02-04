package cn.tigger.boot.core.spring_batch;

import cn.tigger.boot.core.spring_batch.job.MyBatchConfigurer;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.batch.BasicBatchConfigurer;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

/**
 * @author tigger
 * 2023/3/2 20:00
 **/
@EnableBatchProcessing
@Configuration
public class BatchConfig {

    /**
     * 配置job表的操作数据源,如果是shardingjdbc, 则需要指定数据源
     * @param properties
     * @param dataSource
     * @param transactionManagerCustomizers
     * @return
     */
    @Bean
    BasicBatchConfigurer batchConfigurer(BatchProperties properties, DataSource dataSource,
                                         ObjectProvider<TransactionManagerCustomizers> transactionManagerCustomizers) {
        DataSource target;
        if (dataSource instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) dataSource).getDataSourceMap();
            target = dataSourceMap.get("master");
        } else {
            throw new RuntimeException("找不到order-dev");
        }
        return new MyBatchConfigurer(properties, target,
                transactionManagerCustomizers.getIfAvailable());
    }

}
