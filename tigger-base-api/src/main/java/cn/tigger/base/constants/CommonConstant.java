package cn.tigger.base.constants;

import io.vavr.Tuple;
import io.vavr.Tuple2;

import java.util.ArrayList;
import java.util.List;

/**
 * @author tigger
 * 2022/8/30 16:22
 **/
public class CommonConstant {


    public static final Integer EMPTY_SIZE = 0;

    public static final Integer DEFAULT_PAGE_NUM = 1;
    public static final Integer DEFAULT_PAGE_SIZE = 10;


    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("test1");

        Tuple2<String, List<String>> tuple2 = Tuple.of("1", list);
        String s = tuple2._1();
        List<String> strings = tuple2._2();


        System.out.println("strings = " + strings);
        System.out.println("strings = " + strings);


    }
}
