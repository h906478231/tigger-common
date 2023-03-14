package cn.tigger.boot;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author hu
 * 2023/2/22 22:22
 **/
@EnableAspectJAutoProxy(exposeProxy = true)
@Slf4j
// 去除DruidDataSourceAutoConfigure,引入了sharding,druid和sharding都会引入数据源,导致mybatisPlus的自动配置失效(只允许有一个数据源存在)
@SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool"},exclude = DruidDataSourceAutoConfigure.class)
@MapperScan(basePackages = {"cn.tigger.boot.dao"})
public class BootApplication {
    public static void main(String[] args) {
        try {
            SpringApplication.run(BootApplication.class, args);
            log.info("BootApplication run success !!!");
        } catch (Exception e) {
            log.error("BootApplication run failure, e: {}", ExceptionUtils.getStackTrace(e));
        }
    }
}
