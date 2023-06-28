package cn.tigger.im.controller;


import cn.tigger.im.domain.friend.AddFriendReqVO;
import cn.tigger.im.domain.friend.AgreeAddFriendDTO;
import cn.tigger.im.domain.friend.ReqeustAddFriendDTO;
import cn.tigger.im.domain.friend.SearchDTO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.SearchFriendVO;
import cn.tigger.im.service.UserService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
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

    @GetMapping("/search")
    public R<SearchFriendVO> search(@Valid SearchDTO searchDTO) {
        return success(this.userService.search(searchDTO));
    }

    @PostMapping("/requestAddFriend")
    public R<String> requestAddFriend(@Validated @RequestBody ReqeustAddFriendDTO reqeustAddFriendDTO) {
        this.userService.requestAddFriend(reqeustAddFriendDTO);
        return success("ok");
    }

    @GetMapping("/getAddFriendReq")
    public R<List<AddFriendReqVO>> getAddFriendReq() {
        return success(this.userService.getAddFriendReq());
    }


    @PostMapping("/agree")
    public R<String> agreeAddFriend(@Validated @RequestBody AgreeAddFriendDTO agreeAddFriendDTO) {
        this.userService.agreeAddFriend(agreeAddFriendDTO);
        return success("ok");
    }
    @PostMapping("/refuse")
    public R<String> refuseAddFriend(@Validated @RequestBody AgreeAddFriendDTO agreeAddFriendDTO) {
        this.userService.refuseAddFriend(agreeAddFriendDTO);
        return success("ok");
    }

    @DeleteMapping("/delete")
    public R<String> deleteFriend(@Valid @RequestParam(name = "contactId") String contactId) {
        this.userService.deleteFriend(contactId);
        return success("ok");
    }

}

