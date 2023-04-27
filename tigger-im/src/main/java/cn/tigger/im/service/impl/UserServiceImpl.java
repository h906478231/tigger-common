package cn.tigger.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.BCUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.MD5;
import cn.tigger.im.core.config.global.ImConfigManager;
import cn.tigger.im.domain.LoginSuccessVO;
import cn.tigger.im.domain.UserLoginDTO;
import cn.tigger.redis.api.RedisApi;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.UserDao;
import cn.tigger.im.entity.User;
import cn.tigger.im.service.UserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户信息表(User)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:48:01
 */
@Slf4j
@Service("userService")
@AllArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    private final RedisApi redisApi;
    private final ImConfigManager imConfig;


    @Override
    public LoginSuccessVO login(UserLoginDTO loginDTO) {
        User user = this.baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUserName, loginDTO.getAccount())
        );
        if (null == user) {
            throw new RuntimeException("用户不存在");
        }
        String md5Pwd = DigestUtil.md5Hex(loginDTO.getPassword());
        String dbMd5Pwd = user.getPassword();
        if (!StringUtils.equals(dbMd5Pwd, md5Pwd)) {
            throw new RuntimeException("密码错误,请重新输入");
        }
        LoginSuccessVO loginSuccessVO = new LoginSuccessVO();
        BeanUtil.copyProperties(user, loginSuccessVO);

        String token = createToken(loginSuccessVO);
        loginSuccessVO.setToken(token);
        log.info("token : {}", token);
        return loginSuccessVO;
    }

    private String createToken(LoginSuccessVO loginUser) {
        String tokenUuid = IdUtil.fastUUID();
        String userRedisKey = "loginTokenKey:" + tokenUuid;
        // 过期时间两分钟
        redisApi.setObj(userRedisKey, loginUser, imConfig.getLogin().getExpireTime(), TimeUnit.MINUTES);


        long nowTime = System.currentTimeMillis();
        long expTime = 360 * 24 * 3600 * 1000L;
        Map<String, Object> claims = new HashMap<>();
        claims.put("login_user_key", tokenUuid);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(nowTime + expTime))
                .signWith(SignatureAlgorithm.HS512, imConfig.getLogin().getJwtSecret()).compact();
    }
}

