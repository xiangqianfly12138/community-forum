package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.RoleMenuUpdateDTO;
import com.haohao.entity.po.SysMenu;
import com.haohao.entity.po.SysRole;
import com.haohao.security.LoginUser;
import com.haohao.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "角色权限配置接口")
@RequestMapping("/admin/permission")
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "可管理的角色列表（不含超级管理员）")
    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<SysRole>> listRoles() {
        return Result.success(permissionService.listManageableRoles());
    }

    @Operation(summary = "所有菜单")
    @GetMapping("/menus")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<SysMenu>> listMenus() {
        return Result.success(permissionService.listAllMenus());
    }

    @Operation(summary = "获取角色的菜单ID列表")
    @GetMapping("/roles/{roleId}/menus")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Long>> getRoleMenus(@PathVariable Long roleId) {
        return Result.success(permissionService.getMenuIdsByRoleId(roleId));
    }

    @Operation(summary = "更新角色菜单权限")
    @PutMapping("/roles/{roleId}/menus")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateRoleMenus(@AuthenticationPrincipal LoginUser loginUser,
                                        @PathVariable Long roleId,
                                        @Valid @RequestBody RoleMenuUpdateDTO dto) {
        permissionService.updateRoleMenus(loginUser.getUserId(), roleId, dto.getMenuIds());
        return Result.success();
    }
}

