package cn.tigger.im.controller;


import cn.tigger.im.domain.group.CreateGroupAnnouncementDTO;
import cn.tigger.im.domain.group.GroupInfoVO;
import cn.tigger.im.domain.vo.ContactVO;
import cn.tigger.im.domain.vo.RoomMemberVO;
import cn.tigger.im.service.GroupService;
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
@RequestMapping("group")
public class GroupController extends ApiController {
    private final GroupService groupService;

    @GetMapping("/groupList")
    public R<List<ContactVO>> listGroup() {
        return success(this.groupService.groupList());
    }


    @GetMapping("/groupMemberList/{roomId}")
    public R<List<RoomMemberVO>> listGroupMember(@PathVariable(name = "roomId") String roomId) {
        return success(this.groupService.groupMemberList(roomId));
    }

    @GetMapping("/getGroupInfo/{roomId}")
    public R<GroupInfoVO> groupInfo(@PathVariable(name = "roomId") String roomId) {
        return success(this.groupService.groupInfo(roomId));
    }

    @PostMapping("/createGroupAnnouncement")
    public R<String> createGroupAnnouncement(@RequestBody CreateGroupAnnouncementDTO groupAnnouncementDTO) {
        this.groupService.createGroupAnnouncement(groupAnnouncementDTO);
        return success("ok");
    }
}

