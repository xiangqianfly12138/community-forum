package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新帖子DTO
 *
 * @author haohao
 */
@Data
public class PostUpdateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    @NotNull(message = "帖子ID不能为空")
    private Long id;

    /** 板块ID */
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
}
