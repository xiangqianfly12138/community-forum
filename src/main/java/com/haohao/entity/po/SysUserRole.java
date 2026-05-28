package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户角色关联实体类
 *
 * @author haohao
 */
@Data
public class SysUserRole implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
