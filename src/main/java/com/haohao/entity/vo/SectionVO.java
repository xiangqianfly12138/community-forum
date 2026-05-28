package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 板块VO
 *
 * @author haohao
 */
@Data
public class SectionVO implements Serializable {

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

    /** 状态 */
    private Integer status;

    /** 子板块列表 */
    private List<SectionVO> children;
}
