package cn.tigger.boot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author hu
 * 2023/2/22 22:22
 **/
@EnableAspectJAutoProxy(exposeProxy = true)
@Slf4j
@SpringBootApplication(scanBasePackages = {"cn.tigger","cn.hutool"})
public class BootApplication {
    public static void main(String[] args) {
        try {
            SpringApplication.run(BootApplication.class, args);
            log.info("BootApplication run success !!!");
        } catch (Exception e) {
            log.error("BootApplication run failure, e: {}", e.getMessage());
        }
    }
}
