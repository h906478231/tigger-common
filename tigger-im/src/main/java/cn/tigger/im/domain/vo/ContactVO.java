package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.ContactModel;
import cn.tigger.im.domain.model.SessionModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 会话列表联系人VO
 *
 * @author tigger
 * 2023/6/8 15:31
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactVO extends SessionModel {

    /**
     * 添加时间
     */
    private Date addTime;

    private boolean contactFalg = true;

}
