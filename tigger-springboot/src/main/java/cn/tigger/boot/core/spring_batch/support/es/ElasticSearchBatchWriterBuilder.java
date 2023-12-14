package cn.tigger.boot.core.spring_batch.support.es;

import lombok.Data;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.util.Assert;

/**
 * Builder for the {@link ElasticSearchBatchWriter}
 *
 * @author tigger
 * 2023/3/6 17:05
 **/
@Data
public class ElasticSearchBatchWriterBuilder<T> {

    public static final int DEFAULT_MAX_BATCH_SIZE = 1000;

    private ElasticsearchOperations operations;
    private String indexName;
    private Class<T> targetClazz;
    private Integer maxBatchSize;


    public ElasticSearchBatchWriterBuilder<T> template(ElasticsearchOperations operations) {
        this.operations = operations;

        return this;
    }


    public ElasticSearchBatchWriterBuilder<T> indexName(String indexName) {
        this.indexName = indexName;

        return this;
    }


    public ElasticSearchBatchWriterBuilder<T> targetClazz(Class<T> targetClazz) {
        this.targetClazz = targetClazz;

        return this;
    }


    public ElasticSearchBatchWriterBuilder<T> maxBatchSize(Integer maxBatchSize) {
        this.maxBatchSize = maxBatchSize;
        return this;
    }

    /**
     * Validates configuration and builds a new reader instance.
     *
     * @return a fully constructed {@link ElasticSearchBatchWriter}
     */
    public ElasticSearchBatchWriter<T> build() {


        ElasticSearchBatchWriter<T> writer = new ElasticSearchBatchWriter<>();
        Assert.notNull(this.operations, "A rowmapper is required");
        Assert.hasText(this.indexName, "A rowmapper is required");
        Assert.notNull(this.targetClazz, "A rowmapper is required");

        if (this.maxBatchSize == null) {
            writer.setMaxBatchSize(DEFAULT_MAX_BATCH_SIZE);
        }

        writer.setEsTemplate(this.operations);
        writer.setIndexName(this.indexName);
        writer.setTargetClazz(this.targetClazz);
        return writer;
    }
}
