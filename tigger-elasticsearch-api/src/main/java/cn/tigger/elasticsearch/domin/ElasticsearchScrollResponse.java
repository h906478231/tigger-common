package cn.tigger.elasticsearch.domin;

import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 游标res
 *
 * @author tigger
 * 2022/8/25 9:49
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ElasticsearchScrollResponse<T> extends ElasticsearchResponse<T> {

    /**
     * 用于查询,
     */
    private String scrollId;

    @Override
    public ElasticsearchScrollResponse<T> emptyResponse() {
        super.emptyResponse();
        this.scrollId = null;
        return this;
    }
}
