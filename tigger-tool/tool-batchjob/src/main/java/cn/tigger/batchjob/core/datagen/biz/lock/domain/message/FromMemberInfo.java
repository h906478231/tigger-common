package cn.tigger.batchjob.core.datagen.biz.lock.domain.message;

import cn.tigger.batchjob.utils.JSONUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 群聊发送者info
 *
 * @author hu
 * 2022/6/6 10:08
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FromMemberInfo {

    private String fromMemberUserNickName;
    private String fromMemberUserRemarkName;

    public FromMemberInfo(JSONObject message) {
        this.fromMemberUserNickName = JSONUtils.getString(message, "fromMemberNickName");
        this.fromMemberUserRemarkName = JSONUtils.getString(message, "fromMemberDisplayName");
    }
}
