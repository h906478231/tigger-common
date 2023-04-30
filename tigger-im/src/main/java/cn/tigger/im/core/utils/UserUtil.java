package cn.tigger.im.core.utils;

import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.im.core.config.global.ImConfigManager;
import cn.tigger.im.domain.LoginUser;
import cn.tigger.redis.api.RedisApi;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户util
 *
 * @author tigger
 * 2023/4/30 16:07
 **/
@Slf4j
public class UserUtil {

    public static LoginUser getLoginUser() {
        ImConfigManager imConfig = SpringUtil.getBean("imConfigManager", ImConfigManager.class);
        String authorization = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");
        String tokenUuid = "";
        if (StringUtils.isNotBlank(authorization)) {
            Claims data = Jwts.parser()
                    .setSigningKey(imConfig.getLogin().getJwtSecret())
                    .parseClaimsJws(authorization)
                    .getBody();
            tokenUuid = data.get("login_user_key", String.class);
        }

        String userRedisKey = "loginTokenKey:" + tokenUuid;
        return SpringUtil.getBean("redisApi", RedisApi.class).getObj(userRedisKey, LoginUser.class);
    }

    public static void reFreshLoginUser(LoginUser loginUser) {
        long now = System.currentTimeMillis();
        Long expireTime = loginUser.getExpireTime();

        if (expireTime > now && expireTime - now >= 60 * 10 * 1000L) {
            ImConfigManager imConfig = SpringUtil.getBean("imConfigManager", ImConfigManager.class);
            String authorization = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");
            authorization = authorization == null ? "" : authorization;
            Claims data = Jwts.parser()
                    .setSigningKey(imConfig.getLogin().getJwtSecret())
                    .parseClaimsJws(authorization)
                    .getBody();
            String tokenUuid = data.get("login_user_key", String.class);
            String userRedisKey = "loginTokenKey:" + tokenUuid;
            loginUser.setExpireTime(now + imConfig.getLogin().getExpireTime());
            SpringUtil.getBean("redisApi", RedisApi.class).setObj(userRedisKey, loginUser);
            log.debug("reFreshLoginUser  userId: {}", loginUser.getId());
        }

    }


}
