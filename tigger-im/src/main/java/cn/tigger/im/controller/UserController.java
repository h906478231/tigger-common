package cn.tigger.im.controller;


import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.UserLoginDTO;
import cn.tigger.im.domain.model.LoginUser;
import cn.tigger.im.domain.user.UserRegisterDTO;
import cn.tigger.im.service.UserService;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户信息表(User)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class UserController extends ApiController {

    private final UserService userService;

    @PostMapping("/register")
    public R<String> register(@Validated @RequestBody UserRegisterDTO registerDTO) {
        this.userService.register(registerDTO);
        return success("ok");
    }

    @PostMapping("/login")
    public R<LoginUser> login(@Validated @RequestBody UserLoginDTO loginDTO) {
        return success(this.userService.login(loginDTO));
    }

    @GetMapping("/getUserInfo")
    public R<UserInfoVO> getInfo() {

        return success(this.userService.getInfoById());
    }


}

