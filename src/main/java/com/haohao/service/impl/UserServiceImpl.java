package com.haohao.service.impl;

import com.haohao.CommunityForumApplication;
import com.haohao.common.CacheConstants;
import com.haohao.common.Constants;
import com.haohao.common.ResultCode;
import com.haohao.entity.dto.LoginDTO;
import com.haohao.entity.dto.PasswordDTO;
import com.haohao.entity.dto.RegisterDTO;
import com.haohao.entity.dto.UserProfileUpdateDTO;
import com.haohao.entity.dto.UserUpdateDTO;
import com.haohao.entity.po.SysMenu;
import com.haohao.entity.po.SysUser;
import com.haohao.entity.po.SysUserRole;
import com.haohao.entity.po.UserFollow;
import com.haohao.entity.vo.CommentVO;
import com.haohao.entity.vo.LoginVO;
import com.haohao.entity.vo.MenuVO;
import com.haohao.entity.vo.PageVO;
import com.haohao.entity.vo.PostListVO;
import com.haohao.entity.vo.UserVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.SysMenuMapper;
import com.haohao.mapper.SysRoleMapper;
import com.haohao.mapper.SysUserMapper;
import com.haohao.mapper.SysUserRoleMapper;
import com.haohao.mapper.UserFollowMapper;
import com.haohao.mapper.ForumPostMapper;
import com.haohao.mapper.ForumCollectMapper;
import com.haohao.mapper.ForumCommentMapper;
import com.haohao.service.UserService;
import com.haohao.service.SensitiveWordService;
import com.haohao.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final UserFollowMapper userFollowMapper;
    private final ForumPostMapper forumPostMapper;
    private final ForumCollectMapper forumCollectMapper;
    private final ForumCommentMapper forumCommentMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SensitiveWordService sensitiveWordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO registerDTO) {
        // 检查两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次密码不一致");
        }

        // 检查用户名是否已存在
        if (userMapper.countByUsername(registerDTO.getUsername()) > 0) {
            throw new BusinessException(ResultCode.USER_EXIST);
        }

        // 检查邮箱是否已存在
        if (registerDTO.getEmail() != null && userMapper.countByEmail(registerDTO.getEmail()) > 0) {
            throw new BusinessException(ResultCode.EMAIL_EXIST);
        }

        // 检查手机号是否已存在
        if (registerDTO.getPhone() != null && userMapper.countByPhone(registerDTO.getPhone()) > 0) {
            throw new BusinessException(ResultCode.PHONE_EXIST);
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setAvatar(Constants.DEFAULT_AVATAR);
        user.setGender(0);
        user.setStatus(Constants.STATUS_NORMAL);
        user.setDeleted(Constants.NOT_DELETED);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);

        // 分配默认角色（普通用户）
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L); // 普通用户角色ID
        userRoleMapper.insert(userRole);

        log.info("用户注册成功: {}", user.getUsername());
    }

    @Override
    public LoginVO login(LoginDTO loginDTO, String ip) {
        // 查询用户
        SysUser user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        // 检查用户状态
        if (Constants.STATUS_DISABLE.equals(user.getStatus())) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 更新登录信息
        userMapper.updateLoginInfo(user.getId(), ip, LocalDateTime.now());

        // 生成Token
        String accessToken = jwtUtils.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());

        // 将Token存入Redis
        final String redisKey = Constants.REDIS_TOKEN_PREFIX + user.getId();
        redisTemplate.opsForValue().set(redisKey, accessToken, jwtUtils.getExpirationSeconds(), TimeUnit.SECONDS);

        // 构建返回结果
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(jwtUtils.getExpirationSeconds());
        loginVO.setUserInfo(buildUserVO(user));

        log.info("用户登录成功: {}", user.getUsername());
        return loginVO;
    }

    @Override
    public void logout(Long userId) {
        // 从 Redis 中删除 Token
        String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
        log.info("用户登出成功, userId: {}", userId);
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }
        return buildUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, UserUpdateDTO userUpdateDTO) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        // 检查邮箱是否已被他人使用
        if (userUpdateDTO.getEmail() != null && !userUpdateDTO.getEmail().equals(user.getEmail())) {
            if (userMapper.countByEmail(userUpdateDTO.getEmail()) > 0) {
                throw new BusinessException(ResultCode.EMAIL_EXIST);
            }
        }

        // 检查手机号是否已被他人使用
        if (userUpdateDTO.getPhone() != null && !userUpdateDTO.getPhone().equals(user.getPhone())) {
            if (userMapper.countByPhone(userUpdateDTO.getPhone()) > 0) {
                throw new BusinessException(ResultCode.PHONE_EXIST);
            }
        }

        // 更新用户信息（只更新非空字段）
        if (userUpdateDTO.getNickname() != null) {
            user.setNickname(userUpdateDTO.getNickname());
        }
        if (userUpdateDTO.getEmail() != null) {
            user.setEmail(userUpdateDTO.getEmail());
        }
        if (userUpdateDTO.getPhone() != null) {
            user.setPhone(userUpdateDTO.getPhone());
        }
        if (userUpdateDTO.getAvatar() != null) {
            user.setAvatar(userUpdateDTO.getAvatar());
        }
        if (userUpdateDTO.getGender() != null) {
            user.setGender(userUpdateDTO.getGender());
        }
        if (userUpdateDTO.getBirthday() != null) {
            user.setBirthday(userUpdateDTO.getBirthday());
        }
        if (userUpdateDTO.getSignature() != null) {
            user.setSignature(userUpdateDTO.getSignature());
        }
        user.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(user);
        log.info("用户信息更新成功, userId: {}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserProfile(Long userId, UserProfileUpdateDTO userProfileUpdateDTO) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        // 更新用户资料
        user.setNickname(userProfileUpdateDTO.getNickname());
        user.setAvatar(userProfileUpdateDTO.getAvatar());
        user.setSignature(userProfileUpdateDTO.getBio());
        if (userProfileUpdateDTO.getGender() != null) {
            user.setGender(userProfileUpdateDTO.getGender());
        }
        if (userProfileUpdateDTO.getBirthday() != null) {
            user.setBirthday(userProfileUpdateDTO.getBirthday());
        }
        user.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(user);
        log.info("用户资料更新成功, userId: {}", userId);
    }

    @Override
    public void updatePassword(Long userId, PasswordDTO passwordDTO) {
        // 检查两次密码是否一致
        if (!passwordDTO.getNewPassword().equals(passwordDTO.getConfirmPassword())) {
            throw new BusinessException("两次密码不一致");
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        // 验证旧密码
        if (!passwordEncoder.matches(passwordDTO.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(passwordDTO.getNewPassword());
        userMapper.updatePassword(userId, encodedPassword);

        // 修改密码后登出，需要重新登录
        logout(userId);

        log.info("用户密码修改成功, userId: {}", userId);
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        // 验证刷新Token
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

        Long userId = jwtUtils.getUserIdFromToken(refreshToken);
        String username = jwtUtils.getUsernameFromToken(refreshToken);

        // 查询用户
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        if (Constants.STATUS_DISABLE.equals(user.getStatus())) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 生成新Token
        String newAccessToken = jwtUtils.generateToken(userId, username);
        String newRefreshToken = jwtUtils.generateRefreshToken(userId, username);

        // 更新Redis中的Token
        final String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
        redisTemplate.opsForValue().set(redisKey, newAccessToken, jwtUtils.getExpirationSeconds(), TimeUnit.SECONDS);

        // 构建返回结果
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(newAccessToken);
        loginVO.setRefreshToken(newRefreshToken);
        loginVO.setExpiresIn(jwtUtils.getExpirationSeconds());
        loginVO.setUserInfo(buildUserVO(user));

        return loginVO;
    }

    /**
     * 构建UserVO
     */
    private UserVO buildUserVO(SysUser user) {
        UserVO userVO = new UserVO();
        userVO.setId(user.getId());
        userVO.setUsername(user.getUsername());
        userVO.setNickname(user.getNickname());
        userVO.setEmail(user.getEmail());
        userVO.setPhone(user.getPhone());
        userVO.setAvatar(user.getAvatar());
        userVO.setGender(user.getGender());
        userVO.setBirthday(user.getBirthday());
        userVO.setSignature(user.getSignature());
        userVO.setStatus(user.getStatus());
        userVO.setCreateTime(user.getCreateTime());

        // 获取角色列表
        List<String> roles = roleMapper.selectRoleKeysByUserId(user.getId());
        userVO.setRoles(roles);

        // 获取权限列表（缓存）
        List<String> permissions = getUserPermissions(user.getId());
        userVO.setPermissions(permissions);

        // 关注统计
        userVO.setFollowCount(userFollowMapper.countFollowings(user.getId()));
        userVO.setFollowerCount(userFollowMapper.countFollowers(user.getId()));
        userVO.setLikeCount(0L);

        return userVO;
    }

    @Override
    public List<MenuVO> getUserMenus(Long userId) {
        String key = CacheConstants.USER_MENU_KEY + userId;
        @SuppressWarnings("unchecked")
        List<MenuVO> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, List.class);
        if (cached != null) {
            //noinspection unchecked
            return new ArrayList<>((List<MenuVO>) cached);
        }

        // 查询用户菜单列表
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        // 构建菜单树
        List<MenuVO> tree = buildMenuTree(menus, 0L);
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, tree, CacheConstants.USER_MENU_TTL, 120);
        return tree;
    }

    /**
     * 构建菜单树
     */
    private List<MenuVO> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<MenuVO> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId().equals(parentId)) {
                MenuVO menuVO = new MenuVO();
                menuVO.setId(menu.getId());
                menuVO.setParentId(menu.getParentId());
                menuVO.setMenuName(menu.getMenuName());
                menuVO.setMenuType(menu.getMenuType());
                menuVO.setPath(menu.getPath());
                menuVO.setComponent(menu.getComponent());
                menuVO.setPerms(menu.getPerms());
                menuVO.setIcon(menu.getIcon());
                menuVO.setSort(menu.getSort());
                // 递归构建子菜单
                List<MenuVO> children = buildMenuTree(menus, menu.getId());
                if (!children.isEmpty()) {
                    menuVO.setChildren(children);
                }
                tree.add(menuVO);
            }
        }
        return tree;
    }

    /**
     * 获取用户权限（缓存）
     */
    private List<String> getUserPermissions(Long userId) {
        String key = CacheConstants.USER_PERM_KEY + userId;
        @SuppressWarnings("unchecked")
        List<String> cached = CommunityForumApplication.CacheHelper.getValue(redisTemplate, key, List.class);
        if (cached != null) {
            //noinspection unchecked
            return new ArrayList<>((List<String>) cached);
        }
        List<String> permissions = menuMapper.selectPermsByUserId(userId);
        CommunityForumApplication.CacheHelper.setValue(redisTemplate, key, permissions, CacheConstants.USER_MENU_TTL, 120);
        return permissions;
    }

    /**
     * 简单列表分页切片
     */
    private <T> List<T> paginate(List<T> list, Integer pageNum, Integer pageSize) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        int page = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int fromIndex = (page - 1) * size;
        if (fromIndex >= list.size()) {
            return new ArrayList<>();
        }
        int toIndex = Math.min(fromIndex + size, list.size());
        return list.subList(fromIndex, toIndex);
    }

    @Override
    public PageVO<PostListVO> getUserPosts(Long userId, Integer pageNum, Integer pageSize) {
        List<PostListVO> all = forumPostMapper.selectByUserId(userId, Constants.STATUS_NORMAL, Constants.AUDIT_PASS);
        long total = all == null ? 0 : all.size();
        List<PostListVO> pageList = paginate(all, pageNum, pageSize);
        // 敏感词脱敏，保证个人主页列表也看不到原文
        if (pageList != null && !pageList.isEmpty()) {
            for (PostListVO post : pageList) {
                post.setTitle(sensitiveWordService.replaceSensitiveWords(post.getTitle(), "*"));
                post.setSummary(sensitiveWordService.replaceSensitiveWords(post.getSummary(), "*"));
            }
        }
        return new PageVO<>(pageNum, pageSize, total, pageList);
    }

    @Override
    public PageVO<PostListVO> getUserCollections(Long userId, Integer pageNum, Integer pageSize) {
        List<PostListVO> all = forumCollectMapper.selectByUserId(userId);
        long total = all == null ? 0 : all.size();
        List<PostListVO> pageList = paginate(all, pageNum, pageSize);
        return new PageVO<>(pageNum, pageSize, total, pageList);
    }

    @Override
    public PageVO<CommentVO> getUserComments(Long userId, Integer pageNum, Integer pageSize) {
        List<CommentVO> all = forumCommentMapper.selectByUserId(userId);
        long total = all == null ? 0 : all.size();
        List<CommentVO> pageList = paginate(all, pageNum, pageSize);
        return new PageVO<>(pageNum, pageSize, total, pageList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void followUser(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException("不能关注自己");
        }
        SysUser target = userMapper.selectById(targetUserId);
        if (target == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }

        // 已关注则直接返回
        if (userFollowMapper.countExisting(userId, targetUserId) > 0) {
            return;
        }

        UserFollow follow = new UserFollow();
        follow.setUserId(userId);
        follow.setTargetUserId(targetUserId);
        follow.setCreateTime(LocalDateTime.now());
        userFollowMapper.insert(follow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollowUser(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return;
        }
        userFollowMapper.delete(userId, targetUserId);
    }

    @Override
    public boolean isFollowing(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null || userId.equals(targetUserId)) {
            return false;
        }
        return userFollowMapper.countExisting(userId, targetUserId) > 0;
    }

    @Override
    public List<UserVO> getMutualFriends(Long userId) {
        List<UserFollow> followings = userFollowMapper.selectByUser(userId); // 我关注的人
        List<UserFollow> followers = userFollowMapper.selectFollowers(userId); // 关注我的人

        if (followings == null || followings.isEmpty() || followers == null || followers.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> followingIds = followings.stream()
                .map(UserFollow::getTargetUserId)
                .collect(Collectors.toSet());
        Set<Long> followerIds = followers.stream()
                .map(UserFollow::getUserId)
                .collect(Collectors.toSet());

        followingIds.retainAll(followerIds); // 取交集即互相关注

        if (followingIds.isEmpty()) {
            return new ArrayList<>();
        }

        return followingIds.stream()
                .map(userMapper::selectById)
                .filter(Objects::nonNull)
                .map(this::buildUserVO)
                .toList();
    }

    @Override
    public PageVO<UserVO> getFollowings(Long currentUserId, Long targetUserId, Integer pageNum, Integer pageSize) {
        if (!Objects.equals(currentUserId, targetUserId)) {
            throw new BusinessException(ResultCode.ACCESS_DENIED);
        }
        int offset = (pageNum - 1) * pageSize;
        Long total = userFollowMapper.countFollowings(targetUserId);
        List<SysUser> users = userFollowMapper.selectFollowingUsers(targetUserId, offset, pageSize);
        List<UserVO> list = users == null ? new ArrayList<>() : users.stream().map(this::buildUserVO).toList();
        return new PageVO<>(pageNum, pageSize, total, list);
    }

    @Override
    public PageVO<UserVO> getFollowers(Long currentUserId, Long targetUserId, Integer pageNum, Integer pageSize) {
        if (!Objects.equals(currentUserId, targetUserId)) {
            throw new BusinessException(ResultCode.ACCESS_DENIED);
        }
        int offset = (pageNum - 1) * pageSize;
        Long total = userFollowMapper.countFollowers(targetUserId);
        List<SysUser> users = userFollowMapper.selectFollowerUsers(targetUserId, offset, pageSize);
        List<UserVO> list = users == null ? new ArrayList<>() : users.stream().map(this::buildUserVO).toList();
        return new PageVO<>(pageNum, pageSize, total, list);
    }

    // ==================== 管理员接口 ====================

    @Override
    public PageVO<UserVO> getAdminUserList(String keyword, Integer status, Integer pageNum, Integer pageSize) {
        // 查询用户列表
        List<SysUser> users = userMapper.selectList(keyword, null, status);
        Long total = userMapper.selectCount(keyword, null, status);
        
        // 分页处理
        int offset = (pageNum - 1) * pageSize;
        int endIndex = Math.min(offset + pageSize, users.size());
        List<SysUser> pageList = offset < users.size() ? users.subList(offset, endIndex) : new ArrayList<>();
        
        // 转换为UserVO
        List<UserVO> voList = pageList.stream().map(this::buildUserVO).collect(Collectors.toList());
        
        return new PageVO<>(pageNum, pageSize, total, voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, Integer status) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }
        userMapper.updateStatus(userId, status);
        
        // 如果是禁用用户，删除其Token
        if (Constants.STATUS_DISABLE.equals(status)) {
            String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
            redisTemplate.delete(redisKey);
        }
        
        log.info("管理员更新用户状态成功, userId: {}, status: {}", userId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDeleteUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }
        
        // 检查是否为管理员
        List<String> roles = roleMapper.selectRoleKeysByUserId(userId);
        if (roles.contains(Constants.ROLE_ADMIN)) {
            throw new BusinessException("不能删除管理员账号");
        }
        
        userMapper.deleteById(userId);
        
        // 删除Token
        String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
        
        log.info("管理员删除用户成功, userId: {}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetUserPassword(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }
        
        // 重置为默认密码 123456
        String defaultPassword = "123456";
        String encodedPassword = passwordEncoder.encode(defaultPassword);
        userMapper.updatePassword(userId, encodedPassword);
        
        // 删除Token，强制重新登录
        String redisKey = Constants.REDIS_TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
        
        log.info("管理员重置用户密码成功, userId: {}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateUserProfile(Long userId, String nickname, String avatar) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_EXIST);
        }
        
        // 检查是否为管理员
        List<String> roles = roleMapper.selectRoleKeysByUserId(userId);
        if (roles.contains(Constants.ROLE_ADMIN)) {
            throw new BusinessException("不能修改管理员信息");
        }
        
        // 更新用户信息
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
        }
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatar);
        }
        
        userMapper.updateProfile(userId, user.getNickname(), user.getAvatar());
        
        log.info("管理员更新用户信息成功, userId: {}, nickname: {}, avatar: {}", userId, nickname, avatar);
    }
}