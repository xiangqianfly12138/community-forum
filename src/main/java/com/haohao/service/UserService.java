package com.haohao.service;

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

import java.util.List;

/**
 * 用户服务接口
 *
 * @author haohao
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     */
    void register(RegisterDTO registerDTO);

    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @param ip       登录IP
     * @return 登录结果
     */
    LoginVO login(LoginDTO loginDTO, String ip);

    /**
     * 用户登出
     *
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 获取当前用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 更新用户信息
     *
     * @param userId        用户ID
     * @param userUpdateDTO 更新信息
     */
    void updateUserInfo(Long userId, UserUpdateDTO userUpdateDTO);

    /**
     * 更新用户资料（个人主页）
     *
     * @param userId              用户ID
     * @param userProfileUpdateDTO 用户资料更新信息
     */
    void updateUserProfile(Long userId, UserProfileUpdateDTO userProfileUpdateDTO);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param passwordDTO 密码信息
     */
    void updatePassword(Long userId, PasswordDTO passwordDTO);

    /**
     * 刷新Token
     *
     * @param refreshToken 刷新令牌
     * @return 新的登录信息
     */
    LoginVO refreshToken(String refreshToken);

    /**
     * 获取用户菜单列表
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<MenuVO> getUserMenus(Long userId);

    /**
     * 获取用户帖子列表
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 帖子列表
     */
    PageVO<PostListVO> getUserPosts(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户收藏列表
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 收藏列表
     */
    PageVO<PostListVO> getUserCollections(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户评论列表
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 评论列表
     */
    PageVO<CommentVO> getUserComments(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 关注用户
     */
    void followUser(Long userId, Long targetUserId);

    /**
     * 取消关注
     */
    void unfollowUser(Long userId, Long targetUserId);

    /**
     * 是否已关注
     */
    boolean isFollowing(Long userId, Long targetUserId);

    /**
     * 获取与当前用户互相关注的用户列表（好友）
     */
    List<UserVO> getMutualFriends(Long userId);

    /**
     * 获取当前用户的关注列表（仅本人可查）
     */
    PageVO<UserVO> getFollowings(Long currentUserId, Long targetUserId, Integer pageNum, Integer pageSize);

    /**
     * 获取当前用户的粉丝列表（仅本人可查）
     */
    PageVO<UserVO> getFollowers(Long currentUserId, Long targetUserId, Integer pageNum, Integer pageSize);

    // ==================== 管理员接口 ====================

    /**
     * 管理员获取用户列表
     *
     * @param keyword 关键词（用户名/昵称/手机号）
     * @param status  状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 用户列表
     */
    com.haohao.entity.vo.PageVO<UserVO> getAdminUserList(String keyword, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 管理员更新用户状态
     *
     * @param userId 用户ID
     * @param status 状态
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 管理员删除用户
     *
     * @param userId 用户ID
     */
    void adminDeleteUser(Long userId);

    /**
     * 管理员重置用户密码
     *
     * @param userId 用户ID
     */
    void resetUserPassword(Long userId);

    /**
     * 管理员更新用户信息（头像、昵称）
     *
     * @param userId   用户ID
     * @param nickname 昵称
     * @param avatar   头像地址
     */
    void adminUpdateUserProfile(Long userId, String nickname, String avatar);
}