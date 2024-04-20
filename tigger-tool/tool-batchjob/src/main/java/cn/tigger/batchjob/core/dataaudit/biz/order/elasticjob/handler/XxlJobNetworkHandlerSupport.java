package cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.handler;

import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context.ShardingJobContext;
import cn.tigger.batchjob.core.dataaudit.biz.order.elasticjob.context.SimpleJobContext;
import com.xxl.job.core.handler.IJobHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 类名: 网点任务装饰者
 *
 * @author : tigger
 * @date : 2022/11/15 14:10
 **/

@Component
@Slf4j
public abstract class XxlJobNetworkHandlerSupport extends IJobHandler implements TaskHandler<SimpleJobContext>, LogSupport, InitializingBean {


    @Override
    public void handle(SimpleJobContext context) {
        List<String> networkIdList = new ArrayList<>();
        networkIdList.add("1");
        try {
            for (String networkId : networkIdList) {
                handle(networkId);
            }
        } catch (Exception e) {
            error("【{}】任务执行异常, e: {}", getJobName(), ExceptionUtils.getStackTrace(e));
        }
    }


    abstract void handle(String networkId);

}
