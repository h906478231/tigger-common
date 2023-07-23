package cn.tigger.im.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 好友(Idea)表实体类
 *
 * @author tigger
 * @since 2023-07-21 10:04:44
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_idea")
public class Idea {
    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 账号id
     */
    private Long userId;

    /**
     * 分组id
     */
    private Long categoryId;
    /**
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     * 备注
     */
    private String remark;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */

    private Date updateTime;


}

