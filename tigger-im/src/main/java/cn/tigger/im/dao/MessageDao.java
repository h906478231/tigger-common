package cn.tigger.im.dao;

import cn.tigger.im.domain.GetMessageDTO;
import cn.tigger.im.domain.message.MessageVO;
import cn.tigger.im.domain.model.MessageModel;
import cn.tigger.im.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 单聊记录(Message)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:57
 */
public interface MessageDao extends BaseMapper<Message> {


    List<MessageVO> selectFriendMessages(@Param("sessionIds") List<Long> sessionIds, @Param("sessionType") Integer sessionType);

    List<MessageVO> selectRoomMessages(@Param("roomId") Long roomId);
}

