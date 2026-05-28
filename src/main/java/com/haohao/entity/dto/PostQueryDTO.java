package com.haohao.entity.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 帖子查询DTO
 *
 * @author haohao
 */
@Data
public class PostQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 板块ID */
    private Long sectionId;

    /** 作者ID */
    private Long userId;

    /** 关键词（标题/内容） */
    private String keyword;

    /** 审核状态 */
    private Integer auditStatus;

    /** 状态 */
    private Integer status;

    /** 是否置顶 */
    private Integer isTop;

    /** 是否精华 */
    private Integer isEssence;

    /** 排序字段 */
    private String orderBy;

    /** 排序方式：asc/desc */
    private String orderType;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页数量 */
    private Integer pageSize = 10;

    /**
     * 是否绕过缓存（后台管理实时查询）
     */
    private Boolean bypassCache;

    /**
     * 获取分页偏移量
     */
    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
