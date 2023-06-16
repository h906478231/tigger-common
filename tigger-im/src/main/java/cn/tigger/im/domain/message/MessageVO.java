package cn.tigger.im.domain.message;

import cn.tigger.im.domain.model.MessageModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 消息列表VO
 *
 * @author tigger
 * 2023/6/16 12:43
 **/

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageVO extends MessageModel {

    /**
     * 是否已读
     */
    private Boolean readFlag;

}
