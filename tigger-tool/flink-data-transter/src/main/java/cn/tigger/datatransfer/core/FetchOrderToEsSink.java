package cn.tigger.datatransfer.core;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.flink.api.common.functions.RuntimeContext;
import org.apache.flink.streaming.connectors.elasticsearch.ElasticsearchSinkFunction;
import org.apache.flink.streaming.connectors.elasticsearch.RequestIndexer;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.Requests;
import org.elasticsearch.common.xcontent.XContentType;
import org.javers.core.Changes;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.map.EntryChange;
import org.javers.core.diff.changetype.map.EntryValueChange;
import org.javers.core.diff.changetype.map.MapChange;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 *
 * @author tigger
 * 2024/2/23 9:33
 **/
@Slf4j
@Component
public class FetchOrderToEsSink implements ElasticsearchSinkFunction<String>, Serializable {
    @Override
    public void open() throws Exception {
        ElasticsearchSinkFunction.super.open();
    }

    @Override
    public void close() throws Exception {
        ElasticsearchSinkFunction.super.close();
    }

    @Override
    public void process(String element, RuntimeContext runtimeContext, RequestIndexer requestIndexer) {
        log.info("thread: {}, element: {}", Thread.currentThread().getName(), element);
        //将需要写入ES的字段依次添加到Map当中
        JSONObject jsonObject = JSON.parseObject(element);
        String type = jsonObject.getString("type").toUpperCase();
        JSONObject before = jsonObject.getJSONObject("before");
        JSONObject after = jsonObject.getJSONObject("after");
        if (type.equals(TypeEnum.CREATE.name())) {
            IndexRequest source = Requests.indexRequest()
                    .id(after.getString("network_id").concat("_").concat(after.getString("id")))
                    .index("order_tigger")
                    .source(after.toJSONString(), XContentType.JSON);
            requestIndexer.add(source);
        } else if (type.equals(TypeEnum.UPDATE.name())) {
            UpdateRequest updateRequest = new UpdateRequest("my-index",
                    after.getString("network_id").concat("_").concat(after.getString("id")));
            Map<String, Object> changeData = getChangeData(before, after);
            // 这里需要对比算法,确认变更得数据
            updateRequest.doc(changeData);
            updateRequest.detectNoop(true);
            requestIndexer.add(updateRequest);
        } else if (type.equals(TypeEnum.DELETE.name())) {
            DeleteRequest deleteRequest = Requests.deleteRequest("my-index");
            deleteRequest.id(before.getString("network_id").concat("_").concat(before.getString("id")));
            requestIndexer.add(deleteRequest);
        }


    }

    private Map<String, Object> getChangeData(JSONObject before, JSONObject after) {
        Javers javers = JaversBuilder.javers()
                .build();

        JSONObject changeData = new JSONObject();
        Diff compare = javers.compare(before, after);
        Changes changes = compare.getChanges();
        for (Change change : changes) {
            List<EntryValueChange> entryChanges = ((MapChange) change).getEntryChanges();
            for (EntryValueChange entryChange : entryChanges) {

                changeData.put(String.valueOf(entryChange.getKey()), entryChange.getRightValue());
            }
        }
        log.info("changedata: {}", changeData);
        return changeData;
    }
}
