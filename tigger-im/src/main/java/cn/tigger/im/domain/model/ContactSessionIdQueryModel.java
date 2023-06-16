package cn.tigger.im.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 联系人sessionId查询Model
 *
 * @author hu
 * 2023/6/12 22:46
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactSessionIdQueryModel {
    private Long userId;
    private Long contactId;
    private Integer sessionType;

    public ContactSessionIdQueryModel(Long userId, Long contactId) {
        this.userId = userId;
        this.contactId = contactId;
    }
}
