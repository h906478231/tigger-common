package cn.tigger.elasticsearch;

import cn.tigger.elasticsearch.domain.SyncResponse;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MatchAllQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.core.query.UpdateQuery;
import org.springframework.data.elasticsearch.core.query.UpdateResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * @author tigger
 * 2022/8/29 19:59
 **/
@Slf4j
@SpringBootTest(classes = ElasticsearchApplication.class)
public class Test {


    @Autowired
    private ElasticsearchRestTemplate restTemplate;


    @BeforeAll
    public static void init() {
        log.info("method init ");
//        List<String> uris = Lists.newArrayList("43.139.45.205:9200");
//        HttpHost[] httpHosts = new HttpHost[uris.size()];
//        for (int i = 0; i < uris.size(); i++) {
//            httpHosts[i] = new HttpHost(uris.get(i).split(":")[0], Integer.valueOf(uris.get(i).split(":")[1]));
//        }
//        RestClientBuilder builder = RestClient.builder(httpHosts);
//
//        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
//        /*设置账号密码*/
//        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials("elastic", "elastic"));
//
//        builder.setHttpClientConfigCallback(httpAsyncClientBuilder -> {
//            //设置账号密码等
//            httpAsyncClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
//            //最大连接数
//            httpAsyncClientBuilder.setMaxConnTotal(5);
//            //每5分钟发生一次心跳保持连接
//            httpAsyncClientBuilder.setKeepAliveStrategy((response, context) -> Duration.ofMinutes(5).toMillis());
//
//            return httpAsyncClientBuilder;
//        });
//
//        RestHighLevelClient restHighLevelClient = new RestHighLevelClient(builder);
//        restTemplate = new ElasticsearchRestTemplate(restHighLevelClient);

    }

    @org.junit.jupiter.api.Test
    void save(String id) {
        // save
        String description = UUID.randomUUID().toString();
        Integer code = new Random().nextInt(100);
        Assertions.assertDoesNotThrow(() -> {
            SyncResponse save = restTemplate.save(new SyncResponse(id, code, description));
            log.info("save: {}", save);
        });
    }

    @org.junit.jupiter.api.Test
    void get(String id) {
        SyncResponse syncResponse = restTemplate.get(id, SyncResponse.class);
        log.info("get: {}", syncResponse);


    }

    @org.junit.jupiter.api.Test
    void update(String updated, Map<String, Object> updatedObject) {
        IndexCoordinates indexCoordinates = IndexCoordinates.of(SyncResponse.class.getAnnotation(Document.class).indexName());
        UpdateResponse update = restTemplate.update(UpdateQuery.builder(updated)
                        .withDocument(org.springframework.data.elasticsearch.core.document.Document.from(updatedObject)).build(),
                indexCoordinates);
        log.info("update: {}", update.getResult());
    }

    @org.junit.jupiter.api.Test
    void page() {
        save("1");
        save("2");
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery nativeSearchQuery = new NativeSearchQuery(boolQueryBuilder);
        Query query = nativeSearchQuery.setPageable(PageRequest.of(1, 2));
        IndexCoordinates of = IndexCoordinates.of(SyncResponse.class.getAnnotation(Document.class).indexName());
        SearchHits<SyncResponse> search = restTemplate.search(query, SyncResponse.class, of);

        log.info("search result:  total: {}, currSize: {}", search.getTotalHits(), search.getSearchHits().size());
        for (SearchHit<SyncResponse> searchHit : search.getSearchHits()) {
            log.info("SearchHit: {}", searchHit);
        }

    }
}
