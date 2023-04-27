package cn.tigger.im.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.tigger.im.entity.GroupMessage;
import cn.tigger.im.service.GroupMessageService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;

/**
 * 群聊记录(GroupMessage)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:54
 */
@RestController
@RequestMapping("groupMessage")
public class GroupMessageController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private GroupMessageService groupMessageService;

    /**
     * 分页查询所有数据
     *
     * @param page         分页对象
     * @param groupMessage 查询实体
     * @return 所有数据
     */
    @GetMapping
    public R selectAll(Page<GroupMessage> page, GroupMessage groupMessage) {
        return success(this.groupMessageService.page(page, new QueryWrapper<>(groupMessage)));
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.groupMessageService.getById(id));
    }

    /**
     * 新增数据
     *
     * @param groupMessage 实体对象
     * @return 新增结果
     */
    @PostMapping
    public R insert(@RequestBody GroupMessage groupMessage) {
        return success(this.groupMessageService.save(groupMessage));
    }

    /**
     * 修改数据
     *
     * @param groupMessage 实体对象
     * @return 修改结果
     */
    @PutMapping
    public R update(@RequestBody GroupMessage groupMessage) {
        return success(this.groupMessageService.updateById(groupMessage));
    }

    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public R delete(@RequestParam("idList") List<Long> idList) {
        return success(this.groupMessageService.removeByIds(idList));
    }
}

