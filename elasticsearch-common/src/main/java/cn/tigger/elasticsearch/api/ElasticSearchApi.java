package cn.tigger.elasticsearch.api;

import org.springframework.beans.BeansException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 提供的api
 *
 * @author tigger
 * 2022/8/29 15:14
 **/
@ConditionalOnClass({ElasticsearchRestTemplate.class})
@Component
public class ElasticSearchApi implements ApplicationContextAware {


    public ElasticsearchRestTemplate restTemplate;


    public <T> void save(List<T> dataList) {
        Iterable<T> save = restTemplate.save(dataList);
    }



    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.restTemplate = applicationContext.getBean(ElasticsearchRestTemplate.class);
    }
}
