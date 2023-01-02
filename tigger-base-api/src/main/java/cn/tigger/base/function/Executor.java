package cn.tigger.base.function;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 函数执行器
 *
 * @author hu
 * 2022/11/13 17:29
 **/
public class Executor {
    private final static Integer DEFAULT_SIZE = 100;

    public static class Sql<T> {


        /**
         * 批量in查询
         */
        public void select(List<T> lists, Consumer<List<T>> c) {
            if (lists == null || lists.size() == 0) {
                return;
            }
            int beginIndex = 0;
            int endIndex = DEFAULT_SIZE;
            List<T> doList;
            do {
                doList = lists.subList(beginIndex, endIndex);
                beginIndex += DEFAULT_SIZE;
                endIndex += DEFAULT_SIZE;
                c.accept(doList);
            } while (doList.size() > 0);

        }


        // 批量插入集合

    }

}
