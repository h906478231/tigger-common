package cn.tigger.im.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import cn.tigger.im.entity.Idea;

/**
 * 好友(Idea)表数据库访问层
 *
 * @author tigger
 * @since 2023-07-21 10:04:44
 */
public interface IdeaDao extends BaseMapper<Idea> {

    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<Idea> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<Idea> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<Idea> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<Idea> entities);

    List<Idea> selectIdeas(Idea idea);
}

