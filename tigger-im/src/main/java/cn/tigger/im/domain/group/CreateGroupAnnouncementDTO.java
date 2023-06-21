package cn.tigger.im.domain.group;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建群公告DTO
 *
 * @author tigger
 * 2023/6/20 9:35
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateGroupAnnouncementDTO {
    /**
     * 所属群id
     */
    private String belongGroupId;
    /**
     * 公告内容
     */
    private String content;
}
