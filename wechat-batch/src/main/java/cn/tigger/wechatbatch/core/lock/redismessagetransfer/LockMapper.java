package cn.tigger.wechatbatch.core.lock.redismessagetransfer;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 */
@Mapper
public interface LockMapper {
    List<UinMsgId> selectMsgByUinAndMsgIdListForContact(@Param("list") Set<UinMsgId> selectList);
    List<UinMsgId> selectMsgByUinAndMsgIdListForChatRoom(@Param("list") Set<UinMsgId> selectList);
}
