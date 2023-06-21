package cn.tigger.im.dao;

import java.util.List;

import cn.tigger.im.domain.group.AnnouncementVO;
import cn.tigger.im.domain.group.GroupInfoVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.tigger.im.entity.Announcement;

/**
 * 聊天群(Announcement)表数据库访问层
 *
 * @author tigger
 * @since 2023-06-21 16:31:50
 */
public interface AnnouncementDao extends BaseMapper<Announcement> {

    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<Announcement> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<Announcement> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<Announcement> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<Announcement> entities);

    /**
     * 查询群详情
     *
     * @param roomId 群id
     * @return 详情VO
     */
    GroupInfoVO selectRoomInfo(@Param("roomId") String roomId);

    /**
     * 查询公告详情
     *
     * @param roomId
     * @return
     */
    AnnouncementVO selectAnnouncements(@Param("roomId") String roomId);
}

