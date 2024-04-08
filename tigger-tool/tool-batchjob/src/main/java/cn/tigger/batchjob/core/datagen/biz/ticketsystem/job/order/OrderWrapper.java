package cn.tigger.batchjob.core.datagen.biz.ticketsystem.job.order;

import cn.tigger.batchjob.core.datagen.biz.ticketsystem.domain.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author tigger
 * 2023/12/13 11:24
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderWrapper {
    private Order order;
}
