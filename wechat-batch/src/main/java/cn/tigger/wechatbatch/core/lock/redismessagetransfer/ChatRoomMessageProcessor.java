package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.batch.item.ItemProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author tigger
 * 2024/9/19 16:37
 **/
@Slf4j
public class ChatRoomMessageProcessor implements ItemProcessor<List<RedisMessageModel>, List<String>> {

    private final LockMapper lockMapper;

    public ChatRoomMessageProcessor(LockMapper lockMapper) {
        this.lockMapper = lockMapper;
    }

    @Override
    public List<String> process(List<RedisMessageModel> item) {
        if(CollectionUtils.isEmpty(item)){
            return new ArrayList<>();
        }

        Set<UinMsgId> selectList = item.stream().map(it -> UinMsgId.of(it.getUin(), it.getMsgId())).collect(Collectors.toSet());
        List<UinMsgId> existList = lockMapper.selectMsgByUinAndMsgIdListForChatRoom(selectList);
        existList.forEach(selectList::remove);
        List<String> processors = new ArrayList<>();
        for (RedisMessageModel redisMessageModel : item) {
            UinMsgId uinMsgId = UinMsgId.of(redisMessageModel.getUin(), redisMessageModel.getMsgId());
            if(selectList.contains(uinMsgId)){
                processors.add(redisMessageModel.getContent());
            }
        }
        log.info("processors: {}", processors.size());
        return processors;
    }


}
