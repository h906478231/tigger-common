package cn.tigger.im.service;

import cn.tigger.im.domain.session.CreateSessionDTO;
import cn.tigger.im.domain.session.UpdateRemarkDTO;
import cn.tigger.im.domain.session.UpdateSessionStatusDTO;
import cn.tigger.im.domain.session.UpdateUnReadDTO;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * (ImSession)表服务接口
 *
 * @author tigger
 * @since 2023-06-08 16:09:39
 */
public interface SessionService extends IService<Session> {

    void deleteSession(Long userId, Long contactId);


    List<ContactSessionMessageVO> recentMsgList();

    ContactSessionMessageVO createSession(CreateSessionDTO createSessionDTO);

    void updateSessionStatus(UpdateSessionStatusDTO updateDTO);

    void changeRemark(UpdateRemarkDTO updateDTO);

    void clearUnRead(UpdateUnReadDTO updateDTO);

    List<Session> listFriendIgnoreDeleteFlag(Long userId, Long contactId);

    void insertOrUpdateBatch(List<Session> updateSessions);
}

