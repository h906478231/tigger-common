package cn.tigger.activemq;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @author tigger
 * 2022/10/27 16:44
 **/
@Slf4j
@SpringBootApplication(exclude = {DruidDataSourceAutoConfigure.class, DataSourceAutoConfiguration.class},
        scanBasePackages = {"cn.tigger", "cn.hutool"}
)
public class ActivemqApplicaiton {
    public static void main(String[] args) {
        SpringApplication.run(ActivemqApplicaiton.class, args);
        log.info("启动成功!!!");
    }
}
