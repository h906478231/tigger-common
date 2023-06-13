package cn.tigger.im.domain.friend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 请求加好友DTO
 *
 * @author tigger
 * 2023/6/13 20:53
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReqeustAddFriendDTO {


    /**
     * 联系人id
     */
    private String contactId;
    /**
     * 备注
     */
    private String verifiy;


}
