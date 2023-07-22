package cn.tigger.im.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.tigger.im.entity.IdeaCategory;
import cn.tigger.im.service.IdeaCategoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;

/**
 * 好友(IdeaCategory)表控制层
 *
 * @author tigger
 * @since 2023-07-23 01:20:12
 */
@RestController
@RequestMapping("ideaCategory")
public class IdeaCategoryController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private IdeaCategoryService ideaCategoryService;

    /**
     * 分页查询所有数据
     *
     * @param page         分页对象
     * @param ideaCategory 查询实体
     * @return 所有数据
     */
    @GetMapping
    public R selectAll(Page<IdeaCategory> page, IdeaCategory ideaCategory) {
        return success(this.ideaCategoryService.page(page, new QueryWrapper<>(ideaCategory)));
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("{id}")
    public R selectOne(@PathVariable Serializable id) {
        return success(this.ideaCategoryService.getById(id));
    }

    /**
     * 新增数据
     *
     * @param ideaCategory 实体对象
     * @return 新增结果
     */
    @PostMapping
    public R insert(@RequestBody IdeaCategory ideaCategory) {
        return success(this.ideaCategoryService.save(ideaCategory));
    }

    /**
     * 修改数据
     *
     * @param ideaCategory 实体对象
     * @return 修改结果
     */
    @PutMapping
    public R update(@RequestBody IdeaCategory ideaCategory) {
        return success(this.ideaCategoryService.updateById(ideaCategory));
    }

    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public R delete(@RequestParam("idList") List<Long> idList) {
        return success(this.ideaCategoryService.removeByIds(idList));
    }
}

