package cn.tigger.boot.core.spring_batch.job;

import org.springframework.batch.core.configuration.annotation.BatchConfigurer;
import org.springframework.boot.autoconfigure.batch.BasicBatchConfigurer;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizers;

import javax.sql.DataSource;

/**
 *
 * @author tigger
 * 2023/10/18 15:43
 **/
public class MyBatchConfigurer extends BasicBatchConfigurer implements BatchConfigurer {
    /**
     * Create a new {@link BasicBatchConfigurer} instance.
     *
     * @param properties                    the batch properties
     * @param dataSource                    the underlying data source
     * @param transactionManagerCustomizers transaction manager customizers (or
     *                                      {@code null})
     */
    protected MyBatchConfigurer(BatchProperties properties, DataSource dataSource, TransactionManagerCustomizers transactionManagerCustomizers) {
        super(properties, dataSource, transactionManagerCustomizers);
    }
}
