package cn.tigger.im.service;

import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.model.MessageModel;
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


    List<MessageVO> messageList(GetMessageDTO getMessageDTO);

    /**
     * 发送消息
     *
     * @param sendMessageDTO 发送消息DTO
     */
    void sendMessage(SendMessageDTO sendMessageDTO);

    void readMessage(List<String> idList, String contactId);

}

