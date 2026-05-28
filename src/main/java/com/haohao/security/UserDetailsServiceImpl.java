package com.haohao.security;

import com.haohao.common.Constants;
import com.haohao.common.ResultCode;
import com.haohao.entity.po.SysUser;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.SysMenuMapper;
import com.haohao.mapper.SysRoleMapper;
import com.haohao.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户认证服务实现
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("加载用户信息: {}", username);
        
        // 查询用户
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在");
        }

        // 检查用户状态
        if (!Constants.STATUS_NORMAL.equals(user.getStatus())) {
            log.warn("用户已被禁用: {}", username);
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 查询用户角色
        Set<String> roles = new HashSet<>(roleMapper.selectRoleKeysByUserId(user.getId()));
        
        // 查询用户权限
        Set<String> permissions = new HashSet<>();
        if (roles.contains(Constants.ROLE_ADMIN)) {
            // 管理员拥有所有权限
            permissions.add("*:*:*");
        } else {
            List<String> perms = menuMapper.selectPermsByUserId(user.getId());
            permissions.addAll(perms);
        }

        log.info("用户 {} 加载成功，角色: {}, 权限数量: {}", username, roles, permissions.size());
        return new LoginUser(user, roles, permissions);
    }
}
