package cn.tigger.base.test;

import net.bytebuddy.matcher.ElementMatchers;
import org.junit.Test;

/**
 * bytebuddy 测试
 *
 * @author tigger
 * 2022/11/30 9:05
 **/
public class BytebuddyTest {


    @Test
    public void testMatchers(){
        System.out.println("ElementMatchers.anyOf(1).matches(0) = " + ElementMatchers.anyOf(1).matches(1));
    }



}
