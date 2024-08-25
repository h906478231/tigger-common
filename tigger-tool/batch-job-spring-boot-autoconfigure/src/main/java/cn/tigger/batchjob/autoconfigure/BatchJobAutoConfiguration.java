package cn.tigger.batchjob.autoconfigure;

import cn.tigger.batchjob.autoconfigure.exception.BatchDatasourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.shardingjdbc.jdbc.core.datasource.ShardingDataSource;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

/**
 * 自动配置类
 * @author tigger
 * 2024/8/25 18:24
 **/
@ConditionalOnClass(DataSource.class)
@Configuration
@EnableBatchProcessing
@ConditionalOnSingleCandidate(DataSource.class)
@EnableConfigurationProperties(BatchJobProperties.class)
@Slf4j
public class BatchJobAutoConfiguration implements InitializingBean {


    @Bean
    CustomBatchConfigurer batchConfigurer(
            BatchJobProperties batchJobProperties,
            BatchProperties properties,
            DataSource dataSource,
            ObjectProvider<TransactionManagerCustomizers> transactionManagerCustomizers) {
        DataSource target;
        if (dataSource instanceof ShardingDataSource) {
            Map<String, DataSource> dataSourceMap = ((ShardingDataSource) dataSource).getDataSourceMap();
            target = dataSourceMap.get(batchJobProperties.getBatchJobDatabaseName());
            if (target == null) {
                throw new BatchDatasourceNotFoundException("not found shardingDataSource name for '" + batchJobProperties.getBatchJobDatabaseName() + "' ");
            }
        } else {
            target = dataSource;
        }
        return new CustomBatchConfigurer(target, properties,
                transactionManagerCustomizers.getIfAvailable());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("batch job auto configuration loaded");
    }
}
