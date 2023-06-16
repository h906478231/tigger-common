package cn.tigger.im.controller;


import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.SendMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.model.MessageModel;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 单聊记录(Message)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:57
 */
@AllArgsConstructor
@RestController
@RequestMapping("/message")
public class MessageController extends ApiController {

    private final MessageService messageService;


    @GetMapping("/recentMsgList")
    public R<List<ContactSessionMessageVO>> recentMsgList() {
        return success(messageService.recentMsgList());
    }


    @GetMapping
    public R<List<MessageVO>> getMessage(GetMessageDTO getMessageDTO) {
        return success(messageService.messageList(getMessageDTO));
    }

    @PostMapping
    public R<String> sendMessage(@Validated @RequestBody SendMessageDTO sendMessageDTO) {
        messageService.sendMessage(sendMessageDTO);
        return success("ok");
    }
}

