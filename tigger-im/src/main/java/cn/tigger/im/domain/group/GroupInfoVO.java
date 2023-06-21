package cn.tigger.im.domain.group;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 群详情VO
 * 1.群公告等...
 *
 * @author tigger
 * 2023/6/21 16:39
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupInfoVO {
    /**
     * 群id
     */
    private String contactId;
    /**
     * 群名称
     */
    private String contactName;

    /**
     * 群主id
     */
    private String masterId;
    /**
     * 公告列表
     */
    private List<AnnouncementVO> announcements;

}
