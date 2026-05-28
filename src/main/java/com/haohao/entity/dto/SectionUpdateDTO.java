package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新板块DTO
 *
 * @author haohao
 */
@Data
public class SectionUpdateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 板块ID */
    @NotNull(message = "板块ID不能为空")
    private Long id;

    /** 父板块ID */
    private Long parentId;

    /** 板块名称 */
    @NotBlank(message = "板块名称不能为空")
    @Size(max = 50, message = "板块名称长度不能超过50个字符")
    private String sectionName;

    /** 板块描述 */
    @Size(max = 500, message = "板块描述长度不能超过500个字符")
    private String description;

    /** 板块图标 */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 状态：0-禁用 1-正常 */
    private Integer status;
}
