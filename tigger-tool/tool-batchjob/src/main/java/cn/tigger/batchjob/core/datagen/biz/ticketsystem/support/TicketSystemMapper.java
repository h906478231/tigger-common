package cn.tigger.batchjob.core.datagen.biz.ticketsystem.support;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.domain.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 */
@Mapper
public interface TicketSystemMapper {

    void initOrderTable(@Param("tableName") String tableName);

    void batchOrder(@Param("list") List<Order> orders, @Param("tableName") String tableName);

    /**
     * 查询工单根据limit游标查询
     *
     * @param offset  offset
     * @param limit limit
     * @return List<MysqlOrder>
     */
    List<MysqlOrder> selectOrderLimit(@Param("offset") Long offset, @Param("limit") Long limit);
}
