package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.SectionCreateDTO;
import com.haohao.entity.dto.SectionUpdateDTO;
import com.haohao.entity.vo.SectionVO;
import com.haohao.security.LoginUser;
import com.haohao.service.SectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 板块管理控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "板块管理", description = "板块相关接口")
public class SectionController {

    private final SectionService sectionService;

    /**
     * 获取板块列表
     */
    @Operation(summary = "获取板块列表")
    @GetMapping("/sections")
    public Result<List<SectionVO>> getSectionList(
            @Parameter(description = "状态：0-禁用 1-启用") @RequestParam(required = false) Integer status) {
        List<SectionVO> list = sectionService.getSectionList(status);
        return Result.success(list);
    }

    /**
     * 获取板块树形结构
     */
    @Operation(summary = "获取板块树形结构")
    @GetMapping("/sections/tree")
    public Result<List<SectionVO>> getSectionTree() {
        List<SectionVO> tree = sectionService.getSectionTree();
        return Result.success(tree);
    }

    /**
     * 获取板块详情
     */
    @Operation(summary = "获取板块详情")
    @GetMapping("/section/{sectionId}")
    public Result<SectionVO> getSectionById(@PathVariable Long sectionId) {
        SectionVO sectionVO = sectionService.getSectionById(sectionId);
        return Result.success(sectionVO);
    }

    // ==================== 管理员接口 ====================

    /**
     * 创建板块
     */
    @Operation(summary = "创建板块")
    @PostMapping("/admin/section")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createSection(
            @AuthenticationPrincipal LoginUser loginUser,
            @Valid @RequestBody SectionCreateDTO createDTO) {
        Long sectionId = sectionService.createSection(loginUser.getUser().getId(), createDTO);
        return Result.success(sectionId);
    }

    /**
     * 更新板块
     */
    @Operation(summary = "更新板块")
    @PutMapping("/admin/section")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateSection(@Valid @RequestBody SectionUpdateDTO updateDTO) {
        sectionService.updateSection(updateDTO);
        return Result.success();
    }

    /**
     * 删除板块
     */
    @Operation(summary = "删除板块")
    @DeleteMapping("/admin/section/{sectionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteSection(@PathVariable Long sectionId) {
        sectionService.deleteSection(sectionId);
        return Result.success();
    }

    /**
     * 管理员获取所有板块列表（包含禁用的）
     */
    @Operation(summary = "管理员获取所有板块列表")
    @GetMapping("/admin/sections")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<List<SectionVO>> getAdminSectionList(
            @Parameter(description = "状态：0-禁用 1-启用") @RequestParam(required = false) Integer status) {
        List<SectionVO> list = sectionService.getSectionList(status);
        return Result.success(list);
    }
}
