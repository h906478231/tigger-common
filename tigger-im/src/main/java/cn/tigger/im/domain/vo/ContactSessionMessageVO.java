package cn.tigger.im.domain.vo;

import cn.tigger.im.domain.model.SessionModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 会话消息VO
 *
 * @author tigger
 * 2023/6/8 19:40
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContactSessionMessageVO extends SessionModel {

    /**
     * 预览消息
     */
    private String pushContent;

}
