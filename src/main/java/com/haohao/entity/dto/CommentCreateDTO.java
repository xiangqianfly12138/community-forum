package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建评论DTO
 *
 * @author haohao
 */
@Data
public class CommentCreateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    /** 父评论ID（回复评论时填写，一级评论为0或不填） */
    private Long parentId;

    /** 回复的用户ID（回复评论时填写） */
    private Long replyUserId;

    /** 评论内容 */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字")
    private String content;
}
