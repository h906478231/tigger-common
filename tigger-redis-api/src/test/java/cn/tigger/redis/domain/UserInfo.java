package cn.tigger.redis.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author tigger
 * 2022/8/30 20:30
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {


    private String name;

    private Integer age;

    private OutUser outUser;

    private InnerUser innerUser;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InnerUser {
        private Integer innerAge;
        private String innerName;
    }

}
