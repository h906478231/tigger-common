package cn.tigger.boot.core.javers;

import cn.tigger.boot.domin.entity.Customer;
import com.alibaba.fastjson.JSON;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.json.JsonAdvancedTypeAdapter;

import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 *
 * @author tigger
 * 2024/2/4 11:15
 **/
public class JaversTest {

    public static void main(String[] args) {
        Customer customer1 = Customer.builder()
                .custId(1)
                .custName("cus1")
                .custState(0)
                .build();
        Customer customer2 = Customer.builder()
                .custId(1)
                .custName("cus2")
                .custState(1)
                .custAddress("address 2")
                .build();

        Javers javers = JaversBuilder.javers()
                .build();
        Diff compare = javers.compare(customer1, customer2);
        List<Change> changes = compare.getChanges(new Predicate<Change>() {
            @Override
            public boolean test(Change change) {
                AtomicBoolean changeFlag = new AtomicBoolean(true);
                change.getAffectedObject().ifPresent(it -> {
                    if (it instanceof Customer) {
                        if (((Customer) it).getCustState().equals(1)) {
                            changeFlag.set(false);
                        }
                    }
                });
                return changeFlag.get();
            }
        });
        System.out.println("changes = " + changes);
        System.out.println("compare.hasChanges() = " + compare.hasChanges());
        System.out.println("compare.changesSummary() = " + compare.changesSummary());
        System.out.println("compare.prettyPrint() = " + compare.prettyPrint());


    }
}
