package cn.tigger.elasticsearch.api;

import cn.tigger.elasticsearch.common.IndexEntity;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 提供的api
 *
 * @author tigger
 * 2022/8/29 15:14
 **/
@Slf4j
@ConditionalOnClass({ElasticsearchClient.class})
@Component
public class ElasticSearch4JApi implements ApplicationContextAware {
    /**
     * 默认分页页码
     */
    public static final int DEFAULT_PAGE_NUM = 1;
    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;
    /**
     * 默认游标查询数据大小
     */
    public static final int DEFAULT_SCROLL_SIZE = 1000;

    public ElasticsearchClient client4j;



    /**
     * 获取索引属性
     *
     * @param indexs 索引类类
     * @return
     */
    public GetIndexResponse indexOps(List<String> indexs) {
        try {
            GetIndexResponse response = client4j.indices().get(builder -> builder.index(indexs)
            );

            log.info("[es getIndex] res: {}", JSON.toJSONString(response));
            return response;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 保存文档
     * 注意: clazz的类型必须标注 Document注解的indexName字段, 默认转换成小写
     *
     * @param entity 文档id
     * @return 保存的实体
     */
    public <T extends IndexEntity> IndexResponse save(T entity) throws IOException {
        IndexResponse response = client4j.index(builder -> builder
                .index(entity.obtainIndex())
                .id(entity.obtainId())
                .document(entity));
        return response;
    }

    public <T extends IndexEntity> Iterable<T> save(List<T> entityList) throws IOException {
        BulkRequest.Builder br = new BulkRequest.Builder();

        for (T entity : entityList) {
            br.operations(op -> op
                    .index(idx -> idx
                            .index(entity.obtainIndex())
                            .id(entity.obtainId())
                            .document(entity)
                    )
            );
        }

        BulkResponse bulk = client4j.bulk(br.build());
        log.info("保存消息{},", bulk.errors()? "失败" : "成功");
        return entityList;
    }

    /**
     * 批量保存文档到各自的索引中
     *
     * @param entityList 实体列表，每个实体必须包含自己的索引信息
     * @return 保存的实体列表
     */
    public <T extends IndexEntity> Iterable<T> saveAll(List<T> entityList) throws IOException {
        BulkRequest.Builder br = new BulkRequest.Builder();

        for (T entity : entityList) {
            br.operations(op -> op
                    .index(idx -> idx
                            .index(entity.obtainIndex())
                            .id(entity.obtainId())
                            .document(entity)
                    )
            );
        }

        BulkResponse bulk = client4j.bulk(br.build());
        log.info("保存消息{},", bulk.errors()? "失败" : "成功");
        return entityList;
    }





    //
    //
    //    /**
    //     * 根据文档id获取
    //     *
    //     * @param index 索引
    //     * @param cid   文档id
    //     * @param clazz 查询实体class
    //     * @return 查询的实体
    //     */
    //    public <T extends IndexEntity> T get(String index, String cid, Class<T> clazz) {
    //        return restTemplate.get(cid, clazz, IndexCoordinates.of(index));
    //    }
    //
    //
    //    /**
    //     * 根据文档id，更新数据
    //     * 更新方式，传什么更新什么
    //     *
    //     * @param index           索引
    //     * @param cid             文档id
    //     * @param updateObjectMap 更新数据map
    //     * @return {@link UpdateResponse.Result}
    //     */
    //    public UpdateResponse update(String index, String cid, Map<String, Object> updateObjectMap) {
    //        UpdateQuery updateQuery = UpdateQuery.builder(cid).withDocument(Document.from(updateObjectMap)).build();
    //        return restTemplate.update(updateQuery, IndexCoordinates.of(index));
    //    }
    //
    //    /**
    //     * 列表查询
    //     *
    //     * @param index        索引
    //     * @param queryBuilder 查询条件
    //     * @param clazz        查询转换实体类型
    //     * @return {@link ElasticsearchResponse}
    //     */
    //    public <T> ElasticsearchResponse<T> list(String index, QueryBuilder queryBuilder, Class<T> clazz) {
    //        ElasticsearchResponse<T> response = new ElasticsearchResponse<>();
    //        NativeSearchQuery query = new NativeSearchQuery(queryBuilder);
    //
    //        SearchHits<T> search = doSearch(index, clazz, query);
    //        // return emptyObject
    //        if (search.isEmpty()) {
    //            return response.emptyResponse();
    //        }
    //
    //        // set
    //        response.setData(search.getSearchHits().stream().map(SearchHit::getContent).collect(Collectors.toList()));
    //        response.setSize(search.getTotalHits());
    //        return response;
    //    }
    //
    //    /**
    //     * 分页查询
    //     *
    //     * @param index        索引
    //     * @param queryBuilder 查询条件构建器
    //     * @param clazz        查询转换实体类型
    //     * @return {@link ElasticsearchResponse}
    //     */
    //    public <T> ElasticsearchPageResponse<T> page(String index, QueryBuilder queryBuilder, Class<T> clazz) {
    //        return page(index, queryBuilder, DEFAULT_PAGE_NUM, DEFAULT_PAGE_SIZE, clazz);
    //    }
    //
    //    /**
    //     * 分页查询
    //     *
    //     * @param index        索引
    //     * @param queryBuilder 查询条件构建器
    //     * @param pageNo       查询页码，1开始
    //     * @param pageSize     每页大小
    //     * @param clazz        查询转换实体类型
    //     * @return {@link ElasticsearchPageResponse}
    //     */
    //    public <T> ElasticsearchPageResponse<T> page(String index, QueryBuilder queryBuilder, int pageNo, int pageSize, Class<T> clazz) {
    //        if (pageNo < 1) {
    //            throw new IllegalArgumentException("pageNo must not be less than one !");
    //        }
    //        if (pageSize < 1) {
    //            throw new IllegalArgumentException("pageSize must not be less than one !");
    //        }
    //
    //        ElasticsearchPageResponse<T> pageResponse = new ElasticsearchPageResponse<>(pageNo, pageSize);
    //        // set pageParams
    //        NativeSearchQuery query = new NativeSearchQuery(queryBuilder).setPageable(PageRequest.of(pageNo - 1, pageSize));
    //
    //        SearchHits<T> search = doSearch(index, clazz, query);
    //        // return emptyObject
    //        if (search.isEmpty()) {
    //            return pageResponse.emptyResponse();
    //        }
    //
    //        long total = search.getTotalHits();
    //
    //        // set
    //        pageResponse.setTotal(total);
    //        pageResponse.setData(search.getSearchHits().stream().map(SearchHit::getContent).collect(Collectors.toList()));
    //        pageResponse.setSize(search.getSearchHits().size());
    //        return pageResponse;
    //    }
    //
    //
    //    /**
    //     * 游标查询并处理
    //     *
    //     * @param index        索引
    //     * @param queryBuilder 查询条件构建器
    //     * @param clazz        查询转换实体类型
    //     * @param tConsumer    用户函数处理接口
    //     * @return {@link ElasticsearchResponse}
    //     */
    //    public <T> void scrollSearchAndHandle(String index, QueryBuilder queryBuilder, Class<T> clazz, Consumer<List<T>> tConsumer) {
    //        scrollSearchAndHandle(index, queryBuilder, clazz, tConsumer, DEFAULT_SCROLL_SIZE);
    //    }
    //
    //
    //    /**
    //     * 游标查询并处理
    //     *
    //     * @param index        索引
    //     * @param queryBuilder 查询条件构建器
    //     * @param clazz        查询转换实体类型
    //     * @param tConsumer    用户函数处理接口
    //     * @return {@link ElasticsearchResponse}
    //     */
    //    public <T> void scrollSearchAndHandle(String index, QueryBuilder queryBuilder, Class<T> clazz, Consumer<List<T>> tConsumer, Integer scrollSize) {
    //
    //        if (scrollSize < 1) {
    //            throw new IllegalArgumentException("scrollSize must not be less than one !");
    //        }
    //
    //        NativeSearchQuery query = new NativeSearchQuery(queryBuilder);
    //        query.setMaxResults(scrollSize);
    //        // first, search for get scrollId
    //        SearchScrollHits<T> search = restTemplate.searchScrollStart(Duration.ofMinutes(5).toMillis(), query, clazz, IndexCoordinates.of(index));
    //
    //        // if empty, return
    //        if (search.isEmpty()) {
    //            return;
    //        }
    //
    //        // continue,  search for loop
    //        String scrollId = null;
    //        List<T> resultList = search.getSearchHits().stream().map(SearchHit::getContent).collect(Collectors.toList());
    //        do {
    //            if (scrollId != null) {
    //                search = restTemplate.searchScrollContinue(scrollId, Duration.ofMinutes(5).toMillis(), clazz, IndexCoordinates.of(index));
    //                resultList = search.getSearchHits().stream().map(SearchHit::getContent).collect(Collectors.toList());
    //            }
    //            if (resultList.isEmpty()) {
    //                break;
    //            }
    //            // reset scrollId
    //            scrollId = search.getScrollId();
    //
    //            // user handle
    //            tConsumer.accept(resultList);
    //
    //            // continue conditions
    //        } while (!resultList.isEmpty());
    //
    //        // last, clear
    //        restTemplate.searchScrollClear(Lists.newArrayList(scrollId));
    //
    //    }
    //
    //    private <T> SearchHits<T> doSearch(String index, Class<T> clazz, NativeSearchQuery query) {
    //        return restTemplate.search(query, clazz, IndexCoordinates.of(index));
    //    }
    //
    //
    //    /**
    //     * 聚合查询
    //     *
    //     * @param indexName    索引名
    //     * @param queryBuilder 查群builder
    //     * @param clazz        实体类型
    //     * @param <T>          泛型返回实体类型
    //     */
    //    public <T> SearchHits<T> aggregation(String indexName, NativeSearchQueryBuilder queryBuilder, Class<T> clazz) {
    //        return restTemplate.search(queryBuilder.build(), clazz, IndexCoordinates.of(indexName));
    //    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.client4j = applicationContext.getBean(ElasticsearchClient.class);
    }

}
