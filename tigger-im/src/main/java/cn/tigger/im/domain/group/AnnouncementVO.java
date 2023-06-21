package cn.tigger.im.domain.group;

import cn.tigger.im.entity.Announcement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 公告VO
 *
 * @author tigger
 * 2023/6/21 16:43
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementVO extends Announcement {

    /**
     * 公告创建人名称
     */
    private String nickName;

    /**
     * 是否置顶
     */
    private Boolean topFlag;
}
