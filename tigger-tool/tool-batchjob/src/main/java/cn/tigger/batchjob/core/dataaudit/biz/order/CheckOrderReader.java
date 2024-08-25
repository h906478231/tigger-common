package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.autoconfigure.reader.AbstractPageOffsetAuditReader;
import cn.tigger.batchjob.core.dataaudit.biz.order.constants.OrderConstant;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.support.TicketSystemMapper;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 11:20
 **/
@AllArgsConstructor
@Slf4j
public class CheckOrderReader extends AbstractPageOffsetAuditReader<CheckOrderWrapper, MysqlOrder, EsOrder> {


    private final TicketSystemMapper mapper;
    private final ElasticsearchClient client;


    private static Boolean readed = false;

    @Override
    public CheckOrderWrapper read() {
        if (readed) {
            return null;
        }
        List<MysqlOrder> sources = getSource();
        readed = true;
        List<EsOrder> targets = getTarget(sources);

        log.debug("read");
        return new CheckOrderWrapper(sources, targets);
    }

    @Override
    public List<MysqlOrder> getSource() {

        log.debug("查询 offset: {}, limit: {}", offset, limit);
        return mapper.selectOrderLimit(offset, limit);
    }


    @Override
    public void setOffset(Long offset) {
        super.setOffset(offset);
    }


    @Override
    public void setLimit( Long limit) {
        super.setLimit(limit);
    }

    @Override
    public List<EsOrder> getTarget(List<MysqlOrder> sources) {
        List<String> ids = new ArrayList<>();
        for (MysqlOrder source : sources) {
            ids.add(source.getEsId());
        }

        SearchResponse<EsOrder> response = null;
        try {
            response = client.search(
                    builder ->
                            builder
                                    .index(OrderConstant.ORDER_INDEX_NAME)
                                    .query(query -> query
                                            .ids(qids ->
                                                    qids.values(ids)
                                            )
                                    )
                    ,
                    EsOrder.class
            );
        } catch (Exception e) {
            log.error("[es search] e: {}", ExceptionUtils.getStackTrace(e));
        }
        if (response == null) {
            return new ArrayList<>();
        }
        List<EsOrder> targets = new ArrayList<>();
        for (Hit<EsOrder> hit : response.hits().hits()) {
            targets.add(hit.source());
        }
        return targets;
    }


}
