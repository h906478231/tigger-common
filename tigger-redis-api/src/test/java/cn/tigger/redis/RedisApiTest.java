package cn.tigger.redis;

import cn.tigger.redis.api.RedisApi;
import cn.tigger.redis.domain.OutUser;
import cn.tigger.redis.domain.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.Set;

/**
 * redis api test
 *
 * @author tigger
 * 2022/8/30 20:27
 **/
@Slf4j
@SpringBootTest(classes = RedisApplication.class)
public class RedisApiTest {

    @Autowired
    private RedisApi redisApi;

    @Test
    public void setObj() {
        OutUser outUser = new OutUser(1, "outName", new Date());
        UserInfo.InnerUser innerUser = new UserInfo.InnerUser(2, "innerName");
        UserInfo userInfo = new UserInfo();
        userInfo.setAge(3);
        userInfo.setName("userInfo");
        userInfo.setInnerUser(innerUser);
        userInfo.setOutUser(outUser);
        redisApi.setObj("innerUser", innerUser);
        redisApi.setObj("outUser", outUser);
        redisApi.setObj("userInfo", userInfo);
    }

    @Test
    public void getObj() {
        UserInfo.InnerUser innerUser = redisApi.getObj("innerUser", UserInfo.InnerUser.class);
        log.info("innerUser : {}", innerUser.toString());

        OutUser outUser = redisApi.getObj("outUser", OutUser.class);
        log.info("outUser: {}", outUser.toString());

        UserInfo userInfo = redisApi.getObj("userInfo", UserInfo.class);
        log.info("userInfo: {}", userInfo.toString());
    }


    @Test
    public void scan() {
        Set<String> scan = redisApi.scan("unReadMessage:*");
        scan.forEach(it -> {
            log.info("scan : {}", it);
        });
    }

}
