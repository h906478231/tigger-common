package cn.tigger.batchjob.core.datagen.biz.ticketsystem;

import cn.tigger.batchjob.core.datagen.common.GenDataContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.function.Function;

/**
 * 络客上下文
 * @author tigger
 * 2023/11/29 14:33
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TicketSystemContext implements GenDataContext {

    private Long networkId = 1000L;
    private long orderNum = 1000000;



    @Override
    public boolean passCheck(boolean errorThrowException) {
        boolean errored = false;
        return !errored;
    }
}
