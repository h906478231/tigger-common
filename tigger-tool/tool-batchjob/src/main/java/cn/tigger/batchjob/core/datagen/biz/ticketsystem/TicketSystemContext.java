package cn.tigger.batchjob.core.datagen.biz.ticketsystem;

import cn.tigger.batchjob.autoconfigure.gendata.GenDataContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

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
