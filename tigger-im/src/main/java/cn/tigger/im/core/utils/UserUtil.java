package cn.tigger.im.core.utils;

import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.tigger.im.core.config.global.ImConfigManager;
import cn.tigger.im.core.config.global.ImLoginProperties;
import cn.tigger.im.domain.model.LoginUser;
import cn.tigger.redis.api.RedisApi;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户util
 *
 * @author tigger
 * 2023/4/30 16:07
 **/
@Slf4j
public class UserUtil {

    private static final String LOGIN_USER_KEY = "login_user_key";
    private static final String LOGIN_TOKEN_PREFIX_KEY = "loginTokenKey:";

    public static LoginUser getLoginUser() {
        ImConfigManager imConfig = SpringUtil.getBean("imConfigManager", ImConfigManager.class);
        String authorization = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");
        String tokenUuid = "";
        if (StringUtils.isNotBlank(authorization)) {
            Claims data = Jwts.parser()
                    .setSigningKey(imConfig.getLogin().getJwtSecret())
                    .parseClaimsJws(authorization)
                    .getBody();
            tokenUuid = data.get(LOGIN_USER_KEY, String.class);
        }

        String userRedisKey = getUserRedisKey(tokenUuid);
        return SpringUtil.getBean("redisApi", RedisApi.class).getObj(userRedisKey, LoginUser.class);
    }

    public static Long getId() {
        return getLoginUser().getId();
    }

    public static void reFreshLoginUser(LoginUser loginUser) {
        long now = System.currentTimeMillis();
        Long expireTime = loginUser.getExpireTime();
        ImLoginProperties loginConfig = SpringUtil.getBean(ImLoginProperties.class);

        if (expireTime > now && expireTime - now >= 60 * 10 * 1000L) {
            String authorization = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");
            authorization = authorization == null ? "" : authorization;
            Claims data = Jwts.parser()
                    .setSigningKey(loginConfig.getJwtSecret())
                    .parseClaimsJws(authorization)

                    .getBody();
            String tokenUuid = data.get(LOGIN_USER_KEY, String.class);
            String userRedisKey = getUserRedisKey(tokenUuid);
            loginUser.setExpireTime(now + loginConfig.getExpireTime());
            SpringUtil.getBean("redisApi", RedisApi.class).setObj(userRedisKey, loginUser);
            log.debug("reFreshLoginUser  userId: {}", loginUser.getId());
        }

    }

    public static String createToken(LoginUser loginUser) {
        ImLoginProperties loginConfig = SpringUtil.getBean(ImLoginProperties.class);
        RedisApi redisApi = SpringUtil.getBean(RedisApi.class);

        String tokenUuid = IdUtil.fastUUID();
        String userRedisKey = getUserRedisKey(tokenUuid);
        // 过期时间两分钟
        loginUser.setExpireTime(System.currentTimeMillis() + loginConfig.getExpireTime());
//        redisApi.setObj(userRedisKey, loginUser, loginConfig.getExpireTime(), TimeUnit.MINUTES);
        redisApi.setObj(userRedisKey, loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(LOGIN_USER_KEY, tokenUuid);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(loginConfig.getExpireTime()))
                .signWith(SignatureAlgorithm.HS512, loginConfig.getJwtSecret()).compact();
    }

    private static String getUserRedisKey(String tokenUuid) {
        log.debug("tokenUuid: {}", tokenUuid);
        return LOGIN_TOKEN_PREFIX_KEY + tokenUuid;
    }

}
