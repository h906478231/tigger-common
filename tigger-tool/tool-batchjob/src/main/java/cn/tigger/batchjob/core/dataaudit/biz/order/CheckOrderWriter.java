package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.constants.OrderConstant;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderProcessorModel;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.item.ItemWriter;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 11:20
 **/
@Slf4j
public class CheckOrderWriter implements ItemWriter<CheckOrderProcessorModel> {


    private final ElasticsearchClient client;

    public CheckOrderWriter(ElasticsearchClient client) {
        this.client = client;
    }

    @Override
    public void write(List<? extends CheckOrderProcessorModel> items) {
        List<EsOrder> addList = new ArrayList<>();
        List<EsOrder> deleteList = new ArrayList<>();
        List<EsOrder> updateList = new ArrayList<>();
        for (CheckOrderProcessorModel item : items) {
            addList.addAll(item.getSaveList());
            deleteList.addAll(item.getDeleteList());
            updateList.addAll(item.getUpdateList());
        }

        // 处理新增
        try {
            if (CollectionUtils.isNotEmpty(addList)) {
                List<BulkOperation> addOps = new ArrayList<>();
                addList.forEach(d ->
                        addOps.add(BulkOperation.of(b ->
                                b.index(
                                        c ->
                                                c.id(d.getEsId())
                                                        .document(d)
                                )))
                );

                client.bulk(builder ->
                        builder
                                .index(OrderConstant.ORDER_INDEX_NAME)
                                .operations(addOps)
                );
                log.debug("新增es数据: {}", addList.size());
            }
        } catch (Exception e) {
            log.info("插入es数据异常: {}", ExceptionUtils.getStackTrace(e));
        }


        // 处理修改

        try {
            if (CollectionUtils.isNotEmpty(updateList)) {

                for (EsOrder esOrder : updateList) {
                    client.update(builder ->
                    builder.index(OrderConstant.ORDER_INDEX_NAME)
                            .id(esOrder.getEsId())
                            .doc(esOrder)
                            ,EsOrder.class);
                }

                // 2.批量
//                List<BulkOperation> updateOps = new ArrayList<>();
//                updateList.forEach(d ->
//                        updateOps.add(BulkOperation.of(b ->
//                                b.update(
//                                        c ->
//                                                c
////                                                        .index(OrderConstant.ORDER_INDEX_NAME)
//                                                        .id(d.getEsId())
//                                                        .document(d)
//                                )))
//                );
//                client.bulk(builder ->
//                        builder
//                                .index(OrderConstant.ORDER_INDEX_NAME)
//                                .operations(updateOps)
//                );
                log.debug("更新es数据: {}", updateList.size());
            }
        } catch (Exception e) {
            log.info("更新es数据异常: {}", ExceptionUtils.getStackTrace(e));
        }

        // 处理删除
        try {
            if (CollectionUtils.isNotEmpty(deleteList)) {
                List<BulkOperation> deleteOps = new ArrayList<>();
                deleteList.forEach(d ->
                        deleteOps.add(BulkOperation.of(b ->
                                b.delete(c -> c.id(d.getEsId()))
                        ))
                );

                client.bulk(builder ->
                        builder
                                .index(OrderConstant.ORDER_INDEX_NAME)
                                .operations(deleteOps)
                );
                log.debug("删除es数据: {}", deleteList.size());
            }
        } catch (Exception e) {
            log.info("删除es数据异常: {}", ExceptionUtils.getStackTrace(e));
        }

        log.debug("write");
    }
}
