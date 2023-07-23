package cn.tigger.im.domain.idea;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 查询DTO
 *
 * @author tigger
 * 2023/7/23 0:53
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdeaQueryDTO {


    @NotNull(message = "分类id不能为空")
    private Long categoryId;
}
