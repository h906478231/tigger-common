package cn.tigger.elasticsearch;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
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

    @Bean
    public ElasticsearchRestTemplate elasticsearchRestTemplate(ElasticsearchRestClientProperties properties) {
        List<String> uris = properties.getUris();
        HttpHost[] httpHosts = new HttpHost[uris.size()];
        for (int i = 0; i < uris.size(); i++) {
            httpHosts[i] = new HttpHost(uris.get(i).split(":")[0], Integer.valueOf(uris.get(i).split(":")[1]));
        }
        RestClientBuilder builder = RestClient.builder(httpHosts);

        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        /*设置账号密码*/
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(properties.getUsername(), properties.getPassword()));

        builder.setHttpClientConfigCallback(httpAsyncClientBuilder -> {
            //设置账号密码等
            httpAsyncClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
            //最大连接数
            httpAsyncClientBuilder.setMaxConnTotal(5);
            //每5分钟发生一次心跳保持连接
            httpAsyncClientBuilder.setKeepAliveStrategy((response, context) -> Duration.ofMinutes(5).toMillis());

            return httpAsyncClientBuilder;
        });

        RestHighLevelClient restHighLevelClient = new RestHighLevelClient(builder);
        return new ElasticsearchRestTemplate(restHighLevelClient);
    }
}
