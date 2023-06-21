package cn.tigger.im.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 聊天群(Announcement)表实体类
 *
 * @author tigger
 * @since 2023-06-21 16:31:50
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("im_announcement")
public class Announcement extends Model<Announcement> {
    /**
     * id
     */
    private Long id;
    /**
     * 公告内容json
     */
    private String content;
    /**
     * 所属群聊id
     */
    private Long roomId;
    /**
     * 是否置顶
     */
    private Boolean topFlag;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 最终修改时间
     */
    private Date updateTime;
    /**
     * 创建人
     */
    private Long createBy;
    /**
     * 最终修改人
     */
    private Long updateBy;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}

