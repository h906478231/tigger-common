package cn.tigger.im.controller;


import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.service.UserService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天群(Group)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:46
 */
@AllArgsConstructor
@RestController
@RequestMapping("/friend")
public class FriendController extends ApiController {
    private final UserService userService;

    @GetMapping("/friendList")
    public R<List<ContactVO>> listFriend() {
        return success(this.userService.friendList());
    }
}

