package cn.tigger.wechatbatch.core.tool.sqllogcount;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author tigger
 * 2024/9/19 16:57
 **/
@Slf4j
public class CountSqlWriter implements ItemWriter<List<String>> {


    @Override
    public void write(List<? extends List<String>> items) throws Exception {
        if (items.isEmpty()) {
            return;
        }
        List<String> list = new ArrayList<>();
        for (List<String> item : items) {
            if (item.isEmpty()) {
                continue;
            }
            list.addAll(item);
        }
        log.info("size: {}", list.size());

        Map<String, String> map = SqlLogCountJobConfig.TimeCounter.get();
        List<String> findUserTime = new ArrayList<>();
        map.forEach((k, v) -> {
            findUserTime.add(k.concat("&&&").concat(v));
        });
        for (String corpInfo : findUserTime) {
            log.info(corpInfo);
        }

        String collect = list.stream().collect(Collectors.joining(","));
        if (collect.isEmpty()) {
            return;
        }
//        log.info(collect);
    }
}
