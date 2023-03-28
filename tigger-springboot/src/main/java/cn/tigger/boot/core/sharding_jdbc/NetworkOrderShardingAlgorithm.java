package cn.tigger.boot.core.sharding_jdbc;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.shardingsphere.api.sharding.complex.ComplexKeysShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.complex.ComplexKeysShardingValue;

import java.util.*;

/**
 * 注意: 不能随便改动类的位置
 * 根据网点id 和 工单id 进行分片的表分片策略 类
 *
 * @author tigger
 * 2023/3/21 9:28
 **/
@Slf4j
public class NetworkOrderShardingAlgorithm implements ComplexKeysShardingAlgorithm<String> {

    /**
     * 分片的逻辑表名
     */
    private static final String ORDER_CREATE_RECORD_TABLE_NAME = "order_create_record";
    /**
     * 分片字段
     */
    public static final String[] SHARDING_COLUMN_NAMES = new String[]{"network_id", "order_id"};
    /**
     * 分片取模值
     */
    public static final int SHARDING_NUM = 16;
    /**
     * 分隔符
     */
    private static final String SPLIT_STR = "_";

    /**
     * 根据字段值获取分片的表名
     *
     * @param networkId 网点id
     * @param orderId   工单id
     * @return 逻辑表名
     */
    private String getShardingTargetTableName(Long networkId, Long orderId) {

        return ORDER_CREATE_RECORD_TABLE_NAME
                .concat(SPLIT_STR)
                .concat(String.valueOf(networkId % SHARDING_NUM))
                .concat(SPLIT_STR)
                .concat(String.valueOf(orderId % SHARDING_NUM));
    }

    @Override
    public Collection<String> doSharding(Collection<String> availableTargetNames, ComplexKeysShardingValue<String> shardingValue) {

        List<String> targetTableList = new ArrayList<>();
        Map<String, Collection<String>> columnNameAndShardingValuesMap = shardingValue.getColumnNameAndShardingValuesMap();

        // 获取网点列表
        int networkIdColumnIndex = 0;
        int orderIdColumnIndex = 1;
        List<String> networkIdList = (List<String>) columnNameAndShardingValuesMap.get(SHARDING_COLUMN_NAMES[networkIdColumnIndex]);
        List<String> orderIdList = (List<String>) columnNameAndShardingValuesMap.get(SHARDING_COLUMN_NAMES[orderIdColumnIndex]);
        // 只允许一个网点的查询
        if (CollectionUtils.isEmpty(networkIdList) && CollectionUtils.isEmpty(orderIdList)) {
            log.warn("[分表策略] 分表参数异常");
            return targetTableList;
        }

        for (String networkId : networkIdList) {
            // 获取工单id参数列表,允许工单id的批量查询
            for (String orderId : orderIdList) {
                String targetTableName = getShardingTargetTableName(Long.valueOf(networkId), Long.valueOf(orderId));
                Optional<String> orderIdOp = availableTargetNames.stream().filter(it -> it.equals(targetTableName)).findFirst();
                orderIdOp.ifPresent(targetTableList::add);
            }
        }

        return targetTableList;
    }

}
