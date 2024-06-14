package cn.tigger.batchjob.core.dataaudit.biz.order.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.tigger.batchjob.common.EsEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * es的order model
 * @author tigger
 * 2024/3/27 11:38
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class EsOrder extends MysqlOrder implements EsEntity {


    public MysqlOrder toDBOrder() {
        MysqlOrder mysqlOrder = new MysqlOrder();
        BeanUtil.copyProperties(this,mysqlOrder);
        return mysqlOrder;
    }

}
