package cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order;

import cn.tigger.batchjob.autoconfigure.gendata.DataSaveExecute;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.TicketSystemConstants;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.domain.Order;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.support.TicketSystemMapper;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 企微号保存执行
 * @author tigger
 * 2023/11/29 14:52
 **/
@Component
public class OrderDataSaveExecute implements DataSaveExecute<List<OrderWrapper>> {

    private final TicketSystemMapper dao;

    public OrderDataSaveExecute(TicketSystemMapper dao) {
        this.dao = dao;
    }

    @Override
    public void save(List<OrderWrapper> orderWrappers) {
        List<Order> orders = new ArrayList<>();
        for (OrderWrapper orderWrapper : orderWrappers) {
            orders.add(orderWrapper.getOrder());
        }
        Lists.partition(orders, 500).forEach(list -> {
            dao.batchOrder(list, TicketSystemConstants.ORDER_TABLE_NAME);
        });
    }

    @Override
    public Runnable init() {
        return () -> dao.initOrderTable(TicketSystemConstants.ORDER_TABLE_NAME);
    }

}
