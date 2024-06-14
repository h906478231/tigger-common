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
public class CheckOrderProcessorModel {

    /**
     * 新增list
     */
    private List<EsOrder> saveList;
    /**
     * 更新list
     */
    private List<EsOrder> updateList;
    /**
     * 删除list
     */
    private List<EsOrder> deleteList;
}
