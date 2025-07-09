package cn.tigger.batchjob.core.datagen.biz.lock.domain.lastsession;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 最近联系人会话
 *
 * @author tigger
 * 2025/6/15 21:27
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LastContact {
    String uin;
    String userName;
    String contactUserName;
    Date lastTime;

    public String getContactKey() {
        return "_lastContact:" + this.uin;
    }

    public String getRoomKey() {
        return "_lastChatRoomContact:" + this.uin;
    }

    public String getValue() {
        // 例: 1052180674|wxid_isbo7527xoc522|wxid_tbhrvpq82wih12
        return this.uin  + "|" + this.contactUserName + "|" + this.userName;
    }
}
