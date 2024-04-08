package cn.tigger.batchjob;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 *
 * @author tigger
 * 2023/11/29 11:46
 **/
@EnableBatchProcessing
@EnableAspectJAutoProxy(exposeProxy = true)
@Slf4j
// 去除DruidDataSourceAutoConfigure,引入了sharding,druid和sharding都会引入数据源,导致mybatisPlus的自动配置失效(只允许有一个数据源存在)
@SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool","org.apache.shardingsphere.elasticjob"}, exclude = DruidDataSourceAutoConfigure.class)
@MapperScan(basePackages = {"cn.tigger.batchjob"})
public class BatchJobApplication {
    public static void main(String[] args) {

        args = new String[]{"offset(long)=0","limit(long)=10"};
        try {
            SpringApplication.run(BatchJobApplication.class, args);
            log.info("BatchJobApplication run success !!!");
        } catch (Exception e) {
            log.error("BatchJobApplication run failure, e: {}", ExceptionUtils.getStackTrace(e));
        }
    }


}