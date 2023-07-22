package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.IdeaCategoryDao;
import cn.tigger.im.entity.IdeaCategory;
import cn.tigger.im.service.IdeaCategoryService;
import org.springframework.stereotype.Service;

/**
 * 好友(IdeaCategory)表服务实现类
 *
 * @author tigger
 * @since 2023-07-23 01:20:14
 */
@Service("ideaCategoryService")
public class IdeaCategoryServiceImpl extends ServiceImpl<IdeaCategoryDao, IdeaCategory> implements IdeaCategoryService {

}

