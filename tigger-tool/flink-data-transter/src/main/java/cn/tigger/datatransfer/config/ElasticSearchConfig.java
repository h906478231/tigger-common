package cn.tigger.datatransfer.config;

import cn.tigger.datatransfer.EsActionRequestFailureHandler;
import cn.tigger.datatransfer.core.FetchOrderToEsSink;
import lombok.Data;
import org.apache.flink.streaming.connectors.elasticsearch7.ElasticsearchSink;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author admin
 * @description ElasticSearch 配置
 * @date 2020/12/4 9:59
 **/

@Data
@Configuration
//@ConditionalOnProperty(value = "elasticsearch.open")
@ConfigurationProperties(value = "elasticsearch")
public class ElasticSearchConfig {
    /**
     * 协议
     */
    private String schema = "http";
    /**
     * 集群地址，如果有多个用“,”隔开
     */
    private String address;

    private String userName;

    private String password;
    /**
     * 连接超时时间
     */
    private int connectTimeout = 5000;

    /**
     * Socket 连接超时时间
     */
    private int socketTimeout = 10000;

    /**
     * 获取连接的超时时间
     */
    private int connectionRequestTimeout = 5000;

    /**
     * 最大连接数
     */
    private int maxConnectNum = 100;

    /**
     * 最大路由连接数
     */
    private int maxConnectPerRoute = 100;
    /**
     *  es 客户端keep alive 时间
     */
    private final static int MAX_CLIENT_KEEP_ALIVE_SECONDS = 60 * 1000;


    @Bean
    public ElasticsearchSink<String> elasticsearchSink(FetchOrderToEsSink fetchOrderToEsSink) {
        ElasticsearchSink.Builder<String> esB = new ElasticsearchSink.Builder<String>(
                Collections.singletonList(new HttpHost("192.168.8.93", 30444, "http")), fetchOrderToEsSink);

        esB.setBulkFlushMaxActions(1);
        esB.setFailureHandler(new EsActionRequestFailureHandler());
        //设置用户名密码
        esB.setRestClientFactory(
                restClientBuilder -> {
                    // 异步连接延时配置
                    restClientBuilder.setRequestConfigCallback(requestConfigBuilder -> {
                        requestConfigBuilder.setConnectTimeout(connectTimeout);
                        requestConfigBuilder.setSocketTimeout(socketTimeout);
                        requestConfigBuilder.setConnectionRequestTimeout(connectionRequestTimeout);
                        return requestConfigBuilder;
                    });

                    restClientBuilder.setHttpClientConfigCallback(httpAsyncClientBuilder -> {
                        httpAsyncClientBuilder.setKeepAliveStrategy((response, context) -> MAX_CLIENT_KEEP_ALIVE_SECONDS);
                        CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
                        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials("elastic", "lianluoyi"));
                        return httpAsyncClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                    });
                }
        );
        return esB.build();
    }

}