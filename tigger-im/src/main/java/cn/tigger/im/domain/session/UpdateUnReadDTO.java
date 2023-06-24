package cn.tigger.im.domain.session;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新未读DTO
 *
 * @author tigger
 * 2023/6/24 18:00
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUnReadDTO {

    /**
     * 会话id
     */
    private String sessionId;
}
