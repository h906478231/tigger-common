package cn.tigger.im.domain.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 返回的消息VO
 *
 * @author tigger
 * 2023/7/9 22:53
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScrollMessageVO {
    private List<MessageVO> messageList;
    private Integer total;
}
