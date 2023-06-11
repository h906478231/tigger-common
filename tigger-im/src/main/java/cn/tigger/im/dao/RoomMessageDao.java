package cn.tigger.im.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.tigger.im.entity.RoomMessage;

/**
 * 群聊记录(GroupMessage)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:54
 */
public interface RoomMessageDao extends BaseMapper<RoomMessage> {



}

