package cn.tigger.boot.core.sharding_jdbc;

import org.apache.shardingsphere.api.sharding.complex.ComplexKeysShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.complex.ComplexKeysShardingValue;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author tigger
 * 2023/3/21 9:28
 **/
@Component
public class NetworkCustIdShardingAlgorithm implements ComplexKeysShardingAlgorithm<Integer> {
    private static final String ORDER_CREATE_RECORD_TABLE_NAME = "customer";



    private String getShardingTargetTableName(Integer networkId, Integer custId) {
        return ORDER_CREATE_RECORD_TABLE_NAME
                .concat("_")
                .concat(String.valueOf(networkId % 16))
                .concat("_")
                .concat(String.valueOf(custId % 16));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, ComplexKeysShardingValue<Integer> shardingValue) {
        List<String> targetList = new ArrayList<>();
        Map<String, Collection<Integer>> columnNameAndShardingValuesMap = shardingValue.getColumnNameAndShardingValuesMap();
        Integer networkId = ((List<Integer>) columnNameAndShardingValuesMap.get("network_id")).get(0);
        Integer custId = ((List<Integer>) columnNameAndShardingValuesMap.get("cust_id")).get(0);
        String targetTableName = getShardingTargetTableName(networkId,custId);
        Optional<String> first = availableTargetNames.stream().filter(it -> it.equals(targetTableName)).findFirst();
        first.ifPresent(targetList::add);

        return targetList;
    }
}
