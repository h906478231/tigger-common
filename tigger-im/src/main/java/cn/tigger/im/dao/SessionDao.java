package cn.tigger.im.dao;

import cn.tigger.im.domain.vo.ContactSessionMessageVO;
import cn.tigger.im.entity.Session;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * (ImSession)表数据库访问层
 *
 * @author tigger
 * @since 2023-06-08 16:09:38
 */
public interface SessionDao extends BaseMapper<Session> {


    List<ContactSessionMessageVO> selectLastContactSessionList(@Param("userId") Long userId);
}

