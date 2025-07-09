package cn.tigger.elasticsearch.config;

import cn.tigger.base.constants.StringConstant;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchProperties;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;

import java.time.Duration;
import java.util.List;

/**
 * 配置类
 *
 * @author tigger
 * 2022/8/29 14:07
 **/
@Configuration
public class ElasticSearchConfig {
    /**
     * 最大连接数
     */
    public static final int MAX_CONN_NUM = 5;
    /**
     * 保持心跳发送连接的时间,单位:分钟
     */
    public static final int HEART_KEEP_LIVE_MINUTES = 5;


    @Bean
    public ElasticsearchClient elasticsearchClient(ElasticsearchProperties properties) {
        List<String> uris = properties.getUris();
        HttpHost[] httpHosts = new HttpHost[uris.size()];
        for (int i = 0; i < uris.size(); i++) {
            String hostAndPort = uris.get(i);
            Iterable<String> nodeStr = Splitter.on(StringConstant.COLON).split(hostAndPort);
            httpHosts[i] = new HttpHost(Iterables.get(nodeStr, 0), Integer.parseInt(Iterables.get(nodeStr, 1)));
        }

        // 阿里云Elasticsearch集群需要basic auth验证。
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();

        //访问用户名和密码为您创建阿里云Elasticsearch实例时设置的用户名和密码，也是Kibana控制台的登录用户名和密码。
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));
        // 通过builder创建rest client，配置http client的HttpClientConfigCallback。
        // 单击所创建的Elasticsearch实例ID，在基本信息页面获取公网地址，即为ES集群地址。
        RestClient restClient = RestClient.builder(httpHosts)
                .setHttpClientConfigCallback(new RestClientBuilder.HttpClientConfigCallback() {
                    @Override
                    public HttpAsyncClientBuilder customizeHttpClient(HttpAsyncClientBuilder httpClientBuilder) {
                        return httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                    }
                }).build();

        // 使用 Jackson 映射器创建传输
        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

        // 创建 API 客户端
        return new ElasticsearchClient(transport);
    }

    @Bean(value = "elasticsearchRestTemplate")
    public ElasticsearchRestTemplate elasticsearchRestTemplate(ElasticsearchProperties properties) {
        List<String> uris = properties.getUris();
        HttpHost[] httpHosts = new HttpHost[uris.size()];
        for (int i = 0; i < uris.size(); i++) {
            String hostAndPort = uris.get(i);
            Iterable<String> nodeStr = Splitter.on(StringConstant.COLON).split(hostAndPort);
            httpHosts[i] = new HttpHost(Iterables.get(nodeStr, 0), Integer.parseInt(Iterables.get(nodeStr, 1)));
        }

        RestClientBuilder builder = RestClient.builder(httpHosts);

        // 设置账号密码
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();

        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));

        builder.setHttpClientConfigCallback(httpAsyncClientBuilder -> {
            //设置账号密码等
            httpAsyncClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
            //最大连接数
            httpAsyncClientBuilder.setMaxConnTotal(MAX_CONN_NUM);
            //每5分钟发生一次心跳保持连接
            httpAsyncClientBuilder.setKeepAliveStrategy((response, context) -> Duration.ofMinutes(HEART_KEEP_LIVE_MINUTES).toMillis());

            return httpAsyncClientBuilder;
        });

        RestHighLevelClient restHighLevelClient = new RestHighLevelClient(builder);
        return new ElasticsearchRestTemplate(restHighLevelClient);
    }
}
