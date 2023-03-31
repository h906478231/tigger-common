package cn.tigger.activemq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author tigger
 * 2022/10/27 16:44
 **/
@Slf4j
//@SpringBootApplication
public class ActivemqApplicaiton {
    public static void main(String[] args) {
        SpringApplication.run(ActivemqApplicaiton.class, args);
        log.info("启动成功!!!");
    }
}
