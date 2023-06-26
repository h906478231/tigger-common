package cn.tigger.im.core.ws.event.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 抽象的socket数据data
 *
 * @author tigger
 * 2023/6/16 13:48
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractSocketEventData {

    private Integer code = 0;

    private String errorMsg = "";

}
