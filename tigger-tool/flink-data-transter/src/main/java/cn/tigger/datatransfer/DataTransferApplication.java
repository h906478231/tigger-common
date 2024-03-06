package cn.tigger.datatransfer;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 *
 * @author tigger
 * 2023/11/29 11:46
 **/
@EnableAspectJAutoProxy(exposeProxy = true)
@Slf4j
@SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool"}, exclude = {DataSourceAutoConfiguration.class, DruidDataSourceAutoConfigure.class})
public class DataTransferApplication {
    public static void main(String[] args) {
        try {
            SpringApplication.run(DataTransferApplication.class, args);
            log.info("DataTransferApplication run success !!!");
        } catch (Exception e) {
            log.error("DataTransferApplication run failure, e: {}", ExceptionUtils.getStackTrace(e));
        }
    }


}