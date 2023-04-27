package cn.tigger.im.core.security.filter;

import cn.tigger.im.core.config.global.ImConfigManager;
import cn.tigger.im.domain.LoginSuccessVO;
import cn.tigger.redis.api.RedisApi;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.AllArgsConstructor;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.PatternMatchUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * token过滤器 验证token有效性
 *
 * @author admin
 */
@Component
@AllArgsConstructor
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    private final RedisApi redisApi;
    private final ImConfigManager imConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String[] anonUris = imConfig.getLogin().getAnonUris();
        for (String uri : anonUris) {
            if (PatternMatchUtils.simpleMatch(uri, request.getRequestURI())) {
                chain.doFilter(request, response);
                return;
            }

            String token = request.getHeader("Authorization");
            Claims data = Jwts.parser()
                    .setSigningKey(imConfig.getLogin().getJwtSecret())
                    .parseClaimsJws(token)
                    .getBody();
            String tokenUuid = data.get("login_user_key", String.class);
            String userRedisKey = "loginTokenKey:" + tokenUuid;
            LoginSuccessVO loginUser = redisApi.getObj(userRedisKey, LoginSuccessVO.class);

            if (null == loginUser) {
                response.sendError(HttpStatus.FORBIDDEN.value(),
                        "login expire !!!");
            }
        }
    }
}
