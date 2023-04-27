package cn.tigger.im.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.tigger.im.entity.GroupMemberRef;
import cn.tigger.im.service.GroupMemberRefService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;

/**
 * 聊天群成员(GroupMemberRef)表控制层
 *
 * @author tigger
 * @since 2023-04-27 14:47:50
 */
@RestController
@RequestMapping("groupMemberRef")
public class GroupMemberRefController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private GroupMemberRefService groupMemberRefService;

    /**
     * 分页查询所有数据
     *
     * @param page           分页对象
     * @param groupMemberRef 查询实体
     * @return 所有数据
     */
    @GetMapping
    public R selectAll(Page<GroupMemberRef> page, GroupMemberRef groupMemberRef) {
        return success(this.groupMemberRefService.page(page, new QueryWrapper<>(groupMemberRef)));
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.groupMemberRefService.getById(id));
    }

    /**
     * 新增数据
     *
     * @param groupMemberRef 实体对象
     * @return 新增结果
     */
    @PostMapping
    public R insert(@RequestBody GroupMemberRef groupMemberRef) {
        return success(this.groupMemberRefService.save(groupMemberRef));
    }

    /**
     * 修改数据
     *
     * @param groupMemberRef 实体对象
     * @return 修改结果
     */
    @PutMapping
    public R update(@RequestBody GroupMemberRef groupMemberRef) {
        return success(this.groupMemberRefService.updateById(groupMemberRef));
    }

    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public R delete(@RequestParam("idList") List<Long> idList) {
        return success(this.groupMemberRefService.removeByIds(idList));
    }
}

