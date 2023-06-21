package cn.tigger.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.tigger.im.dao.AnnouncementDao;
import cn.tigger.im.entity.Announcement;
import cn.tigger.im.service.AnnouncementService;
import org.springframework.stereotype.Service;

/**
 * 聊天群(Announcement)表服务实现类
 *
 * @author tigger
 * @since 2023-06-21 16:31:51
 */
@Service("announcementService")
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementDao, Announcement> implements AnnouncementService {

}

