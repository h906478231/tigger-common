package cn.tigger.batchjob.core.dataaudit.biz.order.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 工单审计reader实体
 * @author tigger
 * 2024/3/27 11:39
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckOrderWrapper {

    /**
     * 源数据
     */
    private List<MysqlOrder> sources;
    /**
     * 目标源数据
     */
    private List<EsOrder> targets;
}
