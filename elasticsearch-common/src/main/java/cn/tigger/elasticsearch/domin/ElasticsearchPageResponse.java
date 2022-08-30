package cn.tigger.elasticsearch.domin;

import cn.tigger.base.constants.CommonConstant;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.assertj.core.util.Lists;

/**
 * 分页res
 *
 * @author tigger
 * 2022/8/25 9:48
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ElasticsearchPageResponse<T> extends ElasticsearchResponse<T> {

    private long total;

    private int pageNo;

    private int pageSize;

    public ElasticsearchPageResponse(int pageNo, int pageSize) {
        this.pageNo = pageNo;
        this.pageSize = pageSize;
    }


    @Override
    public ElasticsearchPageResponse<T> emptyResponse() {
        super.emptyResponse();
        this.total = CommonConstant.EMPTY_SIZE;
        return this;
    }


}
