package cn.tigger.datatransfer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.flink.streaming.connectors.elasticsearch.ActionRequestFailureHandler;
import org.apache.flink.streaming.connectors.elasticsearch.RequestIndexer;
import org.elasticsearch.action.ActionRequest;

import java.io.Serializable;

/**
 *
 * @author tigger
 * 2024/2/26 16:39
 **/
@Slf4j
public class EsActionRequestFailureHandler implements ActionRequestFailureHandler, Serializable {

    @Override
    public void onFailure(ActionRequest actionRequest, Throwable throwable, int i, RequestIndexer requestIndexer) throws Throwable {
        log.info("buck error: {}", ExceptionUtils.getStackTrace(throwable));
    }
}
