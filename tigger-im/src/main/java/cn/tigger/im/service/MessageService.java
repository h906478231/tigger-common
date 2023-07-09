package cn.tigger.im.service;

import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.ScrollMessageVO;
import cn.tigger.im.entity.Message;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 单聊记录(Message)表服务接口
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
public interface MessageService extends IService<Message> {


    /**
     * 消息列表
     *
     * @param getMessageDTO 查询消息DTO
     * @return
     */
    ScrollMessageVO messageList(GetMessageDTO getMessageDTO);

    /**
     * 发送消息
     *
     * @param sendMessageDTO 发送消息DTO
     */
    void sendMessage(SendMessageDTO sendMessageDTO);

    void readMessage(List<String> idList, String contactId);

}

