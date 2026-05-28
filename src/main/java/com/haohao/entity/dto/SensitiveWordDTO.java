package com.haohao.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 敏感词DTO
 *
 * @author haohao
 */
@Data
public class SensitiveWordDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 敏感词ID（更新时必填） */
    private Long id;

    /** 敏感词 */
    @NotBlank(message = "敏感词不能为空")
    private String word;

    /** 分类 */
    private String category;

    /** 严重等级：1-低 2-中 3-高 */
    @NotNull(message = "严重等级不能为空")
    private Integer level;

    /** 状态：0-禁用 1-启用 */
    private Integer status;
}
