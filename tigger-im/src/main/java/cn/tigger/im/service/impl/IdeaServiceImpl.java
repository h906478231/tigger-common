package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.IdeaDao;
import cn.tigger.im.entity.Idea;
import cn.tigger.im.service.IdeaService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 好友(Idea)表服务实现类
 *
 * @author tigger
 * @since 2023-07-21 10:04:45
 */
@Service("ideaService")
public class IdeaServiceImpl extends ServiceImpl<IdeaDao, Idea> implements IdeaService {

    @Override
    public List<Idea> listIdeas(Idea idea) {

        return this.baseMapper.selectIdeas(idea);
    }
}

