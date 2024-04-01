package cn.tigger.elasticsearch.test;

import cn.tigger.elasticsearch.ElasticsearchApplication;
import cn.tigger.elasticsearch.api.ElasticSearch4JApi;
import cn.tigger.elasticsearch.domin.test.UserDTO;
import cn.tigger.elasticsearch.test.domain.SyncResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author tigger
 * 2022/8/29 19:59
 **/
@Slf4j
@SpringBootTest(classes = ElasticsearchApplication.class)
public class Elastic4jApiTest {


    @Autowired
    private ElasticSearch4JApi client;



    @Test
    void indexOps() {
        client.indexOps(Lists.newArrayList("order_tigger"));
    }

    @Test
    void save() {
        UserDTO userDTO = new UserDTO();
        userDTO.setNetworkId(1000L);
        userDTO.setId(1L);
        userDTO.setAge(20);

        Assertions.assertDoesNotThrow(() -> {

            IndexResponse response = client.save(userDTO);
            log.info("save: {}", response);
        });

    }
//
//    @Test
//    void get(String id) {
//
//        SyncResponse syncResponse = restTemplate.get(id, SyncResponse.class);
//        log.info("get: {}", syncResponse);
//
//
//    }
//
//    @Test
//    void update() {
//        HashMap<String, Object> map = Maps.newHashMap();
//        map.put("description", "updatedescription2");
//        map.put("createBy", "createBy2");
//        UpdateResponse update = elasticSearchApi.update("test", "2", map);
//        log.info("update: {}", update.getResult());
//    }
//
//
//    @Test
//    void list() {
//        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
//        ElasticsearchResponse<SyncResponse> response = elasticSearchApi.list("test", boolQueryBuilder, SyncResponse.class);
//        List<SyncResponse> data = response.getData();
//        for (SyncResponse d : data) {
//            log.info("data: {}", d.toString());
//        }
//        long size = response.getSize();
//        log.info("size: {}", size);
//
//    }
//
//    @Test
//    void defaultPageParamsPage() {
//        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
//        ElasticsearchPageResponse<SyncResponse> pageResponse = elasticSearchApi.page("test",
//                boolQueryBuilder,
//                SyncResponse.class);
//
//        long total = pageResponse.getTotal();
//        log.info("total: {}", total);
//        long size = pageResponse.getSize();
//        log.info("size: {}", size);
//        for (SyncResponse d : pageResponse.getData()) {
//            log.info("data: {}", d);
//        }
//    }
//
//    @Test
//    void page() {
//        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
//        ElasticsearchPageResponse<SyncResponse> pageResponse = elasticSearchApi.page("test",
//                boolQueryBuilder,
//                1,
//                20,
//                SyncResponse.class);
//
//        long total = pageResponse.getTotal();
//        log.info("total: {}", total);
//        long size = pageResponse.getSize();
//        log.info("size: {}", size);
//        for (SyncResponse d : pageResponse.getData()) {
//            log.info("data: {}", d);
//        }
//    }
//
//    @Test
//    void scrollSearchAndHandle() {
//        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
//        elasticSearchApi.scrollSearchAndHandle("test", boolQueryBuilder, SyncResponse.class, list -> {
//
//            log.info("deal data szie: {}", list.size());
//            for (SyncResponse data : list) {
//                log.info("data: {}", data.toString());
//            }
//        }, 10);
//    }
//
//    /**
//     * 聚合去重
//     */
//    @Test
//    void aggregation() {
//        NativeSearchQueryBuilder nativeSearchQueryBuilder = new NativeSearchQueryBuilder();
//        TermsAggregationBuilder groupByCodeAggres = AggregationBuilders.terms("my_aggres").field("code");
//
//        TopHitsAggregationBuilder topHitsAggregationBuilder = new TopHitsAggregationBuilder("my_top_hit_aggres");
//        topHitsAggregationBuilder.docValueField("code");
//        topHitsAggregationBuilder.fetchSource(FetchSourceContext.FETCH_SOURCE);
//        topHitsAggregationBuilder.size(1);
//
//        // 查询数量限制,看看聚合的数据是否会根据查询的数量而变化
////        nativeSearchQueryBuilder.withQuery(QueryBuilders.termQuery("code",53));
//        groupByCodeAggres.subAggregation(topHitsAggregationBuilder);
//        nativeSearchQueryBuilder.addAggregation(groupByCodeAggres);
//
//        SearchHits<SyncResponse> result = elasticSearchApi.aggregation("test", nativeSearchQueryBuilder, SyncResponse.class);
//
//        Aggregations aggregations = result.getAggregations();
//        log.info("aggregations: {}", JSONObject.toJSONString(aggregations));
////
//
//    }


}
