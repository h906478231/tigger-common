package cn.tigger.im.controller;

import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.message.ScrollMessageVO;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author tigger
 * 2023/7/12 0:02
 **/
@AllArgsConstructor
@RestController
@RequestMapping("/resource")
public class ResourceController {

//    @PostMapping("/upload/uploadToCos")
//    public R<ScrollMessageVO> getMessage(GetMessageDTO getMessageDTO) {
//        return success(messageService.messageList(getMessageDTO));
//    }


}
