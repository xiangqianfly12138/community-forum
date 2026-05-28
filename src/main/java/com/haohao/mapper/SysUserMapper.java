package com.haohao.mapper;

import com.haohao.entity.po.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据ID查询用户
     */
    SysUser selectById(@Param("id") Long id);

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     */
    SysUser selectByEmail(@Param("email") String email);

    /**
     * 根据手机号查询用户
     */
    SysUser selectByPhone(@Param("phone") String phone);

    /**
     * 检查用户名是否存在
     */
    Integer countByUsername(@Param("username") String username);

    /**
     * 检查邮箱是否存在
     */
    Integer countByEmail(@Param("email") String email);

    /**
     * 检查手机号是否存在
     */
    Integer countByPhone(@Param("phone") String phone);

    /**
     * 插入用户
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     */
    int updateById(SysUser user);

    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新登录信息
     */
    int updateLoginInfo(@Param("id") Long id, @Param("loginIp") String loginIp, 
                        @Param("loginTime") LocalDateTime loginTime);

    /**
     * 更新用户状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 逻辑删除用户
     */
    int deleteById(@Param("id") Long id);

    /**
     * 查询用户列表
     */
    List<SysUser> selectList(@Param("username") String username,
                             @Param("phone") String phone,
                             @Param("status") Integer status);

    /**
     * 查询用户总数
     */
    Long selectCount(@Param("username") String username,
                     @Param("phone") String phone,
                     @Param("status") Integer status);

    /**
     * 更新用户头像和昵称
     */
    int updateProfile(@Param("id") Long id, 
                      @Param("nickname") String nickname, 
                      @Param("avatar") String avatar);
}
