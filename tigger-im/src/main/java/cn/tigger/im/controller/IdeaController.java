package cn.tigger.im.controller;


import cn.tigger.im.core.utils.UserUtil;
import cn.tigger.im.domain.idea.IdeaQueryDTO;
import cn.tigger.im.entity.Idea;
import cn.tigger.im.service.IdeaService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.api.ApiController;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 好友(Idea)表控制层
 *
 * @author tigger
 * @since 2023-07-21 10:04:44
 */
@RestController
@RequestMapping("/idea")
public class IdeaController extends ApiController {
    /**
     * 服务对象
     */
    @Resource
    private IdeaService ideaService;

    /**
     * 条件查询所有数据
     */
    @GetMapping
    public R<List<Idea>> listIdeas(@Validated IdeaQueryDTO queryDTO) {
        Idea idea = Idea.builder().userId(UserUtil.getId()).categoryId(queryDTO.getCategoryId()).build();
        return success(this.ideaService.listIdeas(idea));
    }

    /**
     * 新增数据
     *
     * @param idea 实体对象
     * @return 新增结果
     */
    @PostMapping
    public R saveIdea(@RequestBody Idea idea) {
        idea.setUserId(UserUtil.getId());
        return success(this.ideaService.save(idea));
    }

    /**
     * 修改数据
     *
     * @param idea 实体对象
     * @return 修改结果
     */
    @PutMapping
    public R updateIdea(@RequestBody Idea idea) {
        return success(this.ideaService.updateById(idea));
    }

    /**
     * 删除数据
     *
     * @param id
     * @return
     */
    @DeleteMapping
    public R deleteIdea(@RequestParam("id") Long id) {
        return success(this.ideaService.removeByIds(Collections.singletonList(id)));
    }

}

