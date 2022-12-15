package cn.tigger.base.test;

import cn.tigger.base.test.domain.UserEntity;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * @author tigger
 * 2022/11/23 16:40
 **/

public class CollTest {


    public static void main(String[] args) {

        Stream<int[]> pythagoreanTriples =
                IntStream.rangeClosed(1, 100).boxed()
                        .flatMap(a ->
                                IntStream.rangeClosed(a, 100)
                                        .filter(b -> Math.sqrt(a * a + b * b) % 1 == 0)
                                        .mapToObj(b -> new int[]{a, b, (int) Math.sqrt(a * a + b * b)}));

        Stream<Stream<int[]>> streamStream =
                IntStream.rangeClosed(1, 100).boxed()
                        .map(a ->
                                IntStream.rangeClosed(a, 100)
                                        .filter(b -> Math.sqrt(a * a + b * b) % 1 == 0)
                                        .mapToObj(b -> new int[]{a, b, (int) Math.sqrt(a * a + b * b)}));

        Stream<IntStream> intStreamStream = IntStream.rangeClosed(1, 100).boxed()
                .map(a ->
                        IntStream.rangeClosed(a, 100));


        MutableList<Integer> list = Lists.mutable.of(1, 2, 3);
        Double collect = list.stream().collect(Collectors.averagingInt(it -> {
            if (it == 2) {
                return it + 1;
            }
            return it;
        }));

        MutableList<UserEntity> list2 = Lists.mutable.of(new UserEntity(1, "111"), new UserEntity(2, "2"), new UserEntity(1, "11"));
        Map<Integer, String> map = list2.stream().collect(
                Collectors.toMap(UserEntity::getId, UserEntity::getName,
                        (o, n) -> {
                            System.out.println("o = " + o);
                            System.out.println("n = " + n);

                            return n;
                        }));
        System.out.println("map = " + map);

//        String reduce = list.stream().reduce("", String::concat);
        System.out.println("reduce = " + collect);


    }

    static TrainJourney link(TrainJourney a, TrainJourney b) {
        if (a == null) return b;
        TrainJourney t = a;
        while (t.onward != null) {
            t = t.onward;
        }
        t.onward = b;
        return a;
    }


    class TrainJourney {
        public int price;
        public TrainJourney onward;

        public TrainJourney(int p, TrainJourney t) {
            price = p;
            onward = t;
        }
    }


    public TrainJourney append(TrainJourney a, TrainJourney b) {
        return null;

    }


}
