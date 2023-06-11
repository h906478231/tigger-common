package cn.tigger.im.dao;

import java.util.List;

import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.tigger.im.entity.Message;

/**
 * 单聊记录(Message)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:57
 */
public interface MessageDao extends BaseMapper<Message> {


}

