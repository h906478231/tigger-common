package cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataItemReader;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.TicketSystemContext;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.domain.Order;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 *
 * @author tigger
 * 2023/11/29 15:26
 **/
@Slf4j
public class OrderReader implements GenDataItemReader<OrderWrapper, TicketSystemContext> {

    private final AtomicLong primary = new AtomicLong(1);
    private final TicketSystemContext context;

    public OrderReader(TicketSystemContext context) {
        this.context = context;
    }


    @Override
    public boolean isExist(TicketSystemContext context) {
        return primary.get() > context.getOrderNum();
    }

    @Override
    public OrderWrapper read() {
        context.passCheck(true);

        if (isExist(context)) {
            return null;
        }
        long primaryId = primary.getAndIncrement();
        Order order = new Order();
        order.setId(String.valueOf(primaryId));
        order.setNetworkId(String.valueOf(context.getNetworkId()));
        order.setExpressNum("expressNum:".concat(String.valueOf(primaryId)));
        order.setCustomerId("cusId:".concat(String.valueOf(primaryId)));
        order.setCustomerName("cusName:".concat(String.valueOf(primaryId)));
        order.setLevel(0);
        order.setType(0);
        order.setStatus(0);
        order.setUrgency("");
        order.setHandleType(0);
        order.setHandleUserId("");
        order.setHandleUserName("");
        order.setCreateTime(new Date());
        order.setFinishUserId("");
        order.setFinishUserName("");
        order.setFinishTime(new Date());
        order.setUpdateBy("");
        order.setUpdateTime(new Date());
        order.setIsArbitration(false);
        order.setArbitrateType(0);
        order.setFeedbackType(0);
        order.setVersion(0);
        order.setFeedbackCnt(0);
        order.setHitMsg("");
        order.setOrderSource(0);
        order.setCloseReason(0);

//        log.info("OrderWrapper read, data: {}", order);
        return new OrderWrapper(order);
    }


}
