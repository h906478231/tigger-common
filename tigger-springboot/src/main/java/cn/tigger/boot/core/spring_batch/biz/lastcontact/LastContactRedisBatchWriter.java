package cn.tigger.boot.core.spring_batch.biz.lastcontact;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.*;
import java.util.stream.Collectors;

/**
 * elasticSearch batch writer
 *
 * @author tigger
 * 2023/3/6 16:51
 **/
@Data
@Slf4j
public class LastContactRedisBatchWriter implements ItemWriter<LastContactModel>, InitializingBean {

    private RedisTemplate<String, String> template;

    private static final Map<String, Boolean> cache = new HashMap<>();

    public LastContactRedisBatchWriter(RedisTemplate<String, String> template) {
        this.template = template;
    }

    @Override
    public void write(List<? extends LastContactModel> items) {
        Map<String, ? extends List<? extends LastContactModel>> result = items.stream().collect(Collectors.groupingBy(it -> it.getWechatUserUin().concat("-").concat(it.getWechatUserName())));

        Iterator<? extends Map.Entry<String, ? extends List<? extends LastContactModel>>> it = result.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ? extends List<? extends LastContactModel>> next = it.next();
            String uinAndWechatUserName = next.getKey();

            Boolean exist = cache.get(uinAndWechatUserName);
            if (exist != null && exist) {
                log.info("微信号redis 数据已满, 不处理, uin: {}", uinAndWechatUserName);
                return;
            }

            List<? extends LastContactModel> userNameList = next.getValue();

            String uin = uinAndWechatUserName.split("-")[0];
            String wecahtUserName = uinAndWechatUserName.split("-")[1];

            String key = "_lastContact".concat(":").concat(uin);
//            String key = "_lastChatRoomContact".concat(":").concat(uin);
            Set<ZSetOperations.TypedTuple<String>> valuesColl = new HashSet<>();

            for (LastContactModel lastContactModel : userNameList) {
                String value = uin.concat("|").concat(lastContactModel.getUserName()).concat("|").concat(wecahtUserName);
                valuesColl.add(new DefaultTypedTuple<>(value, Double.valueOf(String.valueOf(System.currentTimeMillis()))));
            }
            Long sum = template.opsForZSet().zCard(key);
            if (sum != null && sum >= 100) {
                cache.put(uinAndWechatUserName, true);
            }
            List<ZSetOperations.TypedTuple<String>> List = new ArrayList<>(valuesColl);
            int lessAddCount = 100 - (sum == null ? 0 : sum.intValue());
            int index = Math.min(List.size(), lessAddCount);
            if (index <= 0) {
                return;
            }
            template.opsForZSet().add(key, new HashSet<>(List.subList(0, index)));
            log.info("结束处理微信号redis数据, uin: {}", uin);
        }

        log.info("结束处理当前批次redis数据");
    }

    @Override
    public void afterPropertiesSet() throws Exception {

    }
}
