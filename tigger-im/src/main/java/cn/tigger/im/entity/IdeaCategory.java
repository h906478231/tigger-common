package cn.tigger.im.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 好友(IdeaCategory)表实体类
 *
 * @author tigger
 * @since 2023-07-23 01:20:13
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_idea_category")
public class IdeaCategory {
    //主键id
    @TableId(type = IdType.AUTO)
    private Long id;
    //账号id
    private Long userId;
    //分类名称
    private String name;
    //分类排序
    private Integer sort;
    //创建时间
    private Date createTime;
    //更新时间
    private Date updateTime;

}

