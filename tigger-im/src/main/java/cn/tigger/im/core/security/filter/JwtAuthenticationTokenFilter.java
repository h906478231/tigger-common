package cn.tigger.im.core.security.filter;

import cn.tigger.im.core.config.global.ImConfigManager;
import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.domain.model.LoginUser;
import lombok.AllArgsConstructor;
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
    private final ImConfigManager imConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String[] anonUris = imConfig.getLogin().getAnonUris();
        for (String uri : anonUris) {
            if (PatternMatchUtils.simpleMatch(uri, request.getRequestURI())) {
                chain.doFilter(request, response);
                return;
            }
        }
//        LoginUser loginUser = UserUtil.getLoginUser();
//        if (null != loginUser) {
//            UserUtil.reFreshLoginUser(loginUser);
//        }
        chain.doFilter(request, response);
    }
}
