package com.haohao.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 角色菜单更新DTO
 */
@Data
public class RoleMenuUpdateDTO {

    @NotNull(message = "菜单ID列表不能为空")
    private List<Long> menuIds;
}

