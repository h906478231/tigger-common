package cn.tigger.elasticsearch.domin.test;

import cn.tigger.elasticsearch.common.IndexEntity;
import lombok.Data;

/**
 * @author tigger
 * 2022/8/30 13:38
 **/
@Data
public class UserDTO implements IndexEntity {
    private Long networkId;
    private Long id;
    private Integer age;

    @Override
    public String obtainId() {
        return String.valueOf(this.networkId).concat("_").concat(String.valueOf(this.id));
    }

    @Override
    public String obtainIndex() {
        return "elastic4j";
    }
}
