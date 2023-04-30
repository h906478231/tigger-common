package cn.tigger.im.controller;


import cn.tigger.im.domain.LoginUser;
import cn.tigger.im.domain.UserInfoVO;
import cn.tigger.im.domain.UserLoginDTO;
import cn.tigger.im.entity.User;
import cn.tigger.im.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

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


    @PostMapping("/login")
    public R<LoginUser> login(@RequestBody UserLoginDTO loginDTO) {
        return success(this.userService.login(loginDTO));
    }

    @GetMapping("/getInfo")
    public R<UserInfoVO> getInfo() {

        return success(this.userService.getInfoById());
    }

    @GetMapping("/listFriend")
    public R<LoginUser> listFriend(@RequestBody UserLoginDTO loginDTO) {
        return success(this.userService.
                login(loginDTO));
    }

    @GetMapping("/listGroup")
    public R<LoginUser> listGroup(@RequestBody UserLoginDTO loginDTO) {
        return success(this.userService.
                login(loginDTO));
    }


    /**
     * 分页查询所有数据
     *
     * @param page 分页对象
     * @param user 查询实体
     * @return 所有数据
     */
    @GetMapping
    public R selectAll(Page<User> page, User user) {
        return success(this.userService.page(page, new QueryWrapper<>(user)));
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.userService.getById(id));
    }

    /**
     * 新增数据
     *
     * @param user 实体对象
     * @return 新增结果
     */
    @PostMapping
    public R insert(@RequestBody User user) {
        return success(this.userService.save(user));
    }

    /**
     * 修改数据
     *
     * @param user 实体对象
     * @return 修改结果
     */
    @PutMapping
    public R update(@RequestBody User user) {
        return success(this.userService.updateById(user));
    }

    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public R delete(@RequestParam("idList") List<Long> idList) {
        return success(this.userService.removeByIds(idList));
    }
}

