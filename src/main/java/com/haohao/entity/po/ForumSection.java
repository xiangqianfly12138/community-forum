package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 板块实体类
 *
 * @author haohao
 */
@Data
public class ForumSection implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 板块ID */
    private Long id;

    /** 父板块ID */
    private Long parentId;

    /** 板块名称 */
    private String sectionName;

    /** 板块描述 */
    private String description;

    /** 板块图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 帖子数量 */
    private Integer postCount;

    /** 状态：0-禁用 1-正常 */
    private Integer status;

    /** 创建人 */
    private Long createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 是否删除：0-否 1-是 */
    private Integer deleted;
}
