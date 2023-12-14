package cn.tigger.boot.core.spring_batch.support.es;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.util.Assert;

import java.util.List;

/**
 * elasticSearch batch writer
 *
 * @author tigger
 * 2023/3/6 16:51
 **/
@Data
@Slf4j
public class ElasticSearchBatchWriter<T> implements ItemWriter<T>, InitializingBean {

    private ElasticsearchOperations esTemplate;
    private Integer maxBatchSize;
    private Class<T> targetClazz;
    private String indexName;

    @Override
    public void write(List<? extends T> items) {
        esTemplate.save(items, IndexCoordinates.of(indexName));
        log.info("esTemplate save finally, size: {}", items.size());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(indexName, "indexName must be provided");
        Assert.notNull(targetClazz, "targetClazz must be provided");
        Assert.isTrue(maxBatchSize != null && maxBatchSize > 0, "maxBatchSize must be > 0");

    }
}
