package com.haohao.mapper;

import com.haohao.entity.dto.AuditQueryDTO;
import com.haohao.entity.po.ForumAudit;
import com.haohao.entity.vo.AuditRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 审核记录Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumAuditMapper {

    /**
     * 插入审核记录
     */
    int insert(ForumAudit audit);

    /**
     * 分页查询审核记录
     */
    List<AuditRecordVO> selectList(AuditQueryDTO queryDTO);

    /**
     * 查询审核记录总数
     */
    Long selectCount(AuditQueryDTO queryDTO);

    /**
     * 根据目标查询最新审核记录
     */
    ForumAudit selectLatestByTarget(@Param("targetId") Long targetId, @Param("targetType") Integer targetType);

    /**
     * 查询帖子审核记录总数
     */
    @Select("SELECT COUNT(*) FROM forum_post where audit_status = 0")
    Long selectPostCount(AuditQueryDTO queryDTO);

    /**
     * 查询评论审核记录总数
     */
    @Select("SELECT COUNT(*) FROM forum_comment where audit_status = 0")
    Long selectCommentCount(AuditQueryDTO queryDTO);
}
