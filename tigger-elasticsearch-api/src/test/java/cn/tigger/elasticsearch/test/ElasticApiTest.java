package cn.tigger.elasticsearch.test;

import cn.tigger.elasticsearch.ElasticsearchApplication;
import cn.tigger.elasticsearch.api.ElasticSearchApi;
import cn.tigger.elasticsearch.domin.ElasticsearchPageResponse;
import cn.tigger.elasticsearch.domin.ElasticsearchResponse;
import cn.tigger.elasticsearch.test.domain.SyncResponse;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.TopHitsAggregationBuilder;
import org.elasticsearch.search.fetch.subphase.FetchSourceContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.annotations.Highlight;
import org.springframework.data.elasticsearch.annotations.HighlightField;
import org.springframework.data.elasticsearch.core.AggregationsContainer;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.mapping.SimpleElasticsearchMappingContext;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.HighlightQueryBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.UpdateResponse;
import org.springframework.data.mapping.context.MappingContext;

import java.lang.reflect.AnnotatedType;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author tigger
 * 2022/8/29 19:59
 **/
@Slf4j
@SpringBootTest(classes = ElasticsearchApplication.class)
public class ElasticApiTest {


    @Autowired
    private ElasticSearchApi elasticSearchApi;
    @Autowired
    public ElasticsearchRestTemplate restTemplate;


    @Test
    void indexOps() {
        IndexOperations indexOperations = restTemplate.indexOps(SyncResponse.class);
//        System.out.println("indexOperations.delete() = " + indexOperations.delete());
        for (int i = 20; i < 21; i++) {

//            save(String.valueOf(i));
        }
//        System.out.println("indexOperations.create() = " + indexOperations.create());
//        System.out.println("indexOperations.createMapping() = " + indexOperations.createMapping());
//        System.out.println("indexOperations.getMapping().toString() = " + indexOperations.getMapping().toString());
//        System.out.println("indexOperations.getSettings().toString() = " + indexOperations.getSettings().toString());
    }

    @Test
    void save() {
//        String id = "1";
        Long code = /*(long) new Random().nextInt(100)*/56L;
        String description = UUID.randomUUID().toString();
        Assertions.assertDoesNotThrow(() -> {
            SyncResponse syncResponse = elasticSearchApi.save("test", new SyncResponse("21", code, description));
            log.info("save: {}", syncResponse);
        });

    }

    @Test
    void get(String id) {

        SyncResponse syncResponse = restTemplate.get(id, SyncResponse.class);
        log.info("get: {}", syncResponse);


    }

    @Test
    void update() {
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("description", "updatedescription2");
        map.put("createBy", "createBy2");
        UpdateResponse update = elasticSearchApi.update("test", "2", map);
        log.info("update: {}", update.getResult());
    }


    @Test
    void list() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        ElasticsearchResponse<SyncResponse> response = elasticSearchApi.list("test", boolQueryBuilder, SyncResponse.class);
        List<SyncResponse> data = response.getData();
        for (SyncResponse d : data) {
            log.info("data: {}", d.toString());
        }
        long size = response.getSize();
        log.info("size: {}", size);

    }

    @Test
    void defaultPageParamsPage() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        ElasticsearchPageResponse<SyncResponse> pageResponse = elasticSearchApi.page("test",
                boolQueryBuilder,
                SyncResponse.class);

        long total = pageResponse.getTotal();
        log.info("total: {}", total);
        long size = pageResponse.getSize();
        log.info("size: {}", size);
        for (SyncResponse d : pageResponse.getData()) {
            log.info("data: {}", d);
        }
    }

    @Test
    void page() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        ElasticsearchPageResponse<SyncResponse> pageResponse = elasticSearchApi.page("test",
                boolQueryBuilder,
                1,
                20,
                SyncResponse.class);

        long total = pageResponse.getTotal();
        log.info("total: {}", total);
        long size = pageResponse.getSize();
        log.info("size: {}", size);
        for (SyncResponse d : pageResponse.getData()) {
            log.info("data: {}", d);
        }
    }

    @Test
    void scrollSearchAndHandle() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        elasticSearchApi.scrollSearchAndHandle("test", boolQueryBuilder, SyncResponse.class, list -> {

            log.info("deal data szie: {}", list.size());
            for (SyncResponse data : list) {
                log.info("data: {}", data.toString());
            }
        }, 10);
    }

    /**
     * 聚合去重
     */
    @Test
    void aggregation() {
        NativeSearchQueryBuilder nativeSearchQueryBuilder = new NativeSearchQueryBuilder();
        TermsAggregationBuilder groupByCodeAggres = AggregationBuilders.terms("my_aggres").field("code");

        TopHitsAggregationBuilder topHitsAggregationBuilder = new TopHitsAggregationBuilder("my_top_hit_aggres");
        topHitsAggregationBuilder.docValueField("code");
        topHitsAggregationBuilder.fetchSource(FetchSourceContext.FETCH_SOURCE);
        topHitsAggregationBuilder.size(1);

        // 查询数量限制,看看聚合的数据是否会根据查询的数量而变化
//        nativeSearchQueryBuilder.withQuery(QueryBuilders.termQuery("code",53));
        groupByCodeAggres.subAggregation(topHitsAggregationBuilder);
        nativeSearchQueryBuilder.addAggregation(groupByCodeAggres);

        SearchHits<SyncResponse> result = elasticSearchApi.aggregation("test", nativeSearchQueryBuilder, SyncResponse.class);

        AggregationsContainer<?> aggregations = result.getAggregations();

        log.info("aggregations: {}", JSONObject.toJSONString(aggregations.aggregations()));
//

    }


}
