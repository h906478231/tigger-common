package cn.tigger.batchjob.core.dataaudit.biz.order.domain;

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
public class EsOrder extends MysqlOrder{


}
