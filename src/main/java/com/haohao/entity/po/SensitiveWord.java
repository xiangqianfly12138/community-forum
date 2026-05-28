package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 敏感词实体类
 *
 * @author haohao
 */
@Data
public class SensitiveWord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 敏感词ID */
    private Long id;

    /** 敏感词 */
    private String word;

    /** 分类 */
    private String category;

    /** 严重等级：1-低 2-中 3-高 */
    private Integer level;

    /** 状态：0-禁用 1-启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
