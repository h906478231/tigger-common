package cn.tigger.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.Idea;

import java.util.List;

/**
 * 好友(Idea)表服务接口
 *
 * @author tigger
 * @since 2023-07-21 10:04:45
 */
public interface IdeaService extends IService<Idea> {

    List<Idea> listIdeas(Idea idea);
}

