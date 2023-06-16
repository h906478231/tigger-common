package cn.tigger.im;

import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure;
import com.corundumstudio.socketio.SocketIOServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Im启动类
 *
 * @author tigger
 * 2023/4/27 14:05
 **/
@EnableAspectJAutoProxy(exposeProxy = true)
@Slf4j
@SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool","com.corundumstudio.socketio"})
@MapperScan(basePackages = {"cn.tigger.im.dao"})
public class ImApplication {
    public static void main(String[] args) {
        try {
            ConfigurableApplicationContext context = SpringApplication.run(ImApplication.class, args);
            log.info("ImApplication run success !!!");
        } catch (Exception e) {
            log.error("ImApplication run failure, e: {}", ExceptionUtils.getStackTrace(e));
        }
    }
}
