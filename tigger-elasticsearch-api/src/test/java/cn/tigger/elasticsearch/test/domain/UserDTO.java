package cn.tigger.elasticsearch.test.domain;

import cn.tigger.elasticsearch.common.IndexEntity;
import lombok.Data;

/**
 * @author tigger
 * 2022/8/30 13:38
 **/
@Data
public class UserDTO implements IndexEntity {
    private Integer age;
}
