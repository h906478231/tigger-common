package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.UserRefDao;
import cn.tigger.im.entity.UserRef;
import cn.tigger.im.service.UserRefService;
import org.springframework.stereotype.Service;

/**
 * 好友(UserRef)表服务实现类
 *
 * @author tigger
 * @since 2023-04-27 14:48:03
 */
@Service("userRefService")
public class UserRefServiceImpl extends ServiceImpl<UserRefDao, UserRef> implements UserRefService {

}

