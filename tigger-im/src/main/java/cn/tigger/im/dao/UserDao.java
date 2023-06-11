package cn.tigger.im.dao;

import java.util.List;

import cn.tigger.im.domain.vo.ContactVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.tigger.im.entity.User;

/**
 * 用户信息表(User)表数据库访问层
 *
 * @author tigger
 * @since 2023-04-27 14:47:59
 */
public interface UserDao extends BaseMapper<User> {


    List<ContactVO> selectFriendsByUserId(@Param("userId") Long userId);
}

