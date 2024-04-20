package cn.tigger.batchjob.core.dataaudit.biz.order;

import cn.tigger.batchjob.core.dataaudit.biz.order.domain.CheckOrderWrapper;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.EsOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.domain.MysqlOrder;
import cn.tigger.batchjob.core.dataaudit.biz.order.properties.DataMigrateProperties;
import cn.tigger.batchjob.core.datagen.biz.ticketsystem.support.TicketSystemMapper;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author tigger
 * 2024/3/27 11:20
 **/
@Component
@NoArgsConstructor
@Slf4j
@StepScope // 必须加, 不然单例bean会先加载, 没有@Value("#{jobParameters[offset]}")的注入
public class CheckOrderReader extends AbstractAuditReader<CheckOrderWrapper, MysqlOrder, EsOrder> {

    @Autowired
    private DataMigrateProperties properties;

    @Autowired
    private TicketSystemMapper mapper;
    @Autowired
    private ElasticsearchClient client;
//
//    @Value("#{jobParameters[startId]}")
//    private Long startId;
//    @Value("#{jobParameters[endId]}")
//    private Long endId;


    @Value("#{jobParameters[offset]}")
    private Long offset;
    @Value("#{jobParameters[limit]}")
    private Long limit;

    private Boolean readed = false;

    @Override
    public CheckOrderWrapper read() {
        if(readed){
            return null;
        }
        List<MysqlOrder> sources = getSource();
        readed = true;
        List<EsOrder> targets = getTarget(sources);

        //
        log.info("read");
        return new CheckOrderWrapper(sources, targets);
    }

    @Override
    protected List<MysqlOrder> getSource() {
        log.info("查询 offset: {}, limit: {}",offset, limit);
        return mapper.selectOrderLimit(offset, limit);
    }

    @Override
    protected List<EsOrder> getTarget(List<MysqlOrder> sources) {
        List<String> ids = new ArrayList<>();
        for (MysqlOrder source : sources) {
            ids.add(source.getNetworkId().concat("_").concat(source.getId()));
        }

        SearchResponse<EsOrder> response = null;
        try {
//            response = client.search(
//                    builder ->
//                            builder.index("order_tigger_0")
//                                    .query(query -> query
//                                            .terms(terms -> terms.field("_id")
//                                                    .terms(termsf ->
//                                                            termsf.value(ids.stream().map(it -> new FieldValue.Builder().stringValue(it).build()).collect(Collectors.toList()))
//                                                    )
//                                            )
//                                    )
//                    ,
//                    EsOrder.class
//            );
             response = client.search(
                    builder ->
                            builder.index("order_tigger_0")
                                    .query(query -> query
                                            .ids(qids ->
                                                qids.values(ids)
                                            )
//                                            .terms(terms -> terms.field("_id")
//                                                    .terms(termsf ->
//                                                            termsf.value(ids.stream().map(it -> new FieldValue.Builder().stringValue(it).build()).collect(Collectors.toList()))
//                                                    )
//                                            )
                                    )
                    ,
                    EsOrder.class
            );
        } catch (IOException e) {
            log.error("[es search] e: {}", ExceptionUtils.getStackTrace(e));
        }
        if(response == null){
            return  new ArrayList<>();
        }

        List<EsOrder> targets = new ArrayList<>();
        for (Hit<EsOrder> hit : response.hits().hits()) {
            targets.add(hit.source());
        }
        return targets;
    }
}
