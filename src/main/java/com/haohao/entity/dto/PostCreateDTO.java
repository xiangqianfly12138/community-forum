package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建帖子DTO
 *
 * @author haohao
 */
@Data
public class PostCreateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 板块ID */
    @NotNull(message = "板块不能为空")
    private Long sectionId;

    /** 帖子标题 */
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    /** 帖子内容 */
    @NotBlank(message = "内容不能为空")
    private String content;

    /** 封面图片 */
    private String coverImage;

    /** 状态：0-草稿 1-发布 */
    private Integer status;
}
