package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.SessionDao;
import cn.tigger.im.entity.Session;
import cn.tigger.im.service.ImSessionService;
import org.springframework.stereotype.Service;

/**
 * (ImSession)表服务实现类
 *
 * @author tigger
 * @since 2023-06-08 16:09:39
 */
@Service("imSessionService")
public class ImSessionServiceImpl extends ServiceImpl<SessionDao, Session> implements ImSessionService {

}

