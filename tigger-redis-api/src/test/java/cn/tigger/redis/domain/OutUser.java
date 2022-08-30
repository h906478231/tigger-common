package cn.tigger.redis.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author tigger
 * 2022/8/30 20:31
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OutUser {

    private Integer outAge;

    @JsonIgnore
    private String outName;

    @JsonFormat(pattern = "yyyy-MM-dd",timezone = "GMT+8")
    private Date birthday;
}
