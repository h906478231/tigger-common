package cn.tigger.im.controller;


import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.service.ImSessionService;
import cn.tigger.im.service.MessageService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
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
    public R<List<ContactSessionMessageVO>> getMessage() {
        return success(messageService.recentMsgList());
    }

    @PostMapping
    public R<Boolean> sendMessage() {
        return success(messageService.recentMsgList());
    }
}

