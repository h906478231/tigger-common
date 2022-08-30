package cn.tigger.elasticsearch.domin;

import cn.tigger.base.constants.CommonConstant;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * ES响应实体
 *
 * @author tigger
 * 2022/8/24 20:54
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElasticsearchResponse<T> {

    /**
     * 实际返回的业务data类型
     */
    protected List<T> data;
    /**
     * data数据大小
     */
    protected long size;


    public ElasticsearchResponse<T> emptyResponse() {
        this.data = Lists.newArrayList();
        this.size = CommonConstant.EMPTY_SIZE;
        return this;
    }


}
