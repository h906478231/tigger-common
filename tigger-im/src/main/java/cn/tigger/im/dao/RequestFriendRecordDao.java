package cn.tigger.im.dao;

import cn.tigger.im.domain.friend.AddFriendReqVO;
import cn.tigger.im.entity.RequestFriendRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 加粉请求记录(RequestFriendRecord)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:51
 */
public interface RequestFriendRecordDao  extends BaseMapper<RequestFriendRecord> {

    List<AddFriendReqVO> selectAddFriendReqs(@Param("userId") Long userId);
}
