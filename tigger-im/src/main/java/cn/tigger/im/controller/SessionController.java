package cn.tigger.im.controller;


import cn.tigger.im.domain.session.CreateSessionDTO;
import cn.tigger.im.domain.session.UpdateRemarkDTO;
import cn.tigger.im.domain.session.UpdateSessionStatusDTO;
import cn.tigger.im.domain.session.UpdateUnReadDTO;
import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.service.SessionService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话(SESSION)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:46
 */
@AllArgsConstructor
@RestController
@RequestMapping("/session")
public class SessionController extends ApiController {
    private final SessionService sessionService;

    @GetMapping("/sessionList")
    public R<List<ContactSessionMessageVO>> sessionList() {
        return success(sessionService.recentMsgList());
    }

    @PostMapping("/create")
    public R<ContactSessionMessageVO> createSession(@Validated @RequestBody CreateSessionDTO createSessionDTO) {
        return success(sessionService.createSession(createSessionDTO.getSessionId()));
    }

    @PutMapping("/changeSessionStatus")
    public R<String> changeSessionStatus(@Validated @RequestBody UpdateSessionStatusDTO updateDTO) {
        sessionService.updateSessionStatus(updateDTO);
        return success("ok");
    }

    @PutMapping("/changeRemark")
    public R<String> changeRemark(@Validated @RequestBody UpdateRemarkDTO updateDTO) {
        sessionService.changeRemark(updateDTO);
        return success("ok");
    }
    @PutMapping("/clearUnRead")
    public R<String> clearUnRead(@Validated @RequestBody UpdateUnReadDTO updateDTO) {
        sessionService.clearUnRead(updateDTO);
        return success("ok");
    }


}

