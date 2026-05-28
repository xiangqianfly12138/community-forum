package com.haohao.controller;

import com.haohao.common.Result;
import com.haohao.entity.dto.LoginDTO;
import com.haohao.entity.dto.PasswordDTO;
import com.haohao.entity.dto.RegisterDTO;
import com.haohao.entity.dto.UserProfileUpdateDTO;
import com.haohao.entity.dto.UserUpdateDTO;
import com.haohao.entity.vo.CommentVO;
import com.haohao.entity.vo.LoginVO;
import com.haohao.entity.vo.MenuVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.UserVO;
import com.haohao.security.LoginUser;
import com.haohao.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * @author haohao
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册")
    @PostMapping("/auth/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        userService.register(registerDTO);
        return Result.success();
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/auth/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        String ip = getClientIp(request);
        LoginVO loginVO = userService.login(loginDTO, ip);
        return Result.success(loginVO);
    }

    /**
     * 刷新Token
     */
    @Operation(summary = "刷新Token")
    @PostMapping("/auth/refresh")
    public Result<LoginVO> refreshToken(@RequestParam String refreshToken) {
        LoginVO loginVO = userService.refreshToken(refreshToken);
        return Result.success(loginVO);
    }

    /**
     * 用户登出
     */
    @Operation(summary = "用户登出")
    @PostMapping("/user/logout")
    public Result<Void> logout(@AuthenticationPrincipal LoginUser loginUser) {
        userService.logout(loginUser.getUser().getId());
        return Result.success();
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/user/info")
    public Result<UserVO> getCurrentUser(@AuthenticationPrincipal LoginUser loginUser) {
        UserVO userVO = userService.getCurrentUser(loginUser.getUser().getId());
        return Result.success(userVO);
    }

    /**
     * 关注用户
     */
    @Operation(summary = "关注用户")
    @PostMapping("/user/follow/{targetUserId}")
    public Result<Void> followUser(@AuthenticationPrincipal LoginUser loginUser,
                                   @PathVariable Long targetUserId) {
        userService.followUser(loginUser.getUser().getId(), targetUserId);
        return Result.success();
    }

    /**
     * 取消关注
     */
    @Operation(summary = "取消关注")
    @DeleteMapping("/user/follow/{targetUserId}")
    public Result<Void> unfollowUser(@AuthenticationPrincipal LoginUser loginUser,
                                     @PathVariable Long targetUserId) {
        userService.unfollowUser(loginUser.getUser().getId(), targetUserId);
        return Result.success();
    }

    /**
     * 关注状态
     */
    @Operation(summary = "查询是否已关注")
    @GetMapping("/user/follow/{targetUserId}/status")
    public Result<Boolean> followStatus(@AuthenticationPrincipal LoginUser loginUser,
                                        @PathVariable Long targetUserId) {
        if (loginUser == null) {
            return Result.success(false);
        }
        boolean followed = userService.isFollowing(loginUser.getUser().getId(), targetUserId);
        return Result.success(followed);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息")
    @PutMapping("/user/info")
    public Result<Void> updateUserInfo(@AuthenticationPrincipal LoginUser loginUser,
                                       @Valid @RequestBody UserUpdateDTO userUpdateDTO) {
        userService.updateUserInfo(loginUser.getUser().getId(), userUpdateDTO);
        return Result.success();
    }

    /**
     * 更新用户资料（个人主页）
     */
    @Operation(summary = "更新用户资料")
    @PutMapping("/user/profile")
    public Result<Void> updateUserProfile(@AuthenticationPrincipal LoginUser loginUser,
                                          @Valid @RequestBody UserProfileUpdateDTO userProfileUpdateDTO) {
        userService.updateUserProfile(loginUser.getUser().getId(), userProfileUpdateDTO);
        return Result.success();
    }

    /**
     * 获取用户信息（个人主页）
     */
    @Operation(summary = "获取用户信息")
    @GetMapping("/user/profile/{userId}")
    public Result<UserVO> getUserProfile(@PathVariable Long userId) {
        UserVO userVO = userService.getCurrentUser(userId);
        return Result.success(userVO);
    }

    /**
     * 获取用户帖子列表（个人主页）
     */
    @Operation(summary = "获取用户帖子列表")
    @GetMapping("/user/profile/{userId}/posts")
    public Result<PageVO<PostListVO>> getUserPosts(@PathVariable Long userId,
                                                   @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<PostListVO> pageVO = userService.getUserPosts(userId, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 获取用户收藏列表（个人主页）
     */
    @Operation(summary = "获取用户收藏列表")
    @GetMapping("/user/profile/{userId}/collections")
    public Result<PageVO<PostListVO>> getUserCollections(@PathVariable Long userId,
                                                         @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                                         @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<PostListVO> pageVO = userService.getUserCollections(userId, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 获取用户评论列表（个人主页）
     */
    @Operation(summary = "获取用户评论列表")
    @GetMapping("/user/profile/{userId}/comments")
    public Result<PageVO<CommentVO>> getUserComments(@PathVariable Long userId,
                                                     @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                                     @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<CommentVO> pageVO = userService.getUserComments(userId, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码")
    @PutMapping("/user/password")
    public Result<Void> updatePassword(@AuthenticationPrincipal LoginUser loginUser,
                                       @Valid @RequestBody PasswordDTO passwordDTO) {
        userService.updatePassword(loginUser.getUser().getId(), passwordDTO);
        return Result.success();
    }

    /**
     * 获取当前用户菜单
     */
    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/user/menus")
    public Result<List<MenuVO>> getUserMenus(@AuthenticationPrincipal LoginUser loginUser) {
        List<MenuVO> menus = userService.getUserMenus(loginUser.getUser().getId());
        return Result.success(menus);
    }

    /**
     * 获取与当前用户互相关注的好友列表
     */
    @Operation(summary = "获取好友列表（互相关注）")
    @GetMapping("/user/friends")
    public Result<List<UserVO>> getFriends(@AuthenticationPrincipal LoginUser loginUser) {
        List<UserVO> friends = userService.getMutualFriends(loginUser.getUser().getId());
        return Result.success(friends);
    }

    /**
     * 获取当前用户的关注列表（仅本人可见）
     */
    @Operation(summary = "获取当前用户的关注列表")
    @GetMapping("/user/profile/{userId}/followings")
    public Result<PageVO<UserVO>> getFollowings(@AuthenticationPrincipal LoginUser loginUser,
                                                @PathVariable Long userId,
                                                @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                                @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<UserVO> pageVO = userService.getFollowings(loginUser.getUser().getId(), userId, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 获取当前用户的粉丝列表（仅本人可见）
     */
    @Operation(summary = "获取当前用户的粉丝列表")
    @GetMapping("/user/profile/{userId}/followers")
    public Result<PageVO<UserVO>> getFollowers(@AuthenticationPrincipal LoginUser loginUser,
                                               @PathVariable Long userId,
                                               @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
                                               @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<UserVO> pageVO = userService.getFollowers(loginUser.getUser().getId(), userId, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // ==================== 管理员接口 ====================

    /**
     * 管理员获取用户列表
     */
    @Operation(summary = "管理员获取用户列表")
    @GetMapping("/admin/users")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<PageVO<UserVO>> getAdminUserList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageVO<UserVO> pageVO = userService.getAdminUserList(keyword, status, pageNum, pageSize);
        return Result.success(pageVO);
    }

    /**
     * 管理员更新用户状态
     */
    @Operation(summary = "管理员更新用户状态")
    @PutMapping("/admin/user/{userId}/status")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('user:manage')")
    public Result<Void> updateUserStatus(
            @PathVariable Long userId,
            @Parameter(description = "状态：0-禁用 1-启用") @RequestParam Integer status) {
        userService.updateUserStatus(userId, status);
        return Result.success();
    }

    /**
     * 管理员删除用户
     */
    @Operation(summary = "管理员删除用户")
    @DeleteMapping("/admin/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('user:manage')")
    public Result<Void> adminDeleteUser(@PathVariable Long userId) {
        userService.adminDeleteUser(userId);
        return Result.success();
    }

    /**
     * 管理员重置用户密码
     */
    @Operation(summary = "管理员重置用户密码")
    @PutMapping("/admin/user/{userId}/reset-password")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('user:manage')")
    public Result<Void> resetUserPassword(@PathVariable Long userId) {
        userService.resetUserPassword(userId);
        return Result.success();
    }

    /**
     * 管理员更新用户信息（头像、昵称）
     */
    @Operation(summary = "管理员更新用户信息")
    @PutMapping("/admin/user/{userId}/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Result<Void> adminUpdateUserProfile(
            @PathVariable Long userId,
            @Parameter(description = "昵称") @RequestParam(required = false) String nickname,
            @Parameter(description = "头像地址") @RequestParam(required = false) String avatar) {
        userService.adminUpdateUserProfile(userId, nickname, avatar);
        return Result.success();
    }
}