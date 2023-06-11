package cn.tigger.im.service;

import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.tigger.im.entity.Message;

import java.util.List;

/**
 * 单聊记录(Message)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
public interface MessageService extends IService<Message> {

    List<ContactSessionMessageVO> recentMsgList();
}

