package cn.tigger.boot.core.spel.annotion;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 方法跟对象
 *
 * @author tigger
 * 2023/4/13 9:02
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MethodRootObject {

    private Object[] args;

    private Object target;

}
