package cn.tigger.batchjob.autoconfigure;

import org.springframework.batch.core.configuration.annotation.DefaultBatchConfigurer;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.explore.support.JobExplorerFactoryBean;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.support.JobRepositoryFactoryBean;
import org.springframework.batch.support.DatabaseType;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;

import javax.sql.DataSource;

/**
 * 自定义springbatch配置
 * 1.修改了事务的隔离级别
 * 2.重载dataSource, 后续可支持分库分表
 * @author tigger
 * 2023/10/18 15:43
 **/
public class CustomBatchConfigurer extends DefaultBatchConfigurer {
    private DataSource dataSource;
    private final BatchProperties properties;
    private final TransactionManagerCustomizers transactionManagerCustomizers;


    public CustomBatchConfigurer(DataSource dataSource, BatchProperties properties, TransactionManagerCustomizers transactionManagerCustomizers) {
        super(dataSource);
        this.dataSource = dataSource;
        this.properties = properties;
        this.transactionManagerCustomizers = transactionManagerCustomizers;
    }


    @Override
    protected JobRepository createJobRepository() throws Exception {


        JobRepositoryFactoryBean factory = new JobRepositoryFactoryBean();
        factory.setDatabaseType(DatabaseType.MYSQL.name());
        factory.setDataSource(this.dataSource);
        factory.setTransactionManager(getTransactionManager());
        factory.setTablePrefix(this.properties.getJdbc().getTablePrefix());
        // 默认是序列化串行的隔离级别, 太缜密
        factory.setIsolationLevelForCreate("ISOLATION_REPEATABLE_READ");
        factory.afterPropertiesSet();
        return factory.getObject();
    }

    @Override
    protected JobExplorer createJobExplorer() throws Exception {
        JobExplorerFactoryBean jobExplorerFactoryBean = new JobExplorerFactoryBean();
        jobExplorerFactoryBean.setDataSource(dataSource);
        jobExplorerFactoryBean.afterPropertiesSet();
        jobExplorerFactoryBean.setTablePrefix(this.properties.getJdbc().getTablePrefix());
        return jobExplorerFactoryBean.getObject();
    }
}
