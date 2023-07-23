package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.ContactModel;
import cn.tigger.im.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 搜索好友VO
 *
 * @author tigger
 * 2023/6/13 13:07
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchFriendVO extends ContactModel {

    /**
     * // TODO: 2023/6/13
     * 是否已经是好友
     */
    private boolean friendFlag;


    public SearchFriendVO(User user) {
        super.contactId = user.getId().toString();
        super.contactName = user.getUsername();
        super.avatar = user.getAvatar();
    }
}
