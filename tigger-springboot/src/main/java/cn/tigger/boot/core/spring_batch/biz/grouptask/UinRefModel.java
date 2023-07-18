package cn.tigger.boot.core.spring_batch.biz.grouptask;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author tigger
 * 2023/7/17 14:22
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UinRefModel {

    private Long taskId;
    private String uin;
}
