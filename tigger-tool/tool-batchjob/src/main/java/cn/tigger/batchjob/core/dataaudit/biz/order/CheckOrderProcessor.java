package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.batchjob.autoconfigure.utils.MatchUtil;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderProcessorModel;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author tigger
 * 2024/3/27 11:12
 **/
@Slf4j
public class CheckOrderProcessor implements ItemProcessor<CheckOrderWrapper, CheckOrderProcessorModel> {

    @Override
    public CheckOrderProcessorModel process(CheckOrderWrapper item) {
        // 这里执行数据对比
        log.debug("process");
        List<MysqlOrder> sources = item.getSources();
        List<EsOrder> targets = item.getTargets();
        List<EsOrder> addList = new ArrayList<>();
        List<EsOrder> updateList = new ArrayList<>();
        List<EsOrder> deleteList = new ArrayList<>();

        // 对比处理数据
        // 如果mysql存在, es不存在, 则说明mysql有数据, es没有数据, 需要新增
        // 如果mysql不存在, es需要删除
        Map<String, EsOrder> esGroupByIdMap = targets.stream().collect(Collectors.toMap(MysqlOrder::getId, val -> val, (v1, v2) -> v1));
        Map<String, MysqlOrder> dbGroupByIdMap = sources.stream().collect(Collectors.toMap(MysqlOrder::getId, val -> val, (v1, v2) -> v1));
        for (MysqlOrder source : sources) {
            String originId = source.getId();
            EsOrder target = esGroupByIdMap.get(originId);

            MysqlOrder targetDBOrder = target == null ? null : target.toDBOrder();

            if (targetDBOrder == null) {
                // mysql有, es没有需要新增
                EsOrder needAdd = new EsOrder();
                BeanUtil.copyProperties(source, needAdd);
                addList.add(needAdd);
            } else {
                // 不为null
                // 对象对比
                EsOrder updateEsOrder = MatchUtil.checkOrderDiff(source, targetDBOrder, EsOrder.class);
                if (updateEsOrder == null) {
                    continue;
                }
                updateEsOrder.setId(source.getId());
                updateEsOrder.setNetworkId(source.getNetworkId());
                // 这里需要填充修改的数据
                updateList.add(updateEsOrder);
            }
        }

        // 处理删除
        for (EsOrder source : targets) {
            String originId = source.getId();
            //
            MysqlOrder target = dbGroupByIdMap.get(originId);
            if (target == null) {
                // es有, mysql 没有, 删除
                deleteList.add(source);
            }
        }

        return new CheckOrderProcessorModel(addList, updateList, deleteList);
    }


}
