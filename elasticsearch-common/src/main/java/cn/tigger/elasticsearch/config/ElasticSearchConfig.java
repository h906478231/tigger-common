package cn.tigger.elasticsearch.config;

import cn.tigger.base.constants.StringConstant;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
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
    /**
     * 最大连接数
     */
    public static final int MAX_CONN_NUM = 5;
    /**
     * 保持心跳发送连接的时间,单位:分钟
     */
    public static final int HEART_KEEP_LIVE_MINUTES = 5;

    @Bean(name = "elasticsearchRestTemplate")
    public ElasticsearchRestTemplate elasticsearchRestTemplate(ElasticsearchRestClientProperties properties) {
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
